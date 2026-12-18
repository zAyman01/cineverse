package com.cineverse.api;

import com.cineverse.server.CineVerseServer;
import com.cineverse.service.TicketBookingSystem;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * HTTP integration tests for {@link CheckoutApiHandler}. Each test schedules its own showtime,
 * because the booking system is shared by the whole test run.
 */
class CheckoutApiHandlerTest {

    private static final String CARD = "\"methodKey\": \"CreditCard\", \"paymentReference\": \"4111111111111111\"";

    private final HttpClient client = HttpClient.newHttpClient();
    private final TicketBookingSystem system = TicketBookingSystem.getInstance();
    private CineVerseServer server;
    private String showtimeId;

    @BeforeEach
    void startServer() throws IOException {
        server = new CineVerseServer(0);
        server.start();
        showtimeId = server.getCatalog().scheduleShowtime("MV-001", "TH-01", "2030-03-01T18:00").getId();
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    @Test
    @DisplayName("Pricing strategies and payment methods are listed")
    void listsOptions() throws Exception {
        JsonArray strategies = JsonParser.parseString(
                send("GET", "/api/pricing-strategies", null).body()).getAsJsonArray();
        assertEquals(5, strategies.size());
        JsonObject first = strategies.get(0).getAsJsonObject();
        assertEquals("standard", first.get("key").getAsString());
        assertTrue(first.has("name") && first.has("description"));

        JsonArray methods = JsonParser.parseString(
                send("GET", "/api/payment-methods", null).body()).getAsJsonArray();
        assertEquals(3, methods.size());
    }

    @Test
    @DisplayName("The preview itemizes add-ons and applies the strategy")
    void previewsItemizedPrice() throws Exception {
        JsonObject plain = json(preview("\"C1\"", "standard", ""));
        JsonObject withAddOns = json(preview("\"C1\"", "standard", "\"popcorn\", \"3d\""));
        JsonArray addOns = withAddOns.getAsJsonArray("tickets").get(0).getAsJsonObject().getAsJsonArray("addOns");
        assertEquals(2, addOns.size());
        double addOnTotal = addOns.get(0).getAsJsonObject().get("price").getAsDouble()
                + addOns.get(1).getAsJsonObject().get("price").getAsDouble();
        assertTrue(addOnTotal > 0);
        assertEquals(total(plain) + addOnTotal, total(withAddOns), 0.001);

        assertEquals(total(plain) * 0.8, total(json(preview("\"C1\"", "matinee", ""))), 0.01);
    }

    @Test
    @DisplayName("Invalid previews are rejected")
    void rejectsInvalidPreviews() throws Exception {
        assertError(404, preview("\"NOT-A-SEAT\"", "standard", ""));
        assertError(400, preview("", "standard", ""));
        assertError(400, preview("\"C1\"", "unknown", ""));
        assertError(400, preview("\"C1\"", "standard", "\"unknown\""));
        assertError(400, send("POST", "/api/pricing/preview", "{bad"));
        assertError(405, send("GET", "/api/pricing/preview", null));
    }

    @Test
    @DisplayName("Payment charges the server price, ignores a client amount and books the seats once")
    void paysForHeldSeats() throws Exception {
        assertError(409, pay("alice", "\"C1\"", CARD));

        system.holdSeats(showtimeId, "alice", List.of("C1"));
        assertError(409, pay("bob", "\"C1\"", CARD));
        double expected = total(json(preview("\"C1\"", "standard", "")));
        HttpResponse<String> paid = pay("alice", "\"C1\"", CARD + ", \"amount\": 0.01");

        assertEquals(200, paid.statusCode());
        JsonObject receipt = json(paid);
        assertEquals(expected, receipt.get("amount").getAsDouble(), 0.001);
        assertEquals("****1111", receipt.get("maskedReference").getAsString());
        assertTrue(system.findBooking(receipt.get("bookingId").getAsString()).isPresent());
        assertError(409, pay("alice", "\"C1\"", CARD));
    }

    @Test
    @DisplayName("Invalid payment details are rejected and the seat stays held")
    void rejectsInvalidPayments() throws Exception {
        system.holdSeats(showtimeId, "alice", List.of("C1"));
        assertError(400, pay("alice", "\"C1\"", "\"methodKey\": \"CreditCard\", \"paymentReference\": \"12\""));
        assertError(400, pay("alice", "\"C1\"", "\"methodKey\": \"Cash\", \"paymentReference\": \"12345678\""));
        assertEquals("alice", system.requireShowtime(showtimeId).requireSeat("C1").getHeldBySessionId());
    }

    @Test
    @DisplayName("A gift card keeps its remaining balance between payments")
    void giftCardBalanceRunsOut() throws Exception {
        String card = "\"methodKey\": \"GiftCard\", \"paymentReference\": \""
                + UUID.randomUUID().toString().replace("-", "").substring(0, 16) + "\"";
        double price = total(json(preview("\"C1\"", "standard", "")));
        int affordable = (int) (1000 / price);
        for (int column = 1; column <= affordable; column++) {
            system.holdSeats(showtimeId, "alice", List.of("C" + column));
            assertEquals(200, pay("alice", "\"C" + column + "\"", card).statusCode());
        }
        String next = "C" + (affordable + 1);
        system.holdSeats(showtimeId, "alice", List.of(next));
        assertError(400, pay("alice", "\"" + next + "\"", card));
    }

    private HttpResponse<String> preview(String seats, String strategy, String addOns) throws Exception {
        return send("POST", "/api/pricing/preview", "{\"showtimeId\": \"" + showtimeId + "\", \"seatIds\": ["
                + seats + "], \"strategyKey\": \"" + strategy + "\", \"addOnKeys\": [" + addOns + "]}");
    }

    private HttpResponse<String> pay(String sessionId, String seats, String payment) throws Exception {
        return send("POST", "/api/payments/pay", "{\"showtimeId\": \"" + showtimeId + "\", \"sessionId\": \""
                + sessionId + "\", \"customerName\": \"Test Customer\", \"seatIds\": [" + seats
                + "], \"strategyKey\": \"standard\", " + payment + "}");
    }

    private HttpResponse<String> send(String method, String path, String body) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + server.getPort() + path))
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body))
                .build(), HttpResponse.BodyHandlers.ofString());
    }

    private static JsonObject json(HttpResponse<String> response) {
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    private static double total(JsonObject quote) {
        return quote.get("total").getAsDouble();
    }

    private static void assertError(int status, HttpResponse<String> response) {
        assertEquals(status, response.statusCode(), response.body());
        assertTrue(json(response).has("error"));
    }
}
