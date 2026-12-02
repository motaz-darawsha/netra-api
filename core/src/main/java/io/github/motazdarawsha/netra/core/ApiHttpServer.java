package io.github.motazdarawsha.netra.core;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/** Bounded, loopback-configurable read-only REST API. Platform APIs are never called here. */
public final class ApiHttpServer implements AutoCloseable {
    private static final int MAX_PATH_CHARS = 2048;
    private static final int MAX_QUERY_CHARS = 1024;
    private static final int MAX_OFFSET = 100_000;
    static {
        // JDK HttpServer exposes parser limits as JVM-wide properties. Set conservative defaults
        // before its ServerConfig initializes, but never override operator-provided values.
        setDefaultProperty("jdk.httpserver.maxConnections", "128");
        setDefaultProperty("sun.net.httpserver.maxReqHeaders", "64");
        setDefaultProperty("sun.net.httpserver.maxReqHeaderSize", "16384");
        setDefaultProperty("sun.net.httpserver.maxReqTime", "10000");
        setDefaultProperty("sun.net.httpserver.maxRspTime", "10000");
    }
    private final String apiKey;
    private final Supplier<ServerSnapshot> snapshots;
    private final HttpServer server;
    private final ThreadPoolExecutor workers;
    private final RateLimitService rateLimit;

    public ApiHttpServer(InetSocketAddress address, String apiKey, Supplier<ServerSnapshot> snapshots) throws IOException {
        this(address, apiKey, snapshots, new RateLimitService(30, 60));
    }

    ApiHttpServer(InetSocketAddress address, String apiKey, Supplier<ServerSnapshot> snapshots,
                  RateLimitService rateLimit) throws IOException {
        this.apiKey = java.util.Objects.requireNonNull(apiKey);
        this.snapshots = java.util.Objects.requireNonNull(snapshots);
        this.rateLimit = java.util.Objects.requireNonNull(rateLimit);
        server = HttpServer.create(address, 32);
        ThreadFactory factory = task -> { Thread thread = new Thread(task, "netra-api-http"); thread.setDaemon(true); return thread; };
        workers = new ThreadPoolExecutor(4, 8, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<>(128), factory, new ThreadPoolExecutor.AbortPolicy());
        workers.allowCoreThreadTimeOut(false);
        server.setExecutor(workers);
        server.createContext("/", this::handle);
    }

    private static void setDefaultProperty(String property, String value) {
        if (System.getProperty(property) == null) System.setProperty(property, value);
    }

    public void start() { server.start(); }
    /** Returns the bound port, including the ephemeral port selected for isolated tests. */
    public int localPort() { return server.getAddress().getPort(); }
    @Override public void close() {
        server.stop(1);
        workers.shutdown();
        try { if (!workers.awaitTermination(2, TimeUnit.SECONDS)) workers.shutdownNow(); }
        catch (InterruptedException e) { workers.shutdownNow(); Thread.currentThread().interrupt(); }
    }

