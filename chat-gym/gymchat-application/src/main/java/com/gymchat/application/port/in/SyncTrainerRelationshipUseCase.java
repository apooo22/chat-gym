package com.gymchat.application.port.in;

import com.gymchat.domain.user.UserId;
import java.util.UUID;

/** Relación activa entre entrenador y socio, informada por el gimnasio (FR-001, D3). */
public interface SyncTrainerRelationshipUseCase {

  void activate(UUID eventId, UserId trainerId, UserId memberId);

  void end(UUID eventId, UserId trainerId, UserId memberId);
}
