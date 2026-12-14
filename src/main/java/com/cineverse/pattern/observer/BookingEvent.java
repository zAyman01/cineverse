package com.cineverse.pattern.observer;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable booking lifecycle event delivered to every registered {@link BookingObserver}.
 *
 * @param type       kind of event, must not be null
 * @param showtimeId showtime the event relates to, must not be null
 * @param sessionId  user session that triggered the event, may be null for system events
 * @param message    human-readable description, must not be null
 * @param timestamp  UTC instant when the event occurred, must not be null
 */
public record BookingEvent(
        BookingEventType type,
        String showtimeId,
        String sessionId,
        String message,
        Instant timestamp) {

    public BookingEvent {
        Objects.requireNonNull(type, "Event type is required");
        Objects.requireNonNull(showtimeId, "Showtime id is required");
        Objects.requireNonNull(message, "Message is required");
        Objects.requireNonNull(timestamp, "Timestamp is required");
    }

    /**
     * Creates an event stamped with the current time.
     */
    public static BookingEvent of(BookingEventType type, String showtimeId, String sessionId, String message) {
        return new BookingEvent(type, showtimeId, sessionId, message, Instant.now());
    }
}
