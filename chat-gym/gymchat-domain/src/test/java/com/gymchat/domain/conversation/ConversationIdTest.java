package com.gymchat.domain.conversation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.gymchat.domain.shared.InvalidValueException;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ConversationIdTest {

  @Test
  void generatesDistinctIds() {
    assertThat(ConversationId.newId()).isNotEqualTo(ConversationId.newId());
  }

  @Test
  void parsesUuidText() {
    UUID uuid = UUID.randomUUID();
    assertThat(ConversationId.of(uuid.toString()).value()).isEqualTo(uuid);
  }

  @Test
  void rejectsNullOrMalformedValues() {
    assertThatThrownBy(() -> new ConversationId(null)).isInstanceOf(InvalidValueException.class);
    assertThatThrownBy(() -> ConversationId.of("no-uuid"))
        .isInstanceOf(InvalidValueException.class);
  }

  @Test
  void institutionalChannelHasAFixedId() {
    assertThat(ConversationId.INSTITUTIONAL_CHANNEL.value().toString())
        .isEqualTo("00000000-0000-0000-0000-000000000001");
  }
}
