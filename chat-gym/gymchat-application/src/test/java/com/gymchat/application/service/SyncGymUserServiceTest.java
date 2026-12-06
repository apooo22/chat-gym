package com.gymchat.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.gymchat.application.MutableClock;
import com.gymchat.application.audit.AuditEntry;
import com.gymchat.application.audit.AuditType;
import com.gymchat.application.port.in.SyncGymUserUseCase.SyncGymUserCommand;
import com.gymchat.application.port.out.AuditLog;
import com.gymchat.application.port.out.InstitutionalChannel;
import com.gymchat.application.port.out.IntegrationEventLog;
import com.gymchat.application.port.out.UserDirectory;
import com.gymchat.domain.user.GymUser;
import com.gymchat.domain.user.Role;
import com.gymchat.domain.user.UserId;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SyncGymUserServiceTest {

  private static final Instant NOW = Instant.parse("2026-12-05T10:00:00Z");
  private static final UserId ANA = new UserId("socio-1");

  @Mock private UserDirectory users;
  @Mock private IntegrationEventLog integrationEvents;
  @Mock private InstitutionalChannel institutionalChannel;
  @Mock private AuditLog auditLog;

  private SyncGymUserService service;

  @BeforeEach
  void setUp() {
    service =
        new SyncGymUserService(
            users, integrationEvents, institutionalChannel, auditLog, new MutableClock(NOW));
  }

  @Test
  void createsANewActiveUserAndAddsItToTheAnnouncementsChannel() {
    UUID eventId = UUID.randomUUID();
    when(integrationEvents.registerIfNew(eq(eventId), anyString())).thenReturn(true);
    when(users.findById(ANA)).thenReturn(Optional.empty());

    service.sync(new SyncGymUserCommand(eventId, ANA, "Ana", Role.MEMBER, true));

    verify(users).save(GymUser.of(ANA, "Ana", Role.MEMBER, true));
    verify(institutionalChannel).ensureMember(ANA);
    ArgumentCaptor<AuditEntry> audit = ArgumentCaptor.forClass(AuditEntry.class);
    verify(auditLog).record(audit.capture());
    assertThat(audit.getValue().type()).isEqualTo(AuditType.USER_SYNCED);
    assertThat(audit.getValue().actor().isSystem()).isTrue();
    assertThat(audit.getValue().affectedUserId()).contains(ANA);
    assertThat(audit.getValue().occurredAt()).isEqualTo(NOW);
  }

  @Test
  void updatesAnExistingUser() {
    UUID eventId = UUID.randomUUID();
    when(integrationEvents.registerIfNew(eq(eventId), anyString())).thenReturn(true);
    when(users.findById(ANA)).thenReturn(Optional.of(GymUser.of(ANA, "Ana", Role.MEMBER, true)));

    service.sync(new SyncGymUserCommand(eventId, ANA, "Ana P", Role.MEMBER, false));

    verify(users).save(new GymUser(ANA, "Ana P", Role.MEMBER, false, false));
    verify(institutionalChannel, never()).ensureMember(any());
  }

  @Test
  void ignoresRepeatedEvents() {
    UUID eventId = UUID.randomUUID();
    when(integrationEvents.registerIfNew(eq(eventId), anyString())).thenReturn(false);

    service.sync(new SyncGymUserCommand(eventId, ANA, "Ana", Role.MEMBER, true));

    verifyNoInteractions(users, institutionalChannel, auditLog);
  }
}
