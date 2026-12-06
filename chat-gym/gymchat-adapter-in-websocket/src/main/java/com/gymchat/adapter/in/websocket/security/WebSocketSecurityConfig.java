package com.gymchat.adapter.in.websocket.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * T032 (parte tiempo real): el handshake {@code /ws} es público porque la autenticación ocurre en
 * el frame CONNECT ({@link JwtChannelInterceptor}).
 */
@Configuration(proxyBeanMethods = false)
public class WebSocketSecurityConfig {

  @Bean
  @Order(2)
  SecurityFilterChain webSocketSecurityFilterChain(
      HttpSecurity http, @Value("${gymchat.security.require-https:false}") boolean requireHttps) {
    http.securityMatcher("/ws/**")
        .authorizeHttpRequests(authorize -> authorize.anyRequest().permitAll())
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .csrf(AbstractHttpConfigurer::disable);
    if (requireHttps) {
      http.redirectToHttps(Customizer.withDefaults());
    }
    return http.build();
  }
}
