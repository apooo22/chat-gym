package com.gymchat.domain.message;

import com.gymchat.domain.shared.InvalidValueException;
import java.util.UUID;

/** Identificador de un mensaje. */
public record MessageId(UUID value) {

  public MessageId {
    if (value == null) {
      throw new InvalidValueException("El identificador es obligatorio");
    }
  }

  public static MessageId newId() {
    return new MessageId(UUID.randomUUID());
  }

  public static MessageId of(String text) {
    try {
      return new MessageId(UUID.fromString(text));
    } catch (IllegalArgumentException | NullPointerException e) {
      throw new InvalidValueException("Identificador no válido: " + text);
    }
  }
}
