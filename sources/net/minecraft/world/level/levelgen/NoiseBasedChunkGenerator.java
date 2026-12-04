package net.minecraft.world.level.levelgen;

import com.google.common.base.Suppliers;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Util;
import net.minecraft.util.context.ContextMap;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.Zone;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySamplerSet;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/NoiseBasedChunkGenerator.class */
public final class NoiseBasedChunkGenerator extends ChunkGenerator {
    public static final MapCodec<NoiseBasedChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> {
            return g.biomeSource;
        }), NoiseGeneratorSettings.CODEC.fieldOf("settings").forGetter(g2 -> {
            return g2.settings;
        })).apply(i, i.stable(NoiseBasedChunkGenerator::new));
    });
    private static final DecimalFormat DEBUG_DENSITY_FORMAT = new DecimalFormat("0.000", DecimalFormatSymbols.getInstance(Locale.ROOT));
    private final Holder<NoiseGeneratorSettings> settings;
    private final Supplier<Aquifer.FluidPicker> globalFluidPicker;

    public NoiseBasedChunkGenerator(final BiomeSource biomeSource, final Holder<NoiseGeneratorSettings> settings) {
        super(biomeSource);
        this.settings = settings;
        this.globalFluidPicker = Suppliers.memoize(() -> {
            return createFluidPicker((NoiseGeneratorSettings) settings.value());
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Aquifer.FluidPicker createFluidPicker(final NoiseGeneratorSettings settings) {
        Aquifer.FluidStatus lavaStatus = new Aquifer.FluidStatus(-54, Blocks.LAVA.defaultBlockState());
        int seaLevel = settings.seaLevel();
        Aquifer.FluidStatus seaStatus = new Aquifer.FluidStatus(seaLevel, settings.defaultFluid());
        Aquifer.FluidStatus emptyStatus = new Aquifer.FluidStatus(DimensionType.MIN_Y * 2, Blocks.AIR.defaultBlockState());
        return x, y, z -> {
            if (SharedConstants.DEBUG_DISABLE_FLUID_GENERATION) {
                return emptyStatus;
            }
            if (y < Math.min(-54, seaLevel)) {
                return lavaStatus;
            }
            return seaStatus;
        };
    }

    @Override // net.minecraft.world.level.chunk.ChunkGenerator
    protected NoiseBiomeResolver decorateBiomeResolver(final Blender blender, final ProtoChunk protoChunk, NoiseBiomeResolver noiseBiomeResolver) {
        return RetroGen.getBiomeResolver(blender.getBiomeResolver(noiseBiomeResolver), protoChunk);
    }

    private NoiseChunk createNoiseChunk(final RandomState randomState, final DensityVolume chunkVolume, final ContextMap chunkSamplerFields) {
        NoiseGeneratorSettings settings = this.settings.value();
        DensityFunction finalDensity = settings.noiseRouter().finalDensity();
        Aquifer.Config aquifers = settings.aquifers().orElse(null);
        return new NoiseChunk(randomState, chunkVolume, chunkSamplerFields, finalDensity, aquifers, this.globalFluidPicker.get());
    }

    private static DensityVolume chunkVolume(final ChunkAccess chunk, final NoiseSettings noiseSettings) {
        ChunkPos pos = chunk.getPos();
        return new DensityVolume(16, noiseSettings.height(), 16, pos.getMinBlockX(), noiseSettings.minY(), pos.getMinBlockZ());
    }

    private static ContextMap chunkSamplerFields(final ChunkAccess chunk, final Blender blender, final StructureManager structureManager, final DensityVolume volume) {
        ContextMap.Builder userFields = ContextMap.builder().set(Beardifier.CONTEXT_KEY, Beardifier.forStructuresInChunk(structureManager, chunk.getPos()));
        if (!blender.isEmpty()) {
            Blender.OutputBuffer blendBuffer = blender.blendOffsetAndFactor(volume);
            userFields.set(Blender.CONTEXT_KEY, blender).set(Blender.ALPHA_KEY, blendBuffer.createAlphaSampler()).set(Blender.OFFSET_KEY, blendBuffer.createOffsetSampler());
        }
        return userFields.build();
    }

    @Override // net.minecraft.world.level.chunk.ChunkGenerator
    public ChunkPos getOrigin(final RandomState randomState) {
        List<SpawnTargetPoint> spawnTarget = this.settings.value().spawnTarget();
        if (spawnTarget.isEmpty()) {
            return super.getOrigin(randomState);
        }
        SamplerContext samplerContext = SamplerContext.builder().enableCaches().build();
        return ChunkPos.containing(NoiseSpawnFinder.findSpawnPosition(spawnTarget, randomState.samplersWithContext(samplerContext)));
    }

    @Override // net.minecraft.world.level.chunk.ChunkGenerator
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    public Holder<NoiseGeneratorSettings> generatorSettings() {
        return this.settings;
    }

    public boolean stable(final ResourceKey<NoiseGeneratorSettings> expectedPreset) {
        return this.settings.is(expectedPreset);
    }

    @Override // net.minecraft.world.level.chunk.ChunkGenerator
    public void addDebugScreenInfo(final BiConsumer<String, String> addFact, final RandomState randomState, final BlockPos feetPos, final SamplerContext samplerContext) {
        List<NoiseGeneratorSettings.DebugFunctionEntry> functions = this.settings.value().debugFunctions().functions();
        if (functions.isEmpty()) {
            return;
        }
        DensitySamplerSet samplers = randomState.samplersWithContext(samplerContext);
        for (NoiseGeneratorSettings.DebugFunctionEntry entry : functions) {
            addFact.accept(entry.label(), DEBUG_DENSITY_FORMAT.format(samplers.sampleValue(entry.function(), feetPos.getX(), feetPos.getY(), feetPos.getZ())));
        }
    }

    @Override // net.minecraft.world.level.chunk.ChunkGenerator
    public NoiseColumn getBaseColumn(final int blockX, final int blockZ, final LevelHeightAccessor heightAccessor, final RandomState randomState) {
        NoiseSettings noiseSettings = this.settings.value().noiseSettings().clampToHeightAccessor(heightAccessor);
        if (noiseSettings.height() <= 0) {
            return new NoiseColumn(noiseSettings.minY(), 0);
        }
        DensityVolume volume = new DensityVolume(1, noiseSettings.height(), 1, blockX, noiseSettings.minY(), blockZ);
        NoiseChunk noiseChunk = createNoiseChunk(randomState, volume, ContextMap.EMPTY);
        try {
            NoiseColumn prepareColumn = noiseChunk.prepareColumn(0, 0);
            if (noiseChunk != null) {
                noiseChunk.close();
            }
            return prepareColumn;
        } catch (Throwable th) {
            if (noiseChunk != null) {
                try {
                    noiseChunk.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    private CarvingMask generateCarvingMask(final ChunkAccess chunk, final Blender blender, final RandomState randomState, final WorldGenRegion carverBiomeRegion, final NoiseBiomeResolver noiseBiomeResolver, final LevelHeightAccessor heightAccessor, final VerticalAnchor.Context verticalAnchorContext) {
        BiomeGenerationSettings sourceBiomeGenerationSettings;
        if (SharedConstants.DEBUG_DISABLE_CARVERS) {
            return null;
        }
        WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(RandomSupport.generateUniqueSeed()));
        ChunkPos pos = chunk.getPos();
        int protectedBlocksOnTop = chunk.isUpgrading() ? 0 : 7;
        int minY = Math.max(verticalAnchorContext.minY(), heightAccessor.getMinY()) + 1;
        int maxY = Math.min(verticalAnchorContext.maxY(), heightAccessor.getMaxY()) - protectedBlocksOnTop;
        CarvingMask mask = new CarvingMask(minY, maxY);
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                ChunkPos sourcePos = new ChunkPos(pos.x() + dx, pos.z() + dz);
                if (carverBiomeRegion != null) {
                    ChunkAccess carverCenterChunk = carverBiomeRegion.getChunk(sourcePos.x(), sourcePos.z());
                    sourceBiomeGenerationSettings = carverCenterChunk.carverBiome(() -> {
                        return getBiomeGenerationSettingsForCarver(noiseBiomeResolver, sourcePos);
                    });
                } else {
                    sourceBiomeGenerationSettings = getBiomeGenerationSettingsForCarver(noiseBiomeResolver, sourcePos);
                }
                Iterable<Holder<WorldCarver>> carvers = sourceBiomeGenerationSettings.getCarvers();
                int index = 0;
                for (Holder<WorldCarver> carverHolder : carvers) {
                    WorldCarver carver = carverHolder.value();
                    random.setLargeFeatureSeed(randomState.seed() + index, sourcePos.x(), sourcePos.z());
                    if (carver.isStartChunk(random)) {
                        carver.carve(verticalAnchorContext, random, chunk.getPos(), sourcePos, mask);
                    }
                    index++;
                }
            }
        }
        CarvingMask.Filter blenderFilter = blender.getCarvingFilter();
        if (blenderFilter != null) {
            mask.applyFilter(blenderFilter);
        }
        if (mask.isEmpty()) {
            return null;
        }
        return mask;
    }

    private BiomeGenerationSettings getBiomeGenerationSettingsForCarver(final NoiseBiomeResolver noiseBiomeResolver, final ChunkPos sourcePos) {
        int quartX = QuartPos.fromBlock(sourcePos.getMinBlockX());
        int quartZ = QuartPos.fromBlock(sourcePos.getMinBlockZ());
        return getBiomeGenerationSettings(noiseBiomeResolver.getNoiseBiome(quartX, 0, quartZ));
    }

    @Override // net.minecraft.world.level.chunk.ChunkGenerator
    public CompletableFuture<ChunkAccess> buildTerrain(final ChunkAccess chunk, final Blender blender, final RandomState randomState, final StructureManager structureManager, final WorldGenRegion carverBiomeRegion, final Set<Holder<Biome>> possibleBiomes) {
        NoiseSettings noiseSettings = this.settings.value().noiseSettings().clampToHeightAccessor(chunk.getHeightAccessorForGeneration());
        if (noiseSettings.height() <= 0 || SharedConstants.debugVoidTerrain(chunk.getPos())) {
            return CompletableFuture.completedFuture(chunk);
        }
        return CompletableFuture.supplyAsync(() -> {
            return buildTerrain(chunk, blender, randomState, structureManager, carverBiomeRegion, possibleBiomes, noiseSettings);
        }, Util.backgroundExecutor().forName("buildTerrain"));
    }

    private ChunkAccess buildTerrain(final ChunkAccess chunk, final Blender blender, final RandomState randomState, final StructureManager structureManager, final WorldGenRegion carverBiomeRegion, final Set<Holder<Biome>> possibleBiomes, final NoiseSettings noiseSettings) {
        ProfilerFiller profiler = Profiler.get();
        DensityVolume volume = chunkVolume(chunk, noiseSettings);
        ContextMap chunkSamplerFields = chunkSamplerFields(chunk, blender, structureManager, volume);
        NoiseChunk noiseChunk = createNoiseChunk(randomState, volume, chunkSamplerFields);
        try {
            Climate.Sampler noiseClimateSampler = this.settings.value().noiseRouter().createClimateSampler(noiseChunk.cachingSamplers());
            NoiseBiomeResolver noiseBiomeResolver = this.biomeSource.createResolver(noiseClimateSampler);
            Zone zone = profiler.zone("generateCarvingMask");
            CarvingMask carvingMask = generateCarvingMask(chunk, blender, randomState, carverBiomeRegion, noiseBiomeResolver, chunk.getHeightAccessorForGeneration(), randomState.verticalAnchors());
            if (zone != null) {
                zone.close();
            }
            ChunkTerrainBuilder terrainBuilder = new ChunkTerrainBuilder(randomState, noiseChunk.cachingSamplers(), noiseChunk.volumeWithBlocks(), this.settings.value().materialRule().value(), chunk, possibleBiomes);
            Zone zone2 = profiler.zone("fillChunk");
            terrainBuilder.fillChunk(chunk, noiseChunk, carvingMask);
            if (zone2 != null) {
                zone2.close();
            }
            if (noiseChunk != null) {
                noiseChunk.close();
            }
            return chunk;
        } catch (Throwable th) {
            if (noiseChunk != null) {
                try {
                    noiseChunk.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    @Override // net.minecraft.world.level.chunk.ChunkGenerator
    public int getGenDepth() {
        return this.settings.value().noiseSettings().height();
    }

    @Override // net.minecraft.world.level.chunk.ChunkGenerator
    public int getSeaLevel() {
        return this.settings.value().seaLevel();
    }

    @Override // net.minecraft.world.level.chunk.ChunkGenerator
    public int getMinY() {
        return this.settings.value().noiseSettings().minY();
    }

    @Override // net.minecraft.world.level.chunk.ChunkGenerator
    public void spawnOriginalMobs(final WorldGenRegion worldGenRegion) {
        if (this.settings.value().disableMobGeneration()) {
            return;
        }
        ChunkPos center = worldGenRegion.getCenter();
        BlockPos sourcePos = center.getWorldPosition().atY(worldGenRegion.getMaxY());
        WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(RandomSupport.generateUniqueSeed()));
        random.setDecorationSeed(worldGenRegion.getSeed(), center.getMinBlockX(), center.getMinBlockZ());
        NaturalSpawner.spawnMobsForChunkGeneration(worldGenRegion, sourcePos, center, random);
    }
}
