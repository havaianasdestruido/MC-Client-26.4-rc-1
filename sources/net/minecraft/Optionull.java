package net.minecraft;

import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

/* loaded from: client (1).jar:net/minecraft/Optionull.class */
public class Optionull {
    @Deprecated
    public static <T> T orElse(final T t, final T defaultValue) {
        return (T) Objects.requireNonNullElse(t, defaultValue);
    }

    public static <T, R> R map(final T t, final Function<T, R> map) {
        if (t == null) {
            return null;
        }
        return map.apply(t);
    }

    public static <T, R> R mapOrDefault(final T t, final Function<T, R> map, final R defaultValue) {
        return t == null ? defaultValue : map.apply(t);
    }

    public static <T, R> R mapOrElse(final T t, final Function<T, R> map, final Supplier<R> elseSupplier) {
        return t == null ? elseSupplier.get() : map.apply(t);
    }

    public static <T> T first(final Collection<T> collection) {
        Iterator<T> iterator = collection.iterator();
        if (iterator.hasNext()) {
            return iterator.next();
        }
        return null;
    }

    public static <T> T firstOrDefault(final Collection<T> collection, final T defaultValue) {
        Iterator<T> iterator = collection.iterator();
        return iterator.hasNext() ? iterator.next() : defaultValue;
    }

    public static <T> T firstOrElse(final Collection<T> collection, final Supplier<T> elseSupplier) {
        Iterator<T> iterator = collection.iterator();
        return iterator.hasNext() ? iterator.next() : elseSupplier.get();
    }

    public static <T> boolean isNullOrEmpty(final T[] t) {
        return t == null || t.length == 0;
    }

    public static boolean isNullOrEmpty(final boolean[] t) {
        return t == null || t.length == 0;
    }

    public static boolean isNullOrEmpty(final byte[] t) {
        return t == null || t.length == 0;
    }

    public static boolean isNullOrEmpty(final char[] t) {
        return t == null || t.length == 0;
    }

    public static boolean isNullOrEmpty(final short[] t) {
        return t == null || t.length == 0;
    }

    public static boolean isNullOrEmpty(final int[] t) {
        return t == null || t.length == 0;
    }

    public static boolean isNullOrEmpty(final long[] t) {
        return t == null || t.length == 0;
    }

    public static boolean isNullOrEmpty(final float[] t) {
        return t == null || t.length == 0;
    }

    public static boolean isNullOrEmpty(final double[] t) {
        return t == null || t.length == 0;
    }
}
