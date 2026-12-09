package com.cineverse.model.theater;

import java.util.List;

/**
 * Creates the concrete {@link TheaterHall} used for a requested format.
 *
 * <p>The seat grid and price multiplier of each format live in its own class; callers only
 * deal with {@link TheaterHall} and {@link TheaterType}.
 */
// [Pattern: Factory Method - Creator] Instantiates the right TheaterHall subclass for a format.
public final class TheaterFactory {

    private TheaterFactory() {
    }

    /**
     * Creates a hall of the requested format.
     *
     * @param type     hall format, must not be {@code null}
     * @param id       unique hall identifier
     * @param name     hall name shown to customers
     * @param location venue or branch the hall belongs to
     * @return a configured instance of the concrete format class
     * @throws IllegalArgumentException if the format is missing or the hall data is invalid
     */
    public static TheaterHall createTheater(TheaterType type, String id, String name, String location) {
        if (type == null) {
            throw new IllegalArgumentException("Theater type is required");
        }
        switch (type) {
            case STANDARD:
                return new StandardHall(id, name, location);
            case IMAX:
                return new IMAXHall(id, name, location);
            case VIP:
                return new VIPHall(id, name, location);
            case FOUR_DX:
                return new FourDXHall(id, name, location);
            default:
                throw new IllegalArgumentException("Unsupported theater type: " + type);
        }
    }

    /**
     * Lists the hall formats the multiplex can currently build.
     *
     * @return every supported format in declaration order
     */
    public static List<TheaterType> supportedTypes() {
        return List.of(TheaterType.values());
    }
}
