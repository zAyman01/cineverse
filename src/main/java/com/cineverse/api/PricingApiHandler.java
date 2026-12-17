
package com.cineverse.api;

import com.cineverse.catalog.Catalog;
import com.cineverse.catalog.ShowtimeView;
import com.cineverse.model.SeatTier;
import com.cineverse.pattern.strategy.PricingStrategy;
import com.cineverse.pattern.strategy.StandardPricingStrategy;
import com.cineverse.service.PricingService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import com.cineverse.pattern.strategy.CreditCardPayment;
import com.cineverse.pattern.strategy.MobileWalletPayment;
import com.cineverse.pattern.strategy.GiftCardPayment;

import com.cineverse.pattern.strategy.MatineePricingStrategy;
import com.cineverse.pattern.strategy.WeekendSurgePricingStrategy;
import com.cineverse.pattern.strategy.StudentDiscountStrategy;
import com.cineverse.pattern.strategy.LoyaltyPricingStrategy;

import com.cineverse.model.PaymentReceipt;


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

        server.createContext("/api/pricing/preview", exchange -> {
    if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
        sendResponse(exchange, 405,
                "{\"message\":\"Method not allowed\"}");
        return;
    }

    try {
        String body = new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8
        );

        com.google.gson.JsonObject request =
                com.google.gson.JsonParser.parseString(body).getAsJsonObject();

        String showtimeId = request.get("showtimeId").getAsString();

        java.util.Optional<ShowtimeView> optionalShowtime =
                catalog.findShowtime(showtimeId);

        if (optionalShowtime.isEmpty()) {
            sendResponse(exchange, 404,
                    "{\"message\":\"Showtime not found\"}");
            return;
        }

        ShowtimeView showtime = optionalShowtime.get();

        String strategyKey = request.get("strategyKey").getAsString();
        PricingStrategy strategy = getPricingStrategy(strategyKey);

        int seatCount = request.getAsJsonArray("seatIds").size();

        if (seatCount == 0) {
            throw new IllegalArgumentException("Select at least one seat.");
        }

        PricingService pricingService = new PricingService(strategy);

        double unitPrice = pricingService.calculatePrice(
                showtime.price(),
                1.0,
                SeatTier.STANDARD
        );

        double total = Math.round(unitPrice * seatCount * 100.0) / 100.0;

        sendResponse(exchange, 200,
                "{\"showtimeId\":\"" + showtimeId
                + "\",\"seatCount\":" + seatCount
                + ",\"unitPrice\":" + unitPrice
                + ",\"total\":" + total + "}");

    } catch (Exception exception) {
        sendResponse(exchange, 400,
                "{\"message\":\"" + exception.getMessage() + "\"}");
    }
});

        server.createContext("/api/payments/pay", exchange -> {
    if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
        sendResponse(exchange, 405,
                "{\"message\":\"Method not allowed\"}");
        return;
    }

    try {
        String body = new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8
        );

        com.google.gson.JsonObject request =
                com.google.gson.JsonParser.parseString(body).getAsJsonObject();

        String methodKey = request.get("methodKey").getAsString();
        double amount = request.get("amount").getAsDouble();
        String customerName = request.get("customerName").getAsString();
        String paymentReference =
                request.get("paymentReference").getAsString();

        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Invalid payment amount.");
        }

        if (customerName.isBlank() || paymentReference.isBlank()) {
            throw new IllegalArgumentException(
                    "Customer name and payment reference are required."
            );
        }

        com.cineverse.pattern.strategy.PaymentStrategy paymentStrategy;

        switch (methodKey) {
            case "CreditCard":
                paymentStrategy = new CreditCardPayment(paymentReference);
                break;
            case "MobileWallet":
                paymentStrategy = new MobileWalletPayment(paymentReference);
                break;
            case "GiftCard":
                paymentStrategy = new GiftCardPayment(paymentReference);
                break;
            default:
                throw new IllegalArgumentException(
                        "Unsupported payment method: " + methodKey
                );
        }

        PaymentReceipt receipt =
                paymentStrategy.pay(amount, customerName);

        java.util.Map<String, Object> receiptData = new java.util.LinkedHashMap<>();
        receiptData.put("transactionId", receipt.getTransactionId());
        receiptData.put("method", receipt.getMethod());
        receiptData.put("amount", receipt.getAmount());
        receiptData.put("maskedReference", receipt.getMaskedReference());
        receiptData.put("timestamp", receipt.getTimestamp().toString());
        receiptData.put("status", receipt.getStatus());

        String response = new com.google.gson.Gson().toJson(receiptData);

        sendResponse(exchange, 200, response);

 } catch (Exception exception) {
    String errorMessage = exception.getMessage();

    if (errorMessage == null || errorMessage.isBlank()) {
        errorMessage = "Payment request failed.";
    }

    sendResponse(exchange, 400,
            new com.google.gson.Gson().toJson(
                    java.util.Map.of("message", errorMessage)
            ));
}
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

        case "matinee":
            return new MatineePricingStrategy(0.20);

        case "weekend-surge":
            return new WeekendSurgePricingStrategy(0.20);

        case "student-discount":
            return new StudentDiscountStrategy(0.15);

        case "loyalty":
            return new LoyaltyPricingStrategy(0.10);

        default:
            throw new IllegalArgumentException(
                    "Unsupported pricing strategy: " + key
            );
    }
}
}

