package com.cineverse.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

public class CineVerseServer {

    private static final String WEB_RESOURCE_ROOT = "/web";

    private static final Map<String, String> MIME_TYPES = Map.of(
            ".html", "text/html; charset=UTF-8",
            ".css", "text/css; charset=UTF-8",
            ".js", "application/javascript; charset=UTF-8",
            ".json", "application/json; charset=UTF-8",
            ".svg", "image/svg+xml",
            ".png", "image/png",
            ".ico", "image/x-icon"
    );

    private final int requestedPort;
    private final Gson gson;
    private final BookingApi bookingApi;

    private HttpServer server;

    public CineVerseServer(int requestedPort) {
        if (requestedPort < 0 || requestedPort > 65535) {
            throw new IllegalArgumentException(
                    "Port must be between 0 and 65535, got: " + requestedPort
            );
        }

        this.requestedPort = requestedPort;
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.bookingApi = new BookingApi();
    }

    public void start() throws IOException {
        if (server != null) {
            return;
        }

        server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", requestedPort),
                0
        );

        server.setExecutor(Executors.newCachedThreadPool());

        server.createContext("/api/health", this::handleHealth);
        server.createContext("/api/bookings", this::handleBookings);

        server.createContext("/", this::handleStaticAsset);

        server.start();
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
    }

    public int getPort() {
        return server == null ? -1 : server.getAddress().getPort();
    }

    public String getBaseUrl() {
        return "http://localhost:" + getPort();
    }

    private void handleHealth(HttpExchange exchange) throws IOException {

        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(
                    exchange,
                    405,
                    Map.of("error", "Method Not Allowed")
            );
            return;
        }

        Map<String, Object> payload = new LinkedHashMap<>();

        payload.put("status", "OK");
        payload.put("app", "CineVerse");
        payload.put(
                "subtitle",
                "Smart Movie Ticket Booking & Theater Management System"
        );
        payload.put("phase", "Booking & Ticket Management Ready"); 
        payload.put("timestamp", Instant.now().toString());
        payload.put("javaVersion", System.getProperty("java.version"));

        payload.put(
                "patternsPlanned",
                List.of(
                        createPatternSummary(
                                "Singleton",
                                "Creational (Mandatory x2)",
                                "TicketBookingSystem & SessionManager",
                                "com.cineverse.service"
                        ),
                        createPatternSummary(
                                "Factory Method",
                                "Creational (Mandatory x2)",
                                "MovieFactory & TheaterFactory",
                                "com.cineverse.model"
                        ),
                        createPatternSummary(
                                "State",
                                "Behavioral",
                                "BookingStatus (Pending, Confirmed, Cancelled)",
                                "com.cineverse.pattern.state"
                        ),
                        createPatternSummary(
                                "Strategy",
                                "Behavioral",
                                "PricingStrategy & PaymentStrategy",
                                "com.cineverse.pattern.strategy"
                        ),
                        createPatternSummary(
                                "Decorator",
                                "Structural",
                                "TicketComponent add-ons",
                                "com.cineverse.pattern.decorator"
                        ),
                        createPatternSummary(
                                "Observer",
                                "Behavioral",
                                "BookingEventManager & live seat/waitlist alerts",
                                "com.cineverse.pattern.observer"
                        ),
                        createPatternSummary(
                                "Builder",
                                "Creational",
                                "BookingBuilder fluent reservation assembly",
                                "com.cineverse.pattern.builder"
                        )
                )
        );

        sendJson(exchange, 200, payload);
    }

    private void handleBookings(HttpExchange exchange) throws IOException {

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {

            // GET /api/bookings
            if ("GET".equalsIgnoreCase(method)
                    && "/api/bookings".equals(path)) {

                sendJson(
                        exchange,
                        200,
                        bookingApi.getAllBookings()
                );
                return;
            }

            // POST /api/bookings
            if ("POST".equalsIgnoreCase(method)
                    && "/api/bookings".equals(path)) {

                String body = readRequestBody(exchange);

                Map<String, Object> request =
                        gson.fromJson(body, Map.class);

                if (request == null) {
                    sendJson(
                            exchange,
                            400,
                            Map.of("error", "Invalid JSON request")
                    );
                    return;
                }

                String customerName =
                        getRequiredString(request, "customerName");

                String movieName =
                        getRequiredString(request, "movieName");

                String seatNumber =
                        getRequiredString(request, "seatNumber");

                String paymentMethod =
                        getRequiredString(request, "paymentMethod");

                double basePrice =
                        getRequiredDouble(request, "basePrice");

                var booking = bookingApi.createBooking(
                        customerName,
                        movieName,
                        seatNumber,
                        basePrice,
                        paymentMethod
                );

                sendJson(
                        exchange,
                        201,
                        new BookingResponse(booking)
                );

                return;
            }

            String prefix = "/api/bookings/";

            if (path.startsWith(prefix)) {

                String remaining =
                        path.substring(prefix.length());

                if (remaining.isBlank()) {
                    sendJson(
                            exchange,
                            400,
                            Map.of("error", "Booking ID is required")
                    );
                    return;
                }

                String[] parts = remaining.split("/");

                String bookingId = parts[0];

                // GET /api/bookings/{id}
                if ("GET".equalsIgnoreCase(method)
                        && parts.length == 1) {

                    var booking =
                            bookingApi.getBooking(bookingId);

                    if (booking == null) {
                        sendJson(
                                exchange,
                                404,
                                Map.of("error", "Booking not found")
                        );
                        return;
                    }

                    sendJson(
                            exchange,
                            200,
                            new BookingResponse(booking)
                    );

                    return;
                }

                // POST /api/bookings/{id}/confirm
                if ("POST".equalsIgnoreCase(method)
                        && parts.length == 2
                        && "confirm".equalsIgnoreCase(parts[1])) {

                    var booking =
                            bookingApi.confirmBooking(bookingId);

                    sendJson(
                            exchange,
                            200,
                            new BookingResponse(booking)
                    );

                    return;
                }

                // POST /api/bookings/{id}/cancel
                if ("POST".equalsIgnoreCase(method)
                        && parts.length == 2
                        && "cancel".equalsIgnoreCase(parts[1])) {

                    var booking =
                            bookingApi.cancelBooking(bookingId);

                    sendJson(
                            exchange,
                            200,
                            new BookingResponse(booking)
                    );

                    return;
                }

                // GET /api/bookings/{id}/ticket
                if ("GET".equalsIgnoreCase(method)
                        && parts.length == 2
                        && "ticket".equalsIgnoreCase(parts[1])) {

                    String ticket =
                            bookingApi.printTicket(bookingId);

                    sendText(
                            exchange,
                            200,
                            ticket
                    );

                    return;
                }

                // POST /api/bookings/{id}/addon/popcorn
                if ("POST".equalsIgnoreCase(method)
                        && parts.length == 3
                        && "addon".equalsIgnoreCase(parts[1])
                        && "popcorn".equalsIgnoreCase(parts[2])) {

                    var booking =
                            bookingApi.addPopcorn(bookingId);

                    sendJson(
                            exchange,
                            200,
                            new BookingResponse(booking)
                    );

                    return;
                }

                // POST /api/bookings/{id}/addon/3d
                if ("POST".equalsIgnoreCase(method)
                        && parts.length == 3
                        && "addon".equalsIgnoreCase(parts[1])
                        && "3d".equalsIgnoreCase(parts[2])) {

                    var booking =
                            bookingApi.addThreeD(bookingId);

                    sendJson(
                            exchange,
                            200,
                            new BookingResponse(booking)
                    );

                    return;
                }

                // POST /api/bookings/{id}/addon/vip
                if ("POST".equalsIgnoreCase(method)
                        && parts.length == 3
                        && "addon".equalsIgnoreCase(parts[1])
                        && "vip".equalsIgnoreCase(parts[2])) {

                    var booking =
                            bookingApi.addVip(bookingId);

                    sendJson(
                            exchange,
                            200,
                            new BookingResponse(booking)
                    );

                    return;
                }

                // POST /api/bookings/{id}/addon/premium-seat
                if ("POST".equalsIgnoreCase(method)
                        && parts.length == 3
                        && "addon".equalsIgnoreCase(parts[1])
                        && "premium-seat".equalsIgnoreCase(parts[2])) {

                    var booking =
                            bookingApi.addPremiumSeat(bookingId);

                    sendJson(
                            exchange,
                            200,
                            new BookingResponse(booking)
                    );

                    return;
                }

                // POST /api/bookings/{id}/addon/snack
                if ("POST".equalsIgnoreCase(method)
                        && parts.length == 3
                        && "addon".equalsIgnoreCase(parts[1])
                        && "snack".equalsIgnoreCase(parts[2])) {

                    var booking =
                            bookingApi.addSnack(bookingId);

                    sendJson(
                            exchange,
                            200,
                            new BookingResponse(booking)
                    );

                    return;
                }
            }

            sendJson(
                    exchange,
                    404,
                    Map.of("error", "Endpoint not found")
            );

        } catch (IllegalArgumentException e) {

            sendJson(
                    exchange,
                    400,
                    Map.of("error", e.getMessage())
            );

        } catch (Exception e) {

            sendJson(
                    exchange,
                    500,
                    Map.of(
                            "error",
                            "Internal Server Error",
                            "message",
                            e.getMessage()
                    )
            );
        }
    }

    private String readRequestBody(
            HttpExchange exchange) throws IOException {

        try (InputStream inputStream =
                     exchange.getRequestBody()) {

            return new String(
                    inputStream.readAllBytes(),
                    StandardCharsets.UTF_8
            );
        }
    }

    private String getRequiredString(
            Map<String, Object> request,
            String key) {

        Object value = request.get(key);

        if (value == null
                || value.toString().isBlank()) {

            throw new IllegalArgumentException(
                    key + " is required"
            );
        }

        return value.toString();
    }

    private double getRequiredDouble(
            Map<String, Object> request,
            String key) {

        Object value = request.get(key);

        if (value == null) {
            throw new IllegalArgumentException(
                    key + " is required"
            );
        }

        if (!(value instanceof Number)) {
            throw new IllegalArgumentException(
                    key + " must be a number"
            );
        }

        return ((Number) value).doubleValue();
    }

    private void handleStaticAsset(
            HttpExchange exchange) throws IOException {

        if (!"GET".equalsIgnoreCase(
                exchange.getRequestMethod())) {

            sendText(
                    exchange,
                    405,
                    "Method Not Allowed"
            );
            return;
        }

        String rawPath =
                exchange.getRequestURI().getPath();

        String normalizedPath =
                (rawPath == null || "/".equals(rawPath))
                        ? "/index.html"
                        : rawPath;

        if (normalizedPath.contains("..")
                || normalizedPath.contains("\\")) {

            sendText(
                    exchange,
                    400,
                    "Bad Request"
            );
            return;
        }

        String resourcePath =
                WEB_RESOURCE_ROOT
                        + (normalizedPath.startsWith("/")
                        ? normalizedPath
                        : "/" + normalizedPath);

        try (
                InputStream stream =
                        CineVerseServer.class
                                .getResourceAsStream(resourcePath)
        ) {

            if (stream == null) {
                sendText(
                        exchange,
                        404,
                        "Not Found: " + normalizedPath
                );
                return;
            }

            byte[] bytes = stream.readAllBytes();

            Headers headers =
                    exchange.getResponseHeaders();

            headers.set(
                    "Content-Type",
                    resolveMimeType(normalizedPath)
            );

            headers.set(
                    "Cache-Control",
                    "no-store"
            );

            exchange.sendResponseHeaders(
                    200,
                    bytes.length
            );

            try (OutputStream out =
                         exchange.getResponseBody()) {

                out.write(bytes);
            }
        }
    }

    private void sendJson(
            HttpExchange exchange,
            int statusCode,
            Object body) throws IOException {

        byte[] bytes =
                gson.toJson(body)
                        .getBytes(StandardCharsets.UTF_8);

        Headers headers =
                exchange.getResponseHeaders();

        headers.set(
                "Content-Type",
                "application/json; charset=UTF-8"
        );

        headers.set(
                "Cache-Control",
                "no-store"
        );

        exchange.sendResponseHeaders(
                statusCode,
                bytes.length
        );

        try (OutputStream out =
                     exchange.getResponseBody()) {

            out.write(bytes);
        }
    }

    private void sendText(
            HttpExchange exchange,
            int statusCode,
            String message) throws IOException {

        byte[] bytes =
                message.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "text/plain; charset=UTF-8"
        );

        exchange.sendResponseHeaders(
                statusCode,
                bytes.length
        );

        try (OutputStream out =
                     exchange.getResponseBody()) {

            out.write(bytes);
        }
    }

    private String resolveMimeType(String path) {

        int dotIndex =
                path.lastIndexOf('.');

        if (dotIndex >= 0) {

            String extension =
                    path.substring(dotIndex)
                            .toLowerCase();

            if (MIME_TYPES.containsKey(extension)) {
                return MIME_TYPES.get(extension);
            }
        }

        return "application/octet-stream";
    }

    private Map<String, String> createPatternSummary(
            String name,
            String category,
            String role,
            String pkg) {

        Map<String, String> summary =
                new LinkedHashMap<>();

        summary.put("name", name);
        summary.put("category", category);
        summary.put("role", role);
        summary.put("package", pkg);

        return summary;
    }
}
