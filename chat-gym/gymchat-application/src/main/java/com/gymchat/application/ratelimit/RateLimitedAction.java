package com.gymchat.application.ratelimit;

/** Acciones con límite de uso por usuario (R-13). */
public enum RateLimitedAction {
  SEND_MESSAGE,
  UPLOAD_ATTACHMENT,
  REPORT
}
