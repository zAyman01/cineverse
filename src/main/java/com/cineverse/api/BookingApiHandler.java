package com.cineverse.api;

import com.cineverse.pattern.builder.Booking;
import com.cineverse.pattern.decorator.AddOn;
import com.cineverse.service.BookingService;
import com.cineverse.service.PrintableTicket;
import com.cineverse.util.JsonUtil;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Booking endpoints.
 *
 * <ul>
 *   <li>{@code GET /api/bookings} lists every booking</li>
 *   <li>{@code POST /api/bookings} creates an unpaid booking</li>
 *   <li>{@code GET /api/bookings/{id}} returns one booking</li>
 *   <li>{@code GET /api/bookings/{id}/ticket} returns the printable ticket as plain text</li>
 *   <li>{@code POST /api/bookings/{id}/confirm} confirms a booking</li>
 *   <li>{@code POST /api/bookings/{id}/cancel} cancels a booking</li>
 *   <li>{@code POST /api/bookings/{id}/addon/{key}} adds an {@link AddOn}</li>
 * </ul>
 */
public final class BookingApiHandler {

    private static final String BOOKINGS_PATH = "/api/bookings";

    private final BookingService bookingService;

    private BookingApiHandler(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /**
     * Adds the endpoints to a server.
     *
     * @param server         server to extend
     * @param bookingService service that manages the bookings
     */
    public static void register(HttpServer server, BookingService bookingService) {
        BookingApiHandler handler = new BookingApiHandler(bookingService);
        server.createContext(BOOKINGS_PATH, ApiSupport.endpoint(handler::handleAllBookings));
        server.createContext(BOOKINGS_PATH + "/", ApiSupport.endpoint(handler::handleOneBooking));
    }

    private void handleAllBookings(HttpExchange exchange) throws IOException {
        switch (exchange.getRequestMethod()) {
            case "GET" -> listBookings(exchange);
            case "POST" -> createBooking(exchange);
            default -> throw new ApiSupport.MethodNotAllowedException("GET, POST", exchange);
        }
    }

    /** Handles {@code /api/bookings/{id}}, {@code .../{id}/{action}} and {@code .../{id}/addon/{key}}. */
    private void handleOneBooking(HttpExchange exchange) throws IOException {
        String[] segments = exchange.getRequestURI().getPath().substring(BOOKINGS_PATH.length() + 1).split("/", -1);
        String bookingId = segments[0];
        if (segments.length == 1) {
            ApiSupport.requireMethod(exchange, "GET");
            sendBooking(exchange, 200, bookingService.requireBooking(bookingId));
        } else if (segments.length == 2) {
            handleAction(exchange, bookingId, segments[1]);
        } else if (segments.length == 3 && segments[1].equals("addon")) {
            ApiSupport.requireMethod(exchange, "POST");
            sendBooking(exchange, 200, bookingService.addAddOn(bookingId, AddOn.fromKey(segments[2])));
        } else {
            throw ApiSupport.endpointNotFound();
        }
    }

    private void handleAction(HttpExchange exchange, String bookingId, String action) throws IOException {
        switch (action) {
            case "ticket" -> {
                ApiSupport.requireMethod(exchange, "GET");
                ApiSupport.sendText(exchange, 200, PrintableTicket.print(bookingService.requireBooking(bookingId)));
            }
            case "confirm" -> {
                ApiSupport.requireMethod(exchange, "POST");
                sendBooking(exchange, 200, bookingService.confirmBooking(bookingId));
            }
            case "cancel" -> {
                ApiSupport.requireMethod(exchange, "POST");
                sendBooking(exchange, 200, bookingService.cancelBooking(bookingId));
            }
            default -> throw ApiSupport.endpointNotFound();
        }
    }

    private void listBookings(HttpExchange exchange) throws IOException {
        List<BookingResponse> bookings = bookingService.getBookings().stream().map(this::toResponse).toList();
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("count", bookings.size());
        response.put("bookings", bookings);
        ApiSupport.sendJson(exchange, 200, response);
    }

    private void createBooking(HttpExchange exchange) throws IOException {
        JsonObject body = ApiSupport.readJson(exchange);
        sendBooking(exchange, 201, bookingService.createBooking(
                JsonUtil.requiredString(body, "customerName"),
                JsonUtil.requiredString(body, "movieName"),
                JsonUtil.requiredString(body, "seatNumber"),
                JsonUtil.requiredDouble(body, "basePrice"),
                JsonUtil.requiredString(body, "paymentMethod")));
    }

    private void sendBooking(HttpExchange exchange, int status, Booking booking) throws IOException {
        ApiSupport.sendJson(exchange, status, toResponse(booking));
    }

    private BookingResponse toResponse(Booking booking) {
        return BookingResponse.of(booking, bookingService.isPaid(booking.getBookingId()));
    }
}
