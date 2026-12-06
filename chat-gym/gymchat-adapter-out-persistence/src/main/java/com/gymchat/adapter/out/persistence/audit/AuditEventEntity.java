package com.gymchat.adapter.out.persistence.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** Fila de {@code audit_events}: solo inserciones, sin contenido de mensajes (FR-020). */
@Entity
@Table(name = "audit_events")
public class AuditEventEntity {

  @Id private UUID id;

  @Column(nullable = false)
  private String type;

  @Column(nullable = false)
  private String actor;

  @Column(name = "occurred_at", nullable = false)
  private Instant occurredAt;

  @Column(name = "conversation_id")
  private UUID conversationId;

  @Column(name = "affected_user_id")
  private String affectedUserId;

  @Column private String reason;

  @Column(name = "correlation_id")
  private String correlationId;

  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public String getActor() {
    return actor;
  }

  public void setActor(String actor) {
    this.actor = actor;
  }

  public Instant getOccurredAt() {
    return occurredAt;
  }

  public void setOccurredAt(Instant occurredAt) {
    this.occurredAt = occurredAt;
  }

  public UUID getConversationId() {
    return conversationId;
  }

  public void setConversationId(UUID conversationId) {
    this.conversationId = conversationId;
  }

  public String getAffectedUserId() {
    return affectedUserId;
  }

  public void setAffectedUserId(String affectedUserId) {
    this.affectedUserId = affectedUserId;
  }

  public String getReason() {
    return reason;
  }

  public void setReason(String reason) {
    this.reason = reason;
  }

  public String getCorrelationId() {
    return correlationId;
  }

  public void setCorrelationId(String correlationId) {
    this.correlationId = correlationId;
  }
}
