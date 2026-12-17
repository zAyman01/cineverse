package com.cineverse.model;

import com.cineverse.model.movie.MovieGenre;
import com.cineverse.model.theater.TheaterType;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Immutable viewing preferences of a user, used to rank showtimes.
 *
 * @param favoriteGenres       genres the user likes, never null (may be empty)
 * @param preferredTheaterType preferred hall format, or null for no preference
 * @param preferredSeatTier    preferred seat tier, or null for no preference
 */
public record UserPreferences(
        Set<MovieGenre> favoriteGenres,
        TheaterType preferredTheaterType,
        SeatTier preferredSeatTier) {

    /**
     * Copies the genres into an immutable set; {@code null} genres mean no favorites.
     *
     * @throws NullPointerException if the genre set contains {@code null}
     */
    public UserPreferences {
        if (favoriteGenres == null || favoriteGenres.isEmpty()) {
            favoriteGenres = Set.of();
        } else {
            for (MovieGenre genre : favoriteGenres) {
                Objects.requireNonNull(genre, "Favorite genres must not contain null");
            }
            favoriteGenres = Collections.unmodifiableSet(EnumSet.copyOf(favoriteGenres));
        }
    }

    /**
     * Returns preferences with nothing selected.
     *
     * @return empty preferences
     */
    public static UserPreferences none() {
        return new UserPreferences(Set.of(), null, null);
    }

    /**
     * States whether the user has not selected any preference.
     *
     * @return true when no genre, hall format or seat tier is set
     */
    public boolean isEmpty() {
        return favoriteGenres.isEmpty() && preferredTheaterType == null && preferredSeatTier == null;
    }
}
