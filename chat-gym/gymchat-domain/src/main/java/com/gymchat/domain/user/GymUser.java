package com.gymchat.domain.user;

import com.gymchat.domain.shared.InvalidValueException;

/**
 * Proyección local de un usuario del gimnasio (R-04): la alimenta el sistema del gimnasio.
 *
 * @param active pertenece al gimnasio
 * @param erased sus datos fueron suprimidos (Habeas Data)
 */
public record GymUser(
    UserId userId, String displayName, Role role, boolean active, boolean erased) {

  public static final int DISPLAY_NAME_MAX_LENGTH = 120;

  public GymUser {
    if (userId == null) {
      throw new InvalidValueException("El usuario requiere identificador");
    }
    if (role == null) {
      throw new InvalidValueException("El usuario requiere rol");
    }
    if (displayName == null || displayName.isBlank()) {
      throw new InvalidValueException("El nombre visible es obligatorio");
    }
    displayName = displayName.strip();
    if (displayName.length() > DISPLAY_NAME_MAX_LENGTH) {
      throw new InvalidValueException("El nombre visible admite como máximo 120 caracteres");
    }
  }

  public static GymUser of(UserId userId, String displayName, Role role, boolean active) {
    return new GymUser(userId, displayName, role, active, false);
  }

  /** Aplica los datos recibidos del sistema del gimnasio. */
  public GymUser withProfile(String newDisplayName, Role newRole, boolean newActive) {
    if (erased) {
      throw new InvalidValueException("Los datos de este usuario fueron suprimidos");
    }
    return new GymUser(userId, newDisplayName, newRole, newActive, false);
  }
}
