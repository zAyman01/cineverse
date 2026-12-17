package com.cineverse.server;

import com.cineverse.model.SeatTier;
import com.cineverse.model.Showtime;
import com.cineverse.model.UserPreferences;
import com.cineverse.model.UserSession;
import com.cineverse.model.movie.MovieGenre;
import com.cineverse.model.theater.TheaterType;
import com.cineverse.service.SessionManager;
import com.cineverse.util.JsonUtil;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * REST endpoints for the user session and preferences.
 *
 * <ul>
 *   <li>{@code GET /api/session?sessionId=} returns the session and creates it on first use</li>
 *   <li>{@code PUT /api/session/preferences} replaces the {@code UserPreferences} of a session</li>
 * </ul>
 *
 * <p>Both return the preferences with every showtime, best match first.
 */
public class SessionApiHandler {

    private static final Gson GSON = JsonUtil.getGson().newBuilder().serializeNulls().create();

    /**
     * Registers the endpoints on the given server.
     *
     * @param server server that is not started yet
     */
    public static void register(HttpServer server) {
        SessionApiHandler handler = new SessionApiHandler();
        server.createContext("/api/session", handler::handle);
    }

    private void handle(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if (path.equals("/api/session") && method.equals("GET")) {
                getSession(exchange);
            } else if (path.equals("/api/session/preferences") && method.equals("PUT")) {
                updatePreferences(exchange);
            } else {
                sendError(exchange, 404, "Endpoint not found");
            }
        } catch (IllegalArgumentException ex) {
            sendError(exchange, 400, ex.getMessage());
        } catch (NoSuchElementException ex) {
            sendError(exchange, 404, ex.getMessage());
        } catch (RuntimeException ex) {
            sendError(exchange, 500, "Unexpected error: " + ex.getMessage());
        }
    }

    // GET /api/session?sessionId=abc
    private void getSession(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getQuery();
        String sessionId = null;
        if (query != null) {
            for (String part : query.split("&")) {
                if (part.startsWith("sessionId=")) {
                    sessionId = part.substring("sessionId=".length());
                }
            }
        }
        UserSession session = SessionManager.getInstance().createOrGetSession(sessionId, "Guest");
        sendSession(exchange, session);
    }

    // PUT /api/session/preferences
    private void updatePreferences(HttpExchange exchange) throws IOException {
        JsonObject body = JsonUtil.parseObject(
                new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        String sessionId = JsonUtil.requiredString(body, "sessionId");

        Set<MovieGenre> genres = new HashSet<>();
        if (body.has("favoriteGenres") && body.get("favoriteGenres").isJsonArray()) {
            for (JsonElement item : body.getAsJsonArray("favoriteGenres")) {
                genres.add(MovieGenre.valueOf(item.getAsString()));
            }
        }
        TheaterType theaterType = null;
        if (body.has("preferredTheaterType") && !body.get("preferredTheaterType").isJsonNull()) {
            theaterType = TheaterType.valueOf(body.get("preferredTheaterType").getAsString());
        }
        SeatTier seatTier = null;
        if (body.has("preferredSeatTier") && !body.get("preferredSeatTier").isJsonNull()) {
            seatTier = SeatTier.valueOf(body.get("preferredSeatTier").getAsString());
        }

        SessionManager manager = SessionManager.getInstance();
        manager.updatePreferences(sessionId, new UserPreferences(genres, theaterType, seatTier));
        sendSession(exchange, manager.requireSession(sessionId));
    }

    private void sendSession(HttpExchange exchange, UserSession session) throws IOException {
        List<Map<String, Object>> recommended = new ArrayList<>();
        for (Showtime showtime : SessionManager.getInstance()
                .getRecommendedShowtimes(session.getSessionId())) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", showtime.getId());
            item.put("movieTitle", showtime.getMovie().getTitle());
            item.put("theaterName", showtime.getTheaterHall().getName());
            item.put("startsAt", String.valueOf(showtime.getStartsAt()));
            item.put("genre", showtime.getMovie().getGenre());
            item.put("theaterType", showtime.getTheaterHall().getTheaterType());
            recommended.add(item);
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sessionId", session.getSessionId());
        payload.put("userName", session.getUser().name());
        payload.put("preferences", session.getPreferences());
        payload.put("recommendedShowtimes", recommended);
        sendJson(exchange, 200, payload);
    }

    private void sendError(HttpExchange exchange, int status, String message) throws IOException {
        sendJson(exchange, status, Map.of("error", String.valueOf(message)));
    }

    private void sendJson(HttpExchange exchange, int status, Object body) throws IOException {
        byte[] bytes = GSON.toJson(body).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (var out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}