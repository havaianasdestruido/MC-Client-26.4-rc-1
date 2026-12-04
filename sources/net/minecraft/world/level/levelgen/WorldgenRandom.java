package net.minecraft.world.level.levelgen;

import java.util.function.LongFunction;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/WorldgenRandom.class */
public class WorldgenRandom extends LegacyRandomSource {
    private final RandomSource randomSource;
    private int count;

    public WorldgenRandom(final RandomSource randomSource) {
        super(0L);
        this.randomSource = randomSource;
    }

    public int getCount() {
        return this.count;
    }

    @Override // net.minecraft.world.level.levelgen.LegacyRandomSource, net.minecraft.util.RandomSource
    public RandomSource fork() {
        return this.randomSource.fork();
    }

    @Override // net.minecraft.world.level.levelgen.LegacyRandomSource, net.minecraft.util.RandomSource
    public PositionalRandomFactory forkPositional() {
        return this.randomSource.forkPositional();
    }

    @Override // net.minecraft.world.level.levelgen.LegacyRandomSource, net.minecraft.world.level.levelgen.BitRandomSource
    public int next(final int bits) {
        this.count++;
        RandomSource randomSource = this.randomSource;
        if (randomSource instanceof LegacyRandomSource) {
            LegacyRandomSource legacyRandomSource = (LegacyRandomSource) randomSource;
            return legacyRandomSource.next(bits);
        }
        return (int) (this.randomSource.nextLong() >>> (64 - bits));
    }

    @Override // net.minecraft.world.level.levelgen.LegacyRandomSource, net.minecraft.util.RandomSource
    public synchronized void setSeed(final long seed) {
        if (this.randomSource == null) {
            return;
        }
        this.randomSource.setSeed(seed);
    }

    public long setDecorationSeed(final long seed, final int chunkX, final int chunkZ) {
        setSeed(seed);
        long xScale = nextLong() | 1;
        long zScale = nextLong() | 1;
        long result = ((chunkX * xScale) + (chunkZ * zScale)) ^ seed;
        setSeed(result);
        return result;
    }

    public void setFeatureSeed(final long seed, final int index, final int step) {
        long result = seed + index + (10000 * step);
        setSeed(result);
    }

    public void setLargeFeatureSeed(final long seed, final int chunkX, final int chunkZ) {
        setSeed(seed);
        long xScale = nextLong();
        long zScale = nextLong();
        long result = ((chunkX * xScale) ^ (chunkZ * zScale)) ^ seed;
        setSeed(result);
    }

    public void setLargeFeatureWithSalt(final long seed, final int x, final int z, final int blend) {
        long result = (x * 341873128712L) + (z * 132897987541L) + seed + blend;
        setSeed(result);
    }

    public static RandomSource seedSlimeChunk(final int x, final int z, final long seed, final long salt) {
        return RandomSource.createThreadLocalInstance(((((seed + ((x * x) * 4987142)) + (x * 5947611)) + ((z * z) * 4392871)) + (z * 389711)) ^ salt);
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/WorldgenRandom$Algorithm.class */
    public enum Algorithm {
        LEGACY(LegacyRandomSource::new),
        XOROSHIRO(XoroshiroRandomSource::new);
        
        private final LongFunction<RandomSource> constructor;

        Algorithm(final LongFunction constructor) {
            this.constructor = constructor;
        }

        public RandomSource newInstance(final long seed) {
            return this.constructor.apply(seed);
        }
    }
}
