package com.gymchat.domain.user;

import com.gymchat.domain.shared.InvalidValueException;
import java.util.Optional;

/** Responsable de una acción: un usuario o el propio sistema (acciones automáticas). */
public sealed interface Actor permits Actor.UserActor, Actor.SystemActor {

  String SYSTEM = "SYSTEM";

  static Actor system() {
    return SystemActor.INSTANCE;
  }

  static Actor of(UserId userId) {
    return new UserActor(userId);
  }

  /** Representación persistible: el id del usuario o {@code SYSTEM}. */
  String value();

  Optional<UserId> userId();

  default boolean isSystem() {
    return this instanceof SystemActor;
  }

  /** Acción realizada por un usuario. */
  record UserActor(UserId id) implements Actor {

    public UserActor {
      if (id == null) {
        throw new InvalidValueException("El actor requiere un usuario");
      }
    }

    @Override
    public String value() {
      return id.value();
    }

    @Override
    public Optional<UserId> userId() {
      return Optional.of(id);
    }
  }

  /** Acción automática del sistema. */
  enum SystemActor implements Actor {
    INSTANCE;

    @Override
    public String value() {
      return SYSTEM;
    }

    @Override
    public Optional<UserId> userId() {
      return Optional.empty();
    }
  }
}
