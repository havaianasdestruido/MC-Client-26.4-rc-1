package net.minecraft.world.level.levelgen.material;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.DoubleSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensitySamplerSet;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.material.MaterialRules;
import net.minecraft.world.level.levelgen.material.condition.ConditionEvaluator;
import net.minecraft.world.level.levelgen.synth.Noise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/material/MaterialRuleContext.class */
public final class MaterialRuleContext {
    private static final int HOW_FAR_BELOW_PRELIMINARY_SURFACE_LEVEL_TO_BUILD_SURFACE = 8;
    private final MaterialSystem system;
    private final RandomState randomState;
    private final DensityVolume expectedVolume;
    private final DensitySamplerSet densitySamplers;
    private final BiomeResolver biomeGetter;
    private final Set<Holder<Biome>> possibleBiomes;
    private final DensityVolume expectedVolume2d;
    private DensityBuffer preliminarySurfaceBuffer;
    private int blockX;
    private int blockZ;
    private int surfaceGradientX;
    private int surfaceGradientZ;
    private int surfaceDepth;
    private double surfaceSecondary;
    private int minSurfaceLevel;
    private Holder<Biome> biome;
    private int blockY;
    private int waterHeight;
    private int stoneDepthBelow;
    private int stoneDepthAbove;
    private final Map<DensityFunction, PrefillableDensityGetter> densityGetterCache = new HashMap();
    private final Map<ResourceKey<NormalNoise>, DoubleSupplier> noiseSamplers2d = new IdentityHashMap();
    private final Map<ResourceKey<NormalNoise>, DoubleSupplier> noiseSamplers3d = new IdentityHashMap();
    private long lastUpdateXZ = -9223372036854775807L;
    private long lastSurfaceDepth2Update = this.lastUpdateXZ - 1;
    private long lastMinSurfaceLevelUpdate = this.lastUpdateXZ - 1;
    private long lastUpdateY = -9223372036854775807L;
    private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

    public MaterialRuleContext(final MaterialSystem system, final RandomState randomState, final DensityVolume expectedVolume, final DensitySamplerSet densitySamplers, final BiomeResolver biomeGetter, final Set<Holder<Biome>> possibleBiomes) {
        this.system = system;
        this.randomState = randomState;
        this.expectedVolume = expectedVolume;
        this.densitySamplers = densitySamplers;
        this.biomeGetter = biomeGetter;
        this.possibleBiomes = possibleBiomes;
        this.expectedVolume2d = new DensityVolume(expectedVolume.sizeX(), 1, expectedVolume.sizeZ(), expectedVolume.minBlockX(), 0, expectedVolume.minBlockZ(), expectedVolume.stepBlockX(), 1, expectedVolume.stepBlockZ());
    }

    public void updateXZ(final int blockX, final int blockZ, final int surfaceGradientX, final int surfaceGradientZ) {
        this.lastUpdateXZ++;
        this.lastUpdateY++;
        this.blockX = blockX;
        this.blockZ = blockZ;
        this.surfaceGradientX = surfaceGradientX;
        this.surfaceGradientZ = surfaceGradientZ;
        this.surfaceDepth = this.system.getSurfaceDepth(blockX, blockZ);
    }

    public void updateY(final int stoneDepthAbove, final int stoneDepthBelow, final int waterHeight, final int blockY) {
        this.lastUpdateY++;
        this.biome = null;
        this.blockY = blockY;
        this.waterHeight = waterHeight;
        this.stoneDepthBelow = stoneDepthBelow;
        this.stoneDepthAbove = stoneDepthAbove;
    }

    public double getSurfaceSecondary() {
        if (this.lastSurfaceDepth2Update != this.lastUpdateXZ) {
            this.lastSurfaceDepth2Update = this.lastUpdateXZ;
            this.surfaceSecondary = this.system.getSurfaceSecondary(this.blockX, this.blockZ);
        }
        return this.surfaceSecondary;
    }

    public Holder<Biome> getBiome() {
        if (this.biome == null) {
            this.biome = this.biomeGetter.getBiome(this.blockX, this.blockY, this.blockZ);
        }
        return this.biome;
    }

    public int getSeaLevel() {
        return this.system.getSeaLevel();
    }

