package net.minecraft.world.level.levelgen;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.LegacyRandomSource;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/SingleThreadedRandomSource.class */
public class SingleThreadedRandomSource implements BitRandomSource {
    private static final int MODULUS_BITS = 48;
    private static final long MODULUS_MASK = 281474976710655L;
    private static final long MULTIPLIER = 25214903917L;
    private static final long INCREMENT = 11;
    private long seed;
    private MarsagliaPolarGaussian gaussianSource;

    public SingleThreadedRandomSource(final long seed) {
        setSeed(seed);
    }

    @Override // net.minecraft.util.RandomSource
    public RandomSource fork() {
        return new SingleThreadedRandomSource(nextLong());
    }

    @Override // net.minecraft.util.RandomSource
    public PositionalRandomFactory forkPositional() {
        return new LegacyRandomSource.LegacyPositionalRandomFactory(nextLong());
    }

    @Override // net.minecraft.util.RandomSource
    public void setSeed(final long seed) {
        this.seed = (seed ^ MULTIPLIER) & MODULUS_MASK;
        if (this.gaussianSource != null) {
            this.gaussianSource.reset();
        }
    }

    @Override // net.minecraft.world.level.levelgen.BitRandomSource
    public int next(final int bits) {
        long newSeed = ((this.seed * MULTIPLIER) + INCREMENT) & MODULUS_MASK;
        this.seed = newSeed;
        return (int) (newSeed >> (48 - bits));
    }

    @Override // net.minecraft.util.RandomSource
    public double nextGaussian() {
        if (this.gaussianSource == null) {
            this.gaussianSource = new MarsagliaPolarGaussian(this);
        }
        return this.gaussianSource.nextGaussian();
    }
}
