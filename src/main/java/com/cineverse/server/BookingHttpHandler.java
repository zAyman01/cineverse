package com.cineverse.server;

import com.cineverse.pattern.builder.Booking;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Modular HTTP handler exposing booking, add-on customization, lifecycle, and printable ticket
 * endpoints under {@code /api/bookings}.
 */
public class BookingHttpHandler implements HttpHandler {

    private static final String BASE_PATH = "/api/bookings";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final BookingApi bookingApi;

    /**
     * Creates a handler delegating to the supplied {@link BookingApi}.
     *
     * @param bookingApi booking facade, must not be {@code null}
     * @throws IllegalArgumentException if {@code bookingApi} is {@code null}
     */
    public BookingHttpHandler(BookingApi bookingApi) {
        if (bookingApi == null) {
            throw new IllegalArgumentException("BookingApi is required");
        }
        this.bookingApi = bookingApi;
    }

    /**
     * Registers {@code /api/bookings} and sub-routes on the given {@link HttpServer}.
     *
     * @param server     target HTTP server, must not be {@code null}
     * @param bookingApi booking facade, must not be {@code null}
     * @throws IllegalArgumentException if {@code server} or {@code bookingApi} is {@code null}
     */
    public static void register(HttpServer server, BookingApi bookingApi) {
        if (server == null) {
            throw new IllegalArgumentException("Server is required");
        }
        if (bookingApi == null) {
            throw new IllegalArgumentException("BookingApi is required");
        }
        server.createContext(BASE_PATH, new BookingHttpHandler(bookingApi));
    }

