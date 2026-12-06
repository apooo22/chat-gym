package com.gymchat.domain.shared;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class ReasonTest {

  @Test
  void trimsTheText() {
    assertThat(new Reason("  Lenguaje ofensivo ").value()).isEqualTo("Lenguaje ofensivo");
  }

  @Test
  void acceptsUpTo500Characters() {
    assertThat(new Reason("x".repeat(500)).value()).hasSize(500);
  }

  @Test
  void rejectsEmptyOrTooLongText() {
    assertThatThrownBy(() -> new Reason(null)).isInstanceOf(InvalidValueException.class);
    assertThatThrownBy(() -> new Reason("   ")).isInstanceOf(InvalidValueException.class);
    assertThatThrownBy(() -> new Reason("x".repeat(501))).isInstanceOf(InvalidValueException.class);
  }
}
