package com.gymchat.domain.shared;

/** Se superó el límite de uso por usuario (R-13). */
public final class RateLimitedException extends DomainException {

  public RateLimitedException(String message) {
    super(message);
  }

  @Override
  public String code() {
    return "rate-limited";
  }
}
