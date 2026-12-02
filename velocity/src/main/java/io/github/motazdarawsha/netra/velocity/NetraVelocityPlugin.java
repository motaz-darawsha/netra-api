package io.github.motazdarawsha.netra.velocity;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import com.google.inject.Inject;
import io.github.motazdarawsha.netra.core.ApiHttpServer;
import io.github.motazdarawsha.netra.core.ApiKeyProvider;
import io.github.motazdarawsha.netra.core.BackendSnapshot;
import io.github.motazdarawsha.netra.core.PlayerSnapshot;
import io.github.motazdarawsha.netra.core.ServerSnapshot;
import io.github.motazdarawsha.netra.core.SnapshotProvider;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;

/** Velocity-only edition. Backends are discovered from the proxy registry; no Paper plugin is required. */
@Plugin(id = "netra", name = "Netra", version = "0.1.0-SNAPSHOT", description = "Authenticated read-only network status API")
public final class NetraVelocityPlugin {
    private final ProxyServer proxy;
    private final Logger logger;
    private final Path dataDirectory;
    private final SnapshotProvider snapshots = new SnapshotProvider();
    private final AtomicBoolean stopping = new AtomicBoolean();
    private final AtomicBoolean snapshotFailureLogged = new AtomicBoolean();
    private final AtomicBoolean pingFailureLogged = new AtomicBoolean();
    private final Object lifecycleLock = new Object();
    private final AtomicInteger pingsInFlight = new AtomicInteger();
    private final java.util.Set<String> pinging = ConcurrentHashMap.newKeySet();
    private final Map<String, BackendSnapshot> backendHealth = new ConcurrentHashMap<>();
    private volatile ScheduledExecutorService collector;
    private volatile Thread startupThread;
    private ApiHttpServer http;
    private String bindAddress = "127.0.0.1";
    private int port = 8766;
    private int snapshotSeconds = 2;
    private int pingSeconds = 10;

    @Inject public NetraVelocityPlugin(ProxyServer proxy, Logger logger, @DataDirectory Path dataDirectory) {
        this.proxy = proxy; this.logger = logger; this.dataDirectory = dataDirectory;
    }

    @Subscribe public void onProxyInitialize(ProxyInitializeEvent event) {
        Thread startup = new Thread(this::initializeBackground, "netra-velocity-startup");
        startup.setDaemon(true);
        startupThread = startup;
        startup.start();
    }

