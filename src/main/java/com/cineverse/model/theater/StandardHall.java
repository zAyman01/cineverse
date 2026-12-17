package com.cineverse.model.theater;

/**
 * Regular hall: 12 rows of 16 seats at the base price.
 */
// [Pattern: Factory Method - ConcreteProduct] Created by TheaterFactory for TheaterType.STANDARD.
public class StandardHall extends TheaterHall {

    private static final int ROW_COUNT = 12;
    private static final int SEATS_PER_ROW = 16;
    private static final double PRICE_MULTIPLIER = 1.00;
    private static final String SCREEN_SPEC =
            "2K digital projection, 7.1 surround sound";

    /**
     * Creates the hall. Use {@link TheaterFactory} instead of calling this directly.
     *
     * @param id       unique hall identifier
     * @param name     hall name shown to customers
     * @param location venue the hall belongs to
     */
    public StandardHall(String id, String name, String location) {
        super(TheaterType.STANDARD, ROW_COUNT, SEATS_PER_ROW, PRICE_MULTIPLIER, SCREEN_SPEC, id, name, location);
    }
}
