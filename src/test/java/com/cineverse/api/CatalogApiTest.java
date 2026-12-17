package com.cineverse.api;

import com.cineverse.catalog.Catalog;
import com.cineverse.util.SeedDataLoader;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Exercises the catalog endpoints over HTTP against a seeded catalog.
 */
class CatalogApiTest {

    private HttpServer server;
    private HttpClient client;
    private String baseUrl;

    @BeforeEach
    void startServer() throws IOException {
        Catalog catalog = SeedDataLoader.load(LocalDate.of(2026, 12, 8));
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        MovieApiHandler.register(server, catalog);
        TheaterApiHandler.register(server, catalog);
        ShowtimeApiHandler.register(server, catalog);
        server.start();
        baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
        client = HttpClient.newHttpClient();
    }

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    @DisplayName("GET /api/movies returns the seeded catalog with the genre options")
    void listsMovies() throws Exception {
        HttpResponse<String> response = get("/api/movies");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"count\": 8"));
        assertTrue(response.body().contains("Orbital Horizon"));
        assertTrue(response.body().contains("\"genreLabel\": \"Sci-Fi\""));
        assertTrue(response.body().contains("\"label\": \"Animation\""));
    }

    @Test
    @DisplayName("GET /api/movies filters by genre and by title text")
    void filtersMovies() throws Exception {
        HttpResponse<String> sciFi = get("/api/movies?genre=SCI_FI");
        assertEquals(200, sciFi.statusCode());
        assertTrue(sciFi.body().contains("\"count\": 2"));

        HttpResponse<String> search = get("/api/movies?q=sky");
        assertEquals(200, search.statusCode());
        assertTrue(search.body().contains("\"count\": 1"));
        assertTrue(search.body().contains("Sky Pirates"));
    }

    @Test
    @DisplayName("POST /api/movies creates a movie through the factory")
    void createsMovie() throws Exception {
        String body = """
                {"genre": "Drama", "title": "Night Shift", "durationMinutes": 109, "basePrice": 11.5}
                """;
        HttpResponse<String> created = post("/api/movies", body);

        assertEquals(201, created.statusCode());
        assertTrue(created.body().contains("\"id\": \"MV-009\""));
        assertTrue(created.body().contains("\"ageRating\": \"PG-13\""));

        HttpResponse<String> afterCreate = get("/api/movies");
        assertTrue(afterCreate.body().contains("\"count\": 9"));
    }

    @Test
    @DisplayName("POST /api/movies rejects an invalid payload")
    void rejectsInvalidMovie() throws Exception {
        HttpResponse<String> response = post("/api/movies", "{\"title\": \"Night Shift\"}");

        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("error"));
        assertTrue(response.body().contains("genre"));
    }

    @Test
    @DisplayName("POST /api/movies rejects malformed JSON field types with 400")
    void rejectsMalformedFieldTypes() throws Exception {
        HttpResponse<String> badTitle = post("/api/movies",
                "{\"genre\":\"Drama\",\"title\":[\"bad\"],\"durationMinutes\":100,\"basePrice\":10}");
        assertEquals(400, badTitle.statusCode());
        assertTrue(badTitle.body().contains("error"));

        HttpResponse<String> badPrice = post("/api/movies",
                "{\"genre\":\"Drama\",\"title\":\"Night Shift\",\"durationMinutes\":100,\"basePrice\":\"free\"}");
        assertEquals(400, badPrice.statusCode());
        assertTrue(badPrice.body().contains("error"));
    }

    @Test
    @DisplayName("GET /api/theaters returns the seeded halls with the format options")
    void listsTheaters() throws Exception {
        HttpResponse<String> response = get("/api/theaters");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"count\": 4"));
        assertTrue(response.body().contains("IMAX Dome"));
        assertTrue(response.body().contains("\"capacity\": 140"));
        assertTrue(response.body().contains("\"label\": \"4DX\""));
    }

    @Test
    @DisplayName("POST /api/theaters creates a hall through the factory")
    void createsTheater() throws Exception {
        String body = """
                {"type": "VIP", "name": "Sky Lounge", "location": "New Cairo"}
                """;
        HttpResponse<String> created = post("/api/theaters", body);

        assertEquals(201, created.statusCode());
        assertTrue(created.body().contains("\"id\": \"TH-05\""));
        assertTrue(created.body().contains("\"priceMultiplier\": 1.8"));
    }

    @Test
    @DisplayName("GET /api/showtimes returns the schedule with movie and hall details")
    void listsShowtimes() throws Exception {
        HttpResponse<String> response = get("/api/showtimes");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"count\": 8"));
        assertTrue(response.body().contains("Orbital Horizon"));
        assertTrue(response.body().contains("IMAX Dome"));
    }

    @Test
    @DisplayName("POST /api/showtimes schedules a screening")
    void schedulesShowtime() throws Exception {
        String body = """
                {"movieId": "MV-003", "theaterId": "TH-04", "startsAt": "2026-12-12T20:15"}
                """;
        HttpResponse<String> created = post("/api/showtimes", body);

        assertEquals(201, created.statusCode());
        assertTrue(created.body().contains("Wedding Committee"));
        assertTrue(created.body().contains("2026-12-12T20:15"));

        HttpResponse<String> afterCreate = get("/api/showtimes?movieId=MV-003");
        assertTrue(afterCreate.body().contains("\"count\": 2"));
    }

    @Test
    @DisplayName("POST /api/showtimes rejects an unknown movie")
    void rejectsUnknownMovie() throws Exception {
        HttpResponse<String> response = post("/api/showtimes",
                "{\"movieId\": \"MV-999\", \"theaterId\": \"TH-01\", \"startsAt\": \"2026-12-12T20:15\"}");

        assertEquals(404, response.statusCode());
        assertTrue(response.body().contains("Unknown movie"));
    }

    @Test
    @DisplayName("An unsupported method returns 405")
    void rejectsUnsupportedMethod() throws Exception {
        HttpResponse<String> response = send("PUT", "/api/movies", "{}");

        assertEquals(405, response.statusCode());
        assertEquals("GET, POST", response.headers().firstValue("Allow").orElse(""));
    }

    private HttpResponse<String> get(String path) throws Exception {
        return send("GET", path, null);
    }

    private HttpResponse<String> post(String path, String body) throws Exception {
        return send("POST", path, body);
    }

    private HttpResponse<String> send(String method, String path, String body) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .header("Content-Type", "application/json");
        if (body == null) {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            builder.method(method, HttpRequest.BodyPublishers.ofString(body));
        }
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }
}
