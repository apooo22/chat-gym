package com.gymchat.domain.shared;

/** El recurso no existe o no es visible para el usuario. */
public final class NotFoundException extends DomainException {

  public NotFoundException(String message) {
    super(message);
  }

  @Override
  public String code() {
    return "not-found";
  }
}
