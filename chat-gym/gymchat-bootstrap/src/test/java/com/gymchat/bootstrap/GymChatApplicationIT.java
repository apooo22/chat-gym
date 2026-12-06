package com.gymchat.bootstrap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gymchat.application.port.in.SyncGymUserUseCase;
import com.gymchat.application.ratelimit.RateLimitPolicy;
import com.gymchat.domain.conversation.ConversationId;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.web.servlet.MockMvc;

/** Arranque completo: wiring (T038), seguridad (T032), correlación (T037) y transacciones. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(PostgresTestcontainersConfig.class)
class GymChatApplicationIT {

  @Autowired private MockMvc mvc;
  @Autowired private JdbcClient jdbc;
  @Autowired private SyncGymUserUseCase syncGymUser;
  @Autowired private RateLimitPolicy rateLimitPolicy;

  private static JwtRequestPostProcessor gymSystem() {
    return jwt()
        .jwt(token -> token.subject("gym-system"))
        .authorities(new SimpleGrantedAuthority("SCOPE_gymchat.integration"));
  }

  @Test
  void syncsAUserEndToEndWithTheCorrelationId() throws Exception {
    String userId = "socio-" + UUID.randomUUID();
    mvc.perform(
            put("/api/v1/integrations/users/" + userId)
                .with(gymSystem())
                .header("X-Correlation-Id", "corr-boot-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"eventId":"%s","displayName":"Ana","role":"MEMBER","active":true}
                    """
                        .formatted(UUID.randomUUID())))
        .andExpect(status().isNoContent())
        .andExpect(header().string("X-Correlation-Id", "corr-boot-1"));

    assertThat(count("select count(*) from gym_users where user_id = ?", userId)).isEqualTo(1);
    assertThat(
            count(
                "select count(*) from participants where user_id = ? and conversation_id = '"
                    + ConversationId.INSTITUTIONAL_CHANNEL.value()
                    + "'",
                userId))
        .isEqualTo(1);
    assertThat(
            count(
                "select count(*) from audit_events where affected_user_id = ?"
                    + " and correlation_id = 'corr-boot-1'",
                userId))
        .isEqualTo(1);
  }

  @Test
  void rollsBackTheUseCaseWhenItFails() throws Exception {
    UUID eventId = UUID.randomUUID();
    mvc.perform(
            put("/api/v1/integrations/trainer-relationships/coach-desconocido/socio-desconocido")
                .param("eventId", eventId.toString())
                .with(gymSystem()))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.type").value("/problems/not-found"))
        .andExpect(jsonPath("$.correlationId").isNotEmpty());

    assertThat(count("select count(*) from integration_events where event_id = ?", eventId))
        .isZero();
    assertThat(AopUtils.isAopProxy(syncGymUser)).isTrue();
  }

  @Test
  void exposesOnlyTheHealthProbesAnonymously() throws Exception {
    mvc.perform(get("/actuator/health/liveness")).andExpect(status().isOk());
    mvc.perform(get("/actuator/metrics")).andExpect(status().isUnauthorized());
  }

  @Test
  void deniesEverythingOutsideTheDeclaredSurfaces() throws Exception {
    mvc.perform(get("/no-existe")).andExpect(status().is4xxClientError());
    mvc.perform(get("/api/v1/integrations/users/x")).andExpect(status().isUnauthorized());
  }

  @Test
  void readsTheRateLimitsFromConfiguration() {
    assertThat(rateLimitPolicy).isEqualTo(new RateLimitPolicy(30, 20, 10));
  }

  private int count(String sql, Object param) {
    return jdbc.sql(sql).param(param).query(Integer.class).single();
  }
}
