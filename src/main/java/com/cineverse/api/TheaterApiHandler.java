package com.cineverse.api;

import com.cineverse.catalog.Catalog;
import com.cineverse.model.theater.TheaterFactory;
import com.cineverse.model.theater.TheaterHall;
import com.cineverse.model.theater.TheaterType;
import com.cineverse.util.JsonUtil;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Hall endpoints.
 *
 * <ul>
 *   <li>{@code GET /api/theaters?type=} lists halls, optionally by format</li>
 *   <li>{@code POST /api/theaters} adds a hall through {@link TheaterFactory}</li>
 * </ul>
 */
public final class TheaterApiHandler {

    private final Catalog catalog;

    private TheaterApiHandler(Catalog catalog) {
        this.catalog = catalog;
    }

    /**
     * Adds the endpoints to a server.
     *
     * @param server  server to extend
     * @param catalog catalog to read and change
     */
    public static void register(HttpServer server, Catalog catalog) {
        TheaterApiHandler handler = new TheaterApiHandler(catalog);
        server.createContext("/api/theaters", ApiSupport.endpoint(handler::handle));
    }

    private void handle(HttpExchange exchange) throws IOException {
        switch (exchange.getRequestMethod()) {
            case "GET" -> listTheaters(exchange);
            case "POST" -> addTheater(exchange);
            default -> throw new ApiSupport.MethodNotAllowedException("GET, POST", exchange);
        }
    }

    private void listTheaters(HttpExchange exchange) throws IOException {
        String typeText = ApiSupport.queryParam(exchange, "type");
        TheaterType type = typeText == null ? null : TheaterType.fromLabel(typeText);
        List<TheaterResponse> theaters = catalog.listTheaters(type).stream()
                .map(TheaterResponse::of)
                .toList();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("count", theaters.size());
        response.put("types", TheaterFactory.supportedTypes().stream().map(TypeOption::of).toList());
        response.put("theaters", theaters);
        ApiSupport.sendJson(exchange, 200, response);
    }

    private void addTheater(HttpExchange exchange) throws IOException {
        JsonObject body = ApiSupport.readJson(exchange);
        TheaterType type = TheaterType.fromLabel(JsonUtil.requiredString(body, "type"));
        String name = JsonUtil.requiredString(body, "name");
        String location = JsonUtil.requiredString(body, "location");

        TheaterHall hall = catalog.addTheater(
                TheaterFactory.createTheater(type, catalog.nextTheaterId(), name, location));
        ApiSupport.sendJson(exchange, 201, TheaterResponse.of(hall));
    }

    /** A hall format the user can choose. */
    private record TypeOption(String name, String label) {

        static TypeOption of(TheaterType type) {
            return new TypeOption(type.name(), type.getDisplayName());
        }
    }
}
