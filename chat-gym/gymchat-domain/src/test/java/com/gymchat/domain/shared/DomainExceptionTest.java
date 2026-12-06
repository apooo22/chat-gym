package com.gymchat.domain.shared;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DomainExceptionTest {

  @Test
  void eachErrorHasAStableProblemCode() {
    assertThat(new InvalidValueException("x").code()).isEqualTo("invalid-value");
    assertThat(new ForbiddenException("x").code()).isEqualTo("forbidden");
    assertThat(new NotFoundException("x").code()).isEqualTo("not-found");
    assertThat(new PairNotAllowedException("x").code()).isEqualTo("pair-not-allowed");
    assertThat(new ConversationNotWritableException("x").code()).isEqualTo("conversation-archived");
    assertThat(new UserBlockedException("x").code()).isEqualTo("user-blocked");
    assertThat(new InvalidAttachmentException("x").code()).isEqualTo("attachment-invalid");
    assertThat(new RateLimitedException("x").code()).isEqualTo("rate-limited");
  }

  @Test
  void keepsTheMessage() {
    assertThat(new ForbiddenException("sin permiso")).hasMessage("sin permiso");
  }
}
