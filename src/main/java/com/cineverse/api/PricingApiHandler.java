
package com.cineverse.api;

import com.cineverse.catalog.Catalog;
import com.cineverse.catalog.ShowtimeView;
import com.cineverse.model.SeatTier;
import com.cineverse.pattern.strategy.PricingStrategy;
import com.cineverse.pattern.strategy.StandardPricingStrategy;
import com.cineverse.service.PricingService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;


import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class PricingApiHandler {

    private PricingApiHandler() {
    }

    public static void register(HttpServer server, Catalog catalog) {

        server.createContext("/api/pricing-strategies", exchange -> {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405,
                        "{\"message\":\"Method not allowed\"}");
                return;
            }

            sendResponse(exchange, 200,
                    "["
                    + "{\"key\":\"standard\",\"name\":\"Standard Pricing\"},"
                    + "{\"key\":\"matinee\",\"name\":\"Matinee Pricing\"},"
                    + "{\"key\":\"weekend-surge\",\"name\":\"Weekend Surge\"},"
                    + "{\"key\":\"student-discount\",\"name\":\"Student Discount\"},"
                    + "{\"key\":\"loyalty\",\"name\":\"Loyalty Pricing\"}"
                    + "]");
        });

        server.createContext("/api/payment-methods", exchange -> {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405,
                        "{\"message\":\"Method not allowed\"}");
                return;
            }

            sendResponse(exchange, 200,
                    "["
                    + "{\"key\":\"CreditCard\",\"name\":\"Credit Card\"},"
                    + "{\"key\":\"MobileWallet\",\"name\":\"Mobile Wallet\"},"
                    + "{\"key\":\"GiftCard\",\"name\":\"Gift Card\"}"
                    + "]");
        });
    }

    private static void sendResponse(
            HttpExchange exchange,
            int statusCode,
            String response
    ) throws IOException {

        byte[] data = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "application/json; charset=UTF-8"
        );

        exchange.getResponseHeaders().set("Cache-Control", "no-store");

        exchange.sendResponseHeaders(statusCode, data.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(data);
        }
    }

    private static PricingStrategy getPricingStrategy(String key) {
    switch (key) {
        case "standard":
            return new StandardPricingStrategy();

        default:
            throw new IllegalArgumentException(
                    "Unsupported pricing strategy: " + key
            );
    }
}
}

