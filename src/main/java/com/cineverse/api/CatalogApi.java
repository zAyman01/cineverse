package com.cineverse.api;

import com.cineverse.catalog.Catalog;
import com.sun.net.httpserver.HttpServer;

/**
 * Registers the catalog and admin REST endpoints on the embedded server.
 *
 * <p>Exposes {@code /api/movies}, {@code /api/theaters} and {@code /api/showtimes} for the
 * catalog page and the admin panel. Registration is kept in one place so the server only needs
 * a single call: {@code CatalogApi.register(server, catalog)}.
 */
public final class CatalogApi {

    private CatalogApi() {
    }

    /**
     * Attaches the catalog endpoints to a running or not yet started server.
     *
     * @param server  embedded server that will serve the endpoints
     * @param catalog catalog shared by the endpoints
     * @throws IllegalArgumentException if the server or the catalog is {@code null}
     */
    public static void register(HttpServer server, Catalog catalog) {
        if (server == null) {
            throw new IllegalArgumentException("Server is required");
        }
        if (catalog == null) {
            throw new IllegalArgumentException("Catalog is required");
        }
        server.createContext("/api/movies", new MovieApiHandler(catalog));
        server.createContext("/api/theaters", new TheaterApiHandler(catalog));
        server.createContext("/api/showtimes", new ShowtimeApiHandler(catalog));
    }
}
