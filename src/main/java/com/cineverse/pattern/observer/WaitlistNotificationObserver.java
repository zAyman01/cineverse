package com.cineverse.pattern.observer;

import com.cineverse.util.PatternTraceLogger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Concrete observer that tracks per-showtime waitlists and queues an alert for every
 * waiting session when a seat is released.
 */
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
        requireText(showtimeId, "Showtime id");
        requireText(sessionId, "Session id");
        boolean added = waitlists.computeIfAbsent(showtimeId, k -> new LinkedHashSet<>()).add(sessionId);
        if (added) {
            PatternTraceLogger.getInstance().record("Observer", "WaitlistNotificationObserver",
                    "Session " + sessionId + " joined waitlist for " + showtimeId);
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
        Set<String> waiting = waitlists.get(showtimeId);
        return waiting != null && waiting.remove(sessionId);
    }

    /**
     * Returns how many sessions are waiting for a showtime.
     *
     * @param showtimeId showtime id
     * @return waitlist size
     */
    public synchronized int waitlistSize(String showtimeId) {
        Set<String> waiting = waitlists.get(showtimeId);
        return waiting == null ? 0 : waiting.size();
    }

    /**
     * Returns and clears the alerts queued for a session.
     *
     * @param sessionId session id
     * @return alert messages, oldest first (empty if none)
     */
    public synchronized List<String> drainAlerts(String sessionId) {
        List<String> alerts = pendingAlerts.remove(sessionId);
        return alerts == null ? List.of() : List.copyOf(alerts);
    }

    @Override
    public synchronized void onBookingEvent(BookingEvent event) {
        if (event.type() != BookingEventType.SEAT_RELEASED) {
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
        PatternTraceLogger.getInstance().record("Observer", "WaitlistNotificationObserver",
                "Seat released for " + event.showtimeId() + ", alerted " + notified + " waiting sessions");
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " is required");
        }
    }
}