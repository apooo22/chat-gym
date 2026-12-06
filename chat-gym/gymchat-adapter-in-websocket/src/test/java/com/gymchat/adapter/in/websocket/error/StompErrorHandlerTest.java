package com.gymchat.adapter.in.websocket.error;

import static org.assertj.core.api.Assertions.assertThat;

import com.gymchat.contracts.model.RealtimeError;
import com.gymchat.domain.shared.ConversationNotWritableException;
import com.gymchat.domain.shared.InvalidAttachmentException;
import com.gymchat.domain.shared.InvalidValueException;
import com.gymchat.domain.shared.NotFoundException;
import com.gymchat.domain.shared.PairNotAllowedException;
import com.gymchat.domain.shared.RateLimitedException;
import com.gymchat.domain.shared.UserBlockedException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.support.MessageBuilder;
import tools.jackson.databind.json.JsonMapper;

class StompErrorHandlerTest {

  private final StompErrorHandler handler = new StompErrorHandler(JsonMapper.builder().build());

  @Test
  void keepsTheClientMessageIdOfTheCommand() {
    UUID id = UUID.randomUUID();
    byte[] payload =
        ("{\"clientMessageId\":\"" + id + "\",\"text\":\"hola\"}").getBytes(StandardCharsets.UTF_8);

    RealtimeError error =
        handler.handleDomain(
            new UserBlockedException("x"), MessageBuilder.withPayload(payload).build());

    assertThat(error.getClientMessageId()).isEqualTo(id);
    assertThat(error.getProblem().getType()).isEqualTo("/problems/user-blocked");
  }

  @Test
  void toleratesPayloadsWithoutAValidClientMessageId() {
    byte[] payload = "no-json".getBytes(StandardCharsets.UTF_8);

    RealtimeError error =
        handler.handleDomain(
            new InvalidValueException("x"), MessageBuilder.withPayload(payload).build());

    assertThat(error.getClientMessageId()).isNull();
  }

  @Test
  void mapsEveryDomainErrorToItsStatus() {
    assertThat(StompErrorHandler.statusOf(new InvalidValueException("x"))).isEqualTo(400);
    assertThat(StompErrorHandler.statusOf(new NotFoundException("x"))).isEqualTo(404);
    assertThat(StompErrorHandler.statusOf(new PairNotAllowedException("x"))).isEqualTo(422);
    assertThat(StompErrorHandler.statusOf(new InvalidAttachmentException("x"))).isEqualTo(422);
    assertThat(StompErrorHandler.statusOf(new ConversationNotWritableException("x")))
        .isEqualTo(409);
    assertThat(StompErrorHandler.statusOf(new RateLimitedException("x"))).isEqualTo(429);
  }
}
