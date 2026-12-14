package com.cineverse.model;

import java.time.Instant;
import java.util.Objects;

/**
 * A browser session tied to a {@link User} and their current {@link UserPreferences}.
 */
public class UserSession {

    private final String sessionId;
    private final User user;
    private final Instant createdAt;
    private volatile UserPreferences preferences;

    /**
     * Creates a session with empty preferences.
     *
     * @param sessionId unique session identifier, must not be blank
     * @param user      session owner, must not be null
     */
    public UserSession(String sessionId, User user) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException("Session id is required");
        }
        this.sessionId = sessionId.trim();
        this.user = Objects.requireNonNull(user, "User is required");
        this.createdAt = Instant.now();
        this.preferences = UserPreferences.none();
    }

    public String getSessionId() {
        return sessionId;
    }

    public User getUser() {
        return user;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public UserPreferences getPreferences() {
        return preferences;
    }

    /**
     * Replaces the session preferences.
     *
     * @param preferences new preferences, must not be null
     */
    public void setPreferences(UserPreferences preferences) {
        this.preferences = Objects.requireNonNull(preferences, "Preferences are required");
    }
}