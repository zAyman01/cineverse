package com.cineverse.model.theater;

/**
 * VIP lounge: 6 rows of 8 recliners.
 */
// [Pattern: Factory Method - ConcreteProduct] Created by TheaterFactory for TheaterType.VIP.
public class VIPHall extends TheaterHall {

    private static final int ROW_COUNT = 6;
    private static final int SEATS_PER_ROW = 8;
    private static final double PRICE_MULTIPLIER = 1.80;
    private static final String SCREEN_SPEC =
            "Recliner seating with in-seat service and a private lounge";

    /**
     * Creates the hall. Use {@link TheaterFactory} instead of calling this directly.
     *
     * @param id       unique hall identifier
     * @param name     hall name shown to customers
     * @param location venue the hall belongs to
     */
    public VIPHall(String id, String name, String location) {
        super(TheaterType.VIP, ROW_COUNT, SEATS_PER_ROW, PRICE_MULTIPLIER, SCREEN_SPEC, id, name, location);
    }
}
