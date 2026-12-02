package io.github.motazdarawsha.netra.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ApiHttpServerTest {
    @TempDir Path temporaryDirectory;
    private static final String KEY = "abcdefghijklmnopqrstuvwxyzABCDEFG0123456789_-";
    private static final ServerSnapshot SNAPSHOT = new ServerSnapshot(Instant.now(), "PAPER", "test", "Paper test", "25", 20,
        List.of(new PlayerSnapshot(java.util.UUID.fromString("c0a80123-4567-4890-8abc-def012345678"), "TestUser", null)), List.of());
    private final HttpClient client = HttpClient.newHttpClient();

    @Test void healthProbesAreMinimalAndApiRoutesRequireBearerAuthentication() throws Exception {
        try (ApiHttpServer api = server()) {
            api.start();
            HttpResponse<String> live = get(api, "/health/live", null);
            assertEquals(200, live.statusCode());
            assertEquals("{\"status\":\"ok\"}", live.body());
            assertEquals(200, get(api, "/health/ready", null).statusCode());
            assertEquals(401, get(api, "/api/v1/status", null).statusCode());
            assertEquals(401, get(api, "/api/v1/status", "wrong-token").statusCode());
            HttpResponse<String> accepted = get(api, "/api/v1/status", KEY);
            assertEquals(200, accepted.statusCode());
            assertTrue(accepted.body().contains("observedAt"));
            assertEquals(401, get(api, "/api/v1/status?token=" + KEY, null).statusCode());
        }
    }

    @Test void methodsInvalidParametersAndUnknownResourcesAreRejected() throws Exception {
        try (ApiHttpServer api = server()) {
            api.start();
            HttpRequest post = HttpRequest.newBuilder(uri(api, "/api/v1/status")).POST(HttpRequest.BodyPublishers.noBody()).build();
            HttpResponse<String> method = client.send(post, HttpResponse.BodyHandlers.ofString());
            assertEquals(405, method.statusCode());
            assertEquals("GET", method.headers().firstValue("Allow").orElse(""));
            assertEquals(400, get(api, "/api/v1/players?limit=101", KEY).statusCode());
            assertEquals(400, get(api, "/api/v1/players?offset=-1", KEY).statusCode());
            assertEquals(400, get(api, "/api/v1/players?unexpected=value", KEY).statusCode());
            assertEquals(400, get(api, "/api/v1/players?limit=1&limit=2", KEY).statusCode());
            assertEquals(404, get(api, "/api/v1/not-real", KEY).statusCode());
            assertEquals(404, get(api, "/api/v1/players/00000000-0000-0000-0000-000000000000", KEY).statusCode());
        }
    }

    @Test void readOnlyGetEndpointRejectsRequestBodies() throws Exception {
        try (ApiHttpServer api = server()) {
            api.start();
            HttpRequest getWithBody = HttpRequest.newBuilder(uri(api, "/api/v1/status"))
                .header("Authorization", "Bearer " + KEY).method("GET", HttpRequest.BodyPublishers.ofString("ignored")).build();
            HttpResponse<String> response = client.send(getWithBody, HttpResponse.BodyHandlers.ofString());
            assertEquals(413, response.statusCode());
        }
    }

    @Test void unauthenticatedRequestsDoNotConsumeTrustedRateLimitAndTrustedBurstGets429() throws Exception {
        RateLimitService limiter = new RateLimitService(1, 1);
        try (ApiHttpServer api = new ApiHttpServer(new InetSocketAddress("127.0.0.1", 0), KEY, () -> SNAPSHOT, limiter)) {
            api.start();
            assertEquals(401, get(api, "/api/v1/status", null).statusCode());
            assertEquals(200, get(api, "/api/v1/status", KEY).statusCode());
            HttpResponse<String> limited = get(api, "/api/v1/status", KEY);
            assertEquals(429, limited.statusCode());
            assertEquals("1", limited.headers().firstValue("Retry-After").orElse(""));
        }
    }

    @Test void velocityBackendPlayerRouteReturnsOnlyPlayersOnTheRegisteredBackend() throws Exception {
        ServerSnapshot network = new ServerSnapshot(Instant.now(), "VELOCITY", "proxy", "Velocity", "25", null,
            List.of(new PlayerSnapshot(java.util.UUID.fromString("c0a80123-4567-4890-8abc-def012345678"), "NetworkUser", "lobby")),
            List.of(new BackendSnapshot("lobby", BackendSnapshot.Health.ONLINE, 4L, Instant.now())));
        try (ApiHttpServer api = new ApiHttpServer(new InetSocketAddress("127.0.0.1", 0), KEY, () -> network)) {
            api.start();
            HttpResponse<String> response = get(api, "/api/v1/servers/lobby/players", KEY);
            assertEquals(200, response.statusCode());
            assertTrue(response.body().contains("NetworkUser"));
            assertEquals(404, get(api, "/api/v1/servers/unknown/players", KEY).statusCode());
        }
    }

    @Test void replacingStoredKeyAndRecreatingServerRejectsTheOldCredential() throws Exception {
        Path keyFile = temporaryDirectory.resolve("api-key.txt");
        ApiKeyProvider provider = new ApiKeyProvider();
        String oldKey = provider.loadOrCreateApiKey(keyFile);
        try (ApiHttpServer api = new ApiHttpServer(new InetSocketAddress("127.0.0.1", 0), oldKey, () -> SNAPSHOT)) {
            api.start();
            assertEquals(200, get(api, "/api/v1/status", oldKey).statusCode());
        }

        byte[] replacementBytes = new byte[32];
        for (int index = 0; index < replacementBytes.length; index++) replacementBytes[index] = (byte) index;
        String replacement = Base64.getUrlEncoder().withoutPadding().encodeToString(replacementBytes);
        Files.writeString(keyFile, replacement + "\n");
        String loadedReplacement = provider.loadOrCreateApiKey(keyFile);
        try (ApiHttpServer api = new ApiHttpServer(new InetSocketAddress("127.0.0.1", 0), loadedReplacement, () -> SNAPSHOT)) {
            api.start();
            assertEquals(401, get(api, "/api/v1/status", oldKey).statusCode());
            assertEquals(200, get(api, "/api/v1/status", loadedReplacement).statusCode());
        }
    }

    private static ApiHttpServer server() throws Exception {
        return new ApiHttpServer(new InetSocketAddress("127.0.0.1", 0), KEY, () -> SNAPSHOT);
    }
    private HttpResponse<String> get(ApiHttpServer api, String path, String token) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(uri(api, path)).GET();
        if (token != null) request.header("Authorization", "Bearer " + token);
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
    private static URI uri(ApiHttpServer api, String path) {
        return URI.create("http://127.0.0.1:" + api.localPort() + path);
    }
}
