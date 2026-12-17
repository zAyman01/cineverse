package com.cineverse.util;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe bounded ring buffer recording live Design Pattern executions for diagnostics and
 * the Pattern Trace Inspector UI.
 */
public class PatternTraceLogger {

    /** Number of most recent entries the shared logger keeps. */
    public static final int DEFAULT_CAPACITY = 200;

    private final int capacity;
    private final Deque<TraceEntry> entries = new ArrayDeque<>();
    private final AtomicLong sequence = new AtomicLong();

    private static final class Holder {
        private static final PatternTraceLogger INSTANCE = new PatternTraceLogger(DEFAULT_CAPACITY);
    }

    /**
     * Immutable record describing a single traced design-pattern event.
     *
     * @param sequence  monotonically increasing event sequence number
     * @param timestamp UTC instant when the event was recorded
     * @param pattern   design pattern name (e.g., {@code "State"}, {@code "Singleton"})
     * @param role      GoF role or component (e.g., {@code "HeldState"})
     * @param message   human-readable summary of the executed action
     */
    public record TraceEntry(long sequence, Instant timestamp, String pattern, String role, String message) {
    }

    /**
     * Creates a trace logger with the specified maximum ring-buffer capacity.
     *
     * @param capacity maximum number of recent entries retained, must be positive
     * @throws IllegalArgumentException if {@code capacity <= 0}
     */
    public PatternTraceLogger(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive, got: " + capacity);
        }
        this.capacity = capacity;
    }

    /**
     * Returns the shared application-wide {@link PatternTraceLogger} instance.
     *
     * @return shared trace logger
     */
    public static PatternTraceLogger getInstance() {
        return Holder.INSTANCE;
    }

    /**
     * Records a design-pattern execution event, evicting the oldest entry if the buffer is full.
     *
     * @param pattern GoF pattern name, must not be blank
     * @param role    pattern role or class, must not be blank
     * @param message event description, must not be blank
     * @return recorded {@link TraceEntry}
     * @throws IllegalArgumentException if any argument is null or blank
     */
    public synchronized TraceEntry record(String pattern, String role, String message) {
        if (pattern == null || pattern.isBlank()) {
            throw new IllegalArgumentException("Pattern name is required");
        }
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("Pattern role is required");
        }
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Trace message is required");
        }
        TraceEntry entry = new TraceEntry(
                sequence.incrementAndGet(),
                Instant.now(),
                pattern.trim(),
                role.trim(),
                message.trim()
        );
        if (entries.size() >= capacity) {
            entries.removeFirst();
        }
        entries.addLast(entry);
        return entry;
    }

    /**
     * Returns all retained trace entries in chronological order (oldest to newest).
     *
     * @return immutable list of trace entries
     */
    public synchronized List<TraceEntry> getRecentEntries() {
        return List.copyOf(entries);
    }

    /**
     * Returns up to {@code limit} most recent entries in chronological order.
     *
     * @param limit maximum number of entries to return, must be non-negative
     * @return immutable list of the latest entries
     * @throws IllegalArgumentException if {@code limit < 0}
     */
    public synchronized List<TraceEntry> getRecentEntries(int limit) {
        if (limit < 0) {
            throw new IllegalArgumentException("Limit cannot be negative, got: " + limit);
        }
        if (limit == 0 || entries.isEmpty()) {
            return List.of();
        }
        List<TraceEntry> all = new ArrayList<>(entries);
        int fromIndex = Math.max(0, all.size() - limit);
        return List.copyOf(all.subList(fromIndex, all.size()));
    }

    /**
     * Clears all retained entries from the buffer.
     */
    public synchronized void clear() {
        entries.clear();
    }

    /**
     * Returns the current number of retained entries.
     *
     * @return buffer size
     */
    public synchronized int size() {
        return entries.size();
    }

    /**
     * Returns the maximum capacity of this ring buffer.
     *
     * @return buffer capacity
     */
    public int getCapacity() {
        return capacity;
    }
}
