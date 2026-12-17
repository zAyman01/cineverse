package com.cineverse.server;

import com.cineverse.model.SeatView;
import com.cineverse.service.TicketBookingSystem;
import com.cineverse.util.JsonUtil;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * REST endpoints for the live seat grid, seat holds and waitlists, backed by {@link TicketBookingSystem}.
 *
 * <ul>
 *   <li>{@code GET /api/showtimes/{id}/seats} returns the seat grid</li>
 *   <li>{@code POST /api/showtimes/{id}/waitlist} adds a {@code sessionId} to the waitlist</li>
 *   <li>{@code POST /api/seats/hold} holds seats for a session</li>
 *   <li>{@code POST /api/seats/release} releases a session's held seats</li>
 * </ul>
 *
 * <p>The hold and release endpoints take {@code showtimeId}, {@code sessionId} and a {@code seatIds}
 * array. Errors are JSON objects with an {@code error} field: {@code 400} for invalid input,
 * {@code 404} for an unknown showtime, seat or path, and {@code 409} for a seat conflict.
 */
public class SeatApiHandler implements HttpHandler {

    // The trailing slash leaves /api/showtimes itself to the catalog handler.
    private static final String SHOWTIMES_PATH = "/api/showtimes/";
    private static final String SEATS_PATH = "/api/seats/";

    // Nulls are written so every seat always has heldBySessionId and holdExpiresAt.
    private static final Gson GSON = JsonUtil.getGson().newBuilder().serializeNulls().create();

    private final TicketBookingSystem bookingSystem;

    /**
     * Creates a handler delegating to the booking system.
     *
     * @param bookingSystem booking system, must not be {@code null}
     * @throws IllegalArgumentException if {@code bookingSystem} is {@code null}
     */
    public SeatApiHandler(TicketBookingSystem bookingSystem) {
        if (bookingSystem == null) {
            throw new IllegalArgumentException("TicketBookingSystem is required");
        }
        this.bookingSystem = bookingSystem;
    }

    /**
     * Registers the seat endpoints on the given server.
     *
     * @param server        target HTTP server, must not be {@code null}
     * @param bookingSystem booking system, must not be {@code null}
     * @throws IllegalArgumentException if an argument is {@code null}
     */
    public static void register(HttpServer server, TicketBookingSystem bookingSystem) {
        if (server == null) {
            throw new IllegalArgumentException("Server is required");
        }
        SeatApiHandler handler = new SeatApiHandler(bookingSystem);
        server.createContext(SHOWTIMES_PATH, handler);
        server.createContext(SEATS_PATH, handler);
    }

    /**
     * Dispatches a seat request and translates failures to JSON errors.
     *
     * @param exchange current request
     * @throws IOException if the response cannot be written
     */
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            switch (path) {
                case SEATS_PATH + "hold" -> changeSeats(exchange, bookingSystem::holdSeats);
                case SEATS_PATH + "release" -> changeSeats(exchange, bookingSystem::releaseSeats);
                default -> handleShowtimeResource(exchange, path);
            }
        } catch (IllegalArgumentException ex) {
            sendError(exchange, 400, ex.getMessage());
        } catch (NoSuchElementException ex) {
            sendError(exchange, 404, ex.getMessage());
        } catch (IllegalStateException ex) {
            sendError(exchange, 409, ex.getMessage());
        } catch (RuntimeException ex) {
            sendError(exchange, 500, "Unexpected error: " + ex.getMessage());
        }
    }

    private void handleShowtimeResource(HttpExchange exchange, String path) throws IOException {
        String[] parts = path.startsWith(SHOWTIMES_PATH)
                ? path.substring(SHOWTIMES_PATH.length()).split("/", -1)
                : new String[0];
        if (parts.length == 2 && "waitlist".equals(parts[1])) {
            joinWaitlist(exchange, parts[0]);
            return;
        }
        if (parts.length != 2 || !"seats".equals(parts[1])) {
            throw new NoSuchElementException("Endpoint not found");
        }
        if (requireMethod(exchange, "GET")) {
            String showtimeId = bookingSystem.requireShowtime(parts[0]).getId();
            sendSeats(exchange, showtimeId, bookingSystem.getSeatMap(showtimeId));
        }
    }

    private void joinWaitlist(HttpExchange exchange, String showtimeId) throws IOException {
        if (!requireMethod(exchange, "POST")) {
            return;
        }
        boolean added = bookingSystem.joinWaitlist(
                showtimeId, JsonUtil.requiredString(readBody(exchange), "sessionId"));
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("showtimeId", showtimeId);
        payload.put("added", added);
        payload.put("waiting", bookingSystem.getWaitlist().waitlistSize(showtimeId));
        sendJson(exchange, 200, payload);
    }

    private void changeSeats(HttpExchange exchange, SeatOperation operation) throws IOException {
        if (!requireMethod(exchange, "POST")) {
            return;
        }
        JsonObject body = readBody(exchange);
        String showtimeId = JsonUtil.requiredString(body, "showtimeId");
        String sessionId = JsonUtil.requiredString(body, "sessionId");
        List<String> seatIds = JsonUtil.requiredStringList(body, "seatIds");
        sendSeats(exchange, showtimeId, operation.apply(showtimeId, sessionId, seatIds));
    }

    private JsonObject readBody(HttpExchange exchange) throws IOException {
        try (InputStream in = exchange.getRequestBody()) {
            return JsonUtil.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    private boolean requireMethod(HttpExchange exchange, String allowed) throws IOException {
        if (allowed.equalsIgnoreCase(exchange.getRequestMethod())) {
            return true;
        }
        exchange.getResponseHeaders().set("Allow", allowed);
        sendError(exchange, 405, "Method not allowed: " + exchange.getRequestMethod());
        return false;
    }

    private void sendSeats(HttpExchange exchange, String showtimeId, List<SeatView> seats) throws IOException {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("showtimeId", showtimeId);
        payload.put("count", seats.size());
        payload.put("seats", seats);
        sendJson(exchange, 200, payload);
    }

    private void sendError(HttpExchange exchange, int statusCode, String message) throws IOException {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("error", message);
        sendJson(exchange, statusCode, payload);
    }

    private void sendJson(HttpExchange exchange, int statusCode, Object body) throws IOException {
        byte[] bytes = GSON.toJson(body).getBytes(StandardCharsets.UTF_8);
        Headers headers = exchange.getResponseHeaders();
        headers.set("Content-Type", "application/json; charset=UTF-8");
        headers.set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    /** A hold or release call on {@link TicketBookingSystem}. */
    @FunctionalInterface
    private interface SeatOperation {
        List<SeatView> apply(String showtimeId, String sessionId, List<String> seatIds);
    }
}
