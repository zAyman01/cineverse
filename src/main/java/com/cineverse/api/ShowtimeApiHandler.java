package com.cineverse.api;

import com.cineverse.catalog.Catalog;
import com.cineverse.model.Showtime;
import com.cineverse.util.JsonUtil;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Showtime endpoints.
 *
 * <ul>
 *   <li>{@code GET /api/showtimes?movieId=&theaterId=} lists showtimes, optionally by movie and hall</li>
 *   <li>{@code POST /api/showtimes} schedules a movie in a hall</li>
 * </ul>
 */
public final class ShowtimeApiHandler {

    private final Catalog catalog;

    private ShowtimeApiHandler(Catalog catalog) {
        this.catalog = catalog;
    }

    /**
     * Adds the endpoints to a server.
     *
     * @param server  server to extend
     * @param catalog catalog to read and change
     */
    public static void register(HttpServer server, Catalog catalog) {
        ShowtimeApiHandler handler = new ShowtimeApiHandler(catalog);
        server.createContext("/api/showtimes", ApiSupport.endpoint(handler::handle));
    }

    private void handle(HttpExchange exchange) throws IOException {
        switch (exchange.getRequestMethod()) {
            case "GET" -> listShowtimes(exchange);
            case "POST" -> scheduleShowtime(exchange);
            default -> throw new ApiSupport.MethodNotAllowedException("GET, POST", exchange);
        }
    }

    private void listShowtimes(HttpExchange exchange) throws IOException {
        String movieId = ApiSupport.queryParam(exchange, "movieId");
        String theaterId = ApiSupport.queryParam(exchange, "theaterId");
        List<ShowtimeResponse> showtimes = catalog.listShowtimes(movieId, theaterId).stream()
                .map(ShowtimeResponse::of)
                .toList();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("count", showtimes.size());
        response.put("showtimes", showtimes);
        ApiSupport.sendJson(exchange, 200, response);
    }

    private void scheduleShowtime(HttpExchange exchange) throws IOException {
        JsonObject body = ApiSupport.readJson(exchange);
        Showtime showtime = catalog.scheduleShowtime(
                JsonUtil.requiredString(body, "movieId"),
                JsonUtil.requiredString(body, "theaterId"),
                JsonUtil.requiredString(body, "startsAt"));
        ApiSupport.sendJson(exchange, 201, ShowtimeResponse.of(showtime));
    }
}
