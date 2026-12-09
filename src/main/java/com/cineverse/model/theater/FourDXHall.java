package com.cineverse.model.theater;

/**
 * 4DX hall: motion seats with environmental effects for action screenings.
 *
 * <p>Created through {@link TheaterFactory}; the format decides the seat grid and the
 * multiplier applied to the ticket price of every showtime scheduled in this hall.
 */
// [Pattern: Factory Method - ConcreteProduct] 4DX hall with an 8x12 motion seat grid and a 1.65 price multiplier.
public class FourDXHall extends TheaterHall {

    private static final int ROW_COUNT = 8;
    private static final int SEATS_PER_ROW = 12;
    private static final double PRICE_MULTIPLIER = 1.65;

    /**
     * Creates a FourDXHall entry for the multiplex.
     *
     * @param id       unique hall identifier
     * @param name     hall name shown to customers
     * @param location venue or branch the hall belongs to
     */
    public FourDXHall(String id, String name, String location) {
        super(id, name, location);
    }

    /**
     * Returns the format of this hall.
     *
     * @return {@link TheaterType#FOUR_DX}
     */
    @Override
    public TheaterType getTheaterType() {
        return TheaterType.FOUR_DX;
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
        return "Motion seats with wind, water and scent effects";
    }
}
