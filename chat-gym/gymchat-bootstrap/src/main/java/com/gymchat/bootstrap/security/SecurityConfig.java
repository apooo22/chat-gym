package com.gymchat.bootstrap.security;

import java.util.ArrayList;
import java.util.Collection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

/**
 * T032: piezas comunes de seguridad. Cada adaptador declara su propia cadena ({@code /api/**} en
 * REST, {@code /ws/**} en tiempo real); aquí se definen la conversión del JWT (rol desde el claim
 * {@code roles}, R-04), la cadena de Actuator y una cadena final que deniega todo lo demás.
 */
@Configuration(proxyBeanMethods = false)
public class SecurityConfig {

  static final String ROLES_CLAIM = "roles";

  /** {@code roles} → {@code ROLE_x} y {@code scope} → {@code SCOPE_x}; principal = {@code sub}. */
  @Bean
  public JwtAuthenticationConverter jwtAuthenticationConverter() {
    JwtGrantedAuthoritiesConverter scopes = new JwtGrantedAuthoritiesConverter();
    JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
    roles.setAuthoritiesClaimName(ROLES_CLAIM);
    roles.setAuthorityPrefix("ROLE_");

    JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
    converter.setJwtGrantedAuthoritiesConverter(jwt -> {
      Collection<GrantedAuthority> authorities = new ArrayList<>(scopes.convert(jwt));
      authorities.addAll(roles.convert(jwt));
      return authorities;
    });
    return converter;
  }

  /** Sondas de salud públicas (Kubernetes/Docker); el resto de Actuator exige JWT. */
  @Bean
  @Order(3)
  SecurityFilterChain actuatorSecurityFilterChain(HttpSecurity http) {
    http.securityMatcher("/actuator/**")
        .authorizeHttpRequests(authorize ->
            authorize
                .requestMatchers("/actuator/health", "/actuator/health/**", "/actuator/info")
                .permitAll()
                .anyRequest()
                .authenticated())
        .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .csrf(AbstractHttpConfigurer::disable);
    return http.build();
  }

  /** Todo lo que no pertenece a una superficie declarada se deniega. */
  @Bean
  @Order(Ordered.LOWEST_PRECEDENCE)
  SecurityFilterChain denyAllSecurityFilterChain(HttpSecurity http) {
    http.authorizeHttpRequests(
            authorize -> authorize.requestMatchers("/error").permitAll().anyRequest().denyAll())
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .csrf(AbstractHttpConfigurer::disable);
    return http.build();
  }
}
