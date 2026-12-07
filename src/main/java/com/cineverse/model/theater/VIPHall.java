package com.cineverse.model.theater;

/**
 * VIP hall: recliner seating and in-seat service at a premium price.
 *
 * <p>Created through {@link TheaterFactory}; the format decides the seat grid and the
 * multiplier applied to the ticket price of every showtime scheduled in this hall.
 */
// [Pattern: Factory Method - ConcreteProduct] VIP hall with a 6x8 recliner grid and a 1.80 price multiplier.
public class VIPHall extends TheaterHall {

    private static final int ROW_COUNT = 6;
    private static final int SEATS_PER_ROW = 8;
    private static final double PRICE_MULTIPLIER = 1.80;

    /**
     * Creates a VIPHall entry for the multiplex.
     *
     * @param id       unique hall identifier
     * @param name     hall name shown to customers
     * @param location venue or branch the hall belongs to
     */
    public VIPHall(String id, String name, String location) {
        super(id, name, location);
    }

    /**
     * Returns the format of this hall.
     *
     * @return {@link TheaterType#VIP}
     */
    @Override
    public TheaterType getTheaterType() {
        return TheaterType.VIP;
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
        return "Recliner seating with in-seat service and a private lounge";
    }
}
