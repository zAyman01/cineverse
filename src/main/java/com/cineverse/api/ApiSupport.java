package com.cineverse.api;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Helpers shared by the catalog REST handlers: JSON responses, request bodies and query parameters.
 */
final class ApiSupport {

    private ApiSupport() {
    }

    /**
     * Writes a JSON response with the given status code.
     *
     * @param exchange current request
     * @param status   HTTP status code
     * @param body     object serialized as the response body
     * @throws IOException if the response cannot be written
     */
    static void sendJson(HttpExchange exchange, int status, Object body) throws IOException {
        byte[] bytes = JsonSupport.GSON.toJson(body).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    /**
     * Writes an error response as a JSON object with a single {@code error} field.
     *
     * @param exchange current request
     * @param status   HTTP status code
     * @param message  message describing the problem
     * @throws IOException if the response cannot be written
     */
    static void sendError(HttpExchange exchange, int status, String message) throws IOException {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("error", message);
        sendJson(exchange, status, payload);
    }

    /**
     * Reads the request body as UTF-8 text.
     *
     * @param exchange current request
     * @return the body, or an empty string when the request has no body
     * @throws IOException if the body cannot be read
     */
    static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream in = exchange.getRequestBody()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    /**
     * Parses a request body into a JSON object.
     *
     * @param body raw request body
     * @return the parsed object
     * @throws IllegalArgumentException if the body is empty or is not a JSON object
     */
    static JsonObject parseObject(String body) {
        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("Request body is required");
        }
        JsonElement parsed;
        try {
            parsed = JsonParser.parseString(body);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Request body must be valid JSON");
        }
        if (!parsed.isJsonObject()) {
            throw new IllegalArgumentException("Request body must be a JSON object");
        }
        return parsed.getAsJsonObject();
    }

    /**
     * Reads a query parameter from the request URI.
     *
     * @param exchange current request
     * @param name     parameter name
     * @return the decoded value, or {@code null} when the parameter is absent
     */
    static String queryParam(HttpExchange exchange, String name) {
        String rawQuery = exchange.getRequestURI().getRawQuery();
        if (rawQuery == null || rawQuery.isBlank()) {
            return null;
        }
        for (String pair : rawQuery.split("&")) {
            int separator = pair.indexOf('=');
            String key = separator < 0 ? pair : pair.substring(0, separator);
            if (!name.equals(URLDecoder.decode(key, StandardCharsets.UTF_8))) {
                continue;
            }
            String value = separator < 0 ? "" : pair.substring(separator + 1);
            return URLDecoder.decode(value, StandardCharsets.UTF_8);
        }
        return null;
    }

    /**
     * Reads a required text field from a request body.
     *
     * @param body request body
     * @param name field name
     * @return the trimmed value
     * @throws IllegalArgumentException if the field is missing or blank
     */
    static String requiredString(JsonObject body, String name) {
        String value = optionalString(body, name);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Field '" + name + "' is required");
        }
        return value.trim();
    }

    /**
     * Reads an optional text field from a request body.
     *
     * @param body request body
     * @param name field name
     * @return the trimmed value, or {@code null} when the field is absent or null
     */
    static String optionalString(JsonObject body, String name) {
        JsonElement element = body.get(name);
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException("Field '" + name + "' must be a string");
        }
        String value = element.getAsString();
        return value == null || value.isBlank() ? null : value.trim();
    }

    /**
     * Reads a required numeric field from a request body.
     *
     * @param body request body
     * @param name field name
     * @return the value as a double
     * @throws IllegalArgumentException if the field is missing or is not a finite number
     */
    static double requiredDouble(JsonObject body, String name) {
        JsonElement element = body.get(name);
        if (element == null || element.isJsonNull()) {
            throw new IllegalArgumentException("Field '" + name + "' is required");
        }
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException("Field '" + name + "' must be a number");
        }
        double value = element.getAsDouble();
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Field '" + name + "' must be a finite number");
        }
        return value;
    }

    /**
     * Reads a required integer field from a request body.
     *
     * @param body request body
     * @param name field name
     * @return the value as an int
     * @throws IllegalArgumentException if the field is missing or is not a whole number
     */
    static int requiredInt(JsonObject body, String name) {
        double value = requiredDouble(body, name);
        if (value != Math.rint(value) || value < Integer.MIN_VALUE || value > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Field '" + name + "' must be a whole number");
        }
        return (int) value;
    }
}
