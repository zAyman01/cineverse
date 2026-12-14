package com.cineverse.pattern.observer;

/**
 * Observer contract: receives every {@link BookingEvent} published by the
 * {@link BookingEventManager}.
 */
// [Pattern: Observer - Observer] Subscriber contract notified of booking lifecycle events.
@FunctionalInterface
public interface BookingObserver {

    /**
     * Called synchronously whenever a booking event is published.
     *
     * @param event the published event, never null
     */
    void onBookingEvent(BookingEvent event);
}
