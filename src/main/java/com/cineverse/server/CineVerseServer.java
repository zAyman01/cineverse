package com.cineverse.server;

import com.cineverse.api.ApiSupport;
import com.cineverse.api.BookingApiHandler;
import com.cineverse.api.CheckoutApiHandler;
import com.cineverse.api.HealthApiHandler;
import com.cineverse.api.LiveApiHandler;
import com.cineverse.api.MovieApiHandler;
import com.cineverse.api.SeatApiHandler;
import com.cineverse.api.SessionApiHandler;
import com.cineverse.api.ShowtimeApiHandler;
import com.cineverse.api.TheaterApiHandler;
import com.cineverse.catalog.Catalog;
import com.cineverse.service.BookingService;
import com.cineverse.service.SessionManager;
import com.cineverse.service.TicketBookingSystem;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 * The embedded web server. It serves the web page and the REST API on this computer only, using
 * the {@link HttpServer} that ships with Java, so nothing has to be installed.
 */
public class CineVerseServer {

    /** Project phase, shown by {@code /api/health} and at startup. */
    public static final String PHASE = "Phase 5 - Final Release";

    private static final int MAX_PORT = 65535;

    private final int requestedPort;
    private final TicketBookingSystem bookingSystem = TicketBookingSystem.getInstance();
    private HttpServer server;

    /**
     * Creates a server that is not started yet.
     *
     * @param requestedPort port to listen on, or {@code 0} for any free port
     * @throws IllegalArgumentException if the port is out of range
     */
    public CineVerseServer(int requestedPort) {
        if (requestedPort < 0 || requestedPort > MAX_PORT) {
            throw new IllegalArgumentException("Port must be between 0 and 65535, got: " + requestedPort);
        }
        this.requestedPort = requestedPort;
    }

    /**
     * Starts the server. Does nothing if it is already running.
     *
     * @throws IOException if the port cannot be used
     */
    public void start() throws IOException {
        if (server != null) {
            return;
        }
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", requestedPort), 0);
        server.setExecutor(Executors.newCachedThreadPool());
        registerRoutes();
        server.start();
    }

    private void registerRoutes() {
        HealthApiHandler.register(server, PHASE);
        MovieApiHandler.register(server, getCatalog());
        TheaterApiHandler.register(server, getCatalog());
        ShowtimeApiHandler.register(server, getCatalog());
        SeatApiHandler.register(server, bookingSystem);
        CheckoutApiHandler.register(server, bookingSystem);
        BookingApiHandler.register(server, new BookingService(bookingSystem));
        SessionApiHandler.register(server, SessionManager.getInstance());
        LiveApiHandler.register(server, bookingSystem);
        server.createContext("/", ApiSupport.endpoint(new StaticFileHandler()));
    }

    /** Stops the server. Does nothing if it is not running. */
    public void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
    }

    /**
     * Returns the catalog this server shows.
     *
     * @return the shared catalog
     */
    public Catalog getCatalog() {
        return bookingSystem.getCatalog();
    }

    /**
     * Returns the port the server listens on.
     *
     * @return port number, or {@code -1} if the server is not running
     */
    public int getPort() {
        return server == null ? -1 : server.getAddress().getPort();
    }

    /**
     * Returns the address of the web page.
     *
     * @return address such as {@code http://localhost:53765}
     */
    public String getBaseUrl() {
        return "http://localhost:" + getPort();
    }
}
