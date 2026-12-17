package com.cineverse.api;

import com.cineverse.model.PaymentReceipt;
import com.cineverse.pattern.strategy.CreditCardPayment;
import com.cineverse.pattern.strategy.GiftCardPayment;
import com.cineverse.pattern.strategy.LoyaltyPricingStrategy;
import com.cineverse.pattern.strategy.MatineePricingStrategy;
import com.cineverse.pattern.strategy.MobileWalletPayment;
import com.cineverse.pattern.strategy.PaymentStrategy;
import com.cineverse.pattern.strategy.PricingStrategy;
import com.cineverse.pattern.strategy.StandardPricingStrategy;
import com.cineverse.pattern.strategy.StudentDiscountStrategy;
import com.cineverse.pattern.strategy.WeekendSurgePricingStrategy;
import com.cineverse.service.BookingConfirmation;
import com.cineverse.service.TicketBookingSystem;
import com.cineverse.util.JsonUtil;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;

/**
 * REST endpoints for pricing and payment, backed by {@link TicketBookingSystem}.
 *
 * <ul>
 *   <li>{@code GET /api/pricing-strategies} lists the pricing strategies</li>
 *   <li>{@code GET /api/payment-methods} lists the payment methods</li>
 *   <li>{@code POST /api/pricing/preview} returns an itemized price</li>
 *   <li>{@code POST /api/payments/pay} pays for and books seats the session holds</li>
 * </ul>
 *
 * <p>Both {@code POST} endpoints take {@code showtimeId}, {@code seatIds}, {@code strategyKey} and
 * optional {@code addOnKeys}. The payment endpoint also takes {@code sessionId},
 * {@code customerName}, {@code methodKey} and {@code paymentReference}. It calculates the amount
 * itself and never accepts one from the client.
 *
 * <p>Errors are JSON objects with an {@code error} field: {@code 400} for invalid input,
 * {@code 404} for an unknown showtime or seat, and {@code 409} if the session does not hold the seats.
 */
public final class PricingApiHandler {

    /** Opening balance of every gift card, because the project has no gift card issuer. */
    private static final double GIFT_CARD_OPENING_BALANCE = 1000.0;

    private final TicketBookingSystem bookingSystem;
    private final Map<String, PricingStrategy> pricingStrategies = new LinkedHashMap<>();
    // Cards are kept so that each payment reduces the balance left for the next one.
    private final Map<String, GiftCardPayment> giftCards = new ConcurrentHashMap<>();

    private PricingApiHandler(TicketBookingSystem bookingSystem) {
        this.bookingSystem = bookingSystem;
        pricingStrategies.put("standard", new StandardPricingStrategy());
        pricingStrategies.put("matinee", new MatineePricingStrategy(0.20));
        pricingStrategies.put("weekend-surge", new WeekendSurgePricingStrategy(0.20));
        pricingStrategies.put("student-discount", new StudentDiscountStrategy(0.15));
        pricingStrategies.put("loyalty", new LoyaltyPricingStrategy(0.10));
    }

    /**
     * Registers the pricing and payment endpoints on the given server.
     *
     * @param server        target HTTP server, must not be {@code null}
     * @param bookingSystem booking system, must not be {@code null}
     * @throws IllegalArgumentException if an argument is {@code null}
     */
    public static void register(HttpServer server, TicketBookingSystem bookingSystem) {
        if (server == null) {
            throw new IllegalArgumentException("Server is required");
        }
        if (bookingSystem == null) {
            throw new IllegalArgumentException("Booking system is required");
        }
        PricingApiHandler api = new PricingApiHandler(bookingSystem);
        server.createContext("/api/pricing-strategies", endpoint("GET", api::listPricingStrategies));
        server.createContext("/api/payment-methods", endpoint("GET", api::listPaymentMethods));
        server.createContext("/api/pricing/preview", endpoint("POST", api::previewPrice));
        server.createContext("/api/payments/pay", endpoint("POST", api::pay));
    }

    private void listPricingStrategies(HttpExchange exchange) throws IOException {
        List<Map<String, Object>> options = new ArrayList<>();
        pricingStrategies.forEach((key, strategy) -> {
            Map<String, Object> option = new LinkedHashMap<>();
            option.put("key", key);
            option.put("name", strategy.getStrategyName());
            option.put("description", strategy.getDescription());
            options.add(option);
        });
        ApiSupport.sendJson(exchange, 200, options);
    }

