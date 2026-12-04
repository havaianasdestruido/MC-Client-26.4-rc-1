package net.minecraft.util;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Arrays;
import java.util.Objects;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;

/* loaded from: client (1).jar:net/minecraft/util/ByIdMap.class */
public class ByIdMap {

    /* loaded from: client (1).jar:net/minecraft/util/ByIdMap$OutOfBoundsStrategy.class */
    public enum OutOfBoundsStrategy {
        ZERO,
        WRAP,
        CLAMP
    }

    private static <T> IntFunction<T> createMap(final ToIntFunction<T> idGetter, final T[] values) {
        if (values.length == 0) {
            throw new IllegalArgumentException("Empty value list");
        }
        Int2ObjectOpenHashMap int2ObjectOpenHashMap = new Int2ObjectOpenHashMap();
        for (T value : values) {
            int id = idGetter.applyAsInt(value);
            Object put = int2ObjectOpenHashMap.put(id, value);
            if (put != null) {
                throw new IllegalArgumentException("Duplicate entry on id " + id + ": current=" + String.valueOf(value) + ", previous=" + String.valueOf(put));
            }
        }
        return int2ObjectOpenHashMap;
    }

    public static <T> IntFunction<T> sparse(final ToIntFunction<T> idGetter, final T[] values, final T _default) {
        IntFunction<T> idToObject = createMap(idGetter, values);
        return id -> {
            return Objects.requireNonNullElse(idToObject.apply(id), _default);
        };
    }

    private static <T> T[] createSortedArray(final ToIntFunction<T> idGetter, final T[] values) {
        int length = values.length;
        if (length == 0) {
            throw new IllegalArgumentException("Empty value list");
        }
        T[] result = (T[]) ((Object[]) values.clone());
        Arrays.fill(result, (Object) null);
        for (T value : values) {
            int id = idGetter.applyAsInt(value);
            if (id < 0 || id >= length) {
                throw new IllegalArgumentException("Values are not continous, found index " + id + " for value " + String.valueOf(value));
            }
            T previous = result[id];
            if (previous != null) {
                throw new IllegalArgumentException("Duplicate entry on id " + id + ": current=" + String.valueOf(value) + ", previous=" + String.valueOf(previous));
            }
            result[id] = value;
        }
        for (int i = 0; i < length; i++) {
            if (result[i] == null) {
                throw new IllegalArgumentException("Missing value at index: " + i);
            }
        }
        return result;
    }

    public static <T> IntFunction<T> continuous(final ToIntFunction<T> idGetter, final T[] values, final OutOfBoundsStrategy strategy) {
        Object[] createSortedArray = createSortedArray(idGetter, values);
        int length = createSortedArray.length;
        switch (strategy.ordinal()) {
            case 0:
                Object obj = createSortedArray[0];
                return id -> {
                    return (id < 0 || id >= length) ? obj : createSortedArray[id];
                };
            case 1:
                return id2 -> {
                    return createSortedArray[Mth.positiveModulo(id2, length)];
                };
            case 2:
                return id3 -> {
                    return createSortedArray[Math.clamp(id3, 0, length - 1)];
                };
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }
}
