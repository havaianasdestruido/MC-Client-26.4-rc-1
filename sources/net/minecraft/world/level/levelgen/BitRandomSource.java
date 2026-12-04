package net.minecraft.world.level.levelgen;

import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/BitRandomSource.class */
public interface BitRandomSource extends RandomSource {
    public static final float FLOAT_MULTIPLIER = 5.9604645E-8f;
    public static final double DOUBLE_MULTIPLIER = 1.1102230246251565E-16d;

    int next(final int bits);

    @Override // net.minecraft.util.RandomSource
    default int nextInt() {
        return next(32);
    }

    @Override // net.minecraft.util.RandomSource
    default int nextInt(final int bound) {
        int sample;
        int modulo;
        if (bound <= 0) {
            throw new IllegalArgumentException("Bound must be positive");
        }
        if ((bound & (bound - 1)) == 0) {
            return (int) ((bound * next(31)) >> 31);
        }
        do {
            sample = next(31);
            modulo = sample % bound;
        } while ((sample - modulo) + (bound - 1) < 0);
        return modulo;
    }

    @Override // net.minecraft.util.RandomSource
    default long nextLong() {
        int upper = next(32);
        int lower = next(32);
        long shifted = upper << 32;
        return shifted + lower;
    }

    @Override // net.minecraft.util.RandomSource
    default boolean nextBoolean() {
        return next(1) != 0;
    }

    @Override // net.minecraft.util.RandomSource
    default float nextFloat() {
        return next(24) * 5.9604645E-8f;
    }

    @Override // net.minecraft.util.RandomSource
    default double nextDouble() {
        int upper = next(26);
        int lower = next(27);
        long combined = (upper << 27) + lower;
        return combined * 1.1102230246251565E-16d;
    }
}
