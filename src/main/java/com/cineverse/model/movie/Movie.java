package com.cineverse.model.movie;

import com.cineverse.util.Validate;

import java.util.Set;

/**
 * A movie in the catalog. The subclass decides the surcharge of its genre; everything else is
 * shared by all movies.
 */
// [Pattern: Factory Method - Product] Common type of the movies created by MovieFactory.
public abstract class Movie {

    private static final Set<String> FAMILY_RATINGS = Set.of("G", "PG");

    private final String id;
    private final MovieDetails details;
    private final double genreSurcharge;
    private final double basePrice;

    /**
     * Creates a movie. Only subclasses call this, passing their own surcharge.
     *
     * @param id             unique catalog identifier, for example {@code "MV-001"}
     * @param details        title, running time and the other facts about the movie
     * @param genreSurcharge fraction added to the price, for example {@code 0.10} for 10%
     * @param basePrice      ticket price before the genre, hall and seat are applied
     * @throws IllegalArgumentException if the identifier is blank or the price is out of range
     */
    protected Movie(String id, MovieDetails details, double genreSurcharge, double basePrice) {
        this.id = Validate.requireText(id, "Movie id");
        this.details = details;
        this.genreSurcharge = genreSurcharge;
        this.basePrice = Validate.requireNonNegative(basePrice, "Base price");
    }

    /**
     * Returns whether the catalog marks this movie as suitable for families.
     *
     * @return {@code true} if the age rating is G or PG
     */
    public boolean isFamilyFriendly() {
        return FAMILY_RATINGS.contains(getAgeRating());
    }

    /**
     * Returns whether the catalog recommends IMAX or 4DX for this movie.
     *
     * @return {@code true} when a large format hall is recommended
     */
    public boolean isLargeFormatPreferred() {
        return false;
    }

    /**
     * Returns the base price with the genre surcharge added. The hall and seat are not included.
     *
     * @return price in EGP, not rounded
     */
    public double getPriceWithSurcharge() {
        return basePrice * (1 + genreSurcharge);
    }

    /**
     * Returns the genre.
     *
     * @return genre of this movie
     */
    public MovieGenre getGenre() {
        return details.genre();
    }

    /**
     * Returns the genre name shown to the user.
     *
     * @return label such as {@code "Sci-Fi"}
     */
    public String getGenreLabel() {
        return details.genre().getDisplayName();
    }

    /**
     * Returns the fraction this genre adds to the price.
     *
     * @return fraction, for example {@code 0.10} for 10%
     */
    public double getGenreSurcharge() {
        return genreSurcharge;
    }

    /**
     * Returns the catalog identifier.
     *
     * @return identifier such as {@code "MV-001"}
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the title.
     *
     * @return title of the movie
     */
    public String getTitle() {
        return details.title();
    }

    /**
     * Returns the running time.
     *
     * @return duration in minutes
     */
    public int getDurationMinutes() {
        return details.durationMinutes();
    }

    /**
     * Returns the age rating.
     *
     * @return rating such as {@code "PG-13"}
     */
    public String getAgeRating() {
        return details.ageRating();
    }

    /**
     * Returns all facts about the movie, including the director, the poster and the trailer.
     *
     * @return details the movie was created with
     */
    public MovieDetails getDetails() {
        return details;
    }

    /**
     * Returns the ticket price before the genre, hall and seat are applied.
     *
     * @return base price in EGP
     */
    public double getBasePrice() {
        return basePrice;
    }
}
