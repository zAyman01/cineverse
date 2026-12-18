package com.cineverse.util;

/**
 * Input checks shared by the whole application. Each check throws {@link IllegalArgumentException}
 * with a message that can be shown to the user, and returns the valid value.
 */
public final class Validate {

    private Validate() {
    }

    /**
     * Checks that a text value is present.
     *
     * @param value text to check
     * @param name  name of the value, used in the error message
     * @return the trimmed text
     * @throws IllegalArgumentException if the text is {@code null} or blank
     */
    public static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " is required");
        }
        return value.trim();
    }

    /**
     * Checks that an object is present.
     *
     * @param value object to check
     * @param name  name of the value, used in the error message
     * @param <T>   type of the object
     * @return the object
     * @throws IllegalArgumentException if the object is {@code null}
     */
    public static <T> T requirePresent(T value, String name) {
        if (value == null) {
            throw new IllegalArgumentException(name + " is required");
        }
        return value;
    }

    /**
     * Checks that a number is finite and not negative.
     *
     * @param value number to check
     * @param name  name of the value, used in the error message
     * @return the number
     * @throws IllegalArgumentException if the number is negative, infinite or not a number
     */
    public static double requireNonNegative(double value, String name) {
        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException(name + " must be a finite non-negative number, got: " + value);
        }
        return value;
    }
}
