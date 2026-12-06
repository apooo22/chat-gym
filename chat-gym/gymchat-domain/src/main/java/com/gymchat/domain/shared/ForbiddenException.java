package com.gymchat.domain.shared;

/** El usuario no tiene permiso para la operación (rol o pertenencia). */
public final class ForbiddenException extends DomainException {

  public ForbiddenException(String message) {
    super(message);
  }

  @Override
  public String code() {
    return "forbidden";
  }
}