    public int getMinSurfaceLevel() {
        float preliminarySurfaceLevel;
        if (this.lastMinSurfaceLevelUpdate != this.lastUpdateXZ) {
            this.lastMinSurfaceLevelUpdate = this.lastUpdateXZ;
            int index = this.expectedVolume2d.indexOfBlock(this.blockX, 0, this.blockZ);
            if (index != -1) {
                if (this.preliminarySurfaceBuffer == null) {
                    this.preliminarySurfaceBuffer = DensityBuffer.createUnpooled(this.expectedVolume2d.size());
                    this.densitySamplers.get(this.system.preliminarySurfaceFunction()).sampleVolume(this.preliminarySurfaceBuffer, this.expectedVolume2d);
                }
                preliminarySurfaceLevel = this.preliminarySurfaceBuffer.get(index);
            } else {
                preliminarySurfaceLevel = this.densitySamplers.sampleValue(this.system.preliminarySurfaceFunction(), this.blockX, 0, this.blockZ);
            }
            this.minSurfaceLevel = (Mth.floor(preliminarySurfaceLevel) + this.surfaceDepth) - 8;
        }
        return this.minSurfaceLevel;
    }

    public DoubleSupplier getNoiseSampler(final ResourceKey<NormalNoise> noiseId, final boolean is3d) {
        if (is3d) {
            return this.noiseSamplers3d.computeIfAbsent(noiseId, this::createNoiseSampler3d);
        }
        return this.noiseSamplers2d.computeIfAbsent(noiseId, this::createNoiseSampler2d);
    }

