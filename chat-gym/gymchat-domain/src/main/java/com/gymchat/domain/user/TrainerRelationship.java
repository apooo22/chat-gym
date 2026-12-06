package com.gymchat.domain.user;

import com.gymchat.domain.shared.InvalidValueException;

/** Relación activa entre un entrenador y un socio (FR-001, D3), informada por el gimnasio. */
public record TrainerRelationship(UserId trainerId, UserId memberId, boolean active) {

  public TrainerRelationship {
    if (trainerId == null || memberId == null) {
      throw new InvalidValueException("La relación requiere entrenador y socio");
    }
    if (trainerId.equals(memberId)) {
      throw new InvalidValueException("Un usuario no puede relacionarse consigo mismo");
    }
  }

  public static TrainerRelationship active(UserId trainerId, UserId memberId) {
    return new TrainerRelationship(trainerId, memberId, true);
  }

  public TrainerRelationship end() {
    return new TrainerRelationship(trainerId, memberId, false);
  }
}
