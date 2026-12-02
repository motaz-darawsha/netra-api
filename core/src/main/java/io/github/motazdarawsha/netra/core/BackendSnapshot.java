package io.github.motazdarawsha.netra.core;

import java.time.Instant;
import java.util.Objects;

/** Cached server-list ping result; ONLINE is not a full application-health guarantee. */
public record BackendSnapshot(String name, Health health, Long pingMs, Instant checkedAt) {
    public enum Health { UNKNOWN, ONLINE, OFFLINE, STALE }
    public BackendSnapshot {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(health, "health");
        if (!name.matches("[A-Za-z0-9_-]{1,64}")) throw new IllegalArgumentException("invalid server name");
        if (pingMs != null && pingMs < 0) throw new IllegalArgumentException("negative ping");
    }
}
