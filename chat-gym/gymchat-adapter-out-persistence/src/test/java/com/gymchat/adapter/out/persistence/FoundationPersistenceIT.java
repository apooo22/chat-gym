package com.gymchat.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.gymchat.application.audit.AuditEntry;
import com.gymchat.application.audit.AuditType;
import com.gymchat.application.port.out.AuditLog;
import com.gymchat.application.port.out.InstitutionalChannel;
import com.gymchat.application.port.out.IntegrationEventLog;
import com.gymchat.application.port.out.UserDirectory;
import com.gymchat.domain.conversation.ConversationId;
import com.gymchat.domain.shared.Reason;
import com.gymchat.domain.user.Actor;
import com.gymchat.domain.user.GymUser;
import com.gymchat.domain.user.Role;
import com.gymchat.domain.user.TrainerRelationship;
import com.gymchat.domain.user.UserId;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

/** T019: migración V1 y adaptadores de la fase fundacional contra PostgreSQL 16. */
@SpringBootTest(classes = PersistenceTestApplication.class)
@Import(PersistenceTestApplication.PostgresContainerConfig.class)
@Transactional
class FoundationPersistenceIT {

  private static final UserId ANA = new UserId("socio-1");
  private static final UserId COACH = new UserId("coach-1");

  @Autowired private JdbcClient jdbc;
  @Autowired private UserDirectory users;
  @Autowired private AuditLog auditLog;
  @Autowired private IntegrationEventLog integrationEvents;
  @Autowired private InstitutionalChannel institutionalChannel;

  @Test
  void flywayCreatesTheFoundationSchema() {
    List<String> tables =
        jdbc.sql("select table_name from information_schema.tables where table_schema = 'public'")
            .query(String.class)
            .list();
    assertThat(tables)
        .contains(
            "gym_users",
            "trainer_relationships",
            "conversations",
            "participants",
            "audit_events",
            "integration_events");
  }

  @Test
  void theAnnouncementsChannelExists() {
    String groupType =
        jdbc.sql("select group_type from conversations where id = ?")
            .param(ConversationId.INSTITUTIONAL_CHANNEL.value())
            .query(String.class)
            .single();
    assertThat(groupType).isEqualTo("INSTITUTIONAL");
  }

  @Test
  void savesAndReadsUsers() {
    users.save(GymUser.of(ANA, "Ana", Role.MEMBER, true));
    users.save(GymUser.of(ANA, "Ana Pérez", Role.MEMBER, false));

    Optional<GymUser> found = users.findById(ANA);
    assertThat(found).contains(new GymUser(ANA, "Ana Pérez", Role.MEMBER, false, false));
    assertThat(users.findById(new UserId("nadie"))).isEmpty();
  }

  @Test
  void savesTrainerRelationships() {
    users.save(GymUser.of(ANA, "Ana", Role.MEMBER, true));
    users.save(GymUser.of(COACH, "Coach", Role.TRAINER, true));

    users.saveRelationship(TrainerRelationship.active(COACH, ANA));
    assertThat(users.hasActiveRelationship(COACH, ANA)).isTrue();

    users.saveRelationship(TrainerRelationship.active(COACH, ANA).end());
    assertThat(users.hasActiveRelationship(COACH, ANA)).isFalse();
    assertThat(users.hasActiveRelationship(ANA, COACH)).isFalse();
  }

  @Test
  void integrationEventsAreRegisteredOnce() {
    UUID eventId = UUID.randomUUID();
    assertThat(integrationEvents.registerIfNew(eventId, "USER_SYNC")).isTrue();
    assertThat(integrationEvents.registerIfNew(eventId, "USER_SYNC")).isFalse();
  }

  @Test
  void addsUsersToTheAnnouncementsChannelOnce() {
    users.save(GymUser.of(ANA, "Ana", Role.MEMBER, true));

    institutionalChannel.ensureMember(ANA);
    institutionalChannel.ensureMember(ANA);

    Integer members =
        jdbc.sql("select count(*) from participants where conversation_id = ? and user_id = ?")
            .param(ConversationId.INSTITUTIONAL_CHANNEL.value())
            .param(ANA.value())
            .query(Integer.class)
            .single();
    assertThat(members).isEqualTo(1);
  }

  @Test
  void recordsAuditEntriesWithTheCorrelationId() {
    Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
    MDC.put("correlationId", "corr-123");
    try {
      auditLog.record(
          new AuditEntry(
              AuditType.USER_SYNCED,
              Actor.system(),
              now,
              Optional.of(ConversationId.INSTITUTIONAL_CHANNEL),
              Optional.of(ANA),
              Optional.of(new Reason("alta"))));
    } finally {
      MDC.remove("correlationId");
    }

    var row =
        jdbc.sql(
                "select type, actor, affected_user_id, reason, correlation_id, occurred_at"
                    + " from audit_events")
            .query()
            .singleRow();
    assertThat(row)
        .containsEntry("type", "USER_SYNCED")
        .containsEntry("actor", "SYSTEM")
        .containsEntry("affected_user_id", "socio-1")
        .containsEntry("reason", "alta")
        .containsEntry("correlation_id", "corr-123");
  }
}
