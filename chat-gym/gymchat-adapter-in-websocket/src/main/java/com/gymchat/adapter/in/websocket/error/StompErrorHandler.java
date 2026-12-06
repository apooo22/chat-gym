package com.gymchat.adapter.in.websocket.error;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.gymchat.adapter.in.websocket.observability.CorrelationIdChannelInterceptor;
import com.gymchat.contracts.model.Problem;
import com.gymchat.contracts.model.RealtimeError;
import com.gymchat.domain.shared.ConversationNotWritableException;
import com.gymchat.domain.shared.DomainException;
import com.gymchat.domain.shared.ForbiddenException;
import com.gymchat.domain.shared.InvalidAttachmentException;
import com.gymchat.domain.shared.InvalidValueException;
import com.gymchat.domain.shared.NotFoundException;
import com.gymchat.domain.shared.PairNotAllowedException;
import com.gymchat.domain.shared.RateLimitedException;
import com.gymchat.domain.shared.UserBlockedException;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.messaging.Message;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.web.bind.annotation.ControllerAdvice;
import tools.jackson.databind.json.JsonMapper;

/**
 * T036: errores de los comandos STOMP a {@code /user/queue/errors} con el esquema {@code
 * RealtimeError} (Problem de R-18 más el {@code clientMessageId} afectado).
 */
@ControllerAdvice(basePackages = "com.gymchat.adapter.in.websocket")
public class StompErrorHandler {

  static final String ERRORS_QUEUE = "/queue/errors";
  private static final Logger LOG = LoggerFactory.getLogger(StompErrorHandler.class);

  private final JsonMapper jsonMapper;

  public StompErrorHandler(JsonMapper jsonMapper) {
    this.jsonMapper = jsonMapper;
  }

  @MessageExceptionHandler(DomainException.class)
  @SendToUser(destinations = ERRORS_QUEUE, broadcast = false)
  public RealtimeError handleDomain(DomainException error, Message<?> message) {
    return realtimeError(message, error.code(), statusOf(error), error.getMessage());
  }

  @MessageExceptionHandler(Exception.class)
  @SendToUser(destinations = ERRORS_QUEUE, broadcast = false)
  public RealtimeError handleUnexpected(Exception error, Message<?> message) {
    LOG.error("Error no controlado en un comando STOMP", error);
    return realtimeError(message, "internal-error", 500, "Ocurrió un error inesperado");
  }

  static int statusOf(DomainException error) {
    return switch (error) {
      case InvalidValueException _ -> 400;
      case ForbiddenException _, UserBlockedException _ -> 403;
      case NotFoundException _ -> 404;
      case PairNotAllowedException _, InvalidAttachmentException _ -> 422;
      case ConversationNotWritableException _ -> 409;
      case RateLimitedException _ -> 429;
    };
  }

  private RealtimeError realtimeError(Message<?> message, String code, int status, String detail) {
    Problem problem =
        new Problem("/problems/" + code, code, status)
            .detail(detail)
            .instance(SimpMessageHeaderAccessor.getDestination(message.getHeaders()))
            .correlationId(MDC.get(CorrelationIdChannelInterceptor.MDC_KEY));
    return new RealtimeError(problem).clientMessageId(clientMessageIdOf(message));
  }

  private UUID clientMessageIdOf(Message<?> message) {
    if (!(message.getPayload() instanceof byte[] payload) || payload.length == 0) {
      return null;
    }
    try {
      return jsonMapper.readValue(payload, CommandReference.class).clientMessageId();
    } catch (RuntimeException e) {
      return null;
    }
  }

  /** Solo interesa el identificador que asignó el cliente al comando. */
  @JsonIgnoreProperties(ignoreUnknown = true)
  record CommandReference(UUID clientMessageId) {}
}
