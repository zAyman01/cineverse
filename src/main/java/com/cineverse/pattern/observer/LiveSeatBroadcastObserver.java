package com.cineverse.pattern.observer;

import com.cineverse.util.PatternTraceLogger;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Concrete observer that forwards every {@link BookingEvent} to the registered
 * live listeners (for example SSE connections held open by the web layer).
 */
// [Pattern: Observer - ConcreteObserver] Broadcasts booking events to live SSE listeners.
public class LiveSeatBroadcastObserver implements BookingObserver {

    private final CopyOnWriteArrayList<Consumer<BookingEvent>> listeners = new CopyOnWriteArrayList<>();

    /**
     * Registers a listener that receives every broadcast event.
     *
     * @param listener listener to add, must not be null
     */
    public void addListener(Consumer<BookingEvent> listener) {
        Objects.requireNonNull(listener, "Listener is required");
        listeners.addIfAbsent(listener);
    }

    /**
     * Removes a listener (for example when an SSE client disconnects).
     *
     * @param listener listener to remove
     */
    public void removeListener(Consumer<BookingEvent> listener) {
        listeners.remove(listener);
    }

    /**
     * Returns the number of live listeners.
     *
     * @return listener count
     */
    public int listenerCount() {
        return listeners.size();
    }

    @Override
    public void onBookingEvent(BookingEvent event) {
        Objects.requireNonNull(event, "Event is required");
        List<Consumer<BookingEvent>> snapshot = List.copyOf(listeners);
        PatternTraceLogger.getInstance().record("Observer", "LiveSeatBroadcastObserver",
                "Broadcasting " + event.type() + " to " + snapshot.size() + " listeners");
        for (Consumer<BookingEvent> listener : snapshot) {
            try {
                listener.accept(event);
            } catch (RuntimeException ex) {
                // A broken connection must not stay registered or affect the others.
                listeners.remove(listener);
            }
        }
    }
}
