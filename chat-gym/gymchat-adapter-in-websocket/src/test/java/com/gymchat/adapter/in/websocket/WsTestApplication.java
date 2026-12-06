package com.gymchat.adapter.in.websocket;

import com.gymchat.domain.event.DomainEvent;
import com.gymchat.domain.shared.ForbiddenException;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.Principal;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Map;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.stereotype.Controller;

/** Aplicación mínima para probar el adaptador STOMP sin bootstrap. */
@SpringBootApplication
public class WsTestApplication {

  /** Evento de prueba publicado a la cola privada de un usuario. */
  public record TestEvent(Instant occurredAt) implements DomainEvent {}

  /** Claves RSA de prueba: firman y verifican los JWT de los tests. */
  @TestConfiguration(proxyBeanMethods = false)
  public static class JwtTestConfig {

    private final KeyPair keyPair = generate();

    private static KeyPair generate() {
      try {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
      } catch (NoSuchAlgorithmException e) {
        throw new IllegalStateException(e);
      }
    }

    @Bean
    JwtDecoder jwtDecoder() {
      return NimbusJwtDecoder.withPublicKey((RSAPublicKey) keyPair.getPublic()).build();
    }

    @Bean
    JwtEncoder jwtEncoder() {
      RSAKey key =
          new RSAKey.Builder((RSAPublicKey) keyPair.getPublic())
              .privateKey((RSAPrivateKey) keyPair.getPrivate())
              .keyID("test")
              .build();
      return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(key)));
    }

    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
      return new JwtAuthenticationConverter();
    }
  }

  /** Destinos de prueba para ejercitar errores y la identidad de la sesión. */
  @Controller
  static class TestCommandsController {

    @MessageMapping("/test/forbidden")
    void forbidden() {
      throw new ForbiddenException("Operación no permitida");
    }

    @MessageMapping("/test/boom")
    void boom() {
      throw new IllegalStateException("detalle interno");
    }

    @MessageMapping("/test/whoami")
    @SendToUser(destinations = "/queue/events", broadcast = false)
    Map<String, String> whoami(Principal principal) {
      return Map.of("user", principal.getName());
    }
  }
}
