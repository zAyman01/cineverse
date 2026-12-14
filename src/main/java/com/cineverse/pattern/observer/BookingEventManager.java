package com.cineverse.pattern.observer;

import com.cineverse.util.PatternTraceLogger;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Observer pattern subject. Thread-safe registry that fans out each published
 * {@link BookingEvent} to every subscribed {@link BookingObserver}.
 */
// [Pattern: Observer - Subject] Thread-safe registry fanning out BookingEvents to subscribed observers.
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
                    "Subscribed " + observerName(observer));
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
                    "Unsubscribed " + observerName(observer));
        }
    }

    /**
     * Delivers the event to every observer. A failing observer never blocks the others.
     *
     * @param event event to publish, must not be null
     */
    public void notifyObservers(BookingEvent event) {
        Objects.requireNonNull(event, "Event is required");
        List<BookingObserver> snapshot = List.copyOf(observers);
        PatternTraceLogger.getInstance().record("Observer", "BookingEventManager",
                "Notifying " + snapshot.size() + " observers of " + event.type()
                        + " for showtime " + event.showtimeId());
        for (BookingObserver observer : snapshot) {
            try {
                observer.onBookingEvent(event);
            } catch (RuntimeException ex) {
                String detail = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
                PatternTraceLogger.getInstance().record("Observer", "BookingEventManager",
                        observerName(observer) + " failed: " + detail);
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

    private static String observerName(BookingObserver observer) {
        String simpleName = observer.getClass().getSimpleName();
        return simpleName.isEmpty() ? observer.getClass().getName() : simpleName;
    }
}
