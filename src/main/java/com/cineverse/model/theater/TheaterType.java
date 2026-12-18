package com.cineverse.model.theater;

import com.cineverse.util.EnumLabels;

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
     * @param text format text supplied by the caller
     * @return the matching format
     * @throws IllegalArgumentException if the value does not name a supported format
     */
    public static TheaterType fromLabel(String text) {
        return EnumLabels.find(values(), TheaterType::getDisplayName, text, "Theater type");
    }
}
