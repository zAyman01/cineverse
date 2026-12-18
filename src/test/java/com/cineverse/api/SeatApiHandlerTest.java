package com.cineverse.api;

import com.cineverse.server.CineVerseServer;
import com.cineverse.service.TicketBookingSystem;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * HTTP integration tests for {@link SeatApiHandler} served by {@link CineVerseServer}. Each test
 * schedules its own showtime, because the booking system is shared by the whole test run.
 */
class SeatApiHandlerTest {

    private final HttpClient client = HttpClient.newHttpClient();
    private CineVerseServer server;
    private String showtimeId;

    @BeforeEach
    void startServer() throws IOException {
        server = new CineVerseServer(0);
        server.start();
        showtimeId = server.getCatalog().scheduleShowtime("MV-001", "TH-01", "2030-02-01T18:00").getId();
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    @Test
    @DisplayName("The seat grid lists every seat with all documented fields")
    void returnsSeatGrid() throws Exception {
        HttpResponse<String> response = send("GET", "/api/showtimes/" + showtimeId + "/seats", null);

        assertEquals(200, response.statusCode());
        JsonObject body = json(response);
        assertEquals(showtimeId, body.get("showtimeId").getAsString());
        JsonArray seats = body.getAsJsonArray("seats");
        assertEquals(server.getCatalog().requireTheater("TH-01").getCapacity(), seats.size());
        JsonObject first = seats.get(0).getAsJsonObject();
        assertEquals(Set.of("seatId", "row", "column", "tier", "state", "heldBySessionId", "holdExpiresAt"),
                first.keySet());
        assertEquals("A1", first.get("seatId").getAsString());
        assertEquals("A", first.get("row").getAsString());
        assertEquals(1, first.get("column").getAsInt());
        assertEquals("ACCESSIBLE", first.get("tier").getAsString());
        assertEquals("AVAILABLE", first.get("state").getAsString());
        assertTrue(first.get("heldBySessionId").isJsonNull());
        assertTrue(first.get("holdExpiresAt").isJsonNull());
    }

    @Test
    @DisplayName("Hold, conflicting hold, foreign release, release and re-hold")
    void holdsAndReleasesSeats() throws Exception {
        HttpResponse<String> held = change("hold", "alice", "\"C1\", \"C2\"");
        assertEquals(200, held.statusCode());
        JsonObject heldSeat = json(held).getAsJsonArray("seats").get(0).getAsJsonObject();
        assertEquals("HELD", heldSeat.get("state").getAsString());
        assertEquals("alice", heldSeat.get("heldBySessionId").getAsString());
        assertTrue(Instant.parse(heldSeat.get("holdExpiresAt").getAsString()).isAfter(Instant.now()));

        HttpResponse<String> conflict = change("hold", "bob", "\"C2\", \"C3\"");
        assertEquals(409, conflict.statusCode());
        assertTrue(json(conflict).get("error").getAsString().contains("C2"));
        assertEquals("HELD", gridState("C2"));
        assertEquals("AVAILABLE", gridState("C3"), "a conflicting request must hold nothing");

        assertEquals(409, change("release", "bob", "\"C1\"").statusCode());
        assertEquals(200, change("release", "alice", "\"C1\", \"C2\"").statusCode());
        assertEquals("AVAILABLE", gridState("C1"));
        assertEquals(200, change("hold", "bob", "\"C1\"").statusCode());
    }

    @Test
    @DisplayName("Invalid requests return JSON 400 errors")
    void rejectsInvalidRequests() throws Exception {
        assertError(400, send("POST", "/api/seats/hold", ""));
        assertError(400, send("POST", "/api/seats/hold", "not json"));
        assertError(400, send("POST", "/api/seats/hold", "{\"showtimeId\": \"" + showtimeId + "\"}"));
        assertError(400, change("hold", "alice", ""));
        assertError(400, change("release", " ", "\"C1\""));
        assertError(400, change("hold", "alice", "7"));
    }

    @Test
    @DisplayName("Unknown showtimes, seats and paths return 404, wrong methods return 405")
    void rejectsUnknownTargets() throws Exception {
        assertError(404, send("GET", "/api/showtimes/ST-NONE/seats", null));
        assertError(404, send("GET", "/api/showtimes/" + showtimeId + "/unknown", null));
        assertError(404, send("GET", "/api/showtimes/" + showtimeId, null));
        assertError(404, send("POST", "/api/seats/unknown", "{}"));
        assertError(404, change("hold", "alice", "\"Z99\""));

        HttpResponse<String> wrongMethod = send("GET", "/api/seats/hold", null);
        assertError(405, wrongMethod);
        assertEquals("POST", wrongMethod.headers().firstValue("Allow").orElseThrow());
        assertError(405, send("POST", "/api/showtimes/" + showtimeId + "/seats", "{}"));
    }

    @Test
    @DisplayName("A showtime scheduled through the catalog endpoint has bookable seats")
    void scheduledShowtimeIsBookable() throws Exception {
        assertSame(TicketBookingSystem.getInstance().getCatalog(), server.getCatalog());
        HttpResponse<String> created = send("POST", "/api/showtimes",
                "{\"movieId\": \"MV-002\", \"theaterId\": \"TH-02\", \"startsAt\": \"2030-03-01T20:00\"}");
        assertEquals(201, created.statusCode());
        showtimeId = json(created).get("id").getAsString();

        assertEquals(200, change("hold", "alice", "\"C1\"").statusCode());
        assertTrue(send("GET", "/api/showtimes", null).body().contains(showtimeId));
    }

    @Test
    @DisplayName("The seat page serves the seat map and the modules it loads")
    void servesSeatMapPage() throws Exception {
        assertTrue(send("GET", "/seats.html", null).body().contains("id=\"seat-grid\""));
        for (String module : new String[] {"api", "dom", "labels", "liveEvents", "layout",
                "seatMap", "checkout", "inspector"}) {
            assertEquals(200, send("GET", "/js/" + module + ".js", null).statusCode(), module);
        }
    }

    @Test
    @DisplayName("Health reports the current phase and all seven patterns")
    void healthReportsCurrentPhase() throws Exception {
        JsonObject health = json(send("GET", "/api/health", null));
        assertEquals(CineVerseServer.PHASE, health.get("phase").getAsString());
        assertEquals(7, health.getAsJsonArray("patterns").size());
    }

    private HttpResponse<String> change(String action, String sessionId, String seatIds) throws Exception {
        return send("POST", "/api/seats/" + action, "{\"showtimeId\": \"" + showtimeId
                + "\", \"sessionId\": \"" + sessionId + "\", \"seatIds\": [" + seatIds + "]}");
    }

    private String gridState(String seatId) throws Exception {
        JsonArray seats = json(send("GET", "/api/showtimes/" + showtimeId + "/seats", null))
                .getAsJsonArray("seats");
        for (int i = 0; i < seats.size(); i++) {
            JsonObject seat = seats.get(i).getAsJsonObject();
            if (seatId.equals(seat.get("seatId").getAsString())) {
                return seat.get("state").getAsString();
            }
        }
        throw new AssertionError("Seat not in grid: " + seatId);
    }

    private HttpResponse<String> send(String method, String path, String body) throws Exception {
        HttpRequest.BodyPublisher publisher = body == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body);
        return client.send(
                HttpRequest.newBuilder(URI.create(server.getBaseUrl() + path)).method(method, publisher).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private static JsonObject json(HttpResponse<String> response) {
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    private static void assertError(int expectedStatus, HttpResponse<String> response) {
        assertEquals(expectedStatus, response.statusCode());
        assertFalse(json(response).get("error").getAsString().isBlank());
    }
}
