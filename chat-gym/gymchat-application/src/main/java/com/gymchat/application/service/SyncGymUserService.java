package com.gymchat.application.service;

import com.gymchat.application.audit.AuditEntry;
import com.gymchat.application.audit.AuditType;
import com.gymchat.application.port.in.SyncGymUserUseCase;
import com.gymchat.application.port.out.AuditLog;
import com.gymchat.application.port.out.ClockPort;
import com.gymchat.application.port.out.InstitutionalChannel;
import com.gymchat.application.port.out.IntegrationEventLog;
import com.gymchat.application.port.out.UserDirectory;
import com.gymchat.domain.user.Actor;
import com.gymchat.domain.user.GymUser;

/** Sincroniza un usuario del gimnasio y lo incorpora al canal de avisos si está activo. */
public final class SyncGymUserService implements SyncGymUserUseCase {

  static final String EVENT_TYPE = "USER_SYNC";

  private final UserDirectory users;
  private final IntegrationEventLog integrationEvents;
  private final InstitutionalChannel institutionalChannel;
  private final AuditLog auditLog;
  private final ClockPort clock;

  public SyncGymUserService(
      UserDirectory users,
      IntegrationEventLog integrationEvents,
      InstitutionalChannel institutionalChannel,
      AuditLog auditLog,
      ClockPort clock) {
    this.users = users;
    this.integrationEvents = integrationEvents;
    this.institutionalChannel = institutionalChannel;
    this.auditLog = auditLog;
    this.clock = clock;
  }

  @Override
  public void sync(SyncGymUserCommand command) {
    if (!integrationEvents.registerIfNew(command.eventId(), EVENT_TYPE)) {
      return;
    }
    GymUser user =
        users
            .findById(command.userId())
            .map(existing ->
                existing.withProfile(command.displayName(), command.role(), command.active()))
            .orElseGet(() ->
                GymUser.of(
                    command.userId(), command.displayName(), command.role(), command.active()));
    users.save(user);
    if (user.active()) {
      institutionalChannel.ensureMember(user.userId());
    }
    auditLog.record(
        AuditEntry.aboutUser(AuditType.USER_SYNCED, Actor.system(), clock.now(), user.userId()));
  }
}