    private void listPaymentMethods(HttpExchange exchange) throws IOException {
        ApiSupport.sendJson(exchange, 200, List.of(
                Map.of("key", "CreditCard", "name", "Credit Card"),
                Map.of("key", "MobileWallet", "name", "Mobile Wallet"),
                Map.of("key", "GiftCard", "name", "Gift Card")));
    }

    private void previewPrice(HttpExchange exchange) throws IOException {
        JsonObject body = ApiSupport.parseObject(ApiSupport.readBody(exchange));
        ApiSupport.sendJson(exchange, 200, bookingSystem.previewPrice(
                ApiSupport.requiredString(body, "showtimeId"),
                JsonUtil.requiredStringList(body, "seatIds"),
                requirePricingStrategy(body),
                addOnKeys(body)));
    }

    private void pay(HttpExchange exchange) throws IOException {
        JsonObject body = ApiSupport.parseObject(ApiSupport.readBody(exchange));
        BookingConfirmation confirmation = bookingSystem.confirmBooking(
                ApiSupport.requiredString(body, "showtimeId"),
                ApiSupport.requiredString(body, "sessionId"),
                ApiSupport.requiredString(body, "customerName"),
                JsonUtil.requiredStringList(body, "seatIds"),
                requirePricingStrategy(body),
                addOnKeys(body),
                requirePaymentStrategy(body));

        PaymentReceipt receipt = confirmation.receipt();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("bookingId", confirmation.booking().getBookingId());
        payload.put("seatIds", confirmation.seatIds());
        payload.put("transactionId", receipt.getTransactionId());
        payload.put("method", receipt.getMethod());
        payload.put("amount", receipt.getAmount());
        payload.put("maskedReference", receipt.getMaskedReference());
        payload.put("timestamp", receipt.getTimestamp().toString());
        payload.put("status", receipt.getStatus());
        ApiSupport.sendJson(exchange, 200, payload);
    }

    private PricingStrategy requirePricingStrategy(JsonObject body) {
        String key = ApiSupport.requiredString(body, "strategyKey");
        PricingStrategy strategy = pricingStrategies.get(key);
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported pricing strategy: " + key);
        }
        return strategy;
    }

    private PaymentStrategy requirePaymentStrategy(JsonObject body) {
        String key = ApiSupport.requiredString(body, "methodKey");
        String reference = ApiSupport.requiredString(body, "paymentReference");
        return switch (key) {
            case "CreditCard" -> new CreditCardPayment(reference);
            case "MobileWallet" -> new MobileWalletPayment(reference);
            case "GiftCard" -> giftCards.computeIfAbsent(reference,
                    code -> new GiftCardPayment(code, GIFT_CARD_OPENING_BALANCE));
            default -> throw new IllegalArgumentException("Unsupported payment method: " + key);
        };
    }

    private static List<String> addOnKeys(JsonObject body) {
        JsonElement keys = body.get("addOnKeys");
        boolean none = keys == null || keys.isJsonNull()
                || (keys.isJsonArray() && keys.getAsJsonArray().isEmpty());
        return none ? List.of() : JsonUtil.requiredStringList(body, "addOnKeys");
    }

    private static HttpHandler endpoint(String method, HttpHandler action) {
        return exchange -> {
            if (!method.equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().set("Allow", method);
                ApiSupport.sendError(exchange, 405, "Method not allowed: " + exchange.getRequestMethod());
                return;
            }
            try {
                action.handle(exchange);
            } catch (IllegalArgumentException ex) {
                ApiSupport.sendError(exchange, 400, ex.getMessage());
            } catch (NoSuchElementException ex) {
                ApiSupport.sendError(exchange, 404, ex.getMessage());
            } catch (IllegalStateException ex) {
                ApiSupport.sendError(exchange, 409, ex.getMessage());
            } catch (RuntimeException ex) {
                ApiSupport.sendError(exchange, 500, "Unexpected error: " + ex.getMessage());
            }
        };
    }
}
