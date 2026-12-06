package com.gymchat.domain.message;

import com.gymchat.domain.shared.InvalidValueException;

/** Posición de un mensaje dentro de su conversación: empieza en 1 y crece (R-06). */
public record Sequence(long value) implements Comparable<Sequence> {

  public Sequence {
    if (value < 1) {
      throw new InvalidValueException("La secuencia empieza en 1");
    }
  }

  public static Sequence first() {
    return new Sequence(1);
  }

  public Sequence next() {
    return new Sequence(value + 1);
  }

  @Override
  public int compareTo(Sequence other) {
    return Long.compare(value, other.value);
  }
}
