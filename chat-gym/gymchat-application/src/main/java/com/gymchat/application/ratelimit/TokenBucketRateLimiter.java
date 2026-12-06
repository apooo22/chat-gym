package com.gymchat.application.ratelimit;

import com.gymchat.application.port.out.ClockPort;
import com.gymchat.domain.shared.RateLimitedException;
import com.gymchat.domain.user.UserId;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Limitador token bucket en memoria por usuario y acción (R-13). Válido para una instancia (R-03);
 * los cubos se recargan de forma continua a lo largo de su ventana.
 */
public final class TokenBucketRateLimiter {

  private final RateLimitPolicy policy;
  private final ClockPort clock;
  private final Map<Key, Bucket> buckets = new ConcurrentHashMap<>();

  public TokenBucketRateLimiter(RateLimitPolicy policy, ClockPort clock) {
    this.policy = policy;
    this.clock = clock;
  }

  /**
   * Consume una unidad.
   *
   * @throws RateLimitedException si el usuario superó el límite
   */
  public void acquire(UserId userId, RateLimitedAction action) {
    Bucket bucket =
        buckets.computeIfAbsent(
            new Key(userId, action),
            key ->
                new Bucket(
                    policy.capacity(action),
                    policy.window(action).toNanos() / (double) policy.capacity(action),
                    clock.now()));
    if (!bucket.tryConsume(clock.now())) {
      throw new RateLimitedException("Demasiadas solicitudes; inténtalo más tarde");
    }
  }

  private record Key(UserId userId, RateLimitedAction action) {}

  private static final class Bucket {

    private final int capacity;
    private final double nanosPerToken;
    private double tokens;
    private Instant lastRefill;

    Bucket(int capacity, double nanosPerToken, Instant now) {
      this.capacity = capacity;
      this.nanosPerToken = nanosPerToken;
      this.tokens = capacity;
      this.lastRefill = now;
    }

    synchronized boolean tryConsume(Instant now) {
      long elapsed = java.time.Duration.between(lastRefill, now).toNanos();
      if (elapsed > 0) {
        tokens = Math.min(capacity, tokens + elapsed / nanosPerToken);
        lastRefill = now;
      }
      if (tokens < 1) {
        return false;
      }
      tokens -= 1;
      return true;
    }
  }
}
