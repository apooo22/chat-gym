package com.gymchat.adapter.out.persistence.user;

import org.springframework.data.jpa.repository.JpaRepository;

interface GymUserJpaRepository extends JpaRepository<GymUserEntity, String> {}
