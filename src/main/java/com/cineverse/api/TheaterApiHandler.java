package com.cineverse.api;

import com.cineverse.catalog.Catalog;
import com.cineverse.model.theater.TheaterFactory;
import com.cineverse.model.theater.TheaterHall;
import com.cineverse.model.theater.TheaterType;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Serves the hall inventory at {@code /api/theaters}.
 *
 * <p>{@code GET} lists the halls and accepts an optional {@code type} filter; {@code POST} adds a
 * hall through {@link TheaterFactory}.
 */
public class TheaterApiHandler implements HttpHandler {

    private final Catalog catalog;

    /**
     * Creates the handler for a catalog.
     *
     * @param catalog catalog the endpoint reads from and writes to
     */
    public TheaterApiHandler(Catalog catalog) {
        this.catalog = catalog;
    }

    /**
     * Dispatches a request to the list or create operation.
     *
     * @param exchange current request
     * @throws IOException if the response cannot be written
     */
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            if ("GET".equalsIgnoreCase(method)) {
                listTheaters(exchange);
            } else if ("POST".equalsIgnoreCase(method)) {
                createTheater(exchange);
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

    private void listTheaters(HttpExchange exchange) throws IOException {
        String typeParam = ApiSupport.queryParam(exchange, "type");
        TheaterType type = (typeParam == null || typeParam.isBlank()) ? null : TheaterType.fromLabel(typeParam);

        List<Map<String, Object>> theaters = new ArrayList<>();
        for (TheaterHall hall : catalog.listTheaters(type)) {
            theaters.add(toView(hall));
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("count", theaters.size());
        payload.put("types", typeOptions());
        payload.put("theaters", theaters);
        ApiSupport.sendJson(exchange, 200, payload);
    }

    private void createTheater(HttpExchange exchange) throws IOException {
        JsonObject body = ApiSupport.parseObject(ApiSupport.readBody(exchange));
        TheaterType type = TheaterType.fromLabel(ApiSupport.requiredString(body, "type"));
        String name = ApiSupport.requiredString(body, "name");
        String location = ApiSupport.requiredString(body, "location");
        String id = ApiSupport.optionalString(body, "id");
        if (id == null) {
            id = nextTheaterId();
        }

        TheaterHall hall = TheaterFactory.createTheater(type, id, name, location);
        catalog.addTheater(hall);
        ApiSupport.sendJson(exchange, 201, toView(hall));
    }

    private String nextTheaterId() {
        int sequence = catalog.getTheaterCount() + 1;
        String candidate = String.format("TH-%02d", sequence);
        while (catalog.findTheater(candidate).isPresent()) {
            sequence++;
            candidate = String.format("TH-%02d", sequence);
        }
        return candidate;
    }

    private List<Map<String, Object>> typeOptions() {
        List<Map<String, Object>> options = new ArrayList<>();
        for (TheaterType type : TheaterFactory.supportedTypes()) {
            Map<String, Object> option = new LinkedHashMap<>();
            option.put("name", type.name());
            option.put("label", type.getDisplayName());
            options.add(option);
        }
        return options;
    }

    private Map<String, Object> toView(TheaterHall hall) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", hall.getId());
        view.put("name", hall.getName());
        view.put("location", hall.getLocation());
        view.put("type", hall.getTheaterType().name());
        view.put("typeLabel", hall.getTypeLabel());
        view.put("priceMultiplier", hall.getPriceMultiplier());
        view.put("rows", hall.getRowCount());
        view.put("seatsPerRow", hall.getSeatsPerRow());
        view.put("capacity", hall.getCapacity());
        view.put("screenSpec", hall.getScreenSpec());
        return view;
    }
}
