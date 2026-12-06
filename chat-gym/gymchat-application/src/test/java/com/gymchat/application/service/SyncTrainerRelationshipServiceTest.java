package com.gymchat.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.gymchat.application.MutableClock;
import com.gymchat.application.audit.AuditEntry;
import com.gymchat.application.audit.AuditType;
import com.gymchat.application.port.out.AuditLog;
import com.gymchat.application.port.out.IntegrationEventLog;
import com.gymchat.application.port.out.UserDirectory;
import com.gymchat.domain.shared.InvalidValueException;
import com.gymchat.domain.shared.NotFoundException;
import com.gymchat.domain.user.GymUser;
import com.gymchat.domain.user.Role;
import com.gymchat.domain.user.TrainerRelationship;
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
class SyncTrainerRelationshipServiceTest {

  private static final UserId COACH = new UserId("coach-1");
  private static final UserId ANA = new UserId("socio-1");

  @Mock private UserDirectory users;
  @Mock private IntegrationEventLog integrationEvents;
  @Mock private AuditLog auditLog;

  private SyncTrainerRelationshipService service;
  private UUID eventId;

  @BeforeEach
  void setUp() {
    service =
        new SyncTrainerRelationshipService(
            users, integrationEvents, auditLog, new MutableClock(Instant.EPOCH));
    eventId = UUID.randomUUID();
  }

  private void givenUsers() {
    when(integrationEvents.registerIfNew(eq(eventId), anyString())).thenReturn(true);
    when(users.findById(COACH))
        .thenReturn(Optional.of(GymUser.of(COACH, "Coach", Role.TRAINER, true)));
    when(users.findById(ANA)).thenReturn(Optional.of(GymUser.of(ANA, "Ana", Role.MEMBER, true)));
  }

  @Test
  void activatesTheRelationship() {
    givenUsers();

    service.activate(eventId, COACH, ANA);

    verify(users).saveRelationship(TrainerRelationship.active(COACH, ANA));
    ArgumentCaptor<AuditEntry> audit = ArgumentCaptor.forClass(AuditEntry.class);
    verify(auditLog).record(audit.capture());
    assertThat(audit.getValue().type()).isEqualTo(AuditType.TRAINER_RELATIONSHIP_ACTIVATED);
  }

  @Test
  void endsTheRelationship() {
    givenUsers();

    service.end(eventId, COACH, ANA);

    verify(users).saveRelationship(TrainerRelationship.active(COACH, ANA).end());
    ArgumentCaptor<AuditEntry> audit = ArgumentCaptor.forClass(AuditEntry.class);
    verify(auditLog).record(audit.capture());
    assertThat(audit.getValue().type()).isEqualTo(AuditType.TRAINER_RELATIONSHIP_ENDED);
  }

  @Test
  void requiresATrainerAndAMember() {
    when(integrationEvents.registerIfNew(eq(eventId), anyString())).thenReturn(true);
    when(users.findById(COACH))
        .thenReturn(Optional.of(GymUser.of(COACH, "Coach", Role.STAFF, true)));

    assertThatThrownBy(() -> service.activate(eventId, COACH, ANA))
        .isInstanceOf(InvalidValueException.class);
  }

  @Test
  void requiresMemberRoleForTheMember() {
    when(integrationEvents.registerIfNew(eq(eventId), anyString())).thenReturn(true);
    when(users.findById(COACH))
        .thenReturn(Optional.of(GymUser.of(COACH, "Coach", Role.TRAINER, true)));
    when(users.findById(ANA)).thenReturn(Optional.of(GymUser.of(ANA, "Ana", Role.TRAINER, true)));

    assertThatThrownBy(() -> service.activate(eventId, COACH, ANA))
        .isInstanceOf(InvalidValueException.class);
  }

  @Test
  void failsWhenAUserIsUnknown() {
    when(integrationEvents.registerIfNew(eq(eventId), anyString())).thenReturn(true);
    when(users.findById(COACH)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.activate(eventId, COACH, ANA))
        .isInstanceOf(NotFoundException.class);
  }

  @Test
  void ignoresRepeatedEvents() {
    when(integrationEvents.registerIfNew(eq(eventId), anyString())).thenReturn(false);

    service.activate(eventId, COACH, ANA);
    service.end(eventId, COACH, ANA);

    verifyNoInteractions(users, auditLog);
  }
}
