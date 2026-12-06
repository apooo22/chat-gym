package com.gymchat.domain.shared;

/** Un valor no cumple las reglas del dominio. */
public final class InvalidValueException extends DomainException {

  public InvalidValueException(String message) {
    super(message);
  }

  @Override
  public String code() {
    return "invalid-value";
  }
}
