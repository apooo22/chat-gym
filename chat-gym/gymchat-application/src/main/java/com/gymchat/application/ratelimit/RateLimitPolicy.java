package com.gymchat.application.ratelimit;

import com.gymchat.domain.shared.InvalidValueException;
import java.time.Duration;

/** Límites configurables (R-13); por defecto 30 mensajes/min, 20 adjuntos/h, 10 reportes/h. */
public record RateLimitPolicy(
    int sendMessagePerMinute, int uploadAttachmentPerHour, int reportPerHour) {

  public RateLimitPolicy {
    if (sendMessagePerMinute < 1 || uploadAttachmentPerHour < 1 || reportPerHour < 1) {
      throw new InvalidValueException("Los límites de uso deben ser positivos");
    }
  }

  public static RateLimitPolicy defaults() {
    return new RateLimitPolicy(30, 20, 10);
  }

  int capacity(RateLimitedAction action) {
    return switch (action) {
      case SEND_MESSAGE -> sendMessagePerMinute;
      case UPLOAD_ATTACHMENT -> uploadAttachmentPerHour;
      case REPORT -> reportPerHour;
    };
  }

  Duration window(RateLimitedAction action) {
    return action == RateLimitedAction.SEND_MESSAGE ? Duration.ofMinutes(1) : Duration.ofHours(1);
  }
}
