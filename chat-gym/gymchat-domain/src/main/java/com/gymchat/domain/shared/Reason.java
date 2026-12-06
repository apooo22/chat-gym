package com.gymchat.domain.shared;

/** Motivo obligatorio de moderación, bloqueo y cambio de estado: 1 a 500 caracteres. */
public record Reason(String value) {

  public static final int MAX_LENGTH = 500;

  public Reason {
    if (value == null || value.isBlank()) {
      throw new InvalidValueException("El motivo es obligatorio");
    }
    value = value.strip();
    if (value.length() > MAX_LENGTH) {
      throw new InvalidValueException("El motivo admite como máximo 500 caracteres");
    }
  }
}
