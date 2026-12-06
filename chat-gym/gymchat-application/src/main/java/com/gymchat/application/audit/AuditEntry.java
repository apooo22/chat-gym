package com.gymchat.application.audit;

import com.gymchat.domain.conversation.ConversationId;
import com.gymchat.domain.shared.InvalidValueException;
import com.gymchat.domain.shared.Reason;
import com.gymchat.domain.user.Actor;
import com.gymchat.domain.user.UserId;
import java.time.Instant;
import java.util.Optional;

/**
 * Acción relevante registrada con fecha, hora y responsable (FR-020, RN-005). Nunca contiene el
 * contenido de los mensajes.
 */
public record AuditEntry(
    AuditType type,
    Actor actor,
    Instant occurredAt,
    Optional<ConversationId> conversationId,
    Optional<UserId> affectedUserId,
    Optional<Reason> reason) {

  public AuditEntry {
    if (type == null || actor == null || occurredAt == null) {
      throw new InvalidValueException("La auditoría requiere tipo, actor y fecha");
    }
    conversationId = conversationId == null ? Optional.empty() : conversationId;
    affectedUserId = affectedUserId == null ? Optional.empty() : affectedUserId;
    reason = reason == null ? Optional.empty() : reason;
  }

  /** Acción sobre un usuario, sin conversación ni motivo. */
  public static AuditEntry aboutUser(
      AuditType type, Actor actor, Instant occurredAt, UserId affectedUserId) {
    return new AuditEntry(
        type, actor, occurredAt, Optional.empty(), Optional.of(affectedUserId), Optional.empty());
  }
}
