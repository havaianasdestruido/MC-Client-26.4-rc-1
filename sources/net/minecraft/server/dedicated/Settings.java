package net.minecraft.server.dedicated;

import com.google.common.base.MoreObjects;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Properties;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.core.HolderGetter;
import net.minecraft.server.dedicated.Settings;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/dedicated/Settings.class */
public abstract class Settings<T extends Settings<T>> {
    private static final Logger LOGGER = LogUtils.getLogger();
    protected final Properties properties;

    protected abstract T reload(HolderGetter.Provider registryAccess, Properties properties);

    /* loaded from: client (1).jar:net/minecraft/server/dedicated/Settings$MutableValue.class */
    public class MutableValue<V> implements Supplier<V> {
        private final String key;
        private final V value;
        private final Function<V, String> serializer;
        final /* synthetic */ Settings this$0;

        private MutableValue(final Settings this$0, final String key, final V value, final Function<V, String> serializer) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.key = key;
            this.value = value;
            this.serializer = serializer;
        }

        @Override // java.util.function.Supplier
        public V get() {
            return this.value;
        }

        public T update(final HolderGetter.Provider registryAccess, final V value) {
            Properties properties = this.this$0.cloneProperties();
            properties.put(this.key, this.serializer.apply(value));
            return (T) this.this$0.reload(registryAccess, properties);
        }
    }

    public Settings(final Properties properties) {
        this.properties = properties;
    }

    public static Properties loadFromFile(final Path file) {
        try {
            try {
                InputStream is = Files.newInputStream(file, new OpenOption[0]);
                try {
                    CharsetDecoder reportingUtf8Decoder = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT);
                    Properties properties = new Properties();
                    properties.load(new InputStreamReader(is, reportingUtf8Decoder));
                    if (is != null) {
                        is.close();
                    }
                    return properties;
                } catch (Throwable th) {
                    if (is != null) {
                        try {
                            is.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            } catch (CharacterCodingException e) {
                LOGGER.info("Failed to load properties as UTF-8 from file {}, trying ISO_8859_1", file);
                Reader reader = Files.newBufferedReader(file, StandardCharsets.ISO_8859_1);
                Properties properties2 = new Properties();
                properties2.load(reader);
                if (reader != null) {
                    reader.close();
                }
                return properties2;
            }
        } catch (IOException e2) {
            LOGGER.error("Failed to load properties from file: {}", file, e2);
            return new Properties();
        }
    }

    public void store(final Path output) {
        try {
            Writer os = Files.newBufferedWriter(output, StandardCharsets.UTF_8, new OpenOption[0]);
            this.properties.store(os, "Minecraft server properties");
            if (os != null) {
                os.close();
            }
        } catch (IOException e) {
            LOGGER.error("Failed to store properties to file: {}", output);
        }
    }

    private static <V extends Number> Function<String, V> wrapNumberDeserializer(final Function<String, V> inner) {
        return s -> {
            try {
                return (Number) inner.apply(s);
            } catch (NumberFormatException e) {
                return null;
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static <V> Function<String, V> dispatchNumberOrString(final IntFunction<V> intDeserializer, final Function<String, V> stringDeserializer) {
        return s -> {
            try {
                return intDeserializer.apply(Integer.parseInt(s));
            } catch (NumberFormatException e) {
                return stringDeserializer.apply(s);
            }
        };
    }

    private String getStringRaw(final String key) {
        return (String) this.properties.get(key);
    }

    protected <V> V getLegacy(final String key, final Function<String, V> deserializer) {
        String value = getStringRaw(key);
        if (value == null) {
            return null;
        }
        this.properties.remove(key);
        return deserializer.apply(value);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public <V> V get(final String key, final Function<String, V> deserializer, final Function<V, String> serializer, final V defaultValue) {
        String value = getStringRaw(key);
        V result = (V) MoreObjects.firstNonNull(value != null ? deserializer.apply(value) : null, defaultValue);
        this.properties.put(key, serializer.apply(result));
        return result;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    public <V> Settings<T>.MutableValue<V> getMutable(final String key, final Function<String, V> deserializer, final Function<V, String> serializer, final V defaultValue) {
        String value = getStringRaw(key);
        Object firstNonNull = MoreObjects.firstNonNull(value != null ? deserializer.apply(value) : null, defaultValue);
        this.properties.put(key, serializer.apply(firstNonNull));
        return new MutableValue<>(this, key, firstNonNull, serializer);
    }

    protected <V> V get(final String key, final Function<String, V> deserializer, final UnaryOperator<V> validator, final Function<V, String> serializer, final V defaultValue) {
        return (V) get(key, s -> {
            Object apply = deserializer.apply(s);
            if (apply != null) {
                return validator.apply(apply);
            }
            return null;
        }, serializer, defaultValue);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public <V> V get(final String key, final Function<String, V> deserializer, final V defaultValue) {
        return (V) get(key, deserializer, Objects::toString, defaultValue);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public <V> Settings<T>.MutableValue<V> getMutable(final String key, final Function<String, V> deserializer, final V defaultValue) {
        return getMutable(key, deserializer, Objects::toString, defaultValue);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public String get(final String key, final String defaultValue) {
        return (String) get(key, Function.identity(), Function.identity(), defaultValue);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public String getLegacyString(final String key) {
        return (String) getLegacy(key, Function.identity());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int get(final String key, final int defaultValue) {
        return ((Integer) get(key, (Function<String, Function<String, V>>) wrapNumberDeserializer(Integer::parseInt), (Function<String, V>) Integer.valueOf(defaultValue))).intValue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Settings<T>.MutableValue<Integer> getMutable(final String key, final int defaultValue) {
        return (Settings<T>.MutableValue<Integer>) getMutable(key, wrapNumberDeserializer(Integer::parseInt), Integer.valueOf(defaultValue));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Settings<T>.MutableValue<String> getMutable(final String key, final String defaultValue) {
        return (Settings<T>.MutableValue<String>) getMutable(key, String::new, defaultValue);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    public int get(final String key, final UnaryOperator<Integer> validator, final int defaultValue) {
        return ((Integer) get(key, wrapNumberDeserializer(Integer::parseInt), validator, (v0) -> {
            return Objects.toString(v0);
        }, Integer.valueOf(defaultValue))).intValue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public long get(final String key, final long defaultValue) {
        return ((Long) get(key, (Function<String, Function<String, V>>) wrapNumberDeserializer(Long::parseLong), (Function<String, V>) Long.valueOf(defaultValue))).longValue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean get(final String key, final boolean defaultValue) {
        return ((Boolean) get(key, (Function<String, Function<String, V>>) Boolean::valueOf, (Function<String, V>) Boolean.valueOf(defaultValue))).booleanValue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Settings<T>.MutableValue<Boolean> getMutable(final String key, final boolean defaultValue) {
        return (Settings<T>.MutableValue<Boolean>) getMutable(key, Boolean::valueOf, Boolean.valueOf(defaultValue));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Boolean getLegacyBoolean(final String key) {
        return (Boolean) getLegacy(key, Boolean::valueOf);
    }

    protected Properties cloneProperties() {
        Properties result = new Properties();
        result.putAll(this.properties);
        return result;
    }
}
