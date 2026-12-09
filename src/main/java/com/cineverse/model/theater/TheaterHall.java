package com.cineverse.model.theater;

import java.util.ArrayList;
import java.util.List;

/**
 * Base type for every hall in the CineVerse multiplex.
 *
 * <p>A hall owns its identity, seat grid and price multiplier. The seat grid is exposed as
 * labels so the booking engine can create the seat objects of a showtime from it.
 */
// [Pattern: Factory Method - Product] Common interface of the halls produced by TheaterFactory.
public abstract class TheaterHall {

    private final String id;
    private final String name;
    private final String location;

    /**
     * Creates a hall with the data shared by every format.
     *
     * @param id       unique hall identifier, for example {@code "TH-02"}
     * @param name     hall name shown to customers
     * @param location venue or branch the hall belongs to
     * @throws IllegalArgumentException if an identifier, name or location is blank
     */
    protected TheaterHall(String id, String name, String location) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Theater id is required");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Theater name is required");
        }
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Theater location is required");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.location = location.trim();
    }

    /**
     * Returns the format of this hall.
     *
     * @return the concrete format
     */
    public abstract TheaterType getTheaterType();

    /**
     * Returns the price modifier this format applies to the ticket price.
     *
     * @return multiplier where {@code 1.0} keeps the base price
     */
    public abstract double getPriceMultiplier();

    /**
     * Returns the number of seat rows in the hall.
     *
     * @return row count
     */
    public abstract int getRowCount();

    /**
     * Returns the number of seats in each row.
     *
     * @return seats per row
     */
    public abstract int getSeatsPerRow();

    /**
     * Returns the projection and audio specification of the hall.
     *
     * @return short technical description shown on the catalog page
     */
    public abstract String getScreenSpec();

    /**
     * Returns the total number of seats in the hall.
     *
     * @return capacity derived from the seat grid
     */
    public int getCapacity() {
        return getRowCount() * getSeatsPerRow();
    }

    /**
     * Builds the seat labels of the hall in row-major order.
     *
     * @return labels such as {@code A1}, {@code A2} up to the last seat of the last row
     */
    public List<String> getSeatLabels() {
        List<String> labels = new ArrayList<>(getCapacity());
        for (int row = 0; row < getRowCount(); row++) {
            char rowLetter = (char) ('A' + row);
            for (int seat = 1; seat <= getSeatsPerRow(); seat++) {
                labels.add(rowLetter + Integer.toString(seat));
            }
        }
        return List.copyOf(labels);
    }

    /**
     * Returns the hall identifier.
     *
     * @return identifier such as {@code "TH-02"}
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the hall name.
     *
     * @return name shown to customers
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the venue the hall belongs to.
     *
     * @return location text
     */
    public String getLocation() {
        return location;
    }

    /**
     * Returns the format label used by the catalog UI.
     *
     * @return label such as {@code "4DX"}
     */
    public String getTypeLabel() {
        return getTheaterType().getDisplayName();
    }
}
