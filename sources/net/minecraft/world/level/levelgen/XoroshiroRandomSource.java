package net.minecraft.world.level.levelgen;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.serialization.Codec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.RandomSupport;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/XoroshiroRandomSource.class */
public class XoroshiroRandomSource implements RandomSource {
    private static final float FLOAT_UNIT = 5.9604645E-8f;
    private static final double DOUBLE_UNIT = 1.1102230246251565E-16d;
    public static final Codec<XoroshiroRandomSource> CODEC = Xoroshiro128PlusPlus.CODEC.xmap(generator -> {
        return new XoroshiroRandomSource(generator);
    }, source -> {
        return source.randomNumberGenerator;
    });
    private Xoroshiro128PlusPlus randomNumberGenerator;
    private final MarsagliaPolarGaussian gaussianSource = new MarsagliaPolarGaussian(this);

    public XoroshiroRandomSource(final long seed) {
        this.randomNumberGenerator = new Xoroshiro128PlusPlus(RandomSupport.upgradeSeedTo128bit(seed));
    }

    public XoroshiroRandomSource(final RandomSupport.Seed128bit seed) {
        this.randomNumberGenerator = new Xoroshiro128PlusPlus(seed);
    }

    public XoroshiroRandomSource(final long seedLo, final long seedHi) {
        this.randomNumberGenerator = new Xoroshiro128PlusPlus(seedLo, seedHi);
    }

    private XoroshiroRandomSource(final Xoroshiro128PlusPlus randomNumberGenerator) {
        this.randomNumberGenerator = randomNumberGenerator;
    }

    @Override // net.minecraft.util.RandomSource
    public RandomSource fork() {
        return new XoroshiroRandomSource(this.randomNumberGenerator.nextLong(), this.randomNumberGenerator.nextLong());
    }

    @Override // net.minecraft.util.RandomSource
    public PositionalRandomFactory forkPositional() {
        return new XoroshiroPositionalRandomFactory(this.randomNumberGenerator.nextLong(), this.randomNumberGenerator.nextLong());
    }

    @Override // net.minecraft.util.RandomSource
    public void setSeed(final long seed) {
        this.randomNumberGenerator = new Xoroshiro128PlusPlus(RandomSupport.upgradeSeedTo128bit(seed));
        this.gaussianSource.reset();
    }

    @Override // net.minecraft.util.RandomSource
    public int nextInt() {
        return (int) this.randomNumberGenerator.nextLong();
    }

    @Override // net.minecraft.util.RandomSource
    public int nextInt(final int bound) {
        if (bound <= 0) {
            throw new IllegalArgumentException("Bound must be positive");
        }
        long randomBits = Integer.toUnsignedLong(nextInt());
        long multipliedRandomBits = randomBits * bound;
        long fractionalPart = multipliedRandomBits & 4294967295L;
        if (fractionalPart < bound) {
            int unbiasedBucketsStartIndex = Integer.remainderUnsigned((bound ^ (-1)) + 1, bound);
            while (fractionalPart < unbiasedBucketsStartIndex) {
                long randomBits2 = Integer.toUnsignedLong(nextInt());
                multipliedRandomBits = randomBits2 * bound;
                fractionalPart = multipliedRandomBits & 4294967295L;
            }
        }
        long integerPart = multipliedRandomBits >> 32;
        return (int) integerPart;
    }

    @Override // net.minecraft.util.RandomSource
    public long nextLong() {
        return this.randomNumberGenerator.nextLong();
    }

    @Override // net.minecraft.util.RandomSource
    public boolean nextBoolean() {
        return (this.randomNumberGenerator.nextLong() & 1) != 0;
    }

    @Override // net.minecraft.util.RandomSource
    public float nextFloat() {
        return ((float) nextBits(24)) * 5.9604645E-8f;
    }

    @Override // net.minecraft.util.RandomSource
    public double nextDouble() {
        return nextBits(53) * 1.1102230246251565E-16d;
    }

    @Override // net.minecraft.util.RandomSource
    public double nextGaussian() {
        return this.gaussianSource.nextGaussian();
    }

    @Override // net.minecraft.util.RandomSource
    public void consumeCount(final int rounds) {
        for (int i = 0; i < rounds; i++) {
            this.randomNumberGenerator.nextLong();
        }
    }

    private long nextBits(final int bits) {
        return this.randomNumberGenerator.nextLong() >>> (64 - bits);
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/XoroshiroRandomSource$XoroshiroPositionalRandomFactory.class */
    public static class XoroshiroPositionalRandomFactory implements PositionalRandomFactory {
        private final long seedLo;
        private final long seedHi;

        public XoroshiroPositionalRandomFactory(final long seedLo, final long seedHi) {
            this.seedLo = seedLo;
            this.seedHi = seedHi;
        }

        @Override // net.minecraft.world.level.levelgen.PositionalRandomFactory
        public RandomSource at(final int x, final int y, final int z) {
            long positionalSeed = Mth.getSeed(x, y, z);
            long randomSeed = positionalSeed ^ this.seedLo;
            return new XoroshiroRandomSource(randomSeed, this.seedHi);
        }

        @Override // net.minecraft.world.level.levelgen.PositionalRandomFactory
        public RandomSource fromHashOf(final String name) {
            RandomSupport.Seed128bit seed = RandomSupport.seedFromHashOf(name);
            return new XoroshiroRandomSource(seed.xor(this.seedLo, this.seedHi));
        }

        @Override // net.minecraft.world.level.levelgen.PositionalRandomFactory
        public RandomSource fromSeed(final long seed) {
            return new XoroshiroRandomSource(seed ^ this.seedLo, seed ^ this.seedHi);
        }

        @Override // net.minecraft.world.level.levelgen.PositionalRandomFactory
        @VisibleForTesting
        public void parityConfigString(final StringBuilder sb) {
            sb.append("seedLo: ").append(this.seedLo).append(", seedHi: ").append(this.seedHi);
        }
    }
}
