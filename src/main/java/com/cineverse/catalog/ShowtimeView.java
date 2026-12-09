package com.cineverse.catalog;

/**
 * Catalog view of a scheduled screening with the movie and hall details resolved.
 *
 * <p>This is the shape the catalog and admin REST endpoints return and the shape the
 * catalog page renders. The price is the base ticket price for the hall; promotional
 * pricing is applied later by the pricing strategies during checkout.
 *
 * @param id               unique showtime identifier
 * @param movieId          identifier of the scheduled movie
 * @param movieTitle       title of the scheduled movie
 * @param genre            genre constant of the movie
 * @param genreLabel       genre label shown in the catalog
 * @param durationMinutes  running time of the movie
 * @param theaterId        identifier of the hall
 * @param theaterName      name of the hall
 * @param theaterType      hall format constant
 * @param theaterTypeLabel hall format label shown in the catalog
 * @param location         venue of the hall
 * @param startsAt         start time in ISO local date-time form
 * @param capacity         number of seats in the hall
 * @param price            base ticket price for this hall and genre
 */
public record ShowtimeView(String id,
                           String movieId,
                           String movieTitle,
                           String genre,
                           String genreLabel,
                           int durationMinutes,
                           String theaterId,
                           String theaterName,
                           String theaterType,
                           String theaterTypeLabel,
                           String location,
                           String startsAt,
                           int capacity,
                           double price) {
}
