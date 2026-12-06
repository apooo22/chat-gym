package com.gymchat.bootstrap.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

class SecurityConfigTest {

  private final SecurityConfig config = new SecurityConfig();

  private static Jwt jwt(Jwt.Builder builder) {
    return builder.header("alg", "none").subject("coach-1").issuedAt(Instant.now()).build();
  }

  @Test
  void mapsTheRolesClaimAndTheScopesToAuthorities() {
    AbstractAuthenticationToken authentication =
        config
            .jwtAuthenticationConverter()
            .convert(
                jwt(
                    Jwt.withTokenValue("t")
                        .claim("roles", List.of("TRAINER"))
                        .claim("scope", "gymchat.integration")));

    assertThat(authentication.getName()).isEqualTo("coach-1");
    assertThat(applicationAuthorities(authentication))
        .containsExactlyInAnyOrder("ROLE_TRAINER", "SCOPE_gymchat.integration");
  }

  @Test
  void toleratesTokensWithoutRoles() {
    AbstractAuthenticationToken authentication =
        config.jwtAuthenticationConverter().convert(jwt(Jwt.withTokenValue("t")));

    assertThat(applicationAuthorities(authentication)).isEmpty();
  }

  /** Spring Security 7 añade además la autoridad del factor ({@code FACTOR_BEARER}). */
  private static List<String> applicationAuthorities(AbstractAuthenticationToken authentication) {
    return authentication.getAuthorities().stream()
        .map(GrantedAuthority::getAuthority)
        .filter(authority -> !authority.startsWith("FACTOR_"))
        .toList();
  }
}
