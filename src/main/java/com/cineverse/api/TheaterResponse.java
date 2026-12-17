package com.cineverse.api;

import com.cineverse.model.theater.TheaterHall;

/**
 * JSON form of a {@link TheaterHall}.
 *
 * @param id              hall identifier
 * @param name            hall name
 * @param location        venue the hall belongs to
 * @param type            format constant, for example {@code "FOUR_DX"}
 * @param typeLabel       format name shown to the user, for example {@code "4DX"}
 * @param priceMultiplier factor applied to every ticket price
 * @param rows            number of seat rows
 * @param seatsPerRow     number of seats in each row
 * @param capacity        number of seats in the hall
 * @param screenSpec      projection and sound description
 */
record TheaterResponse(
        String id,
        String name,
        String location,
        String type,
        String typeLabel,
        double priceMultiplier,
        int rows,
        int seatsPerRow,
        int capacity,
        String screenSpec) {

    static TheaterResponse of(TheaterHall hall) {
        return new TheaterResponse(
                hall.getId(),
                hall.getName(),
                hall.getLocation(),
                hall.getTheaterType().name(),
                hall.getTypeLabel(),
                hall.getPriceMultiplier(),
                hall.getRowCount(),
                hall.getSeatsPerRow(),
                hall.getCapacity(),
                hall.getScreenSpec());
    }
}
