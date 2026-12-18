package com.cineverse.api;

import com.cineverse.model.SeatView;
import com.cineverse.service.TicketBookingSystem;
import com.cineverse.util.JsonUtil;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Seat endpoints.
 *
 * <ul>
 *   <li>{@code GET /api/showtimes/{id}/seats} returns every seat and its state</li>
 *   <li>{@code POST /api/showtimes/{id}/waitlist} adds a {@code sessionId} to the waitlist</li>
 *   <li>{@code POST /api/seats/hold} holds seats for a session</li>
 *   <li>{@code POST /api/seats/release} releases seats a session holds</li>
 * </ul>
 *
 * <p>Hold and release take {@code showtimeId}, {@code sessionId} and a {@code seatIds} array.
 */
public final class SeatApiHandler {

    /** The trailing slash leaves {@code /api/showtimes} itself to {@link ShowtimeApiHandler}. */
    private static final String SHOWTIMES_PATH = "/api/showtimes/";

    private final TicketBookingSystem bookingSystem;

    private SeatApiHandler(TicketBookingSystem bookingSystem) {
        this.bookingSystem = bookingSystem;
    }

    /**
     * Adds the endpoints to a server.
     *
     * @param server        server to extend
     * @param bookingSystem booking system that owns the seats
     */
    public static void register(HttpServer server, TicketBookingSystem bookingSystem) {
        SeatApiHandler handler = new SeatApiHandler(bookingSystem);
        server.createContext(SHOWTIMES_PATH, ApiSupport.endpoint(handler::handleShowtime));
        server.createContext("/api/seats/", ApiSupport.endpoint(handler::handleSeats));
    }

    private void handleShowtime(HttpExchange exchange) throws IOException {
        String[] segments = exchange.getRequestURI().getPath().substring(SHOWTIMES_PATH.length()).split("/", -1);
        String action = segments.length == 2 ? segments[1] : "";
        String showtimeId = segments[0];
        switch (action) {
            case "seats" -> {
                ApiSupport.requireMethod(exchange, "GET");
                sendSeats(exchange, showtimeId, bookingSystem.getSeatMap(showtimeId));
            }
            case "waitlist" -> {
                ApiSupport.requireMethod(exchange, "POST");
                joinWaitlist(exchange, showtimeId);
            }
            default -> throw ApiSupport.endpointNotFound();
        }
    }

    private void handleSeats(HttpExchange exchange) throws IOException {
        switch (exchange.getRequestURI().getPath()) {
            case "/api/seats/hold" -> changeSeats(exchange, bookingSystem::holdSeats);
            case "/api/seats/release" -> changeSeats(exchange, bookingSystem::releaseSeats);
            default -> throw ApiSupport.endpointNotFound();
        }
    }

    private void changeSeats(HttpExchange exchange, SeatChange change) throws IOException {
        ApiSupport.requireMethod(exchange, "POST");
        JsonObject body = ApiSupport.readJson(exchange);
        String showtimeId = JsonUtil.requiredString(body, "showtimeId");
        String sessionId = JsonUtil.requiredString(body, "sessionId");
        List<String> seatIds = JsonUtil.requiredStringList(body, "seatIds");
        sendSeats(exchange, showtimeId, change.apply(showtimeId, sessionId, seatIds));
    }

    private void joinWaitlist(HttpExchange exchange, String showtimeId) throws IOException {
        String sessionId = JsonUtil.requiredString(ApiSupport.readJson(exchange), "sessionId");
        boolean added = bookingSystem.joinWaitlist(showtimeId, sessionId);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("showtimeId", showtimeId);
        response.put("added", added);
        response.put("waiting", bookingSystem.getWaitlist().waitlistSize(showtimeId));
        ApiSupport.sendJson(exchange, 200, response);
    }

    private static void sendSeats(HttpExchange exchange, String showtimeId, List<SeatView> seats) throws IOException {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("showtimeId", showtimeId);
        response.put("count", seats.size());
        response.put("seats", seats);
        ApiSupport.sendJson(exchange, 200, response);
    }

    /** The hold or release method of {@link TicketBookingSystem}. */
    @FunctionalInterface
    private interface SeatChange {
        List<SeatView> apply(String showtimeId, String sessionId, List<String> seatIds);
    }
}
