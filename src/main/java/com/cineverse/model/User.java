package com.cineverse.model;

/**
 * A CineVerse customer identified by display name.
 *
 * @param name display name, must not be blank
 */
public record User(String name) {

    public User {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("User name is required");
        }
        name = name.trim();
    }
}
