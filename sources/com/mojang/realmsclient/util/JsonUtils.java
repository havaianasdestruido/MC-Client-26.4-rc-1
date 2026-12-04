package com.mojang.realmsclient.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.util.UndashedUuid;
import java.net.URI;
import java.time.Instant;
import java.util.UUID;
import java.util.function.Function;
import org.jetbrains.annotations.Contract;

/* loaded from: client (1).jar:com/mojang/realmsclient/util/JsonUtils.class */
public class JsonUtils {
    public static <T> T getRequired(final String key, final JsonObject node, final Function<JsonObject, T> parser) {
        JsonElement property = node.get(key);
        if (property == null || property.isJsonNull()) {
            throw new IllegalStateException("Missing required property: " + key);
        }
        if (!property.isJsonObject()) {
            throw new IllegalStateException("Required property " + key + " was not a JsonObject as espected");
        }
        return parser.apply(property.getAsJsonObject());
    }

    public static <T> T getOptional(final String key, final JsonObject node, final Function<JsonObject, T> parser) {
        JsonElement property = node.get(key);
        if (property == null || property.isJsonNull()) {
            return null;
        }
        if (!property.isJsonObject()) {
            throw new IllegalStateException("Required property " + key + " was not a JsonObject as espected");
        }
        return parser.apply(property.getAsJsonObject());
    }

    public static String getRequiredString(final String key, final JsonObject node) {
        String result = getStringOr(key, node, null);
        if (result == null) {
            throw new IllegalStateException("Missing required property: " + key);
        }
        return result;
    }

    @Contract("_,_,!null->!null;_,_,null->_")
    public static String getStringOr(final String key, final JsonObject node, final String defaultValue) {
        JsonElement element = node.get(key);
        if (element != null) {
            return element.isJsonNull() ? defaultValue : element.getAsString();
        }
        return defaultValue;
    }

    public static URI getRequiredUri(final String key, final JsonObject node) {
        URI uri = getUriNullable(key, node);
        if (uri == null) {
            throw new IllegalStateException("Missing required URI property: " + key);
        }
        return uri;
    }

    public static URI getUriNullable(final String key, final JsonObject node) {
        String string = getStringOr(key, node, null);
        if (string == null || string.isEmpty()) {
            return null;
        }
        return URI.create(string);
    }

    @Contract("_,_,!null->!null;_,_,null->_")
    public static UUID getUuidOr(final String key, final JsonObject node, final UUID defaultValue) {
        String uuidAsString = getStringOr(key, node, null);
        if (uuidAsString == null) {
            return defaultValue;
        }
        return UndashedUuid.fromStringLenient(uuidAsString);
    }

    public static int getIntOr(final String key, final JsonObject node, final int defaultValue) {
        JsonElement element = node.get(key);
        if (element != null) {
            return element.isJsonNull() ? defaultValue : element.getAsInt();
        }
        return defaultValue;
    }

    public static long getLongOr(final String key, final JsonObject node, final long defaultValue) {
        JsonElement element = node.get(key);
        if (element != null) {
            return element.isJsonNull() ? defaultValue : element.getAsLong();
        }
        return defaultValue;
    }

    public static boolean getBooleanOr(final String key, final JsonObject node, final boolean defaultValue) {
        JsonElement element = node.get(key);
        if (element != null) {
            return element.isJsonNull() ? defaultValue : element.getAsBoolean();
        }
        return defaultValue;
    }

    public static Instant getDateOr(final String key, final JsonObject node) {
        JsonElement element = node.get(key);
        if (element != null) {
            return Instant.ofEpochMilli(Long.parseLong(element.getAsString()));
        }
        return Instant.EPOCH;
    }

    @Contract("_,_,!null->!null;_,_,null->_")
    public static Instant getEpochMillisOr(final String key, final JsonObject node, final Instant defaultValue) {
        JsonElement element = node.get(key);
        if (element != null && !element.isJsonNull()) {
            return Instant.ofEpochMilli(Long.parseLong(element.getAsString()));
        }
        return defaultValue;
    }
}
