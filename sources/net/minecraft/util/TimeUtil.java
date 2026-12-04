package net.minecraft.util;

import java.util.concurrent.TimeUnit;
import net.minecraft.util.valueproviders.UniformInt;

/* loaded from: client (1).jar:net/minecraft/util/TimeUtil.class */
public class TimeUtil {
    public static final long NANOSECONDS_PER_SECOND = TimeUnit.SECONDS.toNanos(1);
    public static final long NANOSECONDS_PER_MILLISECOND = TimeUnit.MILLISECONDS.toNanos(1);
    public static final long MILLISECONDS_PER_SECOND = TimeUnit.SECONDS.toMillis(1);
    public static final long SECONDS_PER_HOUR = TimeUnit.HOURS.toSeconds(1);
    public static final int SECONDS_PER_MINUTE = (int) TimeUnit.MINUTES.toSeconds(1);

    public static UniformInt rangeOfSeconds(final int minInclusive, final int maxInclusive) {
        return UniformInt.of(minInclusive * 20, maxInclusive * 20);
    }
}
