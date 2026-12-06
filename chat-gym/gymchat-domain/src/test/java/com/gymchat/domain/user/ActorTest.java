package com.gymchat.domain.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.gymchat.domain.shared.InvalidValueException;
import org.junit.jupiter.api.Test;

class ActorTest {

  @Test
  void systemActorIsRepresentedAsSystem() {
    assertThat(Actor.system().value()).isEqualTo("SYSTEM");
    assertThat(Actor.system().isSystem()).isTrue();
    assertThat(Actor.system().userId()).isEmpty();
  }

  @Test
  void userActorExposesItsUser() {
    Actor actor = Actor.of(new UserId("coach-1"));
    assertThat(actor.value()).isEqualTo("coach-1");
    assertThat(actor.isSystem()).isFalse();
    assertThat(actor.userId()).contains(new UserId("coach-1"));
  }

  @Test
  void userActorRequiresAUser() {
    assertThatThrownBy(() -> Actor.of(null)).isInstanceOf(InvalidValueException.class);
  }
}
