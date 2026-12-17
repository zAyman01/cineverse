package com.cineverse.pattern.observer;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable booking lifecycle event delivered to every registered {@link BookingObserver}.
 *
 * @param type       kind of event, must not be null
 * @param showtimeId showtime the event relates to, must not be blank
 * @param sessionId  user session that triggered the event, may be null for system events
 * @param message    human-readable description, must not be blank
 * @param timestamp  UTC instant when the event occurred, must not be null
 */
// [Pattern: Observer - Event] Immutable event payload published to BookingObserver instances.
public record BookingEvent(
        BookingEventType type,
        String showtimeId,
        String sessionId,
        String message,
        Instant timestamp) {

    /**
     * Validates the event, trims its text and treats a blank session ID as none.
     *
     * @throws IllegalArgumentException if the showtime ID or message is blank
     * @throws NullPointerException     if the type or timestamp is {@code null}
     */
    public BookingEvent {
        Objects.requireNonNull(type, "Event type is required");
        if (showtimeId == null || showtimeId.isBlank()) {
            throw new IllegalArgumentException("Showtime id is required");
        }
        showtimeId = showtimeId.trim();
        sessionId = (sessionId == null || sessionId.isBlank()) ? null : sessionId.trim();
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Message is required");
        }
        message = message.trim();
        Objects.requireNonNull(timestamp, "Timestamp is required");
    }

    /**
     * Creates an event stamped with the current time.
     *
     * @param type       kind of event, must not be null
     * @param showtimeId showtime the event relates to, must not be blank
     * @param sessionId  triggering session id, or null/blank for system events
     * @param message    human-readable description, must not be blank
     * @return newly created {@link BookingEvent}
     */
    public static BookingEvent of(BookingEventType type, String showtimeId, String sessionId, String message) {
        return new BookingEvent(type, showtimeId, sessionId, message, Instant.now());
    }
}