    private DoubleSupplier createNoiseSampler2d(final ResourceKey<NormalNoise> noiseId) {
        final Noise noise = this.randomState.getOrCreateNoise(noiseId);
        return new DoubleSupplier(this) { // from class: net.minecraft.world.level.levelgen.material.MaterialRuleContext.1
            private long lastUpdateXZ;
            private double lastNoise;
            final /* synthetic */ MaterialRuleContext this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
                this.lastUpdateXZ = this.this$0.lastUpdateXZ - 1;
            }

            @Override // java.util.function.DoubleSupplier
            public double getAsDouble() {
                if (this.lastUpdateXZ != this.this$0.lastUpdateXZ) {
                    this.lastNoise = noise.get(this.this$0.blockX, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, this.this$0.blockZ);
                    this.lastUpdateXZ = this.this$0.lastUpdateXZ;
                }
                return this.lastNoise;
            }
        };
    }

    private DoubleSupplier createNoiseSampler3d(final ResourceKey<NormalNoise> noiseId) {
        final Noise noise = this.randomState.getOrCreateNoise(noiseId);
        return new DoubleSupplier(this) { // from class: net.minecraft.world.level.levelgen.material.MaterialRuleContext.2
            private long lastUpdateY;
            private double lastNoise;
            final /* synthetic */ MaterialRuleContext this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
                this.lastUpdateY = this.this$0.lastUpdateY - 1;
            }

            @Override // java.util.function.DoubleSupplier
            public double getAsDouble() {
                if (this.lastUpdateY != this.this$0.lastUpdateY) {
                    this.lastNoise = noise.get(this.this$0.blockX, this.this$0.blockY, this.this$0.blockZ);
                    this.lastUpdateY = this.this$0.lastUpdateY;
                }
                return this.lastNoise;
            }
        };
    }

    public PositionalRandomFactory getOrCreateRandomFactory(final Identifier name) {
        return this.randomState.getOrCreateRandomFactory(name);
    }

    public MaterialRules.DensityGetter getDensitiesInChunk(final DensityFunction function, final boolean prefill) {
        PrefillableDensityGetter densities = this.densityGetterCache.computeIfAbsent(function, f -> {
            boolean is2d = (f.domainAxes() & 2) == 0;
            DensitySampler.Bound sampler = this.densitySamplers.get(f);
            return new PrefillableDensityGetter(this, sampler, is2d, is2d ? this.expectedVolume2d : this.expectedVolume);
        });
        if (prefill) {
            densities.prefillIfNeeded();
        }
        return densities;
    }

    public Set<Holder<Biome>> possibleBiomes() {
        return this.possibleBiomes;
    }

    public int stoneDepthAbove() {
        return this.stoneDepthAbove;
    }

    public int stoneDepthBelow() {
        return this.stoneDepthBelow;
    }

    public int surfaceDepth() {
        return this.surfaceDepth;
    }

    public int waterHeight() {
        return this.waterHeight;
    }

    public int blockX() {
        return this.blockX;
    }

    public int blockY() {
        return this.blockY;
    }

    public int blockZ() {
        return this.blockZ;
    }

    public BlockPos blockPos() {
        return this.pos.set(this.blockX, this.blockY, this.blockZ);
    }

    public int surfaceGradientX() {
        return this.surfaceGradientX;
    }

    public int surfaceGradientZ() {
        return this.surfaceGradientZ;
    }

    public int resolveAnchorY(final VerticalAnchor anchor) {
        return anchor.resolveY(this.randomState.verticalAnchors());
    }

    public BlockState getBand(final int x, final int y, final int z) {
        return this.system.getBand(x, y, z);
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/material/MaterialRuleContext$LazyXZCondition.class */
    public static abstract class LazyXZCondition implements ConditionEvaluator {
        protected final MaterialRuleContext context;
        private long lastUpdate;
        private Boolean result;

        protected abstract boolean compute();

        /* JADX INFO: Access modifiers changed from: protected */
        public LazyXZCondition(final MaterialRuleContext context) {
            this.context = context;
            this.lastUpdate = context.lastUpdateXZ - 1;
        }

        @Override // net.minecraft.world.level.levelgen.material.condition.ConditionEvaluator
        public boolean test() {
            long lastContextUpdate = this.context.lastUpdateXZ;
            if (lastContextUpdate == this.lastUpdate) {
                if (this.result == null) {
                    throw new IllegalStateException("Update triggered but the result is null");
                }
                return this.result.booleanValue();
            }
            this.lastUpdate = lastContextUpdate;
            this.result = Boolean.valueOf(compute());
            return this.result.booleanValue();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/material/MaterialRuleContext$LazyYCondition.class */
    public static abstract class LazyYCondition implements ConditionEvaluator {
        protected final MaterialRuleContext context;
        private long lastUpdate;
        private Boolean result;

        protected abstract boolean compute();

        /* JADX INFO: Access modifiers changed from: protected */
        public LazyYCondition(final MaterialRuleContext context) {
            this.context = context;
            this.lastUpdate = context.lastUpdateY - 1;
        }

        @Override // net.minecraft.world.level.levelgen.material.condition.ConditionEvaluator
        public boolean test() {
            long lastContextUpdate = this.context.lastUpdateY;
            if (lastContextUpdate == this.lastUpdate) {
                if (this.result == null) {
                    throw new IllegalStateException("Update triggered but the result is null");
                }
                return this.result.booleanValue();
            }
            this.lastUpdate = lastContextUpdate;
            this.result = Boolean.valueOf(compute());
            return this.result.booleanValue();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/material/MaterialRuleContext$PrefillableDensityGetter.class */
    private class PrefillableDensityGetter implements MaterialRules.DensityGetter {
        private final DensitySampler.Bound sampler;
        private final boolean is2d;
        private final DensityVolume prefillVolume;
        private DensityBuffer prefillBuffer;
        private long lastUpdate;
        private float lastValue;
        final /* synthetic */ MaterialRuleContext this$0;

        private PrefillableDensityGetter(final MaterialRuleContext this$0, final DensitySampler.Bound sampler, final boolean is2d, final DensityVolume prefillVolume) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.sampler = sampler;
            this.is2d = is2d;
            this.prefillVolume = prefillVolume;
            this.lastUpdate = is2d ? this$0.lastUpdateXZ : this$0.lastUpdateY;
        }

        public void prefillIfNeeded() {
            if (this.prefillBuffer == null) {
                this.prefillBuffer = DensityBuffer.createUnpooled(this.prefillVolume.size());
                this.sampler.sampleVolume(this.prefillBuffer, this.prefillVolume);
            }
        }

        @Override // net.minecraft.world.level.levelgen.material.MaterialRules.DensityGetter
        public float get() {
            if (this.prefillBuffer != null) {
                int blockY = this.is2d ? 0 : this.this$0.blockY;
                int index = this.prefillVolume.indexOfBlock(this.this$0.blockX, blockY, this.this$0.blockZ);
                if (index != -1) {
                    return this.prefillBuffer.get(index);
                }
            }
            long newUpdate = this.is2d ? this.this$0.lastUpdateXZ : this.this$0.lastUpdateY;
            if (newUpdate != this.lastUpdate) {
                this.lastUpdate = newUpdate;
                this.lastValue = this.sampler.sampleValue(this.this$0.blockX, this.this$0.blockY, this.this$0.blockZ);
            }
            return this.lastValue;
        }
    }
}
