package net.minecraft.world.level.levelgen;

import com.google.common.annotations.VisibleForTesting;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.ThreadingDetector;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/LegacyRandomSource.class */
public class LegacyRandomSource implements BitRandomSource {
    private static final int MODULUS_BITS = 48;
    private static final long MODULUS_MASK = 281474976710655L;
    private static final long MULTIPLIER = 25214903917L;
    private static final long INCREMENT = 11;
    private final AtomicLong seed = new AtomicLong();
    private final MarsagliaPolarGaussian gaussianSource = new MarsagliaPolarGaussian(this);

    public LegacyRandomSource(final long seed) {
        setSeed(seed);
    }

    @Override // net.minecraft.util.RandomSource
    public RandomSource fork() {
        return new LegacyRandomSource(nextLong());
    }

    @Override // net.minecraft.util.RandomSource
    public PositionalRandomFactory forkPositional() {
        return new LegacyPositionalRandomFactory(nextLong());
    }

    @Override // net.minecraft.util.RandomSource
    public void setSeed(final long seed) {
        if (!this.seed.compareAndSet(this.seed.get(), (seed ^ MULTIPLIER) & MODULUS_MASK)) {
            throw ThreadingDetector.makeThreadingException("LegacyRandomSource", null);
        }
        this.gaussianSource.reset();
    }

    @Override // net.minecraft.world.level.levelgen.BitRandomSource
    public int next(final int bits) {
        long oldSeed = this.seed.get();
        long newSeed = ((oldSeed * MULTIPLIER) + INCREMENT) & MODULUS_MASK;
        if (!this.seed.compareAndSet(oldSeed, newSeed)) {
            throw ThreadingDetector.makeThreadingException("LegacyRandomSource", null);
        }
        return (int) (newSeed >> (48 - bits));
    }

    @Override // net.minecraft.util.RandomSource
    public double nextGaussian() {
        return this.gaussianSource.nextGaussian();
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/LegacyRandomSource$LegacyPositionalRandomFactory.class */
    public static class LegacyPositionalRandomFactory implements PositionalRandomFactory {
        private final long seed;

        public LegacyPositionalRandomFactory(final long seed) {
            this.seed = seed;
        }

        @Override // net.minecraft.world.level.levelgen.PositionalRandomFactory
        public RandomSource at(final int x, final int y, final int z) {
            long positionalSeed = Mth.getSeed(x, y, z);
            long randomSeed = positionalSeed ^ this.seed;
            return new LegacyRandomSource(randomSeed);
        }

        @Override // net.minecraft.world.level.levelgen.PositionalRandomFactory
        public RandomSource fromHashOf(final String name) {
            int positionalSeed = name.hashCode();
            return new LegacyRandomSource(positionalSeed ^ this.seed);
        }

        @Override // net.minecraft.world.level.levelgen.PositionalRandomFactory
        public RandomSource fromSeed(final long seed) {
            return new LegacyRandomSource(seed);
        }

        @Override // net.minecraft.world.level.levelgen.PositionalRandomFactory
        @VisibleForTesting
        public void parityConfigString(final StringBuilder sb) {
            sb.append("LegacyPositionalRandomFactory{").append(this.seed).append("}");
        }
    }
}
