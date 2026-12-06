package com.gymchat.adapter.out.persistence.user;

import com.gymchat.application.port.out.UserDirectory;
import com.gymchat.domain.user.GymUser;
import com.gymchat.domain.user.TrainerRelationship;
import com.gymchat.domain.user.UserId;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * T030: proyección local de usuarios y relaciones entrenador–socio (R-04).
 *
 * <p>Se hace flush en cada escritura porque otros adaptadores escriben por JDBC en la misma
 * transacción (p. ej. {@code participants} referencia a {@code gym_users}).
 */
@Component
class JpaUserDirectory implements UserDirectory {

  private final GymUserJpaRepository users;
  private final TrainerRelationshipJpaRepository relationships;
  private final GymUserMapper mapper;

  JpaUserDirectory(
      GymUserJpaRepository users,
      TrainerRelationshipJpaRepository relationships,
      GymUserMapper mapper) {
    this.users = users;
    this.relationships = relationships;
    this.mapper = mapper;
  }

  @Override
  public Optional<GymUser> findById(UserId userId) {
    return users.findById(userId.value()).map(mapper::toDomain);
  }

  @Override
  public void save(GymUser user) {
    users.saveAndFlush(mapper.toEntity(user));
  }

  @Override
  public void saveRelationship(TrainerRelationship relationship) {
    relationships.saveAndFlush(mapper.toEntity(relationship));
  }

  @Override
  public boolean hasActiveRelationship(UserId trainerId, UserId memberId) {
    return relationships.existsByIdTrainerIdAndIdMemberIdAndActiveTrue(
        trainerId.value(), memberId.value());
  }
}
