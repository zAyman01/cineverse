package com.cineverse.util;

import com.cineverse.model.theater.TheaterType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Unit tests for the small helpers {@link Validate}, {@link Money} and {@link EnumLabels}. */
class ValidateAndMoneyTest {

    @Test
    @DisplayName("Valid values are returned, texts are trimmed")
    void returnsValidValues() {
        assertEquals("C5", Validate.requireText(" C5 ", "Seat"));
        assertEquals(0.0, Validate.requireNonNegative(0, "Price"));
    }

    @Test
    @DisplayName("Invalid values are rejected with the name of the value")
    void rejectsInvalidValues() {
        assertEquals("Seat is required", assertThrows(IllegalArgumentException.class,
                () -> Validate.requireText(" ", "Seat")).getMessage());
        assertEquals("Movie is required", assertThrows(IllegalArgumentException.class,
                () -> Validate.requirePresent(null, "Movie")).getMessage());
        assertThrows(IllegalArgumentException.class, () -> Validate.requireNonNegative(-1, "Price"));
        assertThrows(IllegalArgumentException.class, () -> Validate.requireNonNegative(Double.NaN, "Price"));
    }

    @Test
    @DisplayName("Prices are rounded half up to two decimal places")
    void roundsPrices() {
        assertEquals(1.01, Money.round(1.005));
        assertEquals(0.3, Money.round(0.1 + 0.2));
    }

    @Test
    @DisplayName("Enum constants are found by name or label")
    void findsEnumByLabel() {
        assertEquals(TheaterType.FOUR_DX, TheaterType.fromLabel("4dx"));
        assertEquals(TheaterType.FOUR_DX, TheaterType.fromLabel("FOUR_DX"));
        assertThrows(IllegalArgumentException.class, () -> TheaterType.fromLabel("drive-in"));
    }
}
