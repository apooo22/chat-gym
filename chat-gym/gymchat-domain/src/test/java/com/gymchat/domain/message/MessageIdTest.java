package com.gymchat.domain.message;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.gymchat.domain.shared.InvalidValueException;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class MessageIdTest {

  @Test
  void generatesAndParsesIds() {
    UUID uuid = UUID.randomUUID();
    assertThat(MessageId.of(uuid.toString()).value()).isEqualTo(uuid);
    assertThat(MessageId.newId()).isNotEqualTo(MessageId.newId());
  }

  @Test
  void rejectsInvalidValues() {
    assertThatThrownBy(() -> new MessageId(null)).isInstanceOf(InvalidValueException.class);
    assertThatThrownBy(() -> MessageId.of("x")).isInstanceOf(InvalidValueException.class);
  }
}
