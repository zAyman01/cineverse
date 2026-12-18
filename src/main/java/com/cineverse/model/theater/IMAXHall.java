package com.cineverse.model.theater;

/**
 * IMAX hall: 10 rows of 14 seats in front of a curved screen.
 */
// [Pattern: Factory Method - ConcreteProduct] Created by TheaterFactory for TheaterType.IMAX.
public class IMAXHall extends TheaterHall {

    private static final int ROW_COUNT = 10;
    private static final int SEATS_PER_ROW = 14;
    private static final double PRICE_MULTIPLIER = 1.45;
    private static final String SCREEN_SPEC =
            "Dual 4K laser projection on a curved 22 m screen, 12-channel sound";

    /**
     * Creates the hall. Use {@link TheaterFactory} instead of calling this directly.
     *
     * @param id       unique hall identifier
     * @param name     hall name shown to customers
     * @param location venue the hall belongs to
     */
    public IMAXHall(String id, String name, String location) {
        super(TheaterType.IMAX, ROW_COUNT, SEATS_PER_ROW, PRICE_MULTIPLIER, SCREEN_SPEC, id, name, location);
    }
}