    /**
     * Dispatches incoming {@code /api/bookings} HTTP requests.
     *
     * @param exchange HTTP exchange
     * @throws IOException if writing the response fails
     */
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {
            if (BASE_PATH.equals(path)) {
                handleCollection(exchange, method);
                return;
            }
            if (path.startsWith(BASE_PATH + "/")) {
                handleItemRoute(exchange, method, path.substring((BASE_PATH + "/").length()));
                return;
            }
            sendError(exchange, 404, "Endpoint not found");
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

    private void handleCollection(HttpExchange exchange, String method) throws IOException {
        if ("GET".equalsIgnoreCase(method)) {
            List<BookingResponse> bookings = bookingApi.getAllBookings().stream()
                    .map(this::toResponse)
                    .toList();
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("count", bookings.size());
            payload.put("bookings", bookings);
            sendJson(exchange, 200, payload);
            return;
        }
        if ("POST".equalsIgnoreCase(method)) {
            JsonObject body = parseObject(readBody(exchange));
            String customerName = requiredString(body, "customerName");
            String movieName = requiredString(body, "movieName");
            String seatNumber = requiredString(body, "seatNumber");
            String paymentMethod = requiredString(body, "paymentMethod");
            double basePrice = requiredFiniteNonNegativeDouble(body, "basePrice");

            Booking created = bookingApi.createBooking(
                    customerName,
                    movieName,
                    seatNumber,
                    basePrice,
                    paymentMethod
            );
            sendJson(exchange, 201, toResponse(created));
            return;
        }
        methodNotAllowed(exchange, "GET, POST", method);
    }

    private void handleItemRoute(HttpExchange exchange, String method, String remaining) throws IOException {
        if (remaining.isBlank()) {
            sendError(exchange, 400, "Booking ID is required");
            return;
        }

        String[] parts = remaining.split("/", -1);
        String bookingId = URLDecoder.decode(parts[0], StandardCharsets.UTF_8).trim();
        if (bookingId.isEmpty()) {
            sendError(exchange, 400, "Booking ID is required");
            return;
        }

        if (parts.length == 1) {
            if (!"GET".equalsIgnoreCase(method)) {
                methodNotAllowed(exchange, "GET", method);
                return;
            }
            Booking booking = bookingApi.getBooking(bookingId);
            if (booking == null) {
                throw new NoSuchElementException("Booking not found: " + bookingId);
            }
            sendJson(exchange, 200, toResponse(booking));
            return;
        }

        if (parts.length == 2) {
            String action = parts[1].toLowerCase(Locale.ROOT);
            switch (action) {
                case "confirm" -> {
                    if (!"POST".equalsIgnoreCase(method)) {
                        methodNotAllowed(exchange, "POST", method);
                        return;
                    }
                    sendJson(exchange, 200, toResponse(bookingApi.confirmBooking(bookingId)));
                    return;
                }
                case "cancel" -> {
                    if (!"POST".equalsIgnoreCase(method)) {
                        methodNotAllowed(exchange, "POST", method);
                        return;
                    }
                    sendJson(exchange, 200, toResponse(bookingApi.cancelBooking(bookingId)));
                    return;
                }
                case "ticket" -> {
                    if (!"GET".equalsIgnoreCase(method)) {
                        methodNotAllowed(exchange, "GET", method);
                        return;
                    }
                    sendText(exchange, 200, bookingApi.printTicket(bookingId));
                    return;
                }
                default -> {
                    sendError(exchange, 404, "Endpoint not found");
                    return;
                }
            }
        }

        if (parts.length == 3 && "addon".equalsIgnoreCase(parts[1])) {
            String addonType = parts[2].toLowerCase(Locale.ROOT);
            Booking updated = switch (addonType) {
                case "popcorn" -> {
                    if (!"POST".equalsIgnoreCase(method)) {
                        methodNotAllowed(exchange, "POST", method);
                        yield null;
                    }
                    yield bookingApi.addPopcorn(bookingId);
                }
                case "3d" -> {
                    if (!"POST".equalsIgnoreCase(method)) {
                        methodNotAllowed(exchange, "POST", method);
                        yield null;
                    }
                    yield bookingApi.addThreeD(bookingId);
                }
                case "vip" -> {
                    if (!"POST".equalsIgnoreCase(method)) {
                        methodNotAllowed(exchange, "POST", method);
                        yield null;
                    }
                    yield bookingApi.addVip(bookingId);
                }
                case "premium-seat" -> {
                    if (!"POST".equalsIgnoreCase(method)) {
                        methodNotAllowed(exchange, "POST", method);
                        yield null;
                    }
                    yield bookingApi.addPremiumSeat(bookingId);
                }
                case "snack" -> {
                    if (!"POST".equalsIgnoreCase(method)) {
                        methodNotAllowed(exchange, "POST", method);
                        yield null;
                    }
                    yield bookingApi.addSnack(bookingId);
                }
                default -> {
                    sendError(exchange, 404, "Unsupported add-on: " + parts[2]);
                    yield null;
                }
            };
            if (updated != null) {
                sendJson(exchange, 200, toResponse(updated));
            }
            return;
        }

        sendError(exchange, 404, "Endpoint not found");
    }

    private BookingResponse toResponse(Booking booking) {
        return new BookingResponse(booking, bookingApi.isPaid(booking.getBookingId()));
    }

    private void methodNotAllowed(HttpExchange exchange, String allow, String method) throws IOException {
        exchange.getResponseHeaders().set("Allow", allow);
        sendError(exchange, 405, "Method not allowed: " + method);
    }

    private String readBody(HttpExchange exchange) throws IOException {
        try (InputStream in = exchange.getRequestBody()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private JsonObject parseObject(String rawBody) {
        if (rawBody == null || rawBody.isBlank()) {
            throw new IllegalArgumentException("Request body is required");
        }
        JsonElement parsed;
        try {
            parsed = JsonParser.parseString(rawBody);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Request body must be valid JSON");
        }
        if (!parsed.isJsonObject()) {
            throw new IllegalArgumentException("Request body must be a JSON object");
        }
        return parsed.getAsJsonObject();
    }

    private String requiredString(JsonObject body, String field) {
        JsonElement element = body.get(field);
        if (element == null || element.isJsonNull()) {
            throw new IllegalArgumentException("Field '" + field + "' is required");
        }
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException("Field '" + field + "' must be a string");
        }
        String value = element.getAsString().trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Field '" + field + "' is required");
        }
        return value;
    }

    private double requiredFiniteNonNegativeDouble(JsonObject body, String field) {
        JsonElement element = body.get(field);
        if (element == null || element.isJsonNull()) {
            throw new IllegalArgumentException("Field '" + field + "' is required");
        }
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException("Field '" + field + "' must be a number");
        }
        double value = element.getAsDouble();
        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException("Field '" + field + "' must be a finite non-negative number");
        }
        return value;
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

    private void sendText(HttpExchange exchange, int statusCode, String message) throws IOException {
        byte[] bytes = message.getBytes(StandardCharsets.UTF_8);
        Headers headers = exchange.getResponseHeaders();
        headers.set("Content-Type", "text/plain; charset=UTF-8");
        headers.set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
