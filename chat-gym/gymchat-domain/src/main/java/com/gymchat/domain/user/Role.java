package com.gymchat.domain.user;

import com.gymchat.domain.shared.InvalidValueException;
import java.util.Locale;

/** Roles del gimnasio. */
public enum Role {
  MEMBER,
  TRAINER,
  STAFF,
  ADMIN;

  /** Convierte el nombre de un rol (claim {@code roles}) sin distinguir mayúsculas. */
  public static Role parse(String name) {
    if (name == null) {
      throw new InvalidValueException("El rol es obligatorio");
    }
    try {
      return Role.valueOf(name.strip().toUpperCase(Locale.ROOT));
    } catch (IllegalArgumentException e) {
      throw new InvalidValueException("Rol desconocido: " + name);
    }
  }

  /** {@code true} para el personal que modera, publica anuncios y gestiona grupos. */
  public boolean isStaffOrAdmin() {
    return this == STAFF || this == ADMIN;
  }
}
