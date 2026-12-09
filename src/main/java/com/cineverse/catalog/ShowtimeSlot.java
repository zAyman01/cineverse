package com.cineverse.catalog;

/**
 * A scheduled screening: one movie placed in one hall at one start time.
 *
 * <p>The slot only stores references, so the movie and hall data stay the single source of
 * truth for titles, formats and prices.
 *
 * @param id        unique showtime identifier, for example {@code "ST-004"}
 * @param movieId   identifier of the scheduled movie
 * @param theaterId identifier of the hall hosting the screening
 * @param startsAt  start time in ISO local date-time form, for example {@code "2026-12-08T19:30"}
 */
public record ShowtimeSlot(String id, String movieId, String theaterId, String startsAt) {
}
