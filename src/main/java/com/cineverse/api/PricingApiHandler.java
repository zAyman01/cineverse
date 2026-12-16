package com.cineverse.api;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class PricingApiHandler {

    private PricingApiHandler() {
    }

    public static void register(HttpServer server) {
        server.createContext("/api/pricing-strategies", exchange -> {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405,
                        "{\"message\":\"Method not allowed\"}");
                return;
            }

            sendResponse(exchange, 200, "[]");
        });

        server.createContext("/api/payment-methods", exchange -> {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405,
                        "{\"message\":\"Method not allowed\"}");
                return;
            }

            sendResponse(exchange, 200, "[]");
        });
    }

    private static void sendResponse(
            com.sun.net.httpserver.HttpExchange exchange,
            int statusCode,
            String response
    ) throws IOException {

        byte[] data = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "application/json; charset=UTF-8"
        );

        exchange.sendResponseHeaders(statusCode, data.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(data);
        }
    }
}
