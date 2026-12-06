package com.gymchat.domain.shared;

/** Adjunto de tipo o tamaño no permitido (FR-028). */
public final class InvalidAttachmentException extends DomainException {

  public InvalidAttachmentException(String message) {
    super(message);
  }

  @Override
  public String code() {
    return "attachment-invalid";
  }
}
