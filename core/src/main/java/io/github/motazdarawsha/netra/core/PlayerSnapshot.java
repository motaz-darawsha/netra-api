package io.github.motazdarawsha.netra.core;

import java.util.Objects;
import java.util.UUID;

/** Minimal immutable online-player data exposed by the read-only API. */
public record PlayerSnapshot(UUID uuid, String username, String serverName) {
    public PlayerSnapshot {
        Objects.requireNonNull(uuid, "uuid");
        Objects.requireNonNull(username, "username");
        if (username.length() > 64) throw new IllegalArgumentException("username too long");
        if (serverName != null && serverName.length() > 64) throw new IllegalArgumentException("serverName too long");
    }
}
