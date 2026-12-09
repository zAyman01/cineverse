package com.cineverse.model.theater;

/**
 * Standard hall: the default format of the multiplex, priced at the base rate.
 *
 * <p>Created through {@link TheaterFactory}; the format decides the seat grid and the
 * multiplier applied to the ticket price of every showtime scheduled in this hall.
 */
// [Pattern: Factory Method - ConcreteProduct] Standard hall with a 12x16 seat grid at the base price.
public class StandardHall extends TheaterHall {

    private static final int ROW_COUNT = 12;
    private static final int SEATS_PER_ROW = 16;
    private static final double PRICE_MULTIPLIER = 1.00;

    /**
     * Creates a StandardHall entry for the multiplex.
     *
     * @param id       unique hall identifier
     * @param name     hall name shown to customers
     * @param location venue or branch the hall belongs to
     */
    public StandardHall(String id, String name, String location) {
        super(id, name, location);
    }

    /**
     * Returns the format of this hall.
     *
     * @return {@link TheaterType#STANDARD}
     */
    @Override
    public TheaterType getTheaterType() {
        return TheaterType.STANDARD;
    }

    /**
     * Returns the price modifier of this format.
     *
     * @return multiplier applied to the ticket price
     */
    @Override
    public double getPriceMultiplier() {
        return PRICE_MULTIPLIER;
    }

    /**
     * Returns the number of seat rows.
     *
     * @return row count
     */
    @Override
    public int getRowCount() {
        return ROW_COUNT;
    }

    /**
     * Returns the number of seats in each row.
     *
     * @return seats per row
     */
    @Override
    public int getSeatsPerRow() {
        return SEATS_PER_ROW;
    }

    /**
     * Returns the projection and audio specification.
     *
     * @return technical description of the hall
     */
    @Override
    public String getScreenSpec() {
        return "2K digital projection, 7.1 surround sound";
    }
}
