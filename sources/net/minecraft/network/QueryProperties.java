package net.minecraft.network;

import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableMap;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/network/QueryProperties.class */
public class QueryProperties {
    public static final QueryProperties EMPTY = new QueryProperties(LocalTime.ROOT_LOCALE, Map.of());
    private static final Splitter PROPERTY_SPLITTER = Splitter.on('&');
    private String flat;
    private Map<String, String> map;

    private QueryProperties(final String flat, final Map<String, String> map) {
        this.flat = flat;
        this.map = map;
    }

    public boolean isEmpty() {
        return (this.flat != null && this.flat.isEmpty()) || (this.map != null && this.map.isEmpty());
    }

    public static QueryProperties fromMap(final Map<String, String> map) {
        if (map.isEmpty()) {
            return EMPTY;
        }
        return new QueryProperties(null, map);
    }

    public static QueryProperties fromString(final String flat) {
        if (flat.isEmpty()) {
            return EMPTY;
        }
        return new QueryProperties(flat, null);
    }

    public String get(final String key) {
        return asMap().get(key);
    }

    public QueryProperties with(final String key, final String value) {
        return fromMap(Util.copyAndPut(asMap(), key, value));
    }

    public String asString() {
        if (this.flat == null) {
            StringBuilder result = new StringBuilder();
            boolean first = true;
            for (Map.Entry<String, String> entry : ((Map) Objects.requireNonNull(this.map)).entrySet()) {
                if (!first) {
                    result.append('&');
                }
                result.append(escape(entry.getKey()));
                String value = entry.getValue();
                if (!value.isEmpty()) {
                    result.append('=');
                    result.append(escape(value));
                }
                first = false;
            }
            this.flat = result.toString();
        }
        return this.flat;
    }

    public Map<String, String> asMap() {
        if (this.map == null) {
            ImmutableMap.Builder<String, String> result = ImmutableMap.builder();
            for (String property : PROPERTY_SPLITTER.split((CharSequence) Objects.requireNonNull(this.flat))) {
                readProperty(property, result);
            }
            this.map = result.buildKeepingLast();
        }
        return this.map;
    }

    public QueryProperties forceParse() {
        return fromMap(asMap());
    }

    private static void readProperty(final String property, final ImmutableMap.Builder<String, String> result) {
        String key;
        String value;
        int separator = property.indexOf(61);
        if (separator >= 0) {
            key = unescape(property.substring(0, separator));
            value = unescape(property.substring(separator + 1));
        } else {
            key = unescape(property);
            value = LocalTime.ROOT_LOCALE;
        }
        result.put(key, value);
    }

    private static String escape(final String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private static String unescape(final String s) {
        return URLDecoder.decode(s, StandardCharsets.UTF_8);
    }

    public String toString() {
        return asString();
    }

    public boolean equals(final Object o) {
        if (o instanceof QueryProperties) {
            QueryProperties that = (QueryProperties) o;
            if (Objects.equals(asMap(), that.asMap())) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        return asMap().hashCode();
    }
}
