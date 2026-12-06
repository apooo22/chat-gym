package com.gymchat.adapter.in.rest.support;

import com.gymchat.domain.user.UserId;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/** T033: usuario autenticado de la petición, tomado del {@code sub} del JWT (R-04). */
@Component
public class CurrentUser {

  public UserId userId() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication instanceof JwtAuthenticationToken jwt) {
      return new UserId(jwt.getToken().getSubject());
    }
    throw new AuthenticationCredentialsNotFoundException("Se requiere un JWT");
  }
}
