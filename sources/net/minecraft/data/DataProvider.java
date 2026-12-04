package net.minecraft.data;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.google.gson.JsonElement;
import com.google.gson.stream.JsonWriter;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/data/DataProvider.class */
public interface DataProvider {
    public static final ToIntFunction<String> FIXED_ORDER_FIELDS = (ToIntFunction) Util.make(new Object2IntOpenHashMap(), m -> {
        m.put(ChunkRegionIoEvent.Fields.TYPE, 0);
        m.put("parent", 1);
        m.defaultReturnValue(2);
    });
    public static final Comparator<String> KEY_COMPARATOR = Comparator.comparingInt(FIXED_ORDER_FIELDS).thenComparing(e -> {
        return e;
    });
    public static final Logger LOGGER = LogUtils.getLogger();

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/data/DataProvider$Factory.class */
    public interface Factory<T extends DataProvider> {
        T create(PackOutput output);
    }

    CompletableFuture<?> run(CachedOutput cache);

    String getName();

    static <T> CompletableFuture<?> saveAll(final CachedOutput cache, final Codec<T> codec, final PackOutput.PathProvider pathProvider, final Map<Identifier, T> entries) {
        Objects.requireNonNull(pathProvider);
        return saveAll(cache, codec, this::json, entries);
    }

    static <T, E> CompletableFuture<?> saveAll(final CachedOutput cache, final Codec<E> codec, final Function<T, Path> pathGetter, final Map<T, E> contents) {
        return saveAll(cache, e -> {
            return (JsonElement) codec.encodeStart(JsonOps.INSTANCE, e).getOrThrow();
        }, pathGetter, contents);
    }

    static <T, E> CompletableFuture<?> saveAll(final CachedOutput cache, final Function<E, JsonElement> serializer, final Function<T, Path> pathGetter, final Map<T, E> contents) {
        return CompletableFuture.allOf((CompletableFuture[]) contents.entrySet().stream().map(entry -> {
            Path path = (Path) pathGetter.apply(entry.getKey());
            JsonElement json = (JsonElement) serializer.apply(entry.getValue());
            return saveStable(cache, json, path);
        }).toArray(x$0 -> {
            return new CompletableFuture[x$0];
        }));
    }

    static <T> CompletableFuture<?> saveStable(final CachedOutput cache, final HolderGetter.Provider registries, final Codec<T> codec, final T value, final Path path) {
        RegistryOps<JsonElement> ops = registries.createSerializationContext(JsonOps.INSTANCE);
        return saveStable(cache, ops, codec, value, path);
    }

    static <T> CompletableFuture<?> saveStable(final CachedOutput cache, final Codec<T> codec, final T value, final Path path) {
        return saveStable(cache, (DynamicOps<JsonElement>) JsonOps.INSTANCE, codec, value, path);
    }

    private static <T> CompletableFuture<?> saveStable(final CachedOutput cache, final DynamicOps<JsonElement> ops, final Codec<T> codec, final T value, final Path path) {
        JsonElement json = (JsonElement) codec.encodeStart(ops, value).getOrThrow();
        return saveStable(cache, json, path);
    }

    static CompletableFuture<?> saveStable(final CachedOutput cache, final JsonElement root, final Path path) {
        return CompletableFuture.runAsync(() -> {
            try {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                HashingOutputStream hashedBytes = new HashingOutputStream(Hashing.sha1(), bytes);
                JsonWriter jsonWriter = new JsonWriter(new OutputStreamWriter((OutputStream) hashedBytes, StandardCharsets.UTF_8));
                jsonWriter.setSerializeNulls(false);
                jsonWriter.setIndent("  ");
                GsonHelper.writeValue(jsonWriter, root, KEY_COMPARATOR);
                jsonWriter.close();
                cache.writeIfNeeded(path, bytes.toByteArray(), hashedBytes.hash());
            } catch (IOException e) {
                LOGGER.error("Failed to save file to {}", path, e);
            }
        }, Util.backgroundExecutor().forName("saveStable"));
    }
}
