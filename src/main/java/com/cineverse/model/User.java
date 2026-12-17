package com.cineverse.model;

import com.cineverse.util.Validate;

/**
 * A CineVerse customer identified by display name.
 *
 * @param name display name, must not be blank
 */
public record User(String name) {

    /**
     * Validates and trims the name.
     *
     * @throws IllegalArgumentException if {@code name} is blank
     */
    public User {
        name = Validate.requireText(name, "User name");
    }
}
