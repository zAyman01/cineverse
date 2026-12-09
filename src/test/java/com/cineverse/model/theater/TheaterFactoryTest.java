package com.cineverse.model.theater;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies that {@link TheaterFactory} produces the right hall class and seat grid.
 */
class TheaterFactoryTest {

    @Test
    @DisplayName("Each format is created with its own concrete class")
    void createsConcreteClassPerFormat() {
        assertInstanceOf(StandardHall.class,
                TheaterFactory.createTheater(TheaterType.STANDARD, "TH-01", "Hall 1", "Mall of Egypt"));
        assertInstanceOf(IMAXHall.class,
                TheaterFactory.createTheater(TheaterType.IMAX, "TH-02", "IMAX Dome", "Mall of Egypt"));
        assertInstanceOf(VIPHall.class,
                TheaterFactory.createTheater(TheaterType.VIP, "TH-03", "Royal Lounge", "Downtown Cairo"));
        assertInstanceOf(FourDXHall.class,
                TheaterFactory.createTheater(TheaterType.FOUR_DX, "TH-04", "4DX Arena", "City Stars"));
    }

    @Test
    @DisplayName("Premium formats cost more than the standard hall")
    void appliesFormatMultipliers() {
        double standard = TheaterFactory.createTheater(TheaterType.STANDARD, "TH-11", "Hall 1", "Mall of Egypt").getPriceMultiplier();
        double imax = TheaterFactory.createTheater(TheaterType.IMAX, "TH-12", "IMAX Dome", "Mall of Egypt").getPriceMultiplier();
        double fourDx = TheaterFactory.createTheater(TheaterType.FOUR_DX, "TH-13", "4DX Arena", "City Stars").getPriceMultiplier();
        double vip = TheaterFactory.createTheater(TheaterType.VIP, "TH-14", "Royal Lounge", "Downtown Cairo").getPriceMultiplier();

        assertEquals(1.00, standard);
        assertTrue(imax > standard);
        assertTrue(fourDx > imax);
        assertTrue(vip > fourDx);
    }

    @Test
    @DisplayName("The seat grid matches the capacity of the format")
    void generatesSeatGrid() {
        TheaterHall imax = TheaterFactory.createTheater(TheaterType.IMAX, "TH-15", "IMAX Dome", "Mall of Egypt");
        TheaterHall vip = TheaterFactory.createTheater(TheaterType.VIP, "TH-16", "Royal Lounge", "Downtown Cairo");

        assertEquals(10, imax.getRowCount());
        assertEquals(14, imax.getSeatsPerRow());
        assertEquals(140, imax.getCapacity());
        assertEquals(48, vip.getCapacity());

        List<String> seats = imax.getSeatLabels();
        assertEquals(imax.getCapacity(), seats.size());
        assertEquals("A1", seats.get(0));
        assertEquals("J14", seats.get(seats.size() - 1));
    }

    @Test
    @DisplayName("Every format describes its screen specification")
    void describesScreenSpec() {
        for (TheaterType type : TheaterFactory.supportedTypes()) {
            TheaterHall hall = TheaterFactory.createTheater(type, "TH-20", "Hall", "Venue");
            assertEquals(type, hall.getTheaterType());
            assertEquals(type.getDisplayName(), hall.getTypeLabel());
            assertTrue(hall.getScreenSpec() != null && !hall.getScreenSpec().isBlank());
        }
    }

    @Test
    @DisplayName("A missing format or invalid hall data is rejected")
    void rejectsInvalidInput() {
        assertThrows(IllegalArgumentException.class,
                () -> TheaterFactory.createTheater(null, "TH-30", "Hall 1", "Mall of Egypt"));
        assertThrows(IllegalArgumentException.class,
                () -> TheaterFactory.createTheater(TheaterType.STANDARD, " ", "Hall 1", "Mall of Egypt"));
        assertThrows(IllegalArgumentException.class,
                () -> TheaterFactory.createTheater(TheaterType.STANDARD, "TH-31", " ", "Mall of Egypt"));
        assertThrows(IllegalArgumentException.class,
                () -> TheaterFactory.createTheater(TheaterType.STANDARD, "TH-32", "Hall 1", " "));
    }

    @Test
    @DisplayName("Four hall formats are supported")
    void listsSupportedFormats() {
        assertEquals(4, TheaterFactory.supportedTypes().size());
        assertEquals(TheaterType.STANDARD, TheaterFactory.supportedTypes().get(0));
    }
}
