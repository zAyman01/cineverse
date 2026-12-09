package com.cineverse.model.movie;

/**
 * Base type for every movie held in the CineVerse catalog.
 *
 * <p>A movie owns the data shared by all genres (title, running time, age rating and
 * base ticket price) and leaves the genre specific behaviour to its subclasses.
 */
// [Pattern: Factory Method - Product] Common interface of the objects produced by MovieFactory.
public abstract class Movie {

    private final String id;
    private final String title;
    private final int durationMinutes;
    private final String ageRating;
    private final double basePrice;

    /**
     * Creates a movie with the data shared by all genres.
     *
     * @param id              unique catalog identifier, for example {@code "MV-001"}
     * @param title           commercial title of the movie
     * @param durationMinutes running time in minutes, must be positive
     * @param ageRating       age rating shown in the catalog, for example {@code "PG-13"}, must not be blank
     * @param basePrice       base ticket price before hall and genre modifiers
     * @throws IllegalArgumentException if an identifier or title is blank, or a numeric value is out of range
     */
    protected Movie(String id, String title, int durationMinutes, String ageRating, double basePrice) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Movie id is required");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Movie title is required");
        }
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Duration must be positive, got: " + durationMinutes);
        }
        if (!Double.isFinite(basePrice) || basePrice < 0) {
            throw new IllegalArgumentException("Base price must be a finite non-negative number, got: " + basePrice);
        }
        if (ageRating == null || ageRating.isBlank()) {
            throw new IllegalArgumentException("Age rating is required");
        }
        this.id = id.trim();
        this.title = title.trim();
        this.durationMinutes = durationMinutes;
        this.ageRating = ageRating.trim();
        this.basePrice = basePrice;
    }

    /**
     * Returns the genre this movie belongs to.
     *
     * @return the concrete genre
     */
    public abstract MovieGenre getGenre();

    /**
     * Returns the price modifier applied on top of the base price for this genre.
     *
     * @return multiplier expressed as a fraction, for example {@code 0.10} for a ten percent surcharge
     */
    public abstract double getGenreSurcharge();

    /**
     * States whether the movie is suitable for a family audience.
     *
     * @return {@code true} for genres the catalog marks as family friendly
     */
    public boolean isFamilyFriendly() {
        return false;
    }

    /**
     * States whether the movie benefits from a premium large format hall.
     *
     * @return {@code true} when the catalog should recommend IMAX or 4DX for this movie
     */
    public boolean isLargeFormatPreferred() {
        return false;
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
     * Returns the movie title.
     *
     * @return commercial title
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
     * Returns the base ticket price.
     *
     * @return price before hall and genre modifiers
     */
    public double getBasePrice() {
        return basePrice;
    }

    /**
     * Returns the genre label used by the catalog UI.
     *
     * @return label such as {@code "Sci-Fi"}
     */
    public String getGenreLabel() {
        return getGenre().getDisplayName();
    }
}
