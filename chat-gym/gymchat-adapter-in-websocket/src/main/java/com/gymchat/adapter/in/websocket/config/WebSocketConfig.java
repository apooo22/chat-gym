package com.gymchat.adapter.in.websocket.config;

import com.gymchat.adapter.in.websocket.observability.CorrelationIdChannelInterceptor;
import com.gymchat.adapter.in.websocket.security.JwtChannelInterceptor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * T035: STOMP sobre WebSocket con el simple broker en memoria (R-03). El servidor solo envía a
 * colas privadas {@code /user/queue/*}; el cliente envía comandos a {@code /app/...}.
 */
@Configuration(proxyBeanMethods = false)
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

  public static final String ENDPOINT = "/ws";
  private static final long HEARTBEAT_MILLIS = 10_000;

  private final JwtChannelInterceptor jwtInterceptor;
  private final CorrelationIdChannelInterceptor correlationInterceptor;
  private final TaskScheduler heartbeatScheduler;
  private final String[] allowedOriginPatterns;

  public WebSocketConfig(
      JwtChannelInterceptor jwtInterceptor,
      CorrelationIdChannelInterceptor correlationInterceptor,
      @Lazy @Qualifier("messageBrokerTaskScheduler") TaskScheduler heartbeatScheduler,
      @Value("${gymchat.websocket.allowed-origin-patterns:*}") String[] allowedOriginPatterns) {
    this.jwtInterceptor = jwtInterceptor;
    this.correlationInterceptor = correlationInterceptor;
    this.heartbeatScheduler = heartbeatScheduler;
    this.allowedOriginPatterns = allowedOriginPatterns.clone();
  }

  @Override
  public void registerStompEndpoints(StompEndpointRegistry registry) {
    // La autenticación viaja en el frame CONNECT (no en cookies), por lo que el origen no
    // concede privilegios; aun así es configurable por entorno.
    registry.addEndpoint(ENDPOINT).setAllowedOriginPatterns(allowedOriginPatterns);
  }

  @Override
  public void configureMessageBroker(MessageBrokerRegistry registry) {
    registry
        .enableSimpleBroker("/queue")
        .setHeartbeatValue(new long[] {HEARTBEAT_MILLIS, HEARTBEAT_MILLIS})
        .setTaskScheduler(heartbeatScheduler);
    registry.setApplicationDestinationPrefixes("/app");
    registry.setUserDestinationPrefix("/user");
  }

  @Override
  public void configureClientInboundChannel(ChannelRegistration registration) {
    registration.interceptors(correlationInterceptor, jwtInterceptor);
  }
}
