package com.gymchat.adapter.out.persistence.user;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

/** Clave compuesta {@code (trainer_id, member_id)}. */
@Embeddable
public class TrainerRelationshipKey implements Serializable {

  private static final long serialVersionUID = 1L;

  @Column(name = "trainer_id")
  private String trainerId;

  @Column(name = "member_id")
  private String memberId;

  public String getTrainerId() {
    return trainerId;
  }

  public void setTrainerId(String trainerId) {
    this.trainerId = trainerId;
  }

  public String getMemberId() {
    return memberId;
  }

  public void setMemberId(String memberId) {
    this.memberId = memberId;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof TrainerRelationshipKey key
        && Objects.equals(trainerId, key.trainerId)
        && Objects.equals(memberId, key.memberId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(trainerId, memberId);
  }
}
