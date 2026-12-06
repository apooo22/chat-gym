package com.gymchat.application.service;

import com.gymchat.application.audit.AuditEntry;
import com.gymchat.application.audit.AuditType;
import com.gymchat.application.port.in.SyncTrainerRelationshipUseCase;
import com.gymchat.application.port.out.AuditLog;
import com.gymchat.application.port.out.ClockPort;
import com.gymchat.application.port.out.IntegrationEventLog;
import com.gymchat.application.port.out.UserDirectory;
import com.gymchat.domain.shared.InvalidValueException;
import com.gymchat.domain.shared.NotFoundException;
import com.gymchat.domain.user.Actor;
import com.gymchat.domain.user.GymUser;
import com.gymchat.domain.user.Role;
import com.gymchat.domain.user.TrainerRelationship;
import com.gymchat.domain.user.UserId;
import java.util.UUID;

/** Activa o termina la relación entre un entrenador y un socio. */
public final class SyncTrainerRelationshipService implements SyncTrainerRelationshipUseCase {

  static final String EVENT_TYPE = "TRAINER_RELATIONSHIP";

  private final UserDirectory users;
  private final IntegrationEventLog integrationEvents;
  private final AuditLog auditLog;
  private final ClockPort clock;

  public SyncTrainerRelationshipService(
      UserDirectory users,
      IntegrationEventLog integrationEvents,
      AuditLog auditLog,
      ClockPort clock) {
    this.users = users;
    this.integrationEvents = integrationEvents;
    this.auditLog = auditLog;
    this.clock = clock;
  }

  @Override
  public void activate(UUID eventId, UserId trainerId, UserId memberId) {
    apply(
        eventId,
        TrainerRelationship.active(trainerId, memberId),
        AuditType.TRAINER_RELATIONSHIP_ACTIVATED);
  }

  @Override
  public void end(UUID eventId, UserId trainerId, UserId memberId) {
    apply(
        eventId,
        TrainerRelationship.active(trainerId, memberId).end(),
        AuditType.TRAINER_RELATIONSHIP_ENDED);
  }

  private void apply(UUID eventId, TrainerRelationship relationship, AuditType auditType) {
    if (!integrationEvents.registerIfNew(eventId, EVENT_TYPE)) {
      return;
    }
    requireRole(relationship.trainerId(), Role.TRAINER);
    requireRole(relationship.memberId(), Role.MEMBER);
    users.saveRelationship(relationship);
    auditLog.record(
        AuditEntry.aboutUser(auditType, Actor.system(), clock.now(), relationship.memberId()));
  }

  private void requireRole(UserId userId, Role expected) {
    GymUser user =
        users
            .findById(userId)
            .orElseThrow(() -> new NotFoundException("Usuario desconocido: " + userId.value()));
    if (user.role() != expected) {
      throw new InvalidValueException(
          "El usuario " + userId.value() + " debe tener el rol " + expected);
    }
  }
}
