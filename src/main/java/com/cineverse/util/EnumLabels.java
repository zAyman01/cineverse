package com.cineverse.util;

import java.util.Locale;
import java.util.function.Function;

/**
 * Finds enum constants from text typed by a user or sent in a request.
 */
public final class EnumLabels {

    private EnumLabels() {
    }

    /**
     * Finds a constant by its name or display label. Case is ignored, and spaces and hyphens count
     * as underscores, so {@code "sci-fi"}, {@code "SCI_FI"} and {@code "Sci-Fi"} all match.
     *
     * @param constants   every constant of the enum
     * @param displayName reads the display label of a constant
     * @param text        text to look up
     * @param description what the enum stands for, used in the error message
     * @param <E>         enum type
     * @return the matching constant
     * @throws IllegalArgumentException if the text is blank or matches no constant
     */
    public static <E extends Enum<E>> E find(
            E[] constants, Function<E, String> displayName, String text, String description) {
        String label = Validate.requireText(text, description);
        String name = label.toUpperCase(Locale.ROOT).replace('-', '_').replace(' ', '_');
        for (E constant : constants) {
            if (constant.name().equals(name) || displayName.apply(constant).equalsIgnoreCase(label)) {
                return constant;
            }
        }
        throw new IllegalArgumentException("Unsupported " + description.toLowerCase(Locale.ROOT) + ": " + text);
    }
}
