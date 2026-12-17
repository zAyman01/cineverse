package com.cineverse.server;

import com.cineverse.api.CatalogApi;
import com.cineverse.api.PricingApiHandler;
import com.cineverse.catalog.Catalog;
import com.cineverse.service.TicketBookingSystem;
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

/**
 * Embedded HTTP server for CineVerse powered by the JDK's built-in {@link HttpServer}.
 *
 * <p>Why this architecture?
 * <ul>
 *   <li>Zero external web container or Node.js build toolchain required — runs from IntelliJ,
 *       Apache NetBeans, or {@code mvnw} out of the box.</li>
 *   <li>Serves a modern, responsive browser-based GUI instead of legacy Java Swing.</li>
 *   <li>Exposes clean JSON REST endpoints ready for Phase 1–4 domain integration.</li>
 * </ul>
 */
public class CineVerseServer {

    /** Current project phase, shown by {@code /api/health} and the startup banner. */
    public static final String PHASE = "Phase 4 - Modern Offline Web GUI";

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
    private final TicketBookingSystem bookingSystem;
    private final BookingApi bookingApi;
    private HttpServer server;

    /**
     * Creates a new server instance bound to the requested port.
     *
     * @param requestedPort TCP port to bind, or {@code 0} to let the OS assign an ephemeral port
     */
    public CineVerseServer(int requestedPort) {
        if (requestedPort < 0 || requestedPort > 65535) {
            throw new IllegalArgumentException("Port must be between 0 and 65535, got: " + requestedPort);
        }
        this.requestedPort = requestedPort;
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.bookingSystem = TicketBookingSystem.getInstance();
        this.bookingApi = new BookingApi(bookingSystem);
    }

    /**
     * Returns the catalog served by this server, shared with {@link TicketBookingSystem}.
     *
     * @return active catalog registry
     */
    public Catalog getCatalog() {
        return bookingSystem.getCatalog();
    }

    /**
     * Returns the booking API facade served by this server instance.
     *
     * @return active booking API facade
     */
    public BookingApi getBookingApi() {
        return bookingApi;
    }

    /**
     * Starts the HTTP server, registers routes, and begins listening for requests.
     *
     * @throws IOException if the socket cannot be bound
     */
    public void start() throws IOException {
        if (server != null) {
            return;
        }
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", requestedPort), 0);
        server.setExecutor(Executors.newCachedThreadPool());

        // REST API routes
        server.createContext("/api/health", this::handleHealth);
        CatalogApi.register(server, bookingSystem.getCatalog());
        SeatApiHandler.register(server, bookingSystem);
        PricingApiHandler.register(server, bookingSystem);
        BookingHttpHandler.register(server, bookingApi);
        SessionApiHandler.register(server);
        LiveApiHandler.register(server, bookingSystem);

        // Static Web UI route (serves index.html and assets from classpath /web)
        server.createContext("/", this::handleStaticAsset);

        server.start();
    }

    /**
     * Gracefully stops the embedded HTTP server.
     */
    public void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
    }

    /**
     * Returns the actual TCP port the server is listening on.
     *
     * @return bound port number, or {@code -1} if the server is not running
     */
    public int getPort() {
        return server == null ? -1 : server.getAddress().getPort();
    }

    /**
     * Returns the base localhost URL for opening the Web GUI.
     *
     * @return base URL such as {@code http://localhost:8080}
     */
    public String getBaseUrl() {
        return "http://localhost:" + getPort();
    }

    /**
     * Handles {@code GET /api/health} returning system readiness, Java version, and pattern roadmap.
     */
    private void handleHealth(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, Map.of("error", "Method Not Allowed"));
            return;
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("status", "OK");
        payload.put("app", "CineVerse");
        payload.put("subtitle", "Smart Movie Ticket Booking & Theater Management System");
        payload.put("phase", PHASE);
        payload.put("timestamp", Instant.now().toString());
        payload.put("javaVersion", System.getProperty("java.version"));
        payload.put("patternsPlanned", List.of(
                createPatternSummary("Singleton", "Creational (Mandatory x2)", "TicketBookingSystem & SessionManager", "com.cineverse.service"),
                createPatternSummary("Factory Method", "Creational (Mandatory x2)", "MovieFactory & TheaterFactory", "com.cineverse.model"),
                createPatternSummary("State", "Behavioral", "SeatState (Available, Held, Booked)", "com.cineverse.pattern.state"),
                createPatternSummary("Strategy", "Behavioral", "PricingStrategy & PaymentStrategy", "com.cineverse.pattern.strategy"),
                createPatternSummary("Decorator", "Structural", "TicketComponent add-ons (Popcorn, 3D, VIP)", "com.cineverse.pattern.decorator"),
                createPatternSummary("Observer", "Behavioral", "BookingEventManager & live seat/waitlist alerts", "com.cineverse.pattern.observer"),
                createPatternSummary("Builder", "Creational", "BookingBuilder fluent reservation assembly", "com.cineverse.pattern.builder")
        ));

        sendJson(exchange, 200, payload);
    }

    /**
     * Serves static frontend resources from {@code src/main/resources/web/} with traversal protection.
     */
    private void handleStaticAsset(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendText(exchange, 405, "Method Not Allowed");
            return;
        }

        String rawPath = exchange.getRequestURI().getPath();
        String normalizedPath = (rawPath == null || "/".equals(rawPath)) ? "/index.html" : rawPath;

        // Guard against directory traversal or malformed paths
        if (normalizedPath.contains("..") || normalizedPath.contains("\\")) {
            sendText(exchange, 400, "Bad Request");
            return;
        }

        String resourcePath = WEB_RESOURCE_ROOT + (normalizedPath.startsWith("/") ? normalizedPath : "/" + normalizedPath);

        try (InputStream stream = CineVerseServer.class.getResourceAsStream(resourcePath)) {
            if (stream == null) {
                sendText(exchange, 404, "Not Found: " + normalizedPath);
                return;
            }
            byte[] bytes = stream.readAllBytes();
            Headers headers = exchange.getResponseHeaders();
            headers.set("Content-Type", resolveMimeType(normalizedPath));
            headers.set("Cache-Control", "no-store");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        }
    }

    private void sendJson(HttpExchange exchange, int statusCode, Object body) throws IOException {
        byte[] bytes = gson.toJson(body).getBytes(StandardCharsets.UTF_8);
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
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    private String resolveMimeType(String path) {
        int dotIndex = path.lastIndexOf('.');
        if (dotIndex >= 0) {
            String extension = path.substring(dotIndex).toLowerCase();
            if (MIME_TYPES.containsKey(extension)) {
                return MIME_TYPES.get(extension);
            }
        }
        return "application/octet-stream";
    }

    private Map<String, String> createPatternSummary(String name, String category, String role, String pkg) {
        Map<String, String> summary = new LinkedHashMap<>();
        summary.put("name", name);
        summary.put("category", category);
        summary.put("role", role);
        summary.put("package", pkg);
        return summary;
    }
}