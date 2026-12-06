package com.gymchat.application.port.out;

import java.time.Instant;

/** Hora actual; permite controlar el tiempo en los tests. */
@FunctionalInterface
public interface ClockPort {

  Instant now();
}
