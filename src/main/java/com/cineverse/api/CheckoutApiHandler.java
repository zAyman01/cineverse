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
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pricing and payment endpoints.
 *
 * <ul>
 *   <li>{@code GET /api/pricing-strategies} lists the pricing strategies</li>
 *   <li>{@code GET /api/payment-methods} lists the payment methods</li>
 *   <li>{@code POST /api/pricing/preview} returns an itemized price</li>
 *   <li>{@code POST /api/payments/pay} pays for and books seats the session holds</li>
 * </ul>
 *
 * <p>Both {@code POST} endpoints take {@code showtimeId}, {@code seatIds}, {@code strategyKey} and
 * optional {@code addOnKeys}. Payment also takes {@code sessionId}, {@code customerName},
 * {@code methodKey} and {@code paymentReference}. The server always calculates the amount itself.
 */
public final class CheckoutApiHandler {

    /** Opening balance of every gift card, because this project has no gift card issuer. */
    private static final double GIFT_CARD_OPENING_BALANCE = 1000.0;

    private static final List<PaymentMethodOption> PAYMENT_METHODS = List.of(
            new PaymentMethodOption("CreditCard", "Credit Card"),
            new PaymentMethodOption("MobileWallet", "Mobile Wallet"),
            new PaymentMethodOption("GiftCard", "Gift Card"));

    private final TicketBookingSystem bookingSystem;
    private final Map<String, PricingStrategy> pricingStrategies = new LinkedHashMap<>();
    /** Cards that were used before, so each payment lowers the balance left for the next one. */
    private final Map<String, GiftCardPayment> giftCards = new ConcurrentHashMap<>();

    private CheckoutApiHandler(TicketBookingSystem bookingSystem) {
        this.bookingSystem = bookingSystem;
        pricingStrategies.put("standard", new StandardPricingStrategy());
        pricingStrategies.put("matinee", new MatineePricingStrategy(0.20));
        pricingStrategies.put("weekend-surge", new WeekendSurgePricingStrategy(0.20));
        pricingStrategies.put("student-discount", new StudentDiscountStrategy(0.15));
        pricingStrategies.put("loyalty", new LoyaltyPricingStrategy(0.10));
    }

    /**
     * Adds the endpoints to a server.
     *
     * @param server        server to extend
     * @param bookingSystem booking system that prices and books
     */
    public static void register(HttpServer server, TicketBookingSystem bookingSystem) {
        CheckoutApiHandler handler = new CheckoutApiHandler(bookingSystem);
        server.createContext("/api/pricing-strategies", ApiSupport.endpoint(handler::listPricingStrategies));
        server.createContext("/api/payment-methods", ApiSupport.endpoint(handler::listPaymentMethods));
        server.createContext("/api/pricing/preview", ApiSupport.endpoint(handler::previewPrice));
        server.createContext("/api/payments/pay", ApiSupport.endpoint(handler::pay));
    }

    private void listPricingStrategies(HttpExchange exchange) throws IOException {
        ApiSupport.requireMethod(exchange, "GET");
        ApiSupport.sendJson(exchange, 200, pricingStrategies.entrySet().stream()
                .map(entry -> new PricingStrategyOption(
                        entry.getKey(), entry.getValue().getStrategyName(), entry.getValue().getDescription()))
                .toList());
    }

    private void listPaymentMethods(HttpExchange exchange) throws IOException {
        ApiSupport.requireMethod(exchange, "GET");
        ApiSupport.sendJson(exchange, 200, PAYMENT_METHODS);
    }

    private void previewPrice(HttpExchange exchange) throws IOException {
        ApiSupport.requireMethod(exchange, "POST");
        JsonObject body = ApiSupport.readJson(exchange);
        ApiSupport.sendJson(exchange, 200, bookingSystem.previewPrice(
                JsonUtil.requiredString(body, "showtimeId"),
                JsonUtil.requiredStringList(body, "seatIds"),
                choosePricingStrategy(body),
                JsonUtil.optionalStringList(body, "addOnKeys")));
    }

    private void pay(HttpExchange exchange) throws IOException {
        ApiSupport.requireMethod(exchange, "POST");
        JsonObject body = ApiSupport.readJson(exchange);
        BookingConfirmation confirmation = bookingSystem.confirmBooking(
                JsonUtil.requiredString(body, "showtimeId"),
                JsonUtil.requiredString(body, "sessionId"),
                JsonUtil.requiredString(body, "customerName"),
                JsonUtil.requiredStringList(body, "seatIds"),
                choosePricingStrategy(body),
                JsonUtil.optionalStringList(body, "addOnKeys"),
                choosePaymentStrategy(body));

        PaymentReceipt receipt = confirmation.receipt();
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("bookingId", confirmation.booking().getBookingId());
        response.put("seatIds", confirmation.seatIds());
        response.put("transactionId", receipt.transactionId());
        response.put("method", receipt.method());
        response.put("amount", receipt.amount());
        response.put("maskedReference", receipt.maskedReference());
        response.put("timestamp", receipt.timestamp());
        response.put("status", receipt.status());
        ApiSupport.sendJson(exchange, 200, response);
    }

    private PricingStrategy choosePricingStrategy(JsonObject body) {
        String key = JsonUtil.requiredString(body, "strategyKey");
        PricingStrategy strategy = pricingStrategies.get(key);
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported pricing strategy: " + key);
        }
        return strategy;
    }

    private PaymentStrategy choosePaymentStrategy(JsonObject body) {
        String key = JsonUtil.requiredString(body, "methodKey");
        String reference = JsonUtil.requiredString(body, "paymentReference");
        return switch (key) {
            case "CreditCard" -> new CreditCardPayment(reference);
            case "MobileWallet" -> new MobileWalletPayment(reference);
            case "GiftCard" -> giftCards.computeIfAbsent(reference,
                    code -> new GiftCardPayment(code, GIFT_CARD_OPENING_BALANCE));
            default -> throw new IllegalArgumentException("Unsupported payment method: " + key);
        };
    }

    /** A pricing strategy the user can choose. */
    private record PricingStrategyOption(String key, String name, String description) {
    }

    /** A payment method the user can choose. */
    private record PaymentMethodOption(String key, String name) {
    }
}
