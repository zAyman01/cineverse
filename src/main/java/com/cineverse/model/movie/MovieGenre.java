package com.cineverse.model.movie;

import java.util.Locale;

/**
 * Genres supported by the CineVerse catalog.
 *
 * <p>Each constant carries the label rendered by the catalog UI and the age rating used
 * when an administrator does not supply one while creating a movie.
 */
public enum MovieGenre {

    /** Action movies. */
    ACTION("Action", "PG-13"),
    /** Comedy movies. */
    COMEDY("Comedy", "PG"),
    /** Drama movies. */
    DRAMA("Drama", "PG-13"),
    /** Science fiction movies. */
    SCI_FI("Sci-Fi", "PG-13"),
    /** Animated movies. */
    ANIMATION("Animation", "G");

    private final String displayName;
    private final String defaultAgeRating;

    MovieGenre(String displayName, String defaultAgeRating) {
        this.displayName = displayName;
        this.defaultAgeRating = defaultAgeRating;
    }

    /**
     * Returns the human readable genre label.
     *
     * @return label such as {@code "Sci-Fi"}
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the age rating applied when none is provided for a new movie.
     *
     * @return rating such as {@code "PG-13"}
     */
    public String getDefaultAgeRating() {
        return defaultAgeRating;
    }

    /**
     * Resolves a genre from a request value such as {@code "sci-fi"}, {@code "SCI_FI"} or {@code "Sci-Fi"}.
     *
     * @param raw genre text supplied by the caller
     * @return the matching genre
     * @throws IllegalArgumentException if the value does not name a supported genre
     */
    public static MovieGenre fromLabel(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Movie genre is required");
        }
        String trimmed = raw.trim();
        String normalized = trimmed.toUpperCase(Locale.ROOT).replace('-', '_').replace(' ', '_');
        for (MovieGenre genre : values()) {
            if (genre.name().equals(normalized) || genre.displayName.equalsIgnoreCase(trimmed)) {
                return genre;
            }
        }
        throw new IllegalArgumentException("Unsupported movie genre: " + raw);
    }
}
