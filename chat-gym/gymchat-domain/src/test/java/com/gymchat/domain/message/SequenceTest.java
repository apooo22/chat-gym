package com.gymchat.domain.message;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.gymchat.domain.shared.InvalidValueException;
import org.junit.jupiter.api.Test;

class SequenceTest {

  @Test
  void startsAtOneAndGrows() {
    assertThat(Sequence.first().value()).isEqualTo(1L);
    assertThat(Sequence.first().next().value()).isEqualTo(2L);
  }

  @Test
  void rejectsValuesBelowOne() {
    assertThatThrownBy(() -> new Sequence(0)).isInstanceOf(InvalidValueException.class);
    assertThatThrownBy(() -> new Sequence(-5)).isInstanceOf(InvalidValueException.class);
  }

  @Test
  void comparesByValue() {
    assertThat(new Sequence(3)).isGreaterThan(new Sequence(2));
    assertThat(new Sequence(2).compareTo(new Sequence(2))).isZero();
  }
}
