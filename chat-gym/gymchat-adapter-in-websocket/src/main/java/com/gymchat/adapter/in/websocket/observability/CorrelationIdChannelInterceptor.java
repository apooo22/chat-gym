package com.gymchat.adapter.in.websocket.observability;

import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import org.slf4j.MDC;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ExecutorChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

/**
 * T037 (parte STOMP): fija el {@code correlationId} de la sesión en el CONNECT (cabecera {@code
 * correlation-id} o uno nuevo) y lo pone en el MDC mientras se procesa cada frame (R-20).
 */
@Component
public class CorrelationIdChannelInterceptor implements ExecutorChannelInterceptor {

  public static final String MDC_KEY = "correlationId";
  static final String NATIVE_HEADER = "correlation-id";
  private static final Pattern SAFE_ID = Pattern.compile("[A-Za-z0-9._-]{1,64}");

  @Override
  public Message<?> preSend(Message<?> message, MessageChannel channel) {
    StompHeaderAccessor accessor =
        MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
    if (accessor != null
        && accessor.getCommand() == StompCommand.CONNECT
        && accessor.getSessionAttributes() != null) {
      accessor
          .getSessionAttributes()
          .put(MDC_KEY, sanitize(accessor.getFirstNativeHeader(NATIVE_HEADER)));
    }
    return message;
  }

  @Override
  public Message<?> beforeHandle(
      Message<?> message, MessageChannel channel, MessageHandler handler) {
    Map<String, Object> attributes =
        SimpMessageHeaderAccessor.getSessionAttributes(message.getHeaders());
    if (attributes != null && attributes.get(MDC_KEY) instanceof String correlationId) {
      MDC.put(MDC_KEY, correlationId);
    }
    return message;
  }

  @Override
  public void afterMessageHandled(
      Message<?> message, MessageChannel channel, MessageHandler handler, Exception ex) {
    MDC.remove(MDC_KEY);
  }

  static String sanitize(String candidate) {
    if (candidate != null && SAFE_ID.matcher(candidate).matches()) {
      return candidate;
    }
    return UUID.randomUUID().toString();
  }
}
