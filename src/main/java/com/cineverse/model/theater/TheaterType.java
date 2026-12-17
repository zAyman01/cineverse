package com.cineverse.model.theater;

import java.util.Locale;

/**
 * Hall formats offered by CineVerse.
 *
 * <p>Each constant carries the label rendered by the catalog UI and by the admin screen
 * that schedules showtimes.
 */
public enum TheaterType {

    /** Regular hall. */
    STANDARD("Standard"),
    /** Large-format IMAX hall. */
    IMAX("IMAX"),
    /** Small premium lounge. */
    VIP("VIP Lounge"),
    /** Hall with motion seats and effects. */
    FOUR_DX("4DX");

    private final String displayName;

    TheaterType(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns the human readable format label.
     *
     * @return label such as {@code "VIP Lounge"}
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Resolves a hall format from a request value such as {@code "4dx"}, {@code "FOUR_DX"} or {@code "IMAX"}.
     *
     * @param raw format text supplied by the caller
     * @return the matching format
     * @throws IllegalArgumentException if the value does not name a supported format
     */
    public static TheaterType fromLabel(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Theater type is required");
        }
        String trimmed = raw.trim();
        String normalized = trimmed.toUpperCase(Locale.ROOT).replace('-', '_').replace(' ', '_');
        for (TheaterType type : values()) {
            if (type.name().equals(normalized) || type.displayName.equalsIgnoreCase(trimmed)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unsupported theater type: " + raw);
    }
}
