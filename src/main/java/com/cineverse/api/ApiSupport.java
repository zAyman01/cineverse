package com.cineverse.api;

import com.cineverse.util.JsonUtil;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Everything the REST handlers share: reading requests, sending responses and turning exceptions
 * into error responses.
 *
 * <table>
 *   <caption>How an exception becomes a response</caption>
 *   <tr><th>Exception</th><th>HTTP status</th><th>Meaning</th></tr>
 *   <tr><td>{@link IllegalArgumentException}</td><td>400</td><td>invalid input</td></tr>
 *   <tr><td>{@link NoSuchElementException}</td><td>404</td><td>not found</td></tr>
 *   <tr><td>{@link MethodNotAllowedException}</td><td>405</td><td>wrong HTTP method</td></tr>
 *   <tr><td>{@link IllegalStateException}</td><td>409</td><td>conflict, for example a taken seat</td></tr>
 *   <tr><td>any other</td><td>500</td><td>bug in the server</td></tr>
 * </table>
 */
public final class ApiSupport {

    /** The path exists, but not for the HTTP method of the request. */
    static final class MethodNotAllowedException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        private final String allowedMethods;

        MethodNotAllowedException(String allowedMethods, HttpExchange exchange) {
            super("Method not allowed: " + exchange.getRequestMethod());
            this.allowedMethods = allowedMethods;
        }
    }

    private ApiSupport() {
    }

    /**
     * Wraps a handler so that its exceptions become JSON error responses. Handlers can then simply
     * throw and need no error handling of their own.
     *
     * @param handler handler that may throw
     * @return handler that always answers
     */
    public static HttpHandler endpoint(HttpHandler handler) {
        return exchange -> {
            try {
                handler.handle(exchange);
            } catch (IllegalArgumentException ex) {
                sendError(exchange, 400, ex.getMessage());
            } catch (NoSuchElementException ex) {
                sendError(exchange, 404, ex.getMessage());
            } catch (MethodNotAllowedException ex) {
                exchange.getResponseHeaders().set("Allow", ex.allowedMethods);
                sendError(exchange, 405, ex.getMessage());
            } catch (IllegalStateException ex) {
                sendError(exchange, 409, ex.getMessage());
            } catch (RuntimeException ex) {
                sendError(exchange, 500, "Unexpected error: " + ex.getMessage());
            }
        };
    }

    /**
     * Rejects the request unless it uses the given HTTP method.
     *
     * @param exchange current request
     * @param method   the only allowed method, for example {@code "GET"}
     */
    public static void requireMethod(HttpExchange exchange, String method) {
        if (!method.equalsIgnoreCase(exchange.getRequestMethod())) {
            throw new MethodNotAllowedException(method, exchange);
        }
    }

    /**
     * Creates the error for a path that does not exist.
     *
     * @return exception that becomes a 404 response
     */
    static NoSuchElementException endpointNotFound() {
        return new NoSuchElementException("Endpoint not found");
    }

    /**
     * Reads the request body as a JSON object.
     *
     * @param exchange current request
     * @return the JSON object
     * @throws IOException if the body cannot be read
     */
    static JsonObject readJson(HttpExchange exchange) throws IOException {
        return JsonUtil.parseObject(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
    }

    /**
     * Reads a parameter from the query string of the URL.
     *
     * @param exchange current request
     * @param name     parameter name
     * @return trimmed value, or {@code null} if the parameter is missing or blank
     */
    static String queryParam(HttpExchange exchange, String name) {
        String query = exchange.getRequestURI().getRawQuery();
        if (query == null) {
            return null;
        }
        for (String pair : query.split("&")) {
            String[] nameAndValue = pair.split("=", 2);
            if (nameAndValue.length == 2 && nameAndValue[0].equals(name)) {
                String value = URLDecoder.decode(nameAndValue[1], StandardCharsets.UTF_8).trim();
                return value.isEmpty() ? null : value;
            }
        }
        return null;
    }

    /**
     * Sends an object as JSON.
     *
     * @param exchange current request
     * @param status   HTTP status code
     * @param body     object to send
     * @throws IOException if the response cannot be written
     */
    static void sendJson(HttpExchange exchange, int status, Object body) throws IOException {
        send(exchange, status, "application/json; charset=UTF-8",
                JsonUtil.toJson(body).getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Sends plain text.
     *
     * @param exchange current request
     * @param status   HTTP status code
     * @param text     text to send
     * @throws IOException if the response cannot be written
     */
    public static void sendText(HttpExchange exchange, int status, String text) throws IOException {
        send(exchange, status, "text/plain; charset=UTF-8", text.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Sends raw bytes. Browsers are told not to cache, so the page always shows current data.
     *
     * @param exchange    current request
     * @param status      HTTP status code
     * @param contentType value of the {@code Content-Type} header
     * @param body        bytes to send
     * @throws IOException if the response cannot be written
     */
    public static void send(HttpExchange exchange, int status, String contentType, byte[] body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }

    private static void sendError(HttpExchange exchange, int status, String message) throws IOException {
        sendJson(exchange, status, Map.of("error", String.valueOf(message)));
    }
}
