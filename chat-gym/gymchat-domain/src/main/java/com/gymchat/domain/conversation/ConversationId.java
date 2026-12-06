package com.gymchat.domain.conversation;

import com.gymchat.domain.shared.InvalidValueException;
import java.util.UUID;

/** Identificador de una conversación. */
public record ConversationId(UUID value) {

  /** Canal de avisos único del gimnasio, creado por la migración inicial (R-09). */
  public static final ConversationId INSTITUTIONAL_CHANNEL =
      new ConversationId(UUID.fromString("00000000-0000-0000-0000-000000000001"));

  public ConversationId {
    if (value == null) {
      throw new InvalidValueException("El identificador es obligatorio");
    }
  }

  public static ConversationId newId() {
    return new ConversationId(UUID.randomUUID());
  }

  public static ConversationId of(String text) {
    try {
      return new ConversationId(UUID.fromString(text));
    } catch (IllegalArgumentException | NullPointerException e) {
      throw new InvalidValueException("Identificador no válido: " + text);
    }
  }
}
