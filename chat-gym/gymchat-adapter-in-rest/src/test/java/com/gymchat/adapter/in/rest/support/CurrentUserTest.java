package com.gymchat.adapter.in.rest.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.gymchat.domain.user.UserId;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

class CurrentUserTest {

  private final CurrentUser currentUser = new CurrentUser();

  @AfterEach
  void clear() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void readsTheSubjectOfTheJwt() {
    Jwt jwt =
        Jwt.withTokenValue("t")
            .header("alg", "none")
            .subject("socio-1")
            .issuedAt(Instant.now())
            .build();
    SecurityContextHolder.getContext()
        .setAuthentication(new JwtAuthenticationToken(jwt, List.of()));

    assertThat(currentUser.userId()).isEqualTo(new UserId("socio-1"));
  }

  @Test
  void failsWithoutAJwtAuthentication() {
    assertThatThrownBy(currentUser::userId)
        .isInstanceOf(AuthenticationCredentialsNotFoundException.class);

    SecurityContextHolder.getContext()
        .setAuthentication(new TestingAuthenticationToken("socio-1", "n/a"));
    assertThatThrownBy(currentUser::userId)
        .isInstanceOf(AuthenticationCredentialsNotFoundException.class);
  }
}
