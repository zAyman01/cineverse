package com.cineverse.api;

import com.cineverse.model.SeatTier;
import com.cineverse.model.UserPreferences;
import com.cineverse.model.UserSession;
import com.cineverse.model.movie.MovieGenre;
import com.cineverse.model.theater.TheaterType;
import com.cineverse.service.SessionManager;
import com.cineverse.util.JsonUtil;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Session endpoints.
 *
 * <ul>
 *   <li>{@code GET /api/session?sessionId=} returns a session and creates it on first use</li>
 *   <li>{@code PUT /api/session/preferences} replaces the preferences of a session</li>
 * </ul>
 *
 * <p>Both return the preferences and every showtime, best match first.
 */
public final class SessionApiHandler {

    private static final String GUEST_NAME = "Guest";

    private final SessionManager sessionManager;

    private SessionApiHandler(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    /**
     * Adds the endpoints to a server.
     *
     * @param server         server to extend
     * @param sessionManager owner of the sessions
     */
    public static void register(HttpServer server, SessionManager sessionManager) {
        SessionApiHandler handler = new SessionApiHandler(sessionManager);
        server.createContext("/api/session", ApiSupport.endpoint(handler::getSession));
        server.createContext("/api/session/preferences", ApiSupport.endpoint(handler::updatePreferences));
    }

    private void getSession(HttpExchange exchange) throws IOException {
        ApiSupport.requireMethod(exchange, "GET");
        String sessionId = ApiSupport.queryParam(exchange, "sessionId");
        sendSession(exchange, sessionManager.createOrGetSession(sessionId, GUEST_NAME));
    }

    private void updatePreferences(HttpExchange exchange) throws IOException {
        ApiSupport.requireMethod(exchange, "PUT");
        JsonObject body = ApiSupport.readJson(exchange);
        String sessionId = JsonUtil.requiredString(body, "sessionId");
        sessionManager.updatePreferences(sessionId, readPreferences(body));
        sendSession(exchange, sessionManager.requireSession(sessionId));
    }

    private static UserPreferences readPreferences(JsonObject body) {
        Set<MovieGenre> favoriteGenres = JsonUtil.optionalStringList(body, "favoriteGenres").stream()
                .map(MovieGenre::fromLabel)
                .collect(Collectors.toSet());
        String theaterType = JsonUtil.optionalString(body, "preferredTheaterType");
        String seatTier = JsonUtil.optionalString(body, "preferredSeatTier");
        return new UserPreferences(
                favoriteGenres,
                theaterType == null ? null : TheaterType.fromLabel(theaterType),
                seatTier == null ? null : SeatTier.fromLabel(seatTier));
    }

    private void sendSession(HttpExchange exchange, UserSession session) throws IOException {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("sessionId", session.getSessionId());
        response.put("userName", session.getUser().name());
        response.put("preferences", session.getPreferences());
        response.put("recommendedShowtimes",
                sessionManager.getRecommendedShowtimes(session.getSessionId()).stream()
                        .map(ShowtimeResponse::of)
                        .toList());
        ApiSupport.sendJson(exchange, 200, response);
    }
}
