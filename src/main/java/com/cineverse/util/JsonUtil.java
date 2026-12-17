package com.cineverse.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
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
 * Writes JSON and reads fields from a JSON request body. Every reader throws
 * {@link IllegalArgumentException} with a clear message when a field is missing or has the wrong type.
 */
public final class JsonUtil {

    /** Writes {@code null} fields too, so the web page always receives the same fields. */
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .serializeNulls()
            .registerTypeAdapter(Instant.class, textSerializer())
            .registerTypeAdapter(LocalDateTime.class, textSerializer())
            .create();

    private JsonUtil() {
    }

    /** Writes dates as ISO text, for example {@code "2026-12-08T19:30"}. */
    private static JsonSerializer<Object> textSerializer() {
        return (value, type, context) -> new JsonPrimitive(value.toString());
    }

    /**
     * Converts an object to indented JSON.
     *
     * @param value object to convert
     * @return JSON text with several lines
     */
    public static String toJson(Object value) {
        return GSON.toJson(value);
    }

    /**
     * Converts an object to JSON on a single line, as required by server-sent events.
     *
     * @param value object to convert
     * @return JSON text without line breaks
     */
    public static String toSingleLineJson(Object value) {
        return GSON.toJsonTree(value).toString();
    }

    /**
     * Reads a JSON object.
     *
     * @param json JSON text
     * @return the object
     * @throws IllegalArgumentException if the text is blank, malformed or not an object
     */
    public static JsonObject parseObject(String json) {
        Validate.requireText(json, "Request body");
        JsonElement parsed;
        try {
            parsed = JsonParser.parseString(json);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Request body must be valid JSON");
        }
        if (!parsed.isJsonObject()) {
            throw new IllegalArgumentException("Request body must be a JSON object");
        }
        return parsed.getAsJsonObject();
    }

    /**
     * Reads a text field.
     *
     * @param body  JSON object
     * @param field field name
     * @return trimmed text
     * @throws IllegalArgumentException if the field is missing, blank or not a text
     */
    public static String requiredString(JsonObject body, String field) {
        return Validate.requireText(optionalString(body, field), "Field '" + field + "'");
    }

    /**
     * Reads a text field that may be missing.
     *
     * @param body  JSON object
     * @param field field name
     * @return trimmed text, or {@code null} if the field is missing or blank
     * @throws IllegalArgumentException if the field is not a text
     */
    public static String optionalString(JsonObject body, String field) {
        if (isMissing(body, field)) {
            return null;
        }
        if (!isString(body.get(field))) {
            throw new IllegalArgumentException("Field '" + field + "' must be a string");
        }
        String value = body.get(field).getAsString().trim();
        return value.isEmpty() ? null : value;
    }

    /**
     * Reads a number field.
     *
     * @param body  JSON object
     * @param field field name
     * @return finite number
     * @throws IllegalArgumentException if the field is missing or not a finite number
     */
    public static double requiredDouble(JsonObject body, String field) {
        if (isMissing(body, field)) {
            throw new IllegalArgumentException("Field '" + field + "' is required");
        }
        JsonElement element = body.get(field);
        boolean isNumber = element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber();
        if (!isNumber || !Double.isFinite(element.getAsDouble())) {
            throw new IllegalArgumentException("Field '" + field + "' must be a finite number");
        }
        return element.getAsDouble();
    }

    /**
     * Reads a whole number field.
     *
     * @param body  JSON object
     * @param field field name
     * @return whole number
     * @throws IllegalArgumentException if the field is missing or not a whole number
     */
    public static int requiredInt(JsonObject body, String field) {
        double value = requiredDouble(body, field);
        if (value != (int) value) {
            throw new IllegalArgumentException("Field '" + field + "' must be a whole number");
        }
        return (int) value;
    }

    /**
     * Reads a list of texts.
     *
     * @param body  JSON object
     * @param field field name
     * @return trimmed texts
     * @throws IllegalArgumentException if the field is missing, empty or contains anything but texts
     */
    public static List<String> requiredStringList(JsonObject body, String field) {
        List<String> values = optionalStringList(body, field);
        if (values.isEmpty()) {
            throw new IllegalArgumentException("Field '" + field + "' must contain at least one value");
        }
        return values;
    }

    /**
     * Reads a list of texts that may be missing.
     *
     * @param body  JSON object
     * @param field field name
     * @return trimmed texts, or an empty list if the field is missing
     * @throws IllegalArgumentException if the field contains anything but non-blank texts
     */
    public static List<String> optionalStringList(JsonObject body, String field) {
        if (isMissing(body, field)) {
            return List.of();
        }
        if (!body.get(field).isJsonArray()) {
            throw new IllegalArgumentException("Field '" + field + "' must be an array of strings");
        }
        List<String> values = new ArrayList<>();
        for (JsonElement item : body.getAsJsonArray(field)) {
            if (!isString(item) || item.getAsString().isBlank()) {
                throw new IllegalArgumentException("Field '" + field + "' must contain only non-blank strings");
            }
            values.add(item.getAsString().trim());
        }
        return List.copyOf(values);
    }

    private static boolean isMissing(JsonObject body, String field) {
        return !body.has(field) || body.get(field).isJsonNull();
    }

    private static boolean isString(JsonElement element) {
        return element.isJsonPrimitive() && element.getAsJsonPrimitive().isString();
    }
}
