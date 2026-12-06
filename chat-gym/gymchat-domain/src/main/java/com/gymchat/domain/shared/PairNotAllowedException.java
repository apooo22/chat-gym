package com.gymchat.domain.shared;

/** Par de interlocutores no permitido en una conversación privada (FR-001). */
public final class PairNotAllowedException extends DomainException {

  public PairNotAllowedException(String message) {
    super(message);
  }

  @Override
  public String code() {
    return "pair-not-allowed";
  }
}
