package com.cineverse.model.movie;

import com.cineverse.util.Validate;

/**
 * A movie in the catalog. The subclass decides the genre and its surcharge; everything else is
 * shared by all movies.
 */
// [Pattern: Factory Method - Product] Common type of the movies created by MovieFactory.
public abstract class Movie {

    private final MovieGenre genre;
    private final double genreSurcharge;
    private final String id;
    private final String title;
    private final int durationMinutes;
    private final String ageRating;
    private final double basePrice;

    /**
     * Creates a movie. Only subclasses call this, passing their own genre and surcharge.
     *
     * @param genre           genre of the subclass
     * @param genreSurcharge  fraction added to the price, for example {@code 0.10} for 10%
     * @param id              unique catalog identifier, for example {@code "MV-001"}
     * @param title           title of the movie
     * @param durationMinutes running time in minutes, must be positive
     * @param ageRating       age rating, for example {@code "PG-13"}
     * @param basePrice       ticket price before the genre, hall and seat are applied
     * @throws IllegalArgumentException if a text is blank or a number is out of range
     */
    protected Movie(MovieGenre genre, double genreSurcharge, String id, String title,
                    int durationMinutes, String ageRating, double basePrice) {
        this.genre = genre;
        this.genreSurcharge = genreSurcharge;
        this.id = Validate.requireText(id, "Movie id");
        this.title = Validate.requireText(title, "Movie title");
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Duration must be positive, got: " + durationMinutes);
        }
        this.durationMinutes = durationMinutes;
        this.ageRating = Validate.requireText(ageRating, "Age rating");
        this.basePrice = Validate.requireNonNegative(basePrice, "Base price");
    }

    /**
     * Returns whether the catalog marks this movie as suitable for families.
     *
     * @return {@code true} for a family movie
     */
    public boolean isFamilyFriendly() {
        return false;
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
        return genre;
    }

    /**
     * Returns the genre name shown to the user.
     *
     * @return label such as {@code "Sci-Fi"}
     */
    public String getGenreLabel() {
        return genre.getDisplayName();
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
        return title;
    }

    /**
     * Returns the running time.
     *
     * @return duration in minutes
     */
    public int getDurationMinutes() {
        return durationMinutes;
    }

    /**
     * Returns the age rating.
     *
     * @return rating such as {@code "PG-13"}
     */
    public String getAgeRating() {
        return ageRating;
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
