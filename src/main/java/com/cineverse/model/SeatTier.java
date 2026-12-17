package com.cineverse.model;

import java.util.Locale;

/**
 * Seat comfort and pricing tiers supported across CineVerse theater halls.
 */
public enum SeatTier {

    /** Regular seat at the base price. */
    STANDARD("Standard", 1.00, "Standard cinema seat"),
    /** Wide recliner at a higher price. */
    VIP_RECLINER("VIP Recliner", 1.35, "Luxury wide recliner with extra legroom"),
    /** Wheelchair-accessible space at the base price. */
    ACCESSIBLE("Accessible", 1.00, "Wheelchair-accessible companion space"),
    /** Loveseat for two at the highest price. */
    COUPLE("Couple Loveseat", 1.50, "Shared double loveseat for two");

    private final String displayName;
    private final double priceMultiplier;
    private final String description;

    SeatTier(String displayName, double priceMultiplier, String description) {
        this.displayName = displayName;
        this.priceMultiplier = priceMultiplier;
        this.description = description;
    }

    /**
     * Returns the human-readable tier label.
     *
     * @return display name such as {@code "VIP Recliner"}
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the price multiplier applied on top of a showtime's base ticket price.
     *
     * @return multiplier (e.g., {@code 1.35})
     */
    public double getPriceMultiplier() {
        return priceMultiplier;
    }

    /**
     * Returns a short description of the seat tier.
     *
     * @return tier description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Resolves a {@link SeatTier} from a constant name or display label, ignoring case, spaces,
     * and hyphens.
     *
     * @param raw tier label supplied by a caller
     * @return matching {@link SeatTier}
     * @throws IllegalArgumentException if {@code raw} is blank or unknown
     */
    public static SeatTier fromLabel(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Seat tier is required");
        }
        String trimmed = raw.trim();
        String normalized = trimmed.toUpperCase(Locale.ROOT).replace('-', '_').replace(' ', '_');
        for (SeatTier tier : values()) {
            if (tier.name().equals(normalized) || tier.displayName.equalsIgnoreCase(trimmed)) {
                return tier;
            }
        }
        throw new IllegalArgumentException("Unsupported seat tier: " + raw);
    }
}