    private void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            String query = exchange.getRequestURI().getRawQuery();
            if (path == null || path.length() > MAX_PATH_CHARS || (query != null && query.length() > MAX_QUERY_CHARS)
                    || exchange.getRequestHeaders().size() > 64) { error(exchange, 413, "REQUEST_TOO_LARGE", "Request limits exceeded."); return; }
            if (path.equals("/health/live")) {
                if (!method.equals("GET")) { methodNotAllowed(exchange); return; }
                if (hasRequestBody(exchange)) { error(exchange, 413, "REQUEST_TOO_LARGE", "Request bodies are not accepted."); return; }
                send(exchange, 200, Map.of("status", "ok")); return;
            }
            if (path.equals("/health/ready")) {
                if (!method.equals("GET")) { methodNotAllowed(exchange); return; }
                if (hasRequestBody(exchange)) { error(exchange, 413, "REQUEST_TOO_LARGE", "Request bodies are not accepted."); return; }
                if (snapshots.get() == null) { send(exchange, 503, Map.of("status", "not_ready")); return; }
                send(exchange, 200, Map.of("status", "ready")); return;
            }
            if (!path.startsWith("/api/v1/")) { error(exchange, 404, "NOT_FOUND", "Resource not found."); return; }
            if (!method.equals("GET")) { methodNotAllowed(exchange); return; }
            if (hasRequestBody(exchange)) { error(exchange, 413, "REQUEST_TOO_LARGE", "Request bodies are not accepted."); return; }
            if (!authorized(exchange.getRequestHeaders())) { error(exchange, 401, "UNAUTHORIZED", "A valid bearer token is required."); return; }
            // Do not let unauthenticated requests consume the shared quota for trusted API clients.
            if (!rateLimit.tryAcquire()) { exchange.getResponseHeaders().set("Retry-After", "1"); error(exchange, 429, "RATE_LIMITED", "Request rate limit exceeded."); return; }
            ServerSnapshot snapshot = snapshots.get();
            if (snapshot == null) { error(exchange, 503, "NOT_READY", "API is not ready."); return; }
            Map<String, String> params = queryParams(query);
            Object data = route(path.substring("/api/v1".length()), params, snapshot);
            if (data == null) { error(exchange, 404, "NOT_FOUND", "Resource not found."); return; }
            send(exchange, 200, envelope(snapshot, data));
        } catch (BadRequest e) {
            error(exchange, 400, "INVALID_REQUEST", e.getMessage());
        } catch (RuntimeException e) {
            error(exchange, 500, "INTERNAL_ERROR", "An internal error occurred.");
        } finally {
            exchange.close();
        }
    }

    private boolean authorized(Headers headers) {
        String value = headers.getFirst("Authorization");
        if (value == null || !value.startsWith("Bearer ") || value.length() > 256) return false;
        byte[] supplied = value.substring(7).getBytes(StandardCharsets.US_ASCII);
        byte[] expected = apiKey.getBytes(StandardCharsets.US_ASCII);
        return MessageDigest.isEqual(expected, supplied);
    }

    private static boolean hasRequestBody(HttpExchange exchange) {
        List<String> contentLengths = exchange.getRequestHeaders().get("Content-length");
        return exchange.getRequestHeaders().containsKey("Transfer-encoding")
            || (contentLengths != null && contentLengths.stream().anyMatch(v -> !v.trim().equals("0")));
    }

    private Object route(String path, Map<String, String> query, ServerSnapshot s) {
        if (path.equals("/status")) return status(s);
        if (path.equals("/server") && s.edition().equals("PAPER")) {
            Map<String,Object> data = new LinkedHashMap<>(); data.put("name", s.serverName()); data.put("implementation", "Paper");
            data.put("version", s.softwareVersion()); data.put("javaVersion", s.javaVersion()); return data;
        }
        if (path.equals("/players")) return page(s.players(), query, null);
        if (path.startsWith("/players/")) {
            UUID id; try { id = UUID.fromString(path.substring("/players/".length())); }
            catch (IllegalArgumentException ex) { throw new BadRequest("Player UUID is invalid."); }
            return s.players().stream().filter(p -> p.uuid().equals(id)).findFirst().map(ApiHttpServer::player).orElse(null);
        }
        if (s.edition().equals("VELOCITY")) {
            if (path.equals("/servers")) return Map.of("items", s.backends().stream().map(ApiHttpServer::backend).toList(), "total", s.backends().size());
            if (path.startsWith("/servers/")) {
                String[] parts = path.substring("/servers/".length()).split("/", -1);
                if (parts.length < 1 || parts.length > 2 || !parts[0].matches("[A-Za-z0-9_-]{1,64}")) throw new BadRequest("Server name is invalid.");
                BackendSnapshot backend = s.backends().stream().filter(b -> b.name().equals(parts[0])).findFirst().orElse(null);
                if (backend == null) return null;
                if (parts.length == 1) return backend(backend);
                if (parts[1].equals("health")) return backend(backend);
                if (parts[1].equals("players")) return page(s.players(), query, parts[0]);
            }
        }
        return null;
    }

    private static Object status(ServerSnapshot s) {
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("edition", s.edition()); data.put("serverName", s.serverName());
        data.put("onlinePlayers", s.players().size());
        if (s.maxPlayers() != null) data.put("maxPlayers", s.maxPlayers());
        if (s.edition().equals("VELOCITY")) {
            data.put("registeredServers", s.backends().size());
            data.put("onlineServers", s.backends().stream().filter(b -> b.health() == BackendSnapshot.Health.ONLINE).count());
        }
        return data;
    }
    private static Object page(List<PlayerSnapshot> all, Map<String,String> query, String server) {
        int limit = integer(query.getOrDefault("limit", "50"), 1, 100, "limit");
        int offset = integer(query.getOrDefault("offset", "0"), 0, MAX_OFFSET, "offset");
        List<PlayerSnapshot> filtered = server == null ? all : all.stream().filter(p -> server.equals(p.serverName())).toList();
        int from = Math.min(offset, filtered.size()); int to = Math.min(from + limit, filtered.size());
        Map<String,Object> pagination = Map.of("limit", limit, "offset", offset, "total", filtered.size());
        return Map.of("items", filtered.subList(from, to).stream().map(ApiHttpServer::player).toList(), "pagination", pagination);
    }
    private static int integer(String value, int min, int max, String name) {
        if (!value.matches("0|[1-9][0-9]{0,8}")) throw new BadRequest(name + " must be an integer.");
        try { int parsed = Integer.parseInt(value); if (parsed < min || parsed > max) throw new BadRequest(name + " is out of range."); return parsed; }
        catch (NumberFormatException ex) { throw new BadRequest(name + " is out of range."); }
    }
    private static Map<String,String> queryParams(String raw) {
        Map<String,String> result = new LinkedHashMap<>(); if (raw == null || raw.isEmpty()) return result;
        for (String pair : raw.split("&", -1)) {
            String[] kv = pair.split("=", 2); String key = decode(kv[0]); String value = kv.length == 2 ? decode(kv[1]) : "";
            if (!key.equals("limit") && !key.equals("offset")) throw new BadRequest("Unknown query parameter.");
            if (result.putIfAbsent(key, value) != null) throw new BadRequest("Duplicate query parameter.");
        }
        return result;
    }
    private static String decode(String text) { try { return java.net.URLDecoder.decode(text, StandardCharsets.UTF_8); } catch (IllegalArgumentException e) { throw new BadRequest("Malformed query encoding."); } }
    private static Map<String,Object> player(PlayerSnapshot p) {
        Map<String,Object> m = new LinkedHashMap<>(); m.put("uuid", p.uuid().toString()); m.put("username", p.username()); if (p.serverName() != null) m.put("serverName", p.serverName()); return m;
    }
    private static Map<String,Object> backend(BackendSnapshot b) {
        Map<String,Object> m = new LinkedHashMap<>(); m.put("name", b.name()); m.put("health", b.health().name()); m.put("pingMs", b.pingMs()); m.put("checkedAt", b.checkedAt() == null ? null : b.checkedAt().toString()); return m;
    }
    private static Map<String,Object> envelope(ServerSnapshot s, Object data) {
        Instant now = Instant.now(); long age = Math.max(0, Duration.between(s.observedAt(), now).toMillis());
        Map<String,Object> meta = Map.of("apiVersion", "v1", "observedAt", s.observedAt().toString(), "generatedAt", now.toString(), "dataAgeMs", age, "freshness", age > 5_000 ? "STALE" : "FRESH");
        return Map.of("meta", meta, "data", data);
    }
    private static void methodNotAllowed(HttpExchange e) throws IOException { e.getResponseHeaders().set("Allow", "GET"); error(e, 405, "METHOD_NOT_ALLOWED", "Only GET is allowed."); }
    private static void error(HttpExchange e, int status, String code, String message) throws IOException {
        Map<String,Object> detail = Map.of("code", code, "message", message, "requestId", UUID.randomUUID().toString());
        send(e, status, Map.of("error", detail));
    }
    private static void send(HttpExchange e, int status, Object body) throws IOException {
        byte[] bytes = JsonWriter.encode(body).getBytes(StandardCharsets.UTF_8);
        e.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        e.getResponseHeaders().set("Cache-Control", "no-store");
        e.sendResponseHeaders(status, bytes.length);
        try (var out = e.getResponseBody()) { out.write(bytes); }
    }
    private static final class BadRequest extends RuntimeException { BadRequest(String message) { super(message); } }
}
