package com.cineverse.server;

import com.cineverse.model.Showtime;
import com.cineverse.pattern.observer.BookingEvent;
import com.cineverse.service.TicketBookingSystem;
import com.cineverse.util.JsonUtil;
import com.cineverse.util.PatternTraceLogger;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/** Waitlist, analytics, traces and live events (SSE) endpoints. */
public class LiveApiHandler {

    private static final Gson GSON = JsonUtil.getGson();

    private final TicketBookingSystem system;

    private LiveApiHandler(TicketBookingSystem system) {
        this.system = system;
    }

    public static void register(HttpServer server, TicketBookingSystem system) {
        LiveApiHandler api = new LiveApiHandler(system);
        server.createContext("/api/analytics", api::analytics);
        server.createContext("/api/traces", api::traces);
        server.createContext("/api/events", api::events);
        for (Showtime showtime : system.getShowtimes()) {
            String id = showtime.getId();
            server.createContext("/api/showtimes/" + id + "/waitlist",
                    exchange -> api.waitlist(exchange, id));
        }
    }

    private void waitlist(HttpExchange exchange, String showtimeId) throws IOException {
        if (!isMethod(exchange, "POST")) {
            return;
        }
        try {
            JsonObject body = JsonUtil.parseObject(
                    new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            String sessionId = JsonUtil.requiredString(body, "sessionId");
            boolean added = system.joinWaitlist(showtimeId, sessionId);
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("showtimeId", showtimeId);
            payload.put("added", added);
            payload.put("waiting", system.getWaitlist().waitlistSize(showtimeId));
            sendJson(exchange, 200, payload);
        } catch (IllegalArgumentException ex) {
            sendJson(exchange, 400, Map.of("error", String.valueOf(ex.getMessage())));
        }
    }

    private void analytics(HttpExchange exchange) throws IOException {
        if (isMethod(exchange, "GET")) {
            sendJson(exchange, 200, system.getAnalytics().snapshot());
        }
    }

    private void traces(HttpExchange exchange) throws IOException {
        if (!isMethod(exchange, "GET")) {
            return;
        }
        List<Map<String, Object>> list = new ArrayList<>();
        for (PatternTraceLogger.TraceEntry entry : PatternTraceLogger.getInstance().getRecentEntries()) {
            list.add(toMap(entry));
        }
        sendJson(exchange, 200, Map.of("traces", list));
    }

    private void events(HttpExchange exchange) throws IOException {
        if (!isMethod(exchange, "GET")) {
            return;
        }
        String query = exchange.getRequestURI().getQuery();
        String sessionId = null;
        if (query != null) {
            for (String part : query.split("&")) {
                if (part.startsWith("sessionId=")) {
                    sessionId = part.substring("sessionId=".length());
                }
            }
        }

        BlockingQueue<BookingEvent> queue = new LinkedBlockingQueue<>();
        Consumer<BookingEvent> listener = queue::add;
        long lastSequence = 0;
        for (PatternTraceLogger.TraceEntry entry : PatternTraceLogger.getInstance().getRecentEntries()) {
            lastSequence = entry.sequence();
        }

        exchange.getResponseHeaders().set("Content-Type", "text/event-stream; charset=UTF-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(200, 0);
        system.getLiveSeatBroadcast().addListener(listener);

        try (OutputStream out = exchange.getResponseBody()) {
            write(out, ": connected\n\n");
            while (true) {
                BookingEvent event = queue.poll(1, TimeUnit.SECONDS);
                if (event != null) {
                    Map<String, Object> data = new LinkedHashMap<>();
                    data.put("type", event.type());
                    data.put("showtimeId", event.showtimeId());
                    data.put("message", event.message());
                    data.put("timestamp", event.timestamp().toString());
                    send(out, "seat-update", data);
                }
                for (String alert : system.getWaitlist().drainAlerts(sessionId)) {
                    send(out, "waitlist-alert", Map.of("message", alert));
                }
                for (PatternTraceLogger.TraceEntry entry : PatternTraceLogger.getInstance().getRecentEntries()) {
                    if (entry.sequence() > lastSequence) {
                        send(out, "trace", toMap(entry));
                        lastSequence = entry.sequence();
                    }
                }
                write(out, ": ping\n\n");
            }
        } catch (IOException ex) {
            // The browser closed the connection.
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } finally {
            system.getLiveSeatBroadcast().removeListener(listener);
        }
    }

    private static Map<String, Object> toMap(PatternTraceLogger.TraceEntry entry) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("sequence", entry.sequence());
        map.put("timestamp", entry.timestamp().toString());
        map.put("pattern", entry.pattern());
        map.put("role", entry.role());
        map.put("message", entry.message());
        return map;
    }

    private static void send(OutputStream out, String name, Object data) throws IOException {
        // SSE needs each data line on one line, so collapse pretty-printed JSON.
        String json = GSON.toJsonTree(data).toString();
        write(out, "event: " + name + "\ndata: " + json + "\n\n");
    }

    private static void write(OutputStream out, String text) throws IOException {
        out.write(text.getBytes(StandardCharsets.UTF_8));
        out.flush();
    }

    private boolean isMethod(HttpExchange exchange, String allowed) throws IOException {
        if (allowed.equals(exchange.getRequestMethod())) {
            return true;
        }
        sendJson(exchange, 405, Map.of("error", "Method not allowed"));
        return false;
    }

    private void sendJson(HttpExchange exchange, int status, Object body) throws IOException {
        byte[] bytes = GSON.toJson(body).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}