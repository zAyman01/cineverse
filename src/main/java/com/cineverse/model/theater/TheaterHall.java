package com.cineverse.model.theater;

import com.cineverse.util.Validate;

import java.util.ArrayList;
import java.util.List;

/**
 * A cinema hall. The subclass decides the format, seat grid, price multiplier and screen; the
 * identifier, name and location are chosen when the hall is created.
 */
// [Pattern: Factory Method - Product] Common type of the halls created by TheaterFactory.
public abstract class TheaterHall {

    private final TheaterType theaterType;
    private final int rowCount;
    private final int seatsPerRow;
    private final double priceMultiplier;
    private final String screenSpec;
    private final String id;
    private final String name;
    private final String location;

    /**
     * Creates a hall. Only subclasses call this, passing the values of their own format.
     *
     * @param theaterType     format of the subclass
     * @param rowCount        number of seat rows
     * @param seatsPerRow     number of seats in each row
     * @param priceMultiplier factor applied to every ticket price, where {@code 1.0} changes nothing
     * @param screenSpec      projection and sound description
     * @param id              unique hall identifier, for example {@code "TH-02"}
     * @param name            hall name shown to customers
     * @param location        venue the hall belongs to
     * @throws IllegalArgumentException if the identifier, name or location is blank
     */
    protected TheaterHall(TheaterType theaterType, int rowCount, int seatsPerRow, double priceMultiplier,
                          String screenSpec, String id, String name, String location) {
        this.theaterType = theaterType;
        this.rowCount = rowCount;
        this.seatsPerRow = seatsPerRow;
        this.priceMultiplier = priceMultiplier;
        this.screenSpec = screenSpec;
        this.id = Validate.requireText(id, "Theater id");
        this.name = Validate.requireText(name, "Theater name");
        this.location = Validate.requireText(location, "Theater location");
    }

    /**
     * Returns the letter of a row.
     *
     * @param rowIndex zero-based row index
     * @return {@code "A"} for the first row, {@code "B"} for the second, and so on
     */
    public static String rowLabel(int rowIndex) {
        return Character.toString((char) ('A' + rowIndex));
    }

    /**
     * Returns the label of every seat, row by row.
     *
     * @return labels from {@code A1} to the last seat of the last row
     */
    public List<String> getSeatLabels() {
        List<String> labels = new ArrayList<>(getCapacity());
        for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {
            for (int seatNumber = 1; seatNumber <= seatsPerRow; seatNumber++) {
                labels.add(rowLabel(rowIndex) + seatNumber);
            }
        }
        return List.copyOf(labels);
    }

    /**
     * Returns the number of seats in the hall.
     *
     * @return rows multiplied by seats per row
     */
    public int getCapacity() {
        return rowCount * seatsPerRow;
    }

    /**
     * Returns the hall format.
     *
     * @return format of this hall
     */
    public TheaterType getTheaterType() {
        return theaterType;
    }

    /**
     * Returns the format name shown to the user.
     *
     * @return label such as {@code "4DX"}
     */
    public String getTypeLabel() {
        return theaterType.getDisplayName();
    }

    /**
     * Returns the factor applied to every ticket price in this hall.
     *
     * @return multiplier where {@code 1.0} changes nothing
     */
    public double getPriceMultiplier() {
        return priceMultiplier;
    }

    /**
     * Returns the number of seat rows.
     *
     * @return row count
     */
    public int getRowCount() {
        return rowCount;
    }

    /**
     * Returns the number of seats in each row.
     *
     * @return seats per row
     */
    public int getSeatsPerRow() {
        return seatsPerRow;
    }

    /**
     * Returns the projection and sound description.
     *
     * @return short technical description
     */
    public String getScreenSpec() {
        return screenSpec;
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
}
