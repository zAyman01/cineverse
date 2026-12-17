package com.cineverse.api;

import com.cineverse.pattern.observer.BookingEvent;
import com.cineverse.service.TicketBookingSystem;
import com.cineverse.util.JsonUtil;
import com.cineverse.util.PatternTraceLogger;
import com.cineverse.util.PatternTraceLogger.TraceEntry;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Live information endpoints.
 *
 * <ul>
 *   <li>{@code GET /api/analytics} returns the hold, booking, cancellation and revenue totals</li>
 *   <li>{@code GET /api/traces} returns the latest design pattern calls</li>
 *   <li>{@code GET /api/events?sessionId=} keeps the connection open and sends server-sent events
 *       named {@code seat-update}, {@code waitlist-alert} and {@code trace}</li>
 * </ul>
 */
public final class LiveApiHandler {

    private final TicketBookingSystem bookingSystem;
    private final PatternTraceLogger traceLogger = PatternTraceLogger.getInstance();

    private LiveApiHandler(TicketBookingSystem bookingSystem) {
        this.bookingSystem = bookingSystem;
    }

    /**
     * Adds the endpoints to a server.
     *
     * @param server        server to extend
     * @param bookingSystem booking system whose events and totals are shown
     */
    public static void register(HttpServer server, TicketBookingSystem bookingSystem) {
        LiveApiHandler handler = new LiveApiHandler(bookingSystem);
        server.createContext("/api/analytics", ApiSupport.endpoint(handler::sendAnalytics));
        server.createContext("/api/traces", ApiSupport.endpoint(handler::sendTraces));
        server.createContext("/api/events", ApiSupport.endpoint(handler::streamEvents));
    }

    private void sendAnalytics(HttpExchange exchange) throws IOException {
        ApiSupport.requireMethod(exchange, "GET");
        ApiSupport.sendJson(exchange, 200, bookingSystem.getAnalytics().snapshot());
    }

    private void sendTraces(HttpExchange exchange) throws IOException {
        ApiSupport.requireMethod(exchange, "GET");
        ApiSupport.sendJson(exchange, 200, Map.of("traces", traceLogger.getRecentEntries()));
    }

    /** Sends events until the browser closes the connection. */
    private void streamEvents(HttpExchange exchange) throws IOException {
        ApiSupport.requireMethod(exchange, "GET");
        String sessionId = ApiSupport.queryParam(exchange, "sessionId");
        BlockingQueue<BookingEvent> events = new LinkedBlockingQueue<>();
        Consumer<BookingEvent> listener = events::add;
        long lastTraceSent = latestTraceSequence();

        exchange.getResponseHeaders().set("Content-Type", "text/event-stream; charset=UTF-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(200, 0);
        bookingSystem.getLiveSeatBroadcast().addListener(listener);
        try (OutputStream out = exchange.getResponseBody()) {
            write(out, ": connected\n\n");
            while (true) {
                BookingEvent event = events.poll(1, TimeUnit.SECONDS);
                if (event != null) {
                    sendEvent(out, "seat-update", toSeatUpdate(event));
                }
                for (String alert : bookingSystem.getWaitlist().drainAlerts(sessionId)) {
                    sendEvent(out, "waitlist-alert", Map.of("message", alert));
                }
                for (TraceEntry trace : traceLogger.getRecentEntries()) {
                    if (trace.sequence() > lastTraceSent) {
                        sendEvent(out, "trace", trace);
                        lastTraceSent = trace.sequence();
                    }
                }
                // Writing is the only way to notice that the browser has gone.
                write(out, ": ping\n\n");
            }
        } catch (IOException ex) {
            // The browser closed the connection, which is the normal end of the stream.
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } finally {
            bookingSystem.getLiveSeatBroadcast().removeListener(listener);
        }
    }

    private long latestTraceSequence() {
        List<TraceEntry> latest = traceLogger.getRecentEntries(1);
        return latest.isEmpty() ? 0 : latest.get(0).sequence();
    }

    /** Leaves out the session ID, because every open page receives this event. */
    private static Map<String, Object> toSeatUpdate(BookingEvent event) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("type", event.type());
        data.put("showtimeId", event.showtimeId());
        data.put("message", event.message());
        data.put("timestamp", event.timestamp());
        return data;
    }

    private static void sendEvent(OutputStream out, String name, Object data) throws IOException {
        write(out, "event: " + name + "\ndata: " + JsonUtil.toSingleLineJson(data) + "\n\n");
    }

    private static void write(OutputStream out, String text) throws IOException {
        out.write(text.getBytes(StandardCharsets.UTF_8));
        out.flush();
    }
}
