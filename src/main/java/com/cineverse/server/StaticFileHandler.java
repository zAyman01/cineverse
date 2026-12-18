package com.cineverse.server;

import com.cineverse.api.ApiSupport;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/**
 * Serves the web pages, styles and scripts from {@code src/main/resources/web}.
 */
final class StaticFileHandler implements HttpHandler {

    private static final String WEB_ROOT = "/web";

    private static final Map<String, String> CONTENT_TYPES = Map.of(
            "html", "text/html; charset=UTF-8",
            "css", "text/css; charset=UTF-8",
            "js", "application/javascript; charset=UTF-8",
            "json", "application/json; charset=UTF-8",
            "svg", "image/svg+xml",
            "png", "image/png",
            "ico", "image/x-icon");

    /** Sends the requested file, or {@code index.html} for {@code /}. */
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        ApiSupport.requireMethod(exchange, "GET");
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/")) {
            path = "/index.html";
        }
        // Without this check, a path like /../secret could leave the web folder.
        if (path.contains("..") || path.contains("\\")) {
            throw new IllegalArgumentException("Invalid path");
        }
        try (InputStream file = StaticFileHandler.class.getResourceAsStream(WEB_ROOT + path)) {
            if (file == null) {
                ApiSupport.sendText(exchange, 404, "Not Found: " + path);
            } else {
                ApiSupport.send(exchange, 200, contentType(path), file.readAllBytes());
            }
        }
    }

    private static String contentType(String path) {
        String extension = path.substring(path.lastIndexOf('.') + 1).toLowerCase();
        return CONTENT_TYPES.getOrDefault(extension, "application/octet-stream");
    }
}
