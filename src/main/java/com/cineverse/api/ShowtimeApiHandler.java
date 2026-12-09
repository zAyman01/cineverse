package com.cineverse.api;

import com.cineverse.catalog.Catalog;
import com.cineverse.catalog.ShowtimeSlot;
import com.cineverse.catalog.ShowtimeView;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Serves the showtime schedule at {@code /api/showtimes}.
 *
 * <p>{@code GET} lists the schedule with the movie and hall details resolved and accepts an
 * optional {@code movieId} and {@code theaterId} filter; {@code POST} schedules a screening in a
 * registered hall.
 */
public class ShowtimeApiHandler implements HttpHandler {

    private final Catalog catalog;

    /**
     * Creates the handler for a catalog.
     *
     * @param catalog catalog the endpoint reads from and writes to
     */
    public ShowtimeApiHandler(Catalog catalog) {
        this.catalog = catalog;
    }

    /**
     * Dispatches a request to the list or schedule operation.
     *
     * @param exchange current request
     * @throws IOException if the response cannot be written
     */
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            if ("GET".equalsIgnoreCase(method)) {
                listShowtimes(exchange);
            } else if ("POST".equalsIgnoreCase(method)) {
                scheduleShowtime(exchange);
            } else {
                exchange.getResponseHeaders().set("Allow", "GET, POST");
                ApiSupport.sendError(exchange, 405, "Method not allowed: " + method);
            }
        } catch (NoSuchElementException ex) {
            ApiSupport.sendError(exchange, 404, ex.getMessage());
        } catch (IllegalArgumentException ex) {
            ApiSupport.sendError(exchange, 400, ex.getMessage());
        } catch (RuntimeException ex) {
            ApiSupport.sendError(exchange, 500, "Unexpected error: " + ex.getMessage());
        }
    }

    private void listShowtimes(HttpExchange exchange) throws IOException {
        List<ShowtimeView> showtimes = catalog.listShowtimes(
                ApiSupport.queryParam(exchange, "movieId"),
                ApiSupport.queryParam(exchange, "theaterId"));

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("count", showtimes.size());
        payload.put("showtimes", showtimes);
        ApiSupport.sendJson(exchange, 200, payload);
    }

    private void scheduleShowtime(HttpExchange exchange) throws IOException {
        JsonObject body = ApiSupport.parseObject(ApiSupport.readBody(exchange));
        String movieId = ApiSupport.requiredString(body, "movieId");
        String theaterId = ApiSupport.requiredString(body, "theaterId");
        String startsAt = ApiSupport.requiredString(body, "startsAt");

        ShowtimeSlot slot = catalog.scheduleShowtime(movieId, theaterId, startsAt);
        ShowtimeView view = catalog.findShowtime(slot.id())
                .orElseThrow(() -> new NoSuchElementException("Unknown showtime: " + slot.id()));
        ApiSupport.sendJson(exchange, 201, view);
    }
}
