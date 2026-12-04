package net.minecraft.world.level.levelgen;

import com.google.common.annotations.VisibleForTesting;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.densityfunction.DensityBufferPool;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunctionCompiler;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensitySamplerSet;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.densityfunction.op.upscale.Upscaler;
import net.minecraft.world.level.levelgen.material.MaterialSystem;
import net.minecraft.world.level.levelgen.synth.BlendedNoise;
import net.minecraft.world.level.levelgen.synth.Noise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/RandomState.class */
public final class RandomState {
    private static final int MAX_BUFFER_POOLS = 16;
    private static final int MAX_BUFFER_AGE_TICKS = 20;
    private final long seed;
    private final PositionalRandomFactory random;
    private final HolderGetter<NormalNoise> noises;
    private final NoiseRouter router;
    private final VerticalAnchor.Context verticalAnchors;
    private final MaterialSystem materialSystem;
    private final Map<ResourceKey<NormalNoise>, Noise> noiseInstances;
    private final Map<Identifier, PositionalRandomFactory> positionalRandoms;
    private final DensityFunctionCompiler densityFunctionCompiler;
    private final ReentrantLock densityBufferPoolLock = new ReentrantLock();
    private final List<DensityBufferPool> densityBufferPools = new ArrayList(16);

    @VisibleForTesting
    public static RandomState createForTesting(final HolderGetter<NormalNoise> noises, final long seed, final NoiseGeneratorSettings generatorSettings) {
        NoiseSettings noiseSettings = generatorSettings.noiseSettings();
        VerticalAnchor.Context verticalAnchors = new VerticalAnchor.Context(noiseSettings.minY(), noiseSettings.height(), generatorSettings.seaLevel());
        return new RandomState(noises, seed, generatorSettings.useLegacyRandomSource(), generatorSettings.noiseRouter(), verticalAnchors);
    }

    public static RandomState createForGenerator(final HolderGetter<NormalNoise> noises, final long seed, final ChunkGenerator generator, final LevelHeightAccessor heightAccessor) {
        VerticalAnchor.Context verticalAnchors = VerticalAnchor.Context.from(generator, heightAccessor);
        if (generator instanceof NoiseBasedChunkGenerator) {
            NoiseBasedChunkGenerator noiseGenerator = (NoiseBasedChunkGenerator) generator;
            NoiseGeneratorSettings settings = noiseGenerator.generatorSettings().value();
            return new RandomState(noises, seed, settings.useLegacyRandomSource(), settings.noiseRouter(), verticalAnchors);
        }
        return new RandomState(noises, seed, false, NoiseRouterData.none(), verticalAnchors);
    }

