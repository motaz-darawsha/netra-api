package io.github.motazdarawsha.netra.paper;

import io.github.motazdarawsha.netra.core.ApiHttpServer;
import io.github.motazdarawsha.netra.core.ApiKeyProvider;
import io.github.motazdarawsha.netra.core.PlayerSnapshot;
import io.github.motazdarawsha.netra.core.ServerSnapshot;
import io.github.motazdarawsha.netra.core.SnapshotProvider;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/** Paper adapter; live server access is confined to the Paper scheduler thread. */
public final class NetraPaperPlugin extends JavaPlugin {
    private final SnapshotProvider snapshots = new SnapshotProvider();
    private final AtomicBoolean stopping = new AtomicBoolean();
    private final AtomicBoolean collectionFailureLogged = new AtomicBoolean();
    private final Object lifecycleLock = new Object();
    private ApiHttpServer http;

    @Override public void onEnable() {
        collectSnapshot();
        Bukkit.getScheduler().runTaskAsynchronously(this, this::initializeBackground);
    }

    private void initializeBackground() {
        try {
            Path configFile = getDataFolder().toPath().resolve("config.yml");
            saveDefaultConfig();
            if (Files.size(configFile) > 16_384) throw new java.io.IOException("configuration exceeds size limit");
            long seconds = getConfig().getLong("http.snapshot-interval-seconds", 2L);
            String bind = getConfig().getString("http.bind-address", "127.0.0.1");
            int port = getConfig().getInt("http.port", 8765);
            if (seconds < 1 || seconds > 300 || port < 1 || port > 65535 || bind == null || bind.isBlank() || bind.length() > 253)
                throw new java.io.IOException("configuration value is out of range");
            if (!isLoopback(bind)) getLogger().warning("Netra API is bound beyond loopback. Use HTTPS and firewall controls; the bearer key does not encrypt traffic.");
            if (stopping.get()) return;
            long period = seconds * 20L;
            Bukkit.getScheduler().runTask(this, () -> {
                if (!stopping.get()) Bukkit.getScheduler().runTaskTimer(this, this::collectSnapshot, period, period);
            });
            startHttp(bind, port);
        } catch (Exception failure) {
            getLogger().severe("Netra API startup aborted due to invalid configuration or local I/O failure.");
        }
    }

    private void collectSnapshot() {
        if (stopping.get()) return;
        try {
            List<PlayerSnapshot> players = Bukkit.getOnlinePlayers().stream()
                .map(player -> new PlayerSnapshot(player.getUniqueId(), player.getName(), null)).toList();
            snapshots.publish(new ServerSnapshot(Instant.now(), "PAPER", Bukkit.getServer().getName(),
                Bukkit.getServer().getVersion(), System.getProperty("java.version"), Bukkit.getMaxPlayers(), players, List.of()));
            collectionFailureLogged.set(false);
        } catch (RuntimeException failure) {
            if (collectionFailureLogged.compareAndSet(false, true)) getLogger().warning("Paper snapshot refresh failed; preserving the last snapshot.");
        }
    }

    private void startHttp(String bind, int port) {
        try {
            String key = new ApiKeyProvider().loadOrCreateApiKey(getDataFolder().toPath().resolve("api-key.txt"));
            ApiHttpServer created = new ApiHttpServer(new InetSocketAddress(InetAddress.getByName(bind), port), key, snapshots::getLatestSnapshot);
            synchronized (lifecycleLock) {
                if (stopping.get() || !isEnabled()) { created.close(); return; }
                created.start(); http = created;
            }
            getLogger().info("Netra read-only API listening on " + bind + ":" + port + "; API key is stored in the plugin data folder.");
        } catch (Exception failure) {
            getLogger().severe("Netra API could not start; listener remains disabled (" + failure.getClass().getSimpleName() + ").");
        }
    }

    @Override public void onDisable() {
        stopping.set(true);
        Bukkit.getScheduler().cancelTasks(this);
        synchronized (lifecycleLock) {
            ApiHttpServer current = http;
            http = null;
            if (current != null) current.close();
        }
    }

    private static boolean isLoopback(String value) {
        try { return InetAddress.getByName(value).isLoopbackAddress(); }
        catch (Exception ex) { return false; }
    }
}
