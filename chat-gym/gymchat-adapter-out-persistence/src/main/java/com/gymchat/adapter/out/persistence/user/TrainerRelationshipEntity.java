package com.gymchat.adapter.out.persistence.user;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** Fila de {@code trainer_relationships}. */
@Entity
@Table(name = "trainer_relationships")
public class TrainerRelationshipEntity {

  @EmbeddedId private TrainerRelationshipKey id;

  @Column(nullable = false)
  private boolean active;

  public TrainerRelationshipKey getId() {
    return id;
  }

  public void setId(TrainerRelationshipKey id) {
    this.id = id;
  }

  public boolean isActive() {
    return active;
  }

  public void setActive(boolean active) {
    this.active = active;
  }
}
