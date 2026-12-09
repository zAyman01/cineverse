package com.cineverse.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Centralized JSON configuration and strict request-parsing helpers backed by Gson.
 */
public final class JsonUtil {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(Instant.class,
                    (JsonSerializer<Instant>) (src, typeOfSrc, context) ->
                            src == null ? null : new JsonPrimitive(src.toString()))
            .registerTypeAdapter(Instant.class,
                    (JsonDeserializer<Instant>) (json, typeOfT, context) ->
                            Instant.parse(json.getAsString()))
            .registerTypeAdapter(LocalDateTime.class,
                    (JsonSerializer<LocalDateTime>) (src, typeOfSrc, context) ->
                            src == null ? null : new JsonPrimitive(src.toString()))
            .registerTypeAdapter(LocalDateTime.class,
                    (JsonDeserializer<LocalDateTime>) (json, typeOfT, context) ->
                            LocalDateTime.parse(json.getAsString()))
            .create();

    private JsonUtil() {
    }

    /**
     * Returns the shared {@link Gson} instance configured with ISO-8601 date/time adapters.
     *
     * @return shared Gson instance
     */
    public static Gson getGson() {
        return GSON;
    }

    /**
     * Serializes an object to pretty-printed JSON.
     *
     * @param value object to serialize
     * @return JSON text
     */
    public static String toJson(Object value) {
        return GSON.toJson(value);
    }

    /**
     * Deserializes JSON text into the requested target type.
     *
     * @param json JSON string, must not be blank
     * @param type target class
     * @param <T>  target type
     * @return deserialized instance
     * @throws IllegalArgumentException if the JSON cannot be parsed
     */
    public static <T> T fromJson(String json, Class<T> type) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("JSON payload is required");
        }
        try {
            return GSON.fromJson(json, type);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Invalid JSON payload: " + ex.getMessage(), ex);
        }
    }

    /**
     * Parses a raw JSON payload into a {@link JsonObject}.
     *
     * @param body raw JSON string
     * @return parsed JSON object
     * @throws IllegalArgumentException if the payload is blank, malformed, or not a JSON object
     */
    public static JsonObject parseObject(String body) {
        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("Request body is required");
        }
        JsonElement parsed;
        try {
            parsed = JsonParser.parseString(body);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Request body must be valid JSON");
        }
        if (!parsed.isJsonObject()) {
            throw new IllegalArgumentException("Request body must be a JSON object");
        }
        return parsed.getAsJsonObject();
    }

    /**
     * Reads a required non-blank string field from a JSON object.
     *
     * @param body  JSON object
     * @param field field name
     * @return trimmed string value
     * @throws IllegalArgumentException if missing, non-string, or blank
     */
    public static String requiredString(JsonObject body, String field) {
        String value = optionalString(body, field);
        if (value == null) {
            throw new IllegalArgumentException("Field '" + field + "' is required");
        }
        return value;
    }

    /**
     * Reads an optional string field from a JSON object.
     *
     * @param body  JSON object
     * @param field field name
     * @return trimmed value, or {@code null} if absent, null, or blank
     * @throws IllegalArgumentException if present and not a JSON string
     */
    public static String optionalString(JsonObject body, String field) {
        JsonElement element = body.get(field);
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException("Field '" + field + "' must be a string");
        }
        String value = element.getAsString().trim();
        return value.isEmpty() ? null : value;
    }

    /**
     * Reads a required finite double field from a JSON object.
     *
     * @param body  JSON object
     * @param field field name
     * @return finite double value
     * @throws IllegalArgumentException if missing, non-numeric, or non-finite
     */
    public static double requiredDouble(JsonObject body, String field) {
        JsonElement element = body.get(field);
        if (element == null || element.isJsonNull()) {
            throw new IllegalArgumentException("Field '" + field + "' is required");
        }
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException("Field '" + field + "' must be a number");
        }
        double value = element.getAsDouble();
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Field '" + field + "' must be a finite number");
        }
        return value;
    }

    /**
     * Reads a required whole integer field from a JSON object.
     *
     * @param body  JSON object
     * @param field field name
     * @return integer value
     * @throws IllegalArgumentException if missing or not an integer within {@code int} bounds
     */
    public static int requiredInt(JsonObject body, String field) {
        double value = requiredDouble(body, field);
        if (value != Math.rint(value) || value < Integer.MIN_VALUE || value > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Field '" + field + "' must be a whole number");
        }
        return (int) value;
    }

    /**
     * Reads an optional integer field from a JSON object, returning {@code defaultValue} when
     * absent or null.
     *
     * @param body         JSON object
     * @param field        field name
     * @param defaultValue fallback when absent
     * @return parsed integer or {@code defaultValue}
     * @throws IllegalArgumentException if present and not an integer
     */
    public static int optionalInt(JsonObject body, String field, int defaultValue) {
        JsonElement element = body.get(field);
        if (element == null || element.isJsonNull()) {
            return defaultValue;
        }
        return requiredInt(body, field);
    }

    /**
     * Reads a required non-empty array of non-blank strings from a JSON object.
     *
     * @param body  JSON object
     * @param field field name
     * @return immutable list of trimmed non-blank strings
     * @throws IllegalArgumentException if missing, not an array, empty, or containing non-strings
     */
    public static List<String> requiredStringList(JsonObject body, String field) {
        JsonElement element = body.get(field);
        if (element == null || element.isJsonNull()) {
            throw new IllegalArgumentException("Field '" + field + "' is required");
        }
        if (!element.isJsonArray()) {
            throw new IllegalArgumentException("Field '" + field + "' must be an array of strings");
        }
        JsonArray array = element.getAsJsonArray();
        if (array.isEmpty()) {
            throw new IllegalArgumentException("Field '" + field + "' must not be empty");
        }
        List<String> values = new ArrayList<>(array.size());
        for (JsonElement item : array) {
            if (item == null || !item.isJsonPrimitive() || !item.getAsJsonPrimitive().isString()) {
                throw new IllegalArgumentException("Field '" + field + "' must contain only strings");
            }
            String trimmed = item.getAsString().trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("Field '" + field + "' must not contain blank values");
            }
            values.add(trimmed);
        }
        return List.copyOf(values);
    }
}
