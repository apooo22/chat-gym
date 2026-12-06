package com.gymchat.domain.shared;

/** La conversación no admite mensajes (archivada o cerrada, FR-024). */
public final class ConversationNotWritableException extends DomainException {

  public ConversationNotWritableException(String message) {
    super(message);
  }

  @Override
  public String code() {
    return "conversation-archived";
  }
}
