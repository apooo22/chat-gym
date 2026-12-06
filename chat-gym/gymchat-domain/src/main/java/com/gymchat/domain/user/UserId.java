package com.gymchat.domain.user;

import com.gymchat.domain.shared.InvalidValueException;

/** Identificador de usuario: el claim {@code sub} del JWT (R-04). */
public record UserId(String value) {

  public static final int MAX_LENGTH = 255;

  public UserId {
    if (value == null || value.isBlank()) {
      throw new InvalidValueException("El identificador de usuario es obligatorio");
    }
    if (value.length() > MAX_LENGTH) {
      throw new InvalidValueException("El identificador de usuario es demasiado largo");
    }
  }
}