    private void initializeBackground() {
        try { loadConfig(); }
        catch (IOException failure) { logger.error("Netra configuration could not be read; API startup aborted."); return; }
        if (stopping.get()) return;
        if (!isLoopback(bindAddress)) logger.warn("Netra API is bound beyond loopback. Configure HTTPS and firewall controls; bearer credentials do not encrypt traffic.");
        ScheduledExecutorService created = Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, "netra-velocity-collector");
            thread.setDaemon(true);
            return thread;
        });
        synchronized (lifecycleLock) {
            if (stopping.get()) { created.shutdownNow(); return; }
            collector = created;
        }
        refreshRegisteredServers();
        try {
            created.scheduleAtFixedRate(this::refreshRegisteredServers, snapshotSeconds, snapshotSeconds, TimeUnit.SECONDS);
            created.scheduleAtFixedRate(this::refreshBackendPings, 0, pingSeconds, TimeUnit.SECONDS);
        } catch (java.util.concurrent.RejectedExecutionException stopped) {
            return;
        }
        startHttp();
    }

    private void loadConfig() throws IOException {
        Files.createDirectories(dataDirectory);
        Path config = dataDirectory.resolve("config.yml");
        if (!Files.exists(config)) Files.writeString(config, "http:\n  bind-address: \"127.0.0.1\"\n  port: 8766\n  snapshot-interval-seconds: 2\n  backend-ping-interval-seconds: 10\n");
        if (Files.size(config) > 16_384) throw new IOException("configuration exceeds size limit");
        for (String line : Files.readAllLines(config)) {
            String trimmed = line.trim();
            if (trimmed.startsWith("bind-address:")) bindAddress = scalar(trimmed.substring(13));
            else if (trimmed.startsWith("port:")) port = boundedInt(trimmed.substring(5), 1, 65535, "port");
            else if (trimmed.startsWith("snapshot-interval-seconds:")) snapshotSeconds = boundedInt(trimmed.substring(26), 1, 300, "snapshot interval");
            else if (trimmed.startsWith("backend-ping-interval-seconds:")) pingSeconds = boundedInt(trimmed.substring(30), 2, 3600, "ping interval");
        }
        if (bindAddress == null || bindAddress.isBlank() || bindAddress.length() > 253) throw new IOException("bind address invalid");
    }
    private static String scalar(String value) { String result=value.trim(); if (result.length()>=2 && ((result.startsWith("\"") && result.endsWith("\"")) || (result.startsWith("'") && result.endsWith("'")))) return result.substring(1,result.length()-1); return result; }
    private static int boundedInt(String value,int min,int max,String name) throws IOException { try { int n=Integer.parseInt(scalar(value)); if(n<min||n>max) throw new IOException(name+" out of range"); return n; } catch(NumberFormatException e) { throw new IOException(name+" invalid"); } }

    private void startHttp() {
        try {
            String key = new ApiKeyProvider().loadOrCreateApiKey(dataDirectory.resolve("api-key.txt"));
            ApiHttpServer created = new ApiHttpServer(new InetSocketAddress(InetAddress.getByName(bindAddress), port), key, snapshots::getLatestSnapshot);
            synchronized (lifecycleLock) {
                if (stopping.get()) { created.close(); return; }
                created.start(); http = created;
            }
            logger.info("Netra read-only API listening on {}:{}; API key is in the plugin data folder.", bindAddress, port);
        } catch (Exception failure) { logger.error("Netra API could not start; listener remains disabled ({}).", failure.getClass().getSimpleName()); }
    }

    private void refreshRegisteredServers() {
        if (stopping.get()) return;
        try {
            List<RegisteredServer> registered = List.copyOf(proxy.getAllServers());
            for (RegisteredServer server : registered) {
                String name = server.getServerInfo().getName();
                BackendSnapshot previous = backendHealth.get(name);
                if (previous == null) backendHealth.putIfAbsent(name, new BackendSnapshot(name, BackendSnapshot.Health.UNKNOWN, null, null));
            }
            backendHealth.keySet().removeIf(name -> registered.stream().noneMatch(s -> s.getServerInfo().getName().equals(name)));
            List<PlayerSnapshot> players = proxy.getAllPlayers().stream().map(this::playerSnapshot).toList();
            List<BackendSnapshot> backends = registered.stream().map(server -> currentHealth(server.getServerInfo().getName())).toList();
            snapshots.publish(new ServerSnapshot(Instant.now(), "VELOCITY", "velocity", "Velocity", System.getProperty("java.version"), null, players, backends));
            snapshotFailureLogged.set(false);
        } catch (RuntimeException failure) {
            if (snapshotFailureLogged.compareAndSet(false, true)) logger.error("Velocity snapshot refresh failed; preserving the last snapshot.");
        }
    }

    private PlayerSnapshot playerSnapshot(Player player) {
        String backend = player.getCurrentServer().map(connection -> connection.getServer().getServerInfo().getName()).orElse(null);
        return new PlayerSnapshot(player.getUniqueId(), player.getUsername(), backend);
    }

    private BackendSnapshot currentHealth(String name) {
        BackendSnapshot latest = backendHealth.get(name);
        if (latest == null || latest.checkedAt() == null) return new BackendSnapshot(name, BackendSnapshot.Health.UNKNOWN, null, null);
        if (Instant.now().minusSeconds(Math.max(30, pingSeconds * 3L)).isAfter(latest.checkedAt()))
            return new BackendSnapshot(name, BackendSnapshot.Health.STALE, latest.pingMs(), latest.checkedAt());
        return latest;
    }

    private void refreshBackendPings() {
        if (stopping.get()) return;
        try {
            for (RegisteredServer registered : List.copyOf(proxy.getAllServers())) {
                String name = registered.getServerInfo().getName();
                if (!pinging.add(name)) continue;
                if (!acquirePingSlot()) { pinging.remove(name); break; }
                long started = System.nanoTime();
                try {
                    registered.ping().orTimeout(5, TimeUnit.SECONDS).whenComplete((ping, failure) -> {
                        try {
                            if (failure == null) backendHealth.put(name, new BackendSnapshot(name, BackendSnapshot.Health.ONLINE,
                                TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started), Instant.now()));
                            else backendHealth.put(name, new BackendSnapshot(name, BackendSnapshot.Health.OFFLINE, null, Instant.now()));
                        } finally { pinging.remove(name); pingsInFlight.decrementAndGet(); }
                    });
                } catch (RuntimeException failure) {
                    backendHealth.put(name, new BackendSnapshot(name, BackendSnapshot.Health.OFFLINE, null, Instant.now()));
                    pinging.remove(name);
                    pingsInFlight.decrementAndGet();
                }
            }
            pingFailureLogged.set(false);
        } catch (RuntimeException failure) {
            if (pingFailureLogged.compareAndSet(false, true)) logger.error("Velocity backend ping refresh failed; later cycles will retry.");
        }
    }

    private boolean acquirePingSlot() {
        while (true) {
            int current = pingsInFlight.get();
            if (current >= 8) return false;
            if (pingsInFlight.compareAndSet(current, current + 1)) return true;
        }
    }

    @Subscribe public void onProxyShutdown(ProxyShutdownEvent event) {
        if (!stopping.compareAndSet(false, true)) return;
        Thread startup = startupThread;
        if (startup != null) startup.interrupt();
        ScheduledExecutorService currentCollector = collector;
        collector = null;
        if (currentCollector != null) { currentCollector.shutdownNow(); try { currentCollector.awaitTermination(2, TimeUnit.SECONDS); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } }
        synchronized (lifecycleLock) {
            ApiHttpServer current = http; http = null;
            if (current != null) current.close();
        }
    }
    private static boolean isLoopback(String value) { try { return InetAddress.getByName(value).isLoopbackAddress(); } catch (Exception ex) { return false; } }
}
