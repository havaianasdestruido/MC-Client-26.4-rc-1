package net.minecraft.util;

/* loaded from: client (1).jar:net/minecraft/util/LinearCongruentialGenerator.class */
public class LinearCongruentialGenerator {
    private static final long MULTIPLIER = 6364136223846793005L;
    private static final long INCREMENT = 1442695040888963407L;

    public static long next(long rval, final long c) {
        return (rval * ((rval * MULTIPLIER) + INCREMENT)) + c;
    }
}
