package com.gymchat.adapter.in.websocket;

import static org.assertj.core.api.Assertions.assertThat;

import com.gymchat.adapter.in.websocket.WsTestApplication.TestEvent;
import com.gymchat.application.event.RealtimeNotification;
import com.gymchat.application.port.out.EventPublisher;
import com.gymchat.contracts.model.RealtimeError;
import com.gymchat.domain.user.UserId;
import java.lang.reflect.Type;
import java.net.URI;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.messaging.converter.ByteArrayMessageConverter;
import org.springframework.messaging.converter.CompositeMessageConverter;
import org.springframework.messaging.converter.JacksonJsonMessageConverter;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

/** T022: autenticación JWT en CONNECT y colas privadas {@code /user/queue/*} (R-03, R-18). */
@SpringBootTest(
    classes = WsTestApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(WsTestApplication.JwtTestConfig.class)
class StompAuthenticationIT {

  private static final long TIMEOUT_SECONDS = 5;

  @LocalServerPort private int port;
  @Autowired private JwtEncoder jwtEncoder;
  @Autowired private EventPublisher eventPublisher;

  private WebSocketStompClient client;
  private final BlockingQueue<String> errorFrames = new LinkedBlockingQueue<>();

  @BeforeEach
  void createClient() {
    client = new WebSocketStompClient(new StandardWebSocketClient());
    client.setMessageConverter(
        new CompositeMessageConverter(
            List.of(new ByteArrayMessageConverter(), new JacksonJsonMessageConverter())));
  }

  @AfterEach
  void stopClient() {
    client.stop();
  }

  private String token(String subject) {
    Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    JwtClaimsSet claims =
        JwtClaimsSet.builder()
            .subject(subject)
            .issuedAt(now)
            .expiresAt(now.plusSeconds(300))
            .claim("roles", List.of("MEMBER"))
            .build();
    JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();
    return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
  }

  private CompletableFuture<StompSession> connect(String authorization) {
    StompHeaders headers = new StompHeaders();
    if (authorization != null) {
      headers.add("Authorization", authorization);
    }
    headers.add("correlation-id", "corr-ws-1");
    return client.connectAsync(
        URI.create("ws://localhost:" + port + "/ws"),
        new WebSocketHttpHeaders(),
        headers,
        new StompSessionHandlerAdapter() {
          @Override
          public Type getPayloadType(StompHeaders frameHeaders) {
            return byte[].class;
          }

          @Override
          public void handleFrame(StompHeaders frameHeaders, Object payload) {
            errorFrames.add(String.valueOf(frameHeaders.getFirst("message")));
          }

          @Override
          public void handleException(
              StompSession session,
              StompCommand command,
              StompHeaders frameHeaders,
              byte[] payload,
              Throwable exception) {
            errorFrames.add(String.valueOf(exception.getMessage()));
          }
        });
  }

  private static <T> StompFrameHandler collector(Class<T> type, BlockingQueue<T> queue) {
    return new StompFrameHandler() {
      @Override
      public Type getPayloadType(StompHeaders headers) {
        return type;
      }

      @Override
      public void handleFrame(StompHeaders headers, Object payload) {
        queue.add(type.cast(payload));
      }
    };
  }

  /** Repite la acción hasta recibir respuesta: la suscripción se registra de forma asíncrona. */
  private static <T> T awaitAfter(Runnable action, BlockingQueue<T> queue)
      throws InterruptedException {
    for (int attempt = 0; attempt < 10; attempt++) {
      action.run();
      T received = queue.poll(500, TimeUnit.MILLISECONDS);
      if (received != null) {
        return received;
      }
    }
    return null;
  }

  private static void assertRejected(CompletableFuture<StompSession> future) {
    assertThat(future.isDone() && !future.isCompletedExceptionally()).isFalse();
  }

  @Test
  void rejectsConnectWithoutJwt() throws InterruptedException {
    CompletableFuture<StompSession> future = connect(null);

    assertThat(errorFrames.poll(TIMEOUT_SECONDS, TimeUnit.SECONDS)).isNotNull();
    assertRejected(future);
  }

  @Test
  void rejectsConnectWithAnInvalidJwt() throws InterruptedException {
    CompletableFuture<StompSession> future = connect("Bearer no-es-un-jwt");

    assertThat(errorFrames.poll(TIMEOUT_SECONDS, TimeUnit.SECONDS)).isNotNull();
    assertRejected(future);
  }

  @Test
  void authenticatesTheSessionWithTheJwtSubject() throws Exception {
    StompSession session =
        connect("Bearer " + token("socio-1")).get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
    BlockingQueue<Map> events = new LinkedBlockingQueue<>();
    session.subscribe("/user/queue/events", collector(Map.class, events));

    Map<?, ?> answer = awaitAfter(() -> session.send("/app/test/whoami", new byte[0]), events);

    assertThat(answer.get("user")).isEqualTo("socio-1");
  }

  @Test
  void sendsDomainErrorsToTheUserErrorQueue() throws Exception {
    StompSession session =
        connect("Bearer " + token("socio-1")).get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
    BlockingQueue<RealtimeError> errors = new LinkedBlockingQueue<>();
    session.subscribe("/user/queue/errors", collector(RealtimeError.class, errors));
    UUID clientMessageId = UUID.randomUUID();
    StompHeaders send = new StompHeaders();
    send.setDestination("/app/test/forbidden");

    RealtimeError error =
        awaitAfter(
            () -> session.send(send, Map.of("clientMessageId", clientMessageId.toString())),
            errors);

    assertThat(error).isNotNull();
    assertThat(error.getClientMessageId()).isEqualTo(clientMessageId);
    assertThat(error.getProblem().getType()).isEqualTo("/problems/forbidden");
    assertThat(error.getProblem().getStatus()).isEqualTo(403);
    assertThat(error.getProblem().getCorrelationId()).isEqualTo("corr-ws-1");
  }

  @Test
  void hidesUnexpectedErrors() throws Exception {
    StompSession session =
        connect("Bearer " + token("socio-1")).get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
    BlockingQueue<RealtimeError> errors = new LinkedBlockingQueue<>();
    session.subscribe("/user/queue/errors", collector(RealtimeError.class, errors));

    RealtimeError error = awaitAfter(() -> session.send("/app/test/boom", new byte[0]), errors);

    assertThat(error).isNotNull();
    assertThat(error.getClientMessageId()).isNull();
    assertThat(error.getProblem().getType()).isEqualTo("/problems/internal-error");
    assertThat(error.getProblem().getDetail()).doesNotContain("detalle interno");
  }

  @Test
  void onlyAllowsSubscriptionsToPrivateQueues() throws Exception {
    StompSession session =
        connect("Bearer " + token("socio-1")).get(TIMEOUT_SECONDS, TimeUnit.SECONDS);

    session.subscribe(
        "/queue/events-user-ajeno", collector(Map.class, new LinkedBlockingQueue<>()));

    assertThat(errorFrames.poll(TIMEOUT_SECONDS, TimeUnit.SECONDS)).isNotNull();
  }

  @Test
  void publishesEventsToTheRecipientsQueue() throws Exception {
    StompSession session =
        connect("Bearer " + token("coach-1")).get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
    BlockingQueue<Map> events = new LinkedBlockingQueue<>();
    session.subscribe("/user/queue/events", collector(Map.class, events));

    Map<?, ?> event =
        awaitAfter(
            () ->
                eventPublisher.publish(
                    new RealtimeNotification(
                        Set.of(new UserId("coach-1")), new TestEvent(Instant.now()))),
            events);

    assertThat(event.containsKey("occurredAt")).isTrue();
  }
}
