package com.cineverse.api;

import com.google.gson.annotations.SerializedName;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Health endpoint: {@code GET /api/health} shows that the server runs and which design patterns it uses.
 */
public final class HealthApiHandler {

    private static final List<PatternSummary> PATTERNS = List.of(
            new PatternSummary("Singleton", "Creational (Mandatory x2)",
                    "TicketBookingSystem & SessionManager", "com.cineverse.service"),
            new PatternSummary("Factory Method", "Creational (Mandatory x2)",
                    "MovieFactory & TheaterFactory", "com.cineverse.model"),
            new PatternSummary("State", "Behavioral",
                    "SeatState (Available, Held, Booked)", "com.cineverse.pattern.state"),
            new PatternSummary("Strategy", "Behavioral",
                    "PricingStrategy & PaymentStrategy", "com.cineverse.pattern.strategy"),
            new PatternSummary("Decorator", "Structural",
                    "TicketComponent add-ons (Popcorn, 3D, VIP)", "com.cineverse.pattern.decorator"),
            new PatternSummary("Observer", "Behavioral",
                    "BookingEventManager & live seat/waitlist alerts", "com.cineverse.pattern.observer"),
            new PatternSummary("Builder", "Creational",
                    "BookingBuilder fluent reservation assembly", "com.cineverse.pattern.builder"));

    private HealthApiHandler() {
    }

    /**
     * Adds the endpoint to a server.
     *
     * @param server server to extend
     * @param phase  project phase to report
     */
    public static void register(HttpServer server, String phase) {
        server.createContext("/api/health", ApiSupport.endpoint(exchange -> sendHealth(exchange, phase)));
    }

    private static void sendHealth(HttpExchange exchange, String phase) throws IOException {
        ApiSupport.requireMethod(exchange, "GET");
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "OK");
        response.put("app", "CineVerse");
        response.put("subtitle", "Smart Movie Ticket Booking & Theater Management System");
        response.put("phase", phase);
        response.put("timestamp", Instant.now());
        response.put("javaVersion", System.getProperty("java.version"));
        response.put("patterns", PATTERNS);
        ApiSupport.sendJson(exchange, 200, response);
    }

    /** One design pattern shown on the home page. */
    private record PatternSummary(
            String name,
            String category,
            String role,
            @SerializedName("package") String packageName) {
    }
}
