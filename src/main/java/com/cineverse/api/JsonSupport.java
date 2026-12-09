package com.cineverse.api;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Gson configuration shared by the catalog REST handlers.
 *
 * <p>Pretty printing matches the payloads already returned by the Phase 0 server, which keeps
 * the API readable when it is opened directly in a browser.
 */
final class JsonSupport {

    static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private JsonSupport() {
    }
}
