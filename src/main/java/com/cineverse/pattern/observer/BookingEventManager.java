package com.cineverse.pattern.observer;

import com.cineverse.util.PatternTraceLogger;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Observer pattern subject. Thread-safe registry that fans out each published
 * {@link BookingEvent} to every subscribed {@link BookingObserver}.
 */
public class BookingEventManager {

    private final CopyOnWriteArrayList<BookingObserver> observers = new CopyOnWriteArrayList<>();

    /**
     * Registers an observer. Registering the same instance twice has no effect.
     *
     * @param observer observer to add, must not be null
     */
    public void subscribe(BookingObserver observer) {
        Objects.requireNonNull(observer, "Observer is required");
        if (observers.addIfAbsent(observer)) {
            PatternTraceLogger.getInstance().record("Observer", "BookingEventManager",
                    "Subscribed " + observer.getClass().getSimpleName());
        }
    }

    /**
     * Removes an observer. Unknown observers are ignored.
     *
     * @param observer observer to remove
     */
    public void unsubscribe(BookingObserver observer) {
        if (observer != null && observers.remove(observer)) {
            PatternTraceLogger.getInstance().record("Observer", "BookingEventManager",
                    "Unsubscribed " + observer.getClass().getSimpleName());
        }
    }

    /**
     * Delivers the event to every observer. A failing observer never blocks the others.
     *
     * @param event event to publish, must not be null
     */
    public void notifyObservers(BookingEvent event) {
        Objects.requireNonNull(event, "Event is required");
        PatternTraceLogger.getInstance().record("Observer", "BookingEventManager",
                "Notifying " + observers.size() + " observers of " + event.type()
                        + " for showtime " + event.showtimeId());
        for (BookingObserver observer : observers) {
            try {
                observer.onBookingEvent(event);
            } catch (RuntimeException ex) {
                PatternTraceLogger.getInstance().record("Observer", "BookingEventManager",
                        observer.getClass().getSimpleName() + " failed: " + ex.getMessage());
            }
        }
    }

    /**
     * Returns the current number of registered observers.
     *
     * @return observer count
     */
    public int observerCount() {
        return observers.size();
    }
}