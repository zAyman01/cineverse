package com.cineverse.model.theater;

/**
 * 4DX hall: 8 rows of 12 motion seats.
 */
// [Pattern: Factory Method - ConcreteProduct] Created by TheaterFactory for TheaterType.FOUR_DX.
public class FourDXHall extends TheaterHall {

    private static final int ROW_COUNT = 8;
    private static final int SEATS_PER_ROW = 12;
    private static final double PRICE_MULTIPLIER = 1.65;
    private static final String SCREEN_SPEC =
            "Motion seats with wind, water and scent effects";

    /**
     * Creates the hall. Use {@link TheaterFactory} instead of calling this directly.
     *
     * @param id       unique hall identifier
     * @param name     hall name shown to customers
     * @param location venue the hall belongs to
     */
    public FourDXHall(String id, String name, String location) {
        super(TheaterType.FOUR_DX, ROW_COUNT, SEATS_PER_ROW, PRICE_MULTIPLIER, SCREEN_SPEC, id, name, location);
    }
}
