package com.cineverse;

import com.cineverse.server.CineVerseServer;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 0 smoke tests verifying toolchain readiness, Gson serialization,
 * and the embedded {@link CineVerseServer} HTTP endpoints.
 */
class SmokeTest {

    @Test
    @DisplayName("Gson serializes and deserializes JSON cleanly")
    void gsonSerializationWorks() {
        Gson gson = new Gson();
        String json = gson.toJson(Map.of("app", "CineVerse", "phase", 0));

        JsonObject parsed = gson.fromJson(json, JsonObject.class);
        assertEquals("CineVerse", parsed.get("app").getAsString());
        assertEquals(0, parsed.get("phase").getAsInt());
    }

    @Test
    @DisplayName("CineVerseServer serves /api/health and Web UI index.html")
    void serverServesHealthAndIndex() throws Exception {
        CineVerseServer server = new CineVerseServer(0);
        server.start();
        try {
            HttpClient client = HttpClient.newHttpClient();
            String baseUrl = server.getBaseUrl();

            HttpResponse<String> healthResponse = client.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/health")).GET().build(),
                    HttpResponse.BodyHandlers.ofString()
            );
            assertEquals(200, healthResponse.statusCode());
            assertTrue(healthResponse.body().contains("\"status\": \"OK\""));
            assertTrue(healthResponse.body().contains("\"app\": \"CineVerse\""));

            HttpResponse<String> indexResponse = client.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/")).GET().build(),
                    HttpResponse.BodyHandlers.ofString()
            );
            assertEquals(200, indexResponse.statusCode());
            assertTrue(indexResponse.body().contains("CineVerse"));

            HttpResponse<String> moviesResponse = client.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/movies")).GET().build(),
                    HttpResponse.BodyHandlers.ofString()
            );
            assertEquals(200, moviesResponse.statusCode());
            assertTrue(moviesResponse.body().contains("\"movies\""));

            HttpResponse<String> theatersResponse = client.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/theaters")).GET().build(),
                    HttpResponse.BodyHandlers.ofString()
            );
            assertEquals(200, theatersResponse.statusCode());
            assertTrue(theatersResponse.body().contains("\"theaters\""));

            HttpResponse<String> showtimesResponse = client.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/showtimes")).GET().build(),
                    HttpResponse.BodyHandlers.ofString()
            );
            assertEquals(200, showtimesResponse.statusCode());
            assertTrue(showtimesResponse.body().contains("\"showtimes\""));

            HttpResponse<String> catalogPageResponse = client.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/movies.html")).GET().build(),
                    HttpResponse.BodyHandlers.ofString()
            );
            assertEquals(200, catalogPageResponse.statusCode());
            assertTrue(catalogPageResponse.body().contains("All movies"));
        } finally {
            server.stop();
        }
    }
}
