package com.cineverse.api;

import com.cineverse.server.CineVerseServer;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** HTTP integration tests for {@link SessionApiHandler}, {@link LiveApiHandler} and the waitlist route. */
class LiveAndSessionApiTest {

    private final HttpClient client = HttpClient.newHttpClient();
    private final String sessionId = UUID.randomUUID().toString();
    private CineVerseServer server;
    private String showtimeId;

    @BeforeEach
    void startServer() throws IOException {
        server = new CineVerseServer(0);
        server.start();
        // Scheduled after the server started, like a showtime added in the admin panel.
        showtimeId = server.getCatalog().scheduleShowtime("MV-001", "TH-01", "2030-05-01T18:00").getId();
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    @Test
    @DisplayName("Saved preferences rank matching showtimes first")
    void preferencesChangeRecommendations() throws Exception {
        assertEquals(400, send("GET", "/api/session", null).statusCode());
        assertEquals(404, send("PUT", "/api/session/preferences",
                "{\"sessionId\": \"" + sessionId + "\"}").statusCode());
        assertEquals(200, send("GET", "/api/session?sessionId=" + sessionId, null).statusCode());

        HttpResponse<String> saved = send("PUT", "/api/session/preferences",
                "{\"sessionId\": \"" + sessionId + "\", \"favoriteGenres\": [\"COMEDY\"]}");
        assertEquals(200, saved.statusCode());
        JsonObject first = json(saved).getAsJsonArray("recommendedShowtimes").get(0).getAsJsonObject();
        assertEquals("COMEDY", first.get("genre").getAsString());
        assertFalse(first.get("movieTitle").getAsString().isBlank());
        assertFalse(first.get("theaterName").getAsString().isBlank());
    }

    @Test
    @DisplayName("The waitlist accepts a session once, also for showtimes added while the server runs")
    void joinsWaitlist() throws Exception {
        String path = "/api/showtimes/" + showtimeId + "/waitlist";
        String body = "{\"sessionId\": \"" + sessionId + "\"}";
        assertTrue(json(send("POST", path, body)).get("added").getAsBoolean());
        JsonObject again = json(send("POST", path, body));
        assertFalse(again.get("added").getAsBoolean());
        assertEquals(1, again.get("waiting").getAsInt());

        assertEquals(400, send("POST", path, "{}").statusCode());
        assertEquals(405, send("GET", path, null).statusCode());
        assertEquals(404, send("POST", "/api/showtimes/ST-NONE/waitlist", body).statusCode());
    }

    @Test
    @Timeout(20)
    @DisplayName("The event stream delivers seat updates, waitlist alerts and traces")
    void streamsLiveEvents() throws Exception {
        send("POST", "/api/showtimes/" + showtimeId + "/waitlist", "{\"sessionId\": \"" + sessionId + "\"}");
        HttpResponse<InputStream> stream = client.send(
                request("GET", "/api/events?sessionId=" + sessionId, null), HttpResponse.BodyHandlers.ofInputStream());
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream.body(), StandardCharsets.UTF_8))) {
            assertEquals(": connected", reader.readLine());
            String seat = "{\"showtimeId\": \"" + showtimeId + "\", \"sessionId\": \"rival\", \"seatIds\": [\"C1\"]}";
            assertEquals(200, send("POST", "/api/seats/hold", seat).statusCode());
            assertEquals(200, send("POST", "/api/seats/release", seat).statusCode());

            Set<String> expected = new HashSet<>(Set.of("event: seat-update", "event: waitlist-alert", "event: trace"));
            String line;
            while (!expected.isEmpty() && (line = reader.readLine()) != null) {
                expected.remove(line);
            }
            assertTrue(expected.isEmpty(), "missing " + expected);
        }
        assertEquals(200, send("GET", "/api/analytics", null).statusCode());
        assertFalse(json(send("GET", "/api/traces", null)).getAsJsonArray("traces").isEmpty());
    }

    private HttpResponse<String> send(String method, String path, String body) throws Exception {
        return client.send(request(method, path, body), HttpResponse.BodyHandlers.ofString());
    }

    private HttpRequest request(String method, String path, String body) {
        return HttpRequest.newBuilder(URI.create(server.getBaseUrl() + path))
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body))
                .build();
    }

    private static JsonObject json(HttpResponse<String> response) {
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }
}
