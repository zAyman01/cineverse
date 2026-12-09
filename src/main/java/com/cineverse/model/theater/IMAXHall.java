package com.cineverse.model.theater;

/**
 * IMAX hall: premium large format with a curved screen and a higher ticket price.
 *
 * <p>Created through {@link TheaterFactory}; the format decides the seat grid and the
 * multiplier applied to the ticket price of every showtime scheduled in this hall.
 */
// [Pattern: Factory Method - ConcreteProduct] IMAX hall with a 10x14 curved seat grid and a 1.45 price multiplier.
public class IMAXHall extends TheaterHall {

    private static final int ROW_COUNT = 10;
    private static final int SEATS_PER_ROW = 14;
    private static final double PRICE_MULTIPLIER = 1.45;

    /**
     * Creates an IMAXHall entry for the multiplex.
     *
     * @param id       unique hall identifier
     * @param name     hall name shown to customers
     * @param location venue or branch the hall belongs to
     */
    public IMAXHall(String id, String name, String location) {
        super(id, name, location);
    }

    /**
     * Returns the format of this hall.
     *
     * @return {@link TheaterType#IMAX}
     */
    @Override
    public TheaterType getTheaterType() {
        return TheaterType.IMAX;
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
        return "Dual 4K laser projection on a curved 22 m screen, 12-channel sound";
    }
}
