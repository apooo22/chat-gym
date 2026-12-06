package com.gymchat.adapter.out.persistence.user;

import org.springframework.data.jpa.repository.JpaRepository;

interface TrainerRelationshipJpaRepository
    extends JpaRepository<TrainerRelationshipEntity, TrainerRelationshipKey> {

  boolean existsByIdTrainerIdAndIdMemberIdAndActiveTrue(String trainerId, String memberId);
}
