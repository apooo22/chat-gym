package com.gymchat.application;

import com.gymchat.application.port.out.ClockPort;
import java.time.Duration;
import java.time.Instant;

/** Reloj controlable para los tests. */
public final class MutableClock implements ClockPort {

  private Instant now;

  public MutableClock(Instant start) {
    this.now = start;
  }

  @Override
  public Instant now() {
    return now;
  }

  public void advance(Duration duration) {
    now = now.plus(duration);
  }
}
