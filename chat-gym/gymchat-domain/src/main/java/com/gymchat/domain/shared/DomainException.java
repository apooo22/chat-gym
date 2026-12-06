package com.gymchat.domain.shared;

/**
 * Error de negocio. Cada subtipo tiene un código estable que los adaptadores traducen al {@code
 * type} de Problem Details (RFC 9457, R-18).
 */
public abstract sealed class DomainException extends RuntimeException
    permits InvalidValueException,
        ForbiddenException,
        NotFoundException,
        PairNotAllowedException,
        ConversationNotWritableException,
        UserBlockedException,
        InvalidAttachmentException,
        RateLimitedException {

  protected DomainException(String message) {
    super(message);
  }

  /** Código del problema, por ejemplo {@code pair-not-allowed}. */
  public abstract String code();
}
