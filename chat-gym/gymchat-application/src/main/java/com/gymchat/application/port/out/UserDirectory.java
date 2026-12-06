package com.gymchat.application.port.out;

import com.gymchat.domain.user.GymUser;
import com.gymchat.domain.user.TrainerRelationship;
import com.gymchat.domain.user.UserId;
import java.util.Optional;

/** Proyección local de usuarios y relaciones entrenador-socio (R-04, R-05). */
public interface UserDirectory {

  Optional<GymUser> findById(UserId userId);

  void save(GymUser user);

  void saveRelationship(TrainerRelationship relationship);

  boolean hasActiveRelationship(UserId trainerId, UserId memberId);
}
