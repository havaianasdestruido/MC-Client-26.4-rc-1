package net.minecraft.util;

import java.util.concurrent.TimeUnit;
import java.util.function.LongSupplier;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/util/TimeSource.class */
public interface TimeSource {
    long get(TimeUnit timeUnit);

    /* loaded from: client (1).jar:net/minecraft/util/TimeSource$NanoTimeSource.class */
    public interface NanoTimeSource extends LongSupplier, TimeSource {
        @Override // net.minecraft.util.TimeSource
        default long get(final TimeUnit timeUnit) {
            return timeUnit.convert(getAsLong(), TimeUnit.NANOSECONDS);
        }
    }

    static NanoTimeSource constant(final long value) {
        return () -> {
            return value;
        };
    }
}
