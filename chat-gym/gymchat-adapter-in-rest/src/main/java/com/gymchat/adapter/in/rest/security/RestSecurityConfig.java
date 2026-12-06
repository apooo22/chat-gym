package com.gymchat.adapter.in.rest.security;

import com.gymchat.adapter.in.rest.error.ProblemResponses;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import tools.jackson.databind.json.JsonMapper;

/**
 * T032 (parte REST): {@code /api/**} exige JWT; {@code /api/v1/integrations/**} exige además el
 * scope {@code gymchat.integration}. Los rechazos se devuelven como Problem Details.
 */
@Configuration(proxyBeanMethods = false)
public class RestSecurityConfig {

  public static final String INTEGRATION_AUTHORITY = "SCOPE_gymchat.integration";

  @Bean
  @Order(1)
  SecurityFilterChain restSecurityFilterChain(
      HttpSecurity http,
      JsonMapper jsonMapper,
      @Value("${gymchat.security.require-https:false}") boolean requireHttps) {
    AuthenticationEntryPoint unauthorized =
        (request, response, error) -> {
          response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
          ProblemResponses.write(
              response,
              ProblemResponses.problem(
                  HttpStatus.UNAUTHORIZED,
                  "unauthorized",
                  "Unauthorized",
                  "Se requiere un token válido",
                  request),
              jsonMapper);
        };
    AccessDeniedHandler forbidden =
        (request, response, error) ->
            ProblemResponses.write(
                response,
                ProblemResponses.problem(
                    HttpStatus.FORBIDDEN,
                    "forbidden",
                    "Forbidden",
                    "No tiene permiso para esta operación",
                    request),
                jsonMapper);

    http.securityMatcher("/api/**")
        .authorizeHttpRequests(authorize ->
            authorize
                .requestMatchers("/api/v1/integrations/**")
                .hasAuthority(INTEGRATION_AUTHORITY)
                .anyRequest()
                .authenticated())
        .oauth2ResourceServer(oauth2 ->
            oauth2
                .jwt(Customizer.withDefaults())
                .authenticationEntryPoint(unauthorized)
                .accessDeniedHandler(forbidden))
        .exceptionHandling(exceptions ->
            exceptions.authenticationEntryPoint(unauthorized).accessDeniedHandler(forbidden))
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .csrf(AbstractHttpConfigurer::disable);
    if (requireHttps) {
      http.redirectToHttps(Customizer.withDefaults());
    }
    return http.build();
  }
}
