package io.github.motazdarawsha.netra.core;

import java.util.concurrent.atomic.AtomicReference;

/** Global token bucket: constant-memory and independent of spoofable proxy headers. */
public final class RateLimitService {
    private final long intervalNanos;
    private final int capacity;
    private final AtomicReference<State> state;
    public RateLimitService(int requestsPerSecond, int burst) {
        if (requestsPerSecond < 1 || burst < 1) throw new IllegalArgumentException("limits must be positive");
        intervalNanos = Math.max(1L, 1_000_000_000L / requestsPerSecond);
        capacity = burst;
        state = new AtomicReference<>(new State(System.nanoTime(), burst));
    }
    public boolean tryAcquire() {
        while (true) {
            State previous = state.get();
            long now = System.nanoTime();
            long elapsed = Math.max(0L, now - previous.lastRefillNanos());
            long added = elapsed / intervalNanos;
            int tokens = (int) Math.min(capacity, previous.tokens() + added);
            if (tokens == 0) return false;
            long effectiveTime = added == 0 ? previous.lastRefillNanos() : now - (elapsed % intervalNanos);
            if (state.compareAndSet(previous, new State(effectiveTime, tokens - 1))) return true;
        }
    }
    private record State(long lastRefillNanos, int tokens) { }
}
