package io.github.motazdarawsha.netra.core;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/** One immutable platform collection consumed by HTTP workers. */
public record ServerSnapshot(Instant observedAt, String edition, String serverName,
        String softwareVersion, String javaVersion, Integer maxPlayers,
        List<PlayerSnapshot> players, List<BackendSnapshot> backends) {
    public ServerSnapshot {
        Objects.requireNonNull(observedAt, "observedAt");
        Objects.requireNonNull(edition, "edition");
        Objects.requireNonNull(players, "players");
        players = List.copyOf(players);
        backends = List.copyOf(Objects.requireNonNull(backends, "backends"));
        if (maxPlayers != null && maxPlayers < 0) throw new IllegalArgumentException("maxPlayers must be non-negative");
    }
}
