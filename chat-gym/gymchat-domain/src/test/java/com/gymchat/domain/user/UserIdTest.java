package com.gymchat.domain.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.gymchat.domain.shared.InvalidValueException;
import org.junit.jupiter.api.Test;

class UserIdTest {

  @Test
  void keepsTheSubjectValue() {
    assertThat(new UserId("socio-1").value()).isEqualTo("socio-1");
  }

  @Test
  void rejectsNullBlankOrTooLongValues() {
    assertThatThrownBy(() -> new UserId(null)).isInstanceOf(InvalidValueException.class);
    assertThatThrownBy(() -> new UserId("  ")).isInstanceOf(InvalidValueException.class);
    assertThatThrownBy(() -> new UserId("x".repeat(256))).isInstanceOf(InvalidValueException.class);
  }

  @Test
  void isEqualByValue() {
    assertThat(new UserId("a")).isEqualTo(new UserId("a")).isNotEqualTo(new UserId("b"));
  }
}
