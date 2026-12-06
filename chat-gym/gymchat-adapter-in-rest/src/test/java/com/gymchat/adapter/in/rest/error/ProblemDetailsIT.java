package com.gymchat.adapter.in.rest.error;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gymchat.adapter.in.rest.config.RestWebConfig;
import com.gymchat.adapter.in.rest.integration.IntegrationController;
import com.gymchat.adapter.in.rest.security.RestSecurityConfig;
import com.gymchat.adapter.in.rest.support.OpenApiContract;
import com.gymchat.application.port.in.SyncGymUserUseCase;
import com.gymchat.application.port.in.SyncTrainerRelationshipUseCase;
import com.gymchat.domain.shared.ConversationNotWritableException;
import com.gymchat.domain.shared.DomainException;
import com.gymchat.domain.shared.ForbiddenException;
import com.gymchat.domain.shared.InvalidAttachmentException;
import com.gymchat.domain.shared.InvalidValueException;
import com.gymchat.domain.shared.NotFoundException;
import com.gymchat.domain.shared.PairNotAllowedException;
import com.gymchat.domain.shared.RateLimitedException;
import com.gymchat.domain.shared.UserBlockedException;
import java.util.UUID;
import java.util.stream.Stream;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** T021: errores de dominio → {@code application/problem+json} con los {@code type} de R-18. */
@WebMvcTest(controllers = IntegrationController.class)
@Import({RestSecurityConfig.class, RestWebConfig.class, ProblemDetailsAdvice.class})
class ProblemDetailsIT {

  private static final String BODY =
      """
      {"eventId":"%s","displayName":"Ana","role":"MEMBER","active":true}
      """
          .formatted(UUID.randomUUID());

  @Autowired private MockMvc mvc;
  @MockitoBean private SyncGymUserUseCase syncGymUser;
  @MockitoBean private SyncTrainerRelationshipUseCase syncRelationship;
  @MockitoBean private JwtDecoder jwtDecoder;

  static Stream<Arguments> domainErrors() {
    return Stream.of(
        Arguments.of(new InvalidValueException("x"), 400, "/problems/invalid-value"),
        Arguments.of(new ForbiddenException("x"), 403, "/problems/forbidden"),
        Arguments.of(new NotFoundException("x"), 404, "/problems/not-found"),
        Arguments.of(new PairNotAllowedException("x"), 422, "/problems/pair-not-allowed"),
        Arguments.of(
            new ConversationNotWritableException("x"), 409, "/problems/conversation-archived"),
        Arguments.of(new UserBlockedException("x"), 403, "/problems/user-blocked"),
        Arguments.of(new InvalidAttachmentException("x"), 422, "/problems/attachment-invalid"),
        Arguments.of(new RateLimitedException("x"), 429, "/problems/rate-limited"));
  }

  private static MockHttpServletRequestBuilder syncRequest() {
    return put("/api/v1/integrations/users/socio-1")
        .with(
            jwt()
                .jwt(token -> token.subject("gym-system"))
                .authorities(new SimpleGrantedAuthority("SCOPE_gymchat.integration")))
        .contentType(MediaType.APPLICATION_JSON)
        .content(BODY);
  }

  private static ResultActions expectContractProblem(ResultActions result) throws Exception {
    for (String field : OpenApiContract.requiredFieldsOf("Problem")) {
      result.andExpect(jsonPath("$." + field).exists());
    }
    return result.andExpect(
        content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
  }

  @ParameterizedTest
  @MethodSource("domainErrors")
  void mapsDomainErrorsToProblemDetails(DomainException error, int status, String type)
      throws Exception {
    doThrow(error).when(syncGymUser).sync(any());

    expectContractProblem(mvc.perform(syncRequest()))
        .andExpect(status().is(status))
        .andExpect(jsonPath("$.type").value(type))
        .andExpect(jsonPath("$.status").value(status))
        .andExpect(jsonPath("$.instance").value("/api/v1/integrations/users/socio-1"))
        .andExpect(jsonPath("$.correlationId").value(Matchers.not(Matchers.blankOrNullString())));
  }

  @Test
  void keepsTheCorrelationIdOfTheRequest() throws Exception {
    doThrow(new ForbiddenException("x")).when(syncGymUser).sync(any());

    mvc.perform(syncRequest().header("X-Correlation-Id", "corr-42"))
        .andExpect(jsonPath("$.correlationId").value("corr-42"));
  }

  @Test
  void hidesTheDetailsOfUnexpectedErrors() throws Exception {
    doThrow(new IllegalStateException("password=secreto")).when(syncGymUser).sync(any());

    expectContractProblem(mvc.perform(syncRequest()))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.type").value("/problems/internal-error"))
        .andExpect(jsonPath("$.detail").value(Matchers.not(Matchers.containsString("secreto"))));
  }
}
