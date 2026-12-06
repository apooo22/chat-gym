package com.gymchat.adapter.out.persistence.user;

import com.gymchat.domain.user.GymUser;
import com.gymchat.domain.user.TrainerRelationship;
import com.gymchat.domain.user.UserId;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/** Traducción entre el dominio y las entidades JPA de usuarios (MapStruct). */
@Mapper
interface GymUserMapper {

  @Mapping(target = "updatedAt", ignore = true)
  GymUserEntity toEntity(GymUser user);

  GymUser toDomain(GymUserEntity entity);

  @Mapping(target = "id.trainerId", source = "trainerId")
  @Mapping(target = "id.memberId", source = "memberId")
  TrainerRelationshipEntity toEntity(TrainerRelationship relationship);

  default String map(UserId userId) {
    return userId.value();
  }

  default UserId map(String userId) {
    return new UserId(userId);
  }
}