    public RandomState(final HolderGetter<NormalNoise> noises, final long seed, final boolean useLegacyRandom, final NoiseRouter router, final VerticalAnchor.Context verticalAnchors) {
        WorldgenRandom.Algorithm randomAlgorithm = useLegacyRandom ? WorldgenRandom.Algorithm.LEGACY : WorldgenRandom.Algorithm.XOROSHIRO;
        this.seed = seed;
        this.random = randomAlgorithm.newInstance(seed).forkPositional();
        this.noises = noises;
        this.router = router;
        this.verticalAnchors = verticalAnchors;
        this.noiseInstances = new ConcurrentHashMap();
        this.positionalRandoms = new ConcurrentHashMap();
        this.materialSystem = new MaterialSystem(this, verticalAnchors.seaLevel(), router.chunkSurfaceLevel(), this.random);
        this.densityFunctionCompiler = new DensityFunctionCompiler(new DensityFunction.CompileContext(this) { // from class: net.minecraft.world.level.levelgen.RandomState.1
            private final Upscaler.Cache upscalerCache;
            final /* synthetic */ RandomState this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
                this.upscalerCache = new Upscaler.Cache();
            }

            private RandomSource newLegacyInstance(final long seedOffset) {
                return new LegacyRandomSource(seed + seedOffset);
            }

            @Override // net.minecraft.world.level.levelgen.densityfunction.DensityFunction.CompileContext
            public Noise createNoiseSampler(final Holder<NormalNoise> parameters) {
                if (parameters.is(Noises.TEMPERATURE_NETHER)) {
                    return parameters.value().createForLegacyNetherBiome(newLegacyInstance(0L));
                }
                if (parameters.is(Noises.VEGETATION_NETHER)) {
                    return parameters.value().createForLegacyNetherBiome(newLegacyInstance(1L));
                }
                return this.this$0.getOrCreateNoise((ResourceKey) parameters.unwrapKey().orElseThrow());
            }

            @Override // net.minecraft.world.level.levelgen.densityfunction.DensityFunction.CompileContext
            public RandomSource createRandom(final Identifier seed2) {
                if (useLegacyRandom && seed2.equals(BlendedNoise.NOISE_SEED)) {
                    return newLegacyInstance(0L);
                }
                return this.this$0.random.fromHashOf(seed2);
            }

            @Override // net.minecraft.world.level.levelgen.densityfunction.DensityFunction.CompileContext
            public RandomSource createEndIslandRandom() {
                return new LegacyRandomSource(seed);
            }

            @Override // net.minecraft.world.level.levelgen.densityfunction.DensityFunction.CompileContext
            public Upscaler.Cache upscalerCache() {
                return this.upscalerCache;
            }

            @Override // net.minecraft.world.level.levelgen.densityfunction.DensityFunction.CompileContext
            public VerticalAnchor.Context verticalAnchors() {
                return verticalAnchors;
            }
        });
    }

    public DensitySamplerSet samplersWithContext(final SamplerContext context) {
        return new DensitySamplerSet(this) { // from class: net.minecraft.world.level.levelgen.RandomState.2
            final /* synthetic */ RandomState this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.level.levelgen.densityfunction.DensitySamplerSet
            public DensitySampler.Bound get(final DensityFunction function) {
                return this.this$0.getSampler(function).bind(context);
            }

            @Override // net.minecraft.world.level.levelgen.densityfunction.DensitySamplerSet
            public float sampleValue(final DensityFunction function, final int blockX, final int blockY, final int blockZ) {
                return this.this$0.getSampler(function).sampleValue(context, blockX, blockY, blockZ);
            }
        };
    }

    public Climate.Sampler createClimateSampler(final SamplerContext context) {
        return this.router.createClimateSampler(samplersWithContext(context));
    }

    public Noise getOrCreateNoise(final ResourceKey<NormalNoise> noise) {
        return this.noiseInstances.computeIfAbsent(noise, key -> {
            return Noises.instantiate(this.noises, this.random, noise);
        });
    }

    public PositionalRandomFactory getOrCreateRandomFactory(final Identifier name) {
        return this.positionalRandoms.computeIfAbsent(name, key -> {
            return this.random.fromHashOf(name).forkPositional();
        });
    }

    public MaterialSystem materialSystem() {
        return this.materialSystem;
    }

    public DensitySampler getSampler(final DensityFunction function) {
        return this.densityFunctionCompiler.getSampler(function);
    }

    @VisibleForDebug
    public float sampleBlockValueUncached(final DensityFunction function, final int x, final int y, final int z) {
        return getSampler(function).sampleValue(SamplerContext.EMPTY_UNCACHED, x, y, z);
    }

    public DensityBufferPool acquireDensityBufferPool() {
        this.densityBufferPoolLock.lock();
        try {
            if (this.densityBufferPools.isEmpty()) {
                return new DensityBufferPool(20);
            }
            return (DensityBufferPool) this.densityBufferPools.removeLast();
        } finally {
            this.densityBufferPoolLock.unlock();
        }
    }

    public void releaseDensityBufferPool(final DensityBufferPool pool) {
        this.densityBufferPoolLock.lock();
        try {
            if (this.densityBufferPools.size() < 16) {
                this.densityBufferPools.add(pool);
            }
        } finally {
            this.densityBufferPoolLock.unlock();
        }
    }

    public void garbageCollect() {
        this.densityBufferPoolLock.lock();
        try {
            this.densityBufferPools.removeIf(pool -> {
                pool.garbageCollect();
                return pool.isEmpty();
            });
        } finally {
            this.densityBufferPoolLock.unlock();
        }
    }

    @Deprecated
    public long seed() {
        return this.seed;
    }

    public VerticalAnchor.Context verticalAnchors() {
        return this.verticalAnchors;
    }
}
