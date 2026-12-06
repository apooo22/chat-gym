package com.gymchat.adapter.in.rest.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gymchat.adapter.in.rest.config.RestWebConfig;
import com.gymchat.adapter.in.rest.error.ProblemDetailsAdvice;
import com.gymchat.adapter.in.rest.security.RestSecurityConfig;
import com.gymchat.adapter.in.rest.support.OpenApiContract;
import com.gymchat.application.port.in.SyncGymUserUseCase;
import com.gymchat.application.port.in.SyncGymUserUseCase.SyncGymUserCommand;
import com.gymchat.application.port.in.SyncTrainerRelationshipUseCase;
import com.gymchat.domain.user.Role;
import com.gymchat.domain.user.UserId;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** T020: contrato de {@code /integrations/**} (OpenAPI) y su protección por scope. */
@WebMvcTest(controllers = IntegrationController.class)
@Import({RestSecurityConfig.class, RestWebConfig.class, ProblemDetailsAdvice.class})
class IntegrationApiIT {

  private static final UUID EVENT_ID = UUID.fromString("7f0c3c1e-0d8e-4b77-9a39-3b4e2b8d1a01");
  private static final String USER_BODY =
      """
      {"eventId":"%s","displayName":"Ana Pérez","role":"MEMBER","active":true}
      """
          .formatted(EVENT_ID);

  @Autowired private MockMvc mvc;
  @MockitoBean private SyncGymUserUseCase syncGymUser;
  @MockitoBean private SyncTrainerRelationshipUseCase syncRelationship;
  @MockitoBean private JwtDecoder jwtDecoder;

  private static JwtRequestPostProcessor gymSystem() {
    return jwt()
        .jwt(token -> token.subject("gym-system"))
        .authorities(new SimpleGrantedAuthority("SCOPE_gymchat.integration"));
  }

  private static JwtRequestPostProcessor member() {
    return jwt()
        .jwt(token -> token.subject("socio-1"))
        .authorities(new SimpleGrantedAuthority("ROLE_MEMBER"));
  }

  @Test
  void theContractDeclaresTheIntegrationOperations() {
    assertThat(OpenApiContract.methodsOf("/integrations/users/{userId}")).containsExactly("put");
    assertThat(
            OpenApiContract.methodsOf("/integrations/trainer-relationships/{trainerId}/{memberId}"))
        .containsExactlyInAnyOrder("put", "delete");
  }

  @Test
  void syncsAUserWithTheIntegrationScope() throws Exception {
    mvc.perform(
            put("/api/v1/integrations/users/socio-1")
                .with(gymSystem())
                .contentType(MediaType.APPLICATION_JSON)
                .content(USER_BODY))
        .andExpect(status().isNoContent());

    verify(syncGymUser)
        .sync(
            new SyncGymUserCommand(
                EVENT_ID, new UserId("socio-1"), "Ana Pérez", Role.MEMBER, true));
  }

  @Test
  void activatesAndEndsTrainerRelationships() throws Exception {
    String path = "/api/v1/integrations/trainer-relationships/coach-1/socio-1";

    mvc.perform(put(path).param("eventId", EVENT_ID.toString()).with(gymSystem()))
        .andExpect(status().isNoContent());
    mvc.perform(delete(path).param("eventId", EVENT_ID.toString()).with(gymSystem()))
        .andExpect(status().isNoContent());

    verify(syncRelationship).activate(EVENT_ID, new UserId("coach-1"), new UserId("socio-1"));
    verify(syncRelationship).end(EVENT_ID, new UserId("coach-1"), new UserId("socio-1"));
  }

  @Test
  void rejectsCallersWithoutTheIntegrationScope() throws Exception {
    mvc.perform(
            put("/api/v1/integrations/users/socio-1")
                .with(member())
                .contentType(MediaType.APPLICATION_JSON)
                .content(USER_BODY))
        .andExpect(status().isForbidden())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.type").value("/problems/forbidden"))
        .andExpect(jsonPath("$.status").value(403));

    verify(syncGymUser, never()).sync(any());
  }

  @Test
  void rejectsAnonymousCallers() throws Exception {
    mvc.perform(
            put("/api/v1/integrations/users/socio-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(USER_BODY))
        .andExpect(status().isUnauthorized())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.type").value("/problems/unauthorized"));
  }

  @Test
  void rejectsRequestsThatBreakTheContract() throws Exception {
    mvc.perform(
            put("/api/v1/integrations/users/socio-1")
                .with(gymSystem())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"eventId\":\"%s\",\"role\":\"MEMBER\"}".formatted(EVENT_ID)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.type").value("/problems/invalid-value"));

    mvc.perform(put("/api/v1/integrations/trainer-relationships/coach-1/socio-1").with(gymSystem()))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.type").value("/problems/invalid-value"));

    verify(syncGymUser, never()).sync(any());
  }
}
