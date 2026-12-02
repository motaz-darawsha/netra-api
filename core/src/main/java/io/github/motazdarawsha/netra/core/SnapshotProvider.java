package io.github.motazdarawsha.netra.core;

import java.util.concurrent.atomic.AtomicReference;

/** Atomic publication of immutable platform snapshots. */
public final class SnapshotProvider {
    private final AtomicReference<ServerSnapshot> latest = new AtomicReference<>();
    public void publish(ServerSnapshot snapshot) { latest.set(java.util.Objects.requireNonNull(snapshot)); }
    public ServerSnapshot getLatestSnapshot() { return latest.get(); }
    public boolean isReady() { return latest.get() != null; }
}
