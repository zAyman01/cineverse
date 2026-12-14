package com.cineverse.pattern.observer;

import com.cineverse.util.PatternTraceLogger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Concrete observer that tracks per-showtime waitlists and queues an alert for every
 * waiting session when a seat is released or a booking is cancelled.
 */
// [Pattern: Observer - ConcreteObserver] Tracks showtime waitlists and queues alerts when seats free up.
public class WaitlistNotificationObserver implements BookingObserver {

    private final Map<String, Set<String>> waitlists = new HashMap<>();
    private final Map<String, List<String>> pendingAlerts = new HashMap<>();

    /**
     * Adds a session to a showtime's waitlist.
     *
     * @param showtimeId showtime to wait for, must not be blank
     * @param sessionId  waiting session, must not be blank
     * @return true if the session was added, false if it was already waiting
     */
    public synchronized boolean join(String showtimeId, String sessionId) {
        String normalizedShowtime = requireText(showtimeId, "Showtime id");
        String normalizedSession = requireText(sessionId, "Session id");
        boolean added = waitlists.computeIfAbsent(normalizedShowtime, k -> new LinkedHashSet<>())
                .add(normalizedSession);
        if (added) {
            PatternTraceLogger.getInstance().record("Observer", "WaitlistNotificationObserver",
                    "Session " + normalizedSession + " joined waitlist for " + normalizedShowtime);
        }
        return added;
    }

    /**
     * Removes a session from a showtime's waitlist.
     *
     * @param showtimeId showtime id
     * @param sessionId  session id
     * @return true if the session was waiting and has been removed
     */
    public synchronized boolean leave(String showtimeId, String sessionId) {
        if (showtimeId == null || showtimeId.isBlank() || sessionId == null || sessionId.isBlank()) {
            return false;
        }
        String normalizedShowtime = showtimeId.trim();
        Set<String> waiting = waitlists.get(normalizedShowtime);
        if (waiting == null) {
            return false;
        }
        boolean removed = waiting.remove(sessionId.trim());
        if (removed && waiting.isEmpty()) {
            waitlists.remove(normalizedShowtime);
        }
        return removed;
    }

    /**
     * Returns how many sessions are waiting for a showtime.
     *
     * @param showtimeId showtime id
     * @return waitlist size
     */
    public synchronized int waitlistSize(String showtimeId) {
        if (showtimeId == null || showtimeId.isBlank()) {
            return 0;
        }
        Set<String> waiting = waitlists.get(showtimeId.trim());
        return waiting == null ? 0 : waiting.size();
    }

    /**
     * Returns and clears the alerts queued for a session.
     *
     * @param sessionId session id
     * @return alert messages, oldest first (empty if none)
     */
    public synchronized List<String> drainAlerts(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return List.of();
        }
        List<String> alerts = pendingAlerts.remove(sessionId.trim());
        return alerts == null ? List.of() : List.copyOf(alerts);
    }

    @Override
    public synchronized void onBookingEvent(BookingEvent event) {
        Objects.requireNonNull(event, "Event is required");
        if (event.type() != BookingEventType.SEAT_RELEASED
                && event.type() != BookingEventType.BOOKING_CANCELLED) {
            return;
        }
        Set<String> waiting = waitlists.get(event.showtimeId());
        if (waiting == null || waiting.isEmpty()) {
            return;
        }
        int notified = 0;
        for (String waitingSession : waiting) {
            if (waitingSession.equals(event.sessionId())) {
                continue;
            }
            pendingAlerts.computeIfAbsent(waitingSession, k -> new ArrayList<>())
                    .add("A seat is available for showtime " + event.showtimeId());
            notified++;
        }
        if (notified > 0) {
            PatternTraceLogger.getInstance().record("Observer", "WaitlistNotificationObserver",
                    event.type() + " for " + event.showtimeId() + ", alerted " + notified + " waiting sessions");
        }
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " is required");
        }
        return value.trim();
    }
}
