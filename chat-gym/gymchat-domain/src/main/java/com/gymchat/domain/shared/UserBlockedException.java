package com.gymchat.domain.shared;

/** El usuario está bloqueado y solo puede leer (FR-027). */
public final class UserBlockedException extends DomainException {

  public UserBlockedException(String message) {
    super(message);
  }

  @Override
  public String code() {
    return "user-blocked";
  }
}
