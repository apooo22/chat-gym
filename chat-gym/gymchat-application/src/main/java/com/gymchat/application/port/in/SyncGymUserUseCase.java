package com.gymchat.application.port.in;

import com.gymchat.domain.user.Role;
import com.gymchat.domain.user.UserId;
import java.util.UUID;

/** Alta o actualización de un usuario desde el sistema del gimnasio (R-05). */
public interface SyncGymUserUseCase {

  void sync(SyncGymUserCommand command);

  /** Datos recibidos; {@code eventId} hace la operación idempotente. */
  record SyncGymUserCommand(
      UUID eventId, UserId userId, String displayName, Role role, boolean active) {}
}
