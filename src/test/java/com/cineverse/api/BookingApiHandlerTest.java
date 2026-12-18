package com.cineverse.api;

import com.cineverse.server.CineVerseServer;
import com.cineverse.pattern.strategy.CreditCardPayment;
import com.cineverse.pattern.strategy.StandardPricingStrategy;
import com.cineverse.service.BookingConfirmation;
import com.cineverse.service.TicketBookingSystem;
import com.cineverse.service.TicketOrder;
import com.google.gson.JsonElement;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * HTTP integration tests for {@link BookingApiHandler} and the bookings Web UI served by
 * {@link CineVerseServer}.
 */
class BookingApiHandlerTest {

    private CineVerseServer server;
    private HttpClient client;
    private String baseUrl;

    @BeforeEach
    void startServer() throws IOException {
        server = new CineVerseServer(0);
        server.start();
        baseUrl = server.getBaseUrl();
        client = HttpClient.newHttpClient();
    }

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop();
        }
    }

    @Test
    @DisplayName("Full booking flow: create, list DTOs, add all 5 add-ons, confirm, print, and cancel")
    void fullBookingFlow() throws Exception {
        String createBody = """
                {
                  "customerName": "Fatma",
                  "movieName": "Orbital Horizon",
                  "seatNumber": "C5",
                  "basePrice": 150.0,
                  "paymentMethod": "Credit Card"
                }
                """;
        HttpResponse<String> created = post("/api/bookings", createBody);
        assertEquals(201, created.statusCode());

        JsonObject createdJson = JsonParser.parseString(created.body()).getAsJsonObject();
        String bookingId = createdJson.get("bookingId").getAsString();
        assertEquals("PENDING", createdJson.get("status").getAsString());
        assertEquals(150.0, createdJson.get("totalPrice").getAsDouble(), 0.001);

        HttpResponse<String> list = get("/api/bookings");
        assertEquals(200, list.statusCode());
        JsonObject listJson = JsonParser.parseString(list.body()).getAsJsonObject();
        // Other tests may leave paid bookings in the shared booking system, so look for this one only.
        JsonObject listed = findBooking(listJson, bookingId);
        assertTrue(listed.has("ticketDescription"));
        assertFalse(listed.get("paid").getAsBoolean());
        assertFalse(list.body().contains("\"wrappedTicket\""));

        assertEquals(200, post("/api/bookings/" + bookingId + "/addon/popcorn", "").statusCode());
        assertEquals(200, post("/api/bookings/" + bookingId + "/addon/3d", "").statusCode());
        assertEquals(200, post("/api/bookings/" + bookingId + "/addon/vip", "").statusCode());
        assertEquals(200, post("/api/bookings/" + bookingId + "/addon/premium-seat", "").statusCode());
        HttpResponse<String> afterAllAddons = post("/api/bookings/" + bookingId + "/addon/snack", "");
        assertEquals(200, afterAllAddons.statusCode());

        JsonObject addonJson = JsonParser.parseString(afterAllAddons.body()).getAsJsonObject();
        assertEquals(445.0, addonJson.get("totalPrice").getAsDouble(), 0.001);

        HttpResponse<String> confirmed = post("/api/bookings/" + bookingId + "/confirm", "");
        assertEquals(200, confirmed.statusCode());
        assertTrue(confirmed.body().contains("\"status\": \"CONFIRMED\""));

        HttpResponse<String> duplicateConfirm = post("/api/bookings/" + bookingId + "/confirm", "");
        assertEquals(409, duplicateConfirm.statusCode());

        HttpResponse<String> ticket = get("/api/bookings/" + bookingId + "/ticket");
        assertEquals(200, ticket.statusCode());
        assertTrue(ticket.body().contains("Total Price: 445.00 EGP"));

        HttpResponse<String> cancelled = post("/api/bookings/" + bookingId + "/cancel", "");
        assertEquals(200, cancelled.statusCode());
        assertTrue(cancelled.body().contains("\"status\": \"CANCELLED\""));

        HttpResponse<String> addonAfterCancel = post("/api/bookings/" + bookingId + "/addon/popcorn", "");
        assertEquals(409, addonAfterCancel.statusCode());
    }

    @Test
    @DisplayName("A booking paid at checkout is listed, printable, locked, and frees its seat when cancelled")
    void paidBookingAppearsInMyBookings() throws Exception {
        TicketBookingSystem system = TicketBookingSystem.getInstance();
        String showtimeId = server.getCatalog().scheduleShowtime("MV-001", "TH-01", "2030-04-01T18:00").getId();
        system.holdSeats(showtimeId, "alice", List.of("C1"));
        BookingConfirmation paid = system.confirmBooking(
                new TicketOrder(showtimeId, List.of("C1"), new StandardPricingStrategy(), List.of()),
                "alice", "Alice", new CreditCardPayment("4111111111111111"));
        String path = "/api/bookings/" + paid.booking().getBookingId();

        JsonObject listed = findBooking(
                JsonParser.parseString(get("/api/bookings").body()).getAsJsonObject(),
                paid.booking().getBookingId());
        assertEquals("CONFIRMED", listed.get("status").getAsString());
        assertTrue(listed.get("paid").getAsBoolean());
        assertEquals(paid.receipt().amount(), listed.get("totalPrice").getAsDouble(), 0.001);
        assertEquals(200, get(path).statusCode());
        assertTrue(get(path + "/ticket").body().contains("Customer: Alice"));

        assertEquals(409, post(path + "/addon/popcorn", "").statusCode());
        assertEquals(409, post(path + "/confirm", "").statusCode());

        HttpResponse<String> cancelled = post(path + "/cancel", "");
        assertEquals(200, cancelled.statusCode());
        assertTrue(cancelled.body().contains("\"status\": \"CANCELLED\""));
        assertEquals("AVAILABLE", system.requireShowtime(showtimeId).requireSeat("C1").getStateName());
        assertEquals(409, post(path + "/cancel", "").statusCode());
    }

    @Test
    @DisplayName("Invalid payloads, unknown bookings, and unsupported methods return proper HTTP codes")
    void errorHandling() throws Exception {
        assertEquals(400, post("/api/bookings", "{\"customerName\": \"Fatma\"}").statusCode());
        assertEquals(400, post("/api/bookings",
                "{\"customerName\":\"A\",\"movieName\":\"B\",\"seatNumber\":\"C1\",\"basePrice\":-5,\"paymentMethod\":\"Cash\"}")
                .statusCode());
        assertEquals(404, get("/api/bookings/missing-id").statusCode());
        assertEquals(404, post("/api/bookings/missing-id/confirm", "").statusCode());
        assertEquals(404, get("/api/bookings/missing-id/ticket").statusCode());

        HttpResponse<String> wrongMethod = send("DELETE", "/api/bookings", null);
        assertEquals(405, wrongMethod.statusCode());
        assertEquals("GET, POST", wrongMethod.headers().firstValue("Allow").orElse(""));
    }

    @Test
    @DisplayName("GET /bookings.html serves the Bookings Web UI")
    void servesBookingsPage() throws Exception {
        HttpResponse<String> response = get("/bookings.html");
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("My Bookings"));
    }

    private static JsonObject findBooking(JsonObject list, String bookingId) {
        for (JsonElement item : list.getAsJsonArray("bookings")) {
            if (bookingId.equals(item.getAsJsonObject().get("bookingId").getAsString())) {
                return item.getAsJsonObject();
            }
        }
        throw new AssertionError("Booking not listed: " + bookingId);
    }

    private HttpResponse<String> get(String path) throws Exception {
        return send("GET", path, null);
    }

    private HttpResponse<String> post(String path, String body) throws Exception {
        return send("POST", path, body);
    }

    private HttpResponse<String> send(String method, String path, String body) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .header("Content-Type", "application/json");
        if (body == null) {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            builder.method(method, HttpRequest.BodyPublishers.ofString(body));
        }
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }
}
