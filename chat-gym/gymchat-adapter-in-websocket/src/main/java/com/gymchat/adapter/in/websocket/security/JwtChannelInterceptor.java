package com.gymchat.adapter.in.websocket.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;

/**
 * T035: autentica la sesión STOMP con el JWT del frame CONNECT (R-04) y limita las suscripciones a
 * las colas privadas del propio usuario (R-03).
 */
@Component
public class JwtChannelInterceptor implements ChannelInterceptor {

  static final String AUTHORIZATION_HEADER = "Authorization";
  private static final String BEARER_PREFIX = "Bearer ";
  private static final String PRIVATE_QUEUES = "/user/queue/";

  private final JwtDecoder jwtDecoder;
  private final Converter<Jwt, ? extends AbstractAuthenticationToken> authenticationConverter;

  public JwtChannelInterceptor(
      JwtDecoder jwtDecoder,
      Converter<Jwt, ? extends AbstractAuthenticationToken> authenticationConverter) {
    this.jwtDecoder = jwtDecoder;
    this.authenticationConverter = authenticationConverter;
  }

  @Override
  public Message<?> preSend(Message<?> message, MessageChannel channel) {
    StompHeaderAccessor accessor =
        MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
    if (accessor == null || accessor.getCommand() == null) {
      return message;
    }
    StompCommand command = accessor.getCommand();
    if (command == StompCommand.CONNECT) {
      accessor.setUser(authenticate(message, accessor.getFirstNativeHeader(AUTHORIZATION_HEADER)));
      return message;
    }
    if ((command == StompCommand.SEND || command == StompCommand.SUBSCRIBE)
        && accessor.getUser() == null) {
      throw new MessageDeliveryException(message, "Sesión no autenticada");
    }
    if (command == StompCommand.SUBSCRIBE) {
      String destination = accessor.getDestination();
      if (destination == null || !destination.startsWith(PRIVATE_QUEUES)) {
        throw new MessageDeliveryException(message, "Destino de suscripción no permitido");
      }
    }
    return message;
  }

  private AbstractAuthenticationToken authenticate(Message<?> message, String authorization) {
    if (authorization == null || !authorization.startsWith(BEARER_PREFIX)) {
      throw new MessageDeliveryException(message, "Se requiere un token Bearer");
    }
    try {
      Jwt jwt = jwtDecoder.decode(authorization.substring(BEARER_PREFIX.length()));
      AbstractAuthenticationToken authentication = authenticationConverter.convert(jwt);
      if (authentication == null) {
        throw new MessageDeliveryException(message, "Token no válido");
      }
      return authentication;
    } catch (JwtException e) {
      throw new MessageDeliveryException(message, "Token no válido");
    }
  }
}
