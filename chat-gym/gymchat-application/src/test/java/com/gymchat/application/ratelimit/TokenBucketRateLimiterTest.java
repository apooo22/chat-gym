package com.gymchat.application.ratelimit;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.gymchat.application.MutableClock;
import com.gymchat.domain.shared.InvalidValueException;
import com.gymchat.domain.shared.RateLimitedException;
import com.gymchat.domain.user.UserId;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TokenBucketRateLimiterTest {

  private static final UserId ANA = new UserId("socio-1");
  private static final UserId LUIS = new UserId("socio-2");

  private MutableClock clock;
  private TokenBucketRateLimiter limiter;

  @BeforeEach
  void setUp() {
    clock = new MutableClock(Instant.parse("2026-12-05T10:00:00Z"));
    limiter = new TokenBucketRateLimiter(RateLimitPolicy.defaults(), clock);
  }

  @Test
  void allowsUpTo30MessagesPerMinute() {
    for (int i = 0; i < 30; i++) {
      limiter.acquire(ANA, RateLimitedAction.SEND_MESSAGE);
    }
    assertThatThrownBy(() -> limiter.acquire(ANA, RateLimitedAction.SEND_MESSAGE))
        .isInstanceOf(RateLimitedException.class);
  }

  @Test
  void refillsOverTime() {
    for (int i = 0; i < 30; i++) {
      limiter.acquire(ANA, RateLimitedAction.SEND_MESSAGE);
    }
    clock.advance(Duration.ofSeconds(2));
    assertThatCode(() -> limiter.acquire(ANA, RateLimitedAction.SEND_MESSAGE))
        .doesNotThrowAnyException();
  }

  @Test
  void keepsSeparateBucketsPerUserAndAction() {
    for (int i = 0; i < 30; i++) {
      limiter.acquire(ANA, RateLimitedAction.SEND_MESSAGE);
    }
    assertThatCode(() -> limiter.acquire(LUIS, RateLimitedAction.SEND_MESSAGE))
        .doesNotThrowAnyException();
    assertThatCode(() -> limiter.acquire(ANA, RateLimitedAction.REPORT)).doesNotThrowAnyException();
  }

  @Test
  void appliesHourlyLimitsToAttachmentsAndReports() {
    for (int i = 0; i < 20; i++) {
      limiter.acquire(ANA, RateLimitedAction.UPLOAD_ATTACHMENT);
    }
    assertThatThrownBy(() -> limiter.acquire(ANA, RateLimitedAction.UPLOAD_ATTACHMENT))
        .isInstanceOf(RateLimitedException.class);
    for (int i = 0; i < 10; i++) {
      limiter.acquire(ANA, RateLimitedAction.REPORT);
    }
    assertThatThrownBy(() -> limiter.acquire(ANA, RateLimitedAction.REPORT))
        .isInstanceOf(RateLimitedException.class);
  }

  @Test
  void usesConfiguredLimits() {
    limiter = new TokenBucketRateLimiter(new RateLimitPolicy(1, 1, 1), clock);
    limiter.acquire(ANA, RateLimitedAction.SEND_MESSAGE);
    assertThatThrownBy(() -> limiter.acquire(ANA, RateLimitedAction.SEND_MESSAGE))
        .isInstanceOf(RateLimitedException.class);
  }

  @Test
  void rejectsNonPositiveLimits() {
    assertThatThrownBy(() -> new RateLimitPolicy(0, 1, 1))
        .isInstanceOf(InvalidValueException.class);
  }
}
