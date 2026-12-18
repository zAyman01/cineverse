package com.cineverse.api;

import com.cineverse.model.Showtime;
import com.cineverse.model.movie.Movie;
import com.cineverse.model.theater.TheaterHall;

import java.time.LocalDateTime;

/**
 * JSON form of a {@link Showtime}, including the movie and hall details the page shows.
 *
 * @param id               showtime identifier
 * @param movieId          movie identifier
 * @param movieTitle       movie title
 * @param genre            genre constant
 * @param genreLabel       genre name shown to the user
 * @param durationMinutes  running time in minutes
 * @param theaterId        hall identifier
 * @param theaterName      hall name
 * @param theaterType      format constant
 * @param theaterTypeLabel format name shown to the user
 * @param location         venue the hall belongs to
 * @param startsAt         start date and time
 * @param capacity         number of seats in the hall
 * @param availableSeats   number of seats that are neither held nor booked
 * @param price            price of a standard seat
 */
record ShowtimeResponse(
        String id,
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
        LocalDateTime startsAt,
        int capacity,
        int availableSeats,
        double price) {

    static ShowtimeResponse of(Showtime showtime) {
        Movie movie = showtime.getMovie();
        TheaterHall hall = showtime.getTheaterHall();
        return new ShowtimeResponse(
                showtime.getId(),
                movie.getId(),
                movie.getTitle(),
                movie.getGenre().name(),
                movie.getGenreLabel(),
                movie.getDurationMinutes(),
                hall.getId(),
                hall.getName(),
                hall.getTheaterType().name(),
                hall.getTypeLabel(),
                hall.getLocation(),
                showtime.getStartsAt(),
                hall.getCapacity(),
                showtime.getAvailableSeatCount(),
                showtime.getBaseTicketPrice());
    }
}
