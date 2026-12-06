package com.gymchat.domain.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.gymchat.domain.shared.InvalidValueException;
import org.junit.jupiter.api.Test;

class TrainerRelationshipTest {

  @Test
  void linksATrainerAndAMember() {
    TrainerRelationship relationship =
        TrainerRelationship.active(new UserId("coach-1"), new UserId("socio-1"));
    assertThat(relationship.active()).isTrue();
    assertThat(relationship.end().active()).isFalse();
  }

  @Test
  void rejectsSelfRelationshipsAndMissingIds() {
    assertThatThrownBy(() -> TrainerRelationship.active(new UserId("a"), new UserId("a")))
        .isInstanceOf(InvalidValueException.class);
    assertThatThrownBy(() -> TrainerRelationship.active(null, new UserId("a")))
        .isInstanceOf(InvalidValueException.class);
    assertThatThrownBy(() -> TrainerRelationship.active(new UserId("a"), null))
        .isInstanceOf(InvalidValueException.class);
  }
}
