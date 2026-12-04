package net.minecraft.world.level.chunk;

import com.google.common.base.Suppliers;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Util;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.CachedChunkBiomeResolver;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.FeatureSorter;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.RandomSupport;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.densityfunction.DensityBufferPool;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.feature.FeatureCountTracker;
import net.minecraft.world.level.levelgen.placement.FeaturePlacer;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureSpawnOverride;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.apache.commons.lang3.mutable.MutableBoolean;

/* loaded from: client (1).jar:net/minecraft/world/level/chunk/ChunkGenerator.class */
public abstract class ChunkGenerator {
    public static final Codec<ChunkGenerator> CODEC = BuiltInRegistries.CHUNK_GENERATOR.byNameCodec().dispatchStable((v0) -> {
        return v0.codec();
    }, Function.identity());
    protected final BiomeSource biomeSource;
    private final Supplier<List<FeatureSorter.StepFeatureData>> featuresPerStep;
    private final Function<Holder<Biome>, BiomeGenerationSettings> generationSettingsGetter;

    protected abstract MapCodec<? extends ChunkGenerator> codec();

    public abstract void spawnOriginalMobs(WorldGenRegion worldGenRegion);

    public abstract int getGenDepth();

    public abstract CompletableFuture<ChunkAccess> buildTerrain(ChunkAccess chunk, Blender blender, RandomState randomState, StructureManager structureManager, WorldGenRegion carverBiomeRegion, Set<Holder<Biome>> possibleBiomes);

    public abstract int getSeaLevel();

    public abstract int getMinY();

    public abstract NoiseColumn getBaseColumn(final int x, final int z, final LevelHeightAccessor heightAccessor, final RandomState randomState);

    public abstract void addDebugScreenInfo(final BiConsumer<String, String> addFact, final RandomState randomState, final BlockPos feetPos, final SamplerContext samplerContext);

    public ChunkGenerator(final BiomeSource biomeSource) {
        this(biomeSource, biome -> {
            return ((Biome) biome.value()).getGenerationSettings();
        });
    }

    public ChunkGenerator(final BiomeSource biomeSource, final Function<Holder<Biome>, BiomeGenerationSettings> generationSettingsGetter) {
        this.biomeSource = biomeSource;
        this.generationSettingsGetter = generationSettingsGetter;
        this.featuresPerStep = Suppliers.memoize(() -> {
            return FeatureSorter.buildFeaturesPerStep(List.copyOf(biomeSource.possibleBiomes()), b -> {
                return ((BiomeGenerationSettings) generationSettingsGetter.apply(b)).features();
            }, true);
        });
    }

    public void validate() {
        this.featuresPerStep.get();
    }

    public ChunkPos getOrigin(final RandomState randomState) {
        return ChunkPos.ZERO;
    }

    public ChunkGeneratorStructureState createState(final HolderLookup<StructureSet> structureSets, final RandomState randomState, final long legacyLevelSeed) {
        return ChunkGeneratorStructureState.createForNormal(randomState, legacyLevelSeed, getOrigin(randomState), this.biomeSource, structureSets);
    }

    public Optional<Identifier> getTypeNameForDataFixer() {
        return BuiltInRegistries.CHUNK_GENERATOR.getResourceKey(codec()).map((v0) -> {
            return v0.identifier();
        });
    }

    public CompletableFuture<ChunkAccess> createNoiseBiomes(final RandomState randomState, final Blender blender, final ProtoChunk protoChunk, final PalettedContainerFactory containerFactory) {
        return CompletableFuture.supplyAsync(() -> {
            doCreateNoiseBiomes(blender, randomState, protoChunk, containerFactory);
            return protoChunk;
        }, Util.backgroundExecutor().forName("createNoiseBiomes"));
    }

    private void doCreateNoiseBiomes(final Blender blender, final RandomState randomState, final ProtoChunk protoChunk, final PalettedContainerFactory containerFactory) {
        DensityBufferPool bufferPool = randomState.acquireDensityBufferPool();
        SamplerContext samplerContext = SamplerContext.builder().enableCaches().useBufferArena(bufferPool).build();
        try {
            Climate.Sampler climateSampler = randomState.createClimateSampler(samplerContext);
            ChunkPos pos = protoChunk.getPos();
            NoiseBiomeResolver noiseBiomeResolver = this.biomeSource.createResolverForChunk(climateSampler, QuartPos.fromBlock(pos.getMinBlockX()), QuartPos.fromBlock(protoChunk.getMinY()), QuartPos.fromBlock(pos.getMinBlockZ()), QuartPos.fromBlock(16), QuartPos.fromBlock(protoChunk.getHeight()), QuartPos.fromBlock(16));
            protoChunk.fillNoiseBiomesFromNoise(containerFactory, decorateBiomeResolver(blender, protoChunk, noiseBiomeResolver));
            samplerContext.clearCaches();
            randomState.releaseDensityBufferPool(bufferPool);
        } catch (Throwable th) {
            samplerContext.clearCaches();
            randomState.releaseDensityBufferPool(bufferPool);
            throw th;
        }
    }

    protected NoiseBiomeResolver decorateBiomeResolver(final Blender blender, final ProtoChunk protoChunk, final NoiseBiomeResolver biomeResolver) {
        return biomeResolver;
    }

    public CompletableFuture<ChunkAccess> createBiomes(final NoiseBiomeResolver noiseBiomeResolver, final RandomState randomState, final ChunkAccess protoChunk) {
        return CompletableFuture.supplyAsync(() -> {
            protoChunk.fillBiomes(new CachedChunkBiomeResolver(protoChunk, noiseBiomeResolver, BiomeManager.obfuscateSeed(randomState.seed())));
            return protoChunk;
        }, Util.backgroundExecutor().forName("createBiomes"));
    }

    public Pair<BlockPos, Holder<Structure>> findNearestMapStructure(final ServerLevel level, final HolderSet<Structure> wantedStructures, final BlockPos pos, final int maxSearchRadius, final boolean createReference) {
        if (SharedConstants.DEBUG_DISABLE_FEATURES || !level.getServer().getWorldGenSettings().options().generateStructures()) {
            return null;
        }
        ChunkGeneratorStructureState generatorState = level.getChunkSource().getGeneratorState();
        Object2ObjectArrayMap object2ObjectArrayMap = new Object2ObjectArrayMap();
        Iterator<Structure> it = wantedStructures.iterator();
        while (it.hasNext()) {
            Holder<Structure> structure = (Holder) it.next();
            for (StructurePlacement placement : generatorState.getPlacementsForStructure(structure)) {
                ((Set) object2ObjectArrayMap.computeIfAbsent(placement, p -> {
                    return new ObjectArraySet();
                })).add(structure);
            }
        }
        if (object2ObjectArrayMap.isEmpty()) {
            return null;
        }
        Pair<BlockPos, Holder<Structure>> nearest = null;
        double distanceSqr = Double.MAX_VALUE;
        StructureManager structureManager = level.structureManager();
        List<Map.Entry<StructurePlacement, Set<Holder<Structure>>>> randomSpreadEntries = new ArrayList<>(object2ObjectArrayMap.size());
        for (Map.Entry<StructurePlacement, Set<Holder<Structure>>> entry : object2ObjectArrayMap.entrySet()) {
            StructurePlacement placement2 = entry.getKey();
            if (placement2 instanceof ConcentricRingsStructurePlacement) {
                ConcentricRingsStructurePlacement rings = (ConcentricRingsStructurePlacement) placement2;
                Pair<BlockPos, Holder<Structure>> generating = getNearestGeneratedStructure(entry.getValue(), level, structureManager, pos, createReference, rings);
                if (generating != null) {
                    double newDistanceSqr = pos.distSqr((BlockPos) generating.getFirst());
                    if (newDistanceSqr < distanceSqr) {
                        distanceSqr = newDistanceSqr;
                        nearest = generating;
                    }
                }
            } else if (placement2 instanceof RandomSpreadStructurePlacement) {
                randomSpreadEntries.add(entry);
            }
        }
        if (!randomSpreadEntries.isEmpty()) {
            int chunkOriginX = SectionPos.blockToSectionCoord(pos.getX());
            int chunkOriginZ = SectionPos.blockToSectionCoord(pos.getZ());
            for (int radius = 0; radius <= maxSearchRadius; radius++) {
                boolean foundSomething = false;
                for (Map.Entry<StructurePlacement, Set<Holder<Structure>>> entry2 : randomSpreadEntries) {
                    RandomSpreadStructurePlacement randomPlacement = (RandomSpreadStructurePlacement) entry2.getKey();
                    Pair<BlockPos, Holder<Structure>> structurePos = getNearestGeneratedStructure(entry2.getValue(), level, structureManager, chunkOriginX, chunkOriginZ, radius, createReference, generatorState.getLevelSeed(), randomPlacement);
                    if (structurePos != null) {
                        foundSomething = true;
                        double newDistanceSqr2 = pos.distSqr((Vec3i) structurePos.getFirst());
                        if (newDistanceSqr2 < distanceSqr) {
                            distanceSqr = newDistanceSqr2;
                            nearest = structurePos;
                        }
                    }
                }
                if (foundSomething) {
                    return nearest;
                }
            }
        }
        return nearest;
    }

    private Pair<BlockPos, Holder<Structure>> getNearestGeneratedStructure(final Set<Holder<Structure>> structures, final ServerLevel level, final StructureManager structureManager, final BlockPos pos, final boolean createReference, final ConcentricRingsStructurePlacement rings) {
        Pair<BlockPos, Holder<Structure>> generating;
        List<ChunkPos> positions = level.getChunkSource().getGeneratorState().getRingPositionsFor(rings);
        if (positions == null) {
            throw new IllegalStateException("Somehow tried to find structures for a placement that doesn't exist");
        }
        Pair<BlockPos, Holder<Structure>> closestPos = null;
        double closest = Double.MAX_VALUE;
        BlockPos.MutableBlockPos structurePos = new BlockPos.MutableBlockPos();
        for (ChunkPos chunkPos : positions) {
            structurePos.set(SectionPos.sectionToBlockCoord(chunkPos.x(), 8), 32, SectionPos.sectionToBlockCoord(chunkPos.z(), 8));
            double distSqr = structurePos.distSqr(pos);
            boolean isClosest = closestPos == null || distSqr < closest;
            if (isClosest && (generating = getStructureGeneratingAt(structures, level, structureManager, createReference, rings, chunkPos)) != null) {
                closestPos = generating;
                closest = distSqr;
            }
        }
        return closestPos;
    }

    private static Pair<BlockPos, Holder<Structure>> getNearestGeneratedStructure(final Set<Holder<Structure>> structures, final LevelReader level, final StructureManager structureManager, final int chunkOriginX, final int chunkOriginZ, final int radius, final boolean createReference, final long seed, final RandomSpreadStructurePlacement config) {
        int spacing = config.spacing();
        int x = -radius;
        while (x <= radius) {
            boolean xEdge = x == (-radius) || x == radius;
            int z = -radius;
            while (z <= radius) {
                boolean zEdge = z == (-radius) || z == radius;
                if (xEdge || zEdge) {
                    int sectorX = chunkOriginX + (spacing * x);
                    int sectorZ = chunkOriginZ + (spacing * z);
                    ChunkPos chunkTarget = config.getPotentialStructureChunk(seed, sectorX, sectorZ);
                    Pair<BlockPos, Holder<Structure>> generating = getStructureGeneratingAt(structures, level, structureManager, createReference, config, chunkTarget);
                    if (generating != null) {
                        return generating;
                    }
                }
                z++;
            }
            x++;
        }
        return null;
    }

    private static Pair<BlockPos, Holder<Structure>> getStructureGeneratingAt(final Set<Holder<Structure>> structures, final LevelReader level, final StructureManager structureManager, final boolean createReference, final StructurePlacement config, final ChunkPos chunkTarget) {
        for (Holder<Structure> structure : structures) {
            StructureCheckResult fastCheckResult = structureManager.checkStructurePresence(chunkTarget, structure.value(), config, createReference);
            if (fastCheckResult != StructureCheckResult.START_NOT_PRESENT) {
                if (!createReference && fastCheckResult == StructureCheckResult.START_PRESENT) {
                    return Pair.of(config.getLocatePos(chunkTarget), structure);
                }
                ChunkAccess chunk = level.getChunk(chunkTarget.x(), chunkTarget.z(), ChunkStatus.STRUCTURE_STARTS);
                StructureStart start = structureManager.getStartForStructure(structure.value(), chunk);
                if (start != null && (!createReference || tryAddReference(structureManager, start))) {
                    return Pair.of(config.getLocatePos(start.getChunkPos()), structure);
                }
            }
        }
        return null;
    }

    private static boolean tryAddReference(final StructureManager manager, final StructureStart start) {
        if (start.canBeReferenced()) {
            manager.addReference(start);
            return true;
        }
        return false;
    }

    public void applyBiomeDecoration(final WorldGenLevel level, final ChunkAccess chunk, final StructureManager structureManager) {
        ChunkPos centerPos = chunk.getPos();
        if (SharedConstants.debugVoidTerrain(centerPos)) {
            return;
        }
        SectionPos sectionPos = SectionPos.of(centerPos, level.getMinSectionY());
        BlockPos origin = sectionPos.origin();
        Registry<Structure> structuresRegistry = level.registryAccess().lookupOrThrow((ResourceKey) Registries.STRUCTURE);
        Map<Integer, List<Structure>> structuresByStep = (Map) structuresRegistry.stream().collect(Collectors.groupingBy(structure -> {
            return Integer.valueOf(structure.step().ordinal());
        }));
        List<FeatureSorter.StepFeatureData> featureList = this.featuresPerStep.get();
        WorldgenRandom random = new WorldgenRandom(new XoroshiroRandomSource(RandomSupport.generateUniqueSeed()));
        long decorationSeed = random.setDecorationSeed(level.getSeed(), origin.getX(), origin.getZ());
        ObjectArraySet<Holder<Biome>> objectArraySet = new ObjectArraySet();
        ChunkPos.rangeClosed(sectionPos.chunk(), 1).forEach(chunkPos -> {
            ChunkAccess chunkInRange = level.getChunk(chunkPos.x(), chunkPos.z());
            chunkInRange.collectBiomesInPalette(objectArraySet);
        });
        objectArraySet.retainAll(this.biomeSource.possibleBiomes());
        int featureStepCount = featureList.size();
        FeaturePlacer placer = new FeaturePlacer(level, this);
        try {
            Registry<PlacedFeature> featureRegistry = level.registryAccess().lookupOrThrow((ResourceKey) Registries.PLACED_FEATURE);
            int generationSteps = Math.max(GenerationStep.Decoration.values().length, featureStepCount);
            for (int stepIndex = 0; stepIndex < generationSteps; stepIndex++) {
                int index = 0;
                if (structureManager.shouldGenerateStructures()) {
                    List<Structure> structures = structuresByStep.getOrDefault(Integer.valueOf(stepIndex), Collections.emptyList());
                    for (Structure structure2 : structures) {
                        random.setFeatureSeed(decorationSeed, index, stepIndex);
                        Supplier<String> currentlyGenerating = () -> {
                            Optional map = structuresRegistry.getResourceKey(structure2).map((v0) -> {
                                return v0.toString();
                            });
                            Objects.requireNonNull(structure2);
                            return (String) map.orElseGet(this::toString);
                        };
                        try {
                            level.setCurrentlyGenerating(currentlyGenerating);
                            structureManager.startsForStructure(sectionPos.x(), sectionPos.z(), structure2).forEach(start -> {
                                start.placeInChunk(level, structureManager, this, random, getWritableArea(chunk), centerPos);
                            });
                            index++;
                        } catch (Exception e) {
                            CrashReport report = CrashReport.forThrowable(e, "Feature placement");
                            CrashReportCategory addCategory = report.addCategory("Feature");
                            Objects.requireNonNull(currentlyGenerating);
                            addCategory.setDetail("Description", this::get);
                            throw new ReportedException(report);
                        }
                    }
                }
                if (stepIndex < featureStepCount) {
                    IntArraySet intArraySet = new IntArraySet();
                    for (Holder<Biome> biome : objectArraySet) {
                        List<HolderSet<PlacedFeature>> featuresInBiome = this.generationSettingsGetter.apply(biome).features();
                        if (stepIndex < featuresInBiome.size()) {
                            HolderSet<PlacedFeature> featuresInBiomeThisStep = featuresInBiome.get(stepIndex);
                            FeatureSorter.StepFeatureData stepFeatureData = featureList.get(stepIndex);
                            featuresInBiomeThisStep.stream().map((v0) -> {
                                return v0.value();
                            }).forEach(feature -> {
                                intArraySet.add(stepFeatureData.indexMapping().applyAsInt(feature));
                            });
                        }
                    }
                    int numberOfFeaturesInStep = intArraySet.size();
                    int[] indexArray = intArraySet.toIntArray();
                    Arrays.sort(indexArray);
                    FeatureSorter.StepFeatureData stepFeatureData2 = featureList.get(stepIndex);
                    for (int featureIndex = 0; featureIndex < numberOfFeaturesInStep; featureIndex++) {
                        int globalIndexOfFeature = indexArray[featureIndex];
                        PlacedFeature feature2 = stepFeatureData2.features().get(globalIndexOfFeature);
                        Supplier<String> currentlyGenerating2 = () -> {
                            Optional map = featureRegistry.getResourceKey(feature2).map((v0) -> {
                                return v0.toString();
                            });
                            Objects.requireNonNull(feature2);
                            return (String) map.orElseGet(this::toString);
                        };
                        random.setFeatureSeed(decorationSeed, globalIndexOfFeature, stepIndex);
                        try {
                            level.setCurrentlyGenerating(currentlyGenerating2);
                            placer.placeWithBiomeCheck(feature2, random, origin);
                        } catch (Exception e2) {
                            CrashReport report2 = CrashReport.forThrowable(e2, "Feature placement");
                            CrashReportCategory addCategory2 = report2.addCategory("Feature");
                            Objects.requireNonNull(currentlyGenerating2);
                            addCategory2.setDetail("Description", this::get);
                            throw new ReportedException(report2);
                        }
                    }
                    continue;
                }
            }
            level.setCurrentlyGenerating(null);
            if (SharedConstants.DEBUG_FEATURE_COUNT) {
                FeatureCountTracker.chunkDecorated(level.getLevel());
            }
        } catch (Exception e3) {
            CrashReport report3 = CrashReport.forThrowable(e3, "Biome decoration");
            report3.addCategory("Generation").setDetail("CenterX", Integer.valueOf(centerPos.x())).setDetail("CenterZ", Integer.valueOf(centerPos.z())).setDetail("Decoration Seed", Long.valueOf(decorationSeed));
            throw new ReportedException(report3);
        }
    }

    private static BoundingBox getWritableArea(final ChunkAccess chunk) {
        ChunkPos chunkPos = chunk.getPos();
        int targetBlockX = chunkPos.getMinBlockX();
        int targetBlockZ = chunkPos.getMinBlockZ();
        LevelHeightAccessor heightAccessor = chunk.getHeightAccessorForGeneration();
        int minY = heightAccessor.getMinY() + 1;
        int maxY = heightAccessor.getMaxY();
        return new BoundingBox(targetBlockX, minY, targetBlockZ, targetBlockX + 15, maxY, targetBlockZ + 15);
    }

    public int getSpawnHeight(final LevelHeightAccessor heightAccessor) {
        return 64;
    }

    public BiomeSource getBiomeSource() {
        return this.biomeSource;
    }

    public WeightedList<MobSpawnSettings.SpawnerData> getMobsAt(final Level level, final StructureManager structureManager, final MobCategory mobCategory, final BlockPos pos) {
        Predicate<StructureStart> predicate;
        Map<Structure, LongSet> structures = structureManager.getAllStructuresAt(pos);
        for (Map.Entry<Structure, LongSet> entry : structures.entrySet()) {
            Structure structure = entry.getKey();
            StructureSpawnOverride override = structure.spawnOverrides().get(mobCategory);
            if (override != null) {
                MutableBoolean inOverrideBox = new MutableBoolean(false);
                if (override.boundingBox() == StructureSpawnOverride.BoundingBoxType.PIECE) {
                    predicate = start -> {
                        return structureManager.structureHasPieceAt(pos, start);
                    };
                } else {
                    predicate = start2 -> {
                        return start2.getBoundingBox().isInside(pos);
                    };
                }
                Predicate<StructureStart> check = predicate;
                structureManager.fillStartsForStructure(structure, entry.getValue(), start3 -> {
                    if (inOverrideBox.isFalse() && check.test(start3)) {
                        inOverrideBox.setTrue();
                    }
                });
                if (inOverrideBox.isTrue()) {
                    return override.spawns();
                }
            }
        }
        return ((MobSpawnSettings) level.environmentAttributes().getValue(EnvironmentAttributes.NATURAL_MOB_SPAWNS, pos)).getMobsToSpawn(mobCategory);
    }

    public CompletableFuture<ChunkAccess> createStructures(final HolderGetter.Provider registryAccess, final ChunkGeneratorStructureState state, final StructureManager structureManager, final ChunkAccess centerChunk, final StructureTemplateManager structureTemplateManager, final ResourceKey<Level> level) {
        ChunkPos sourceChunkPos = centerChunk.getPos();
        List<Holder<StructureSet>> structureSetsInChunk = state.possibleStructureSets().stream().filter(set -> {
            StructurePlacement featurePlacement = ((StructureSet) set.value()).placement();
            List<StructureSet.StructureSelectionEntry> structures = ((StructureSet) set.value()).structures();
            for (StructureSet.StructureSelectionEntry structure : structures) {
                StructureStart existingStart = structureManager.getStartForStructure(structure.structure().value(), centerChunk);
                if (existingStart != null) {
                    return false;
                }
            }
            return featurePlacement.isStructureChunk(state, sourceChunkPos.x(), sourceChunkPos.z());
        }).toList();
        if (structureSetsInChunk.isEmpty()) {
            return CompletableFuture.completedFuture(centerChunk);
        }
        return CompletableFuture.supplyAsync(() -> {
            return createStructuresForSets(structureSetsInChunk, registryAccess, state, structureManager, centerChunk, structureTemplateManager, level);
        }, Util.backgroundExecutor().forName("createStructures"));
    }

    private ChunkAccess createStructuresForSets(final List<Holder<StructureSet>> structureSetsInChunk, final HolderGetter.Provider registryAccess, final ChunkGeneratorStructureState state, final StructureManager structureManager, final ChunkAccess centerChunk, final StructureTemplateManager structureTemplateManager, final ResourceKey<Level> level) {
        Climate.Sampler climateSampler = state.randomState().createClimateSampler(SamplerContext.builder().enableCaches().build());
        structureSetsInChunk.forEach(set -> {
            StructureStart start = ((StructureSet) set.value()).tryGenerateStartInChunk(this, registryAccess, state, centerChunk.getPos(), centerChunk, structureTemplateManager, level, climateSampler);
            if (start == null) {
                return;
            }
            int references = fetchReferences(structureManager, centerChunk, start.getStructure());
            start.setReferences(references);
            structureManager.setStartForStructure(start.getStructure(), start, centerChunk);
        });
        return centerChunk;
    }

    private static int fetchReferences(final StructureManager structureManager, final ChunkAccess centerChunk, final Structure structure) {
        StructureStart prevEntry = structureManager.getStartForStructure(structure, centerChunk);
        if (prevEntry != null) {
            return prevEntry.getReferences();
        }
        return 0;
    }

    public void createReferences(final WorldGenLevel level, final StructureManager structureManager, final ChunkAccess centerChunk) {
        ChunkPos chunkPos = centerChunk.getPos();
        int targetX = chunkPos.x();
        int targetZ = chunkPos.z();
        int targetBlockX = chunkPos.getMinBlockX();
        int targetBlockZ = chunkPos.getMinBlockZ();
        SectionPos.bottomOf(centerChunk);
        for (int sourceX = targetX - 8; sourceX <= targetX + 8; sourceX++) {
            for (int sourceZ = targetZ - 8; sourceZ <= targetZ + 8; sourceZ++) {
                long sourceChunkKey = ChunkPos.pack(sourceX, sourceZ);
                for (StructureStart start : level.getChunk(sourceX, sourceZ).getAllStarts().values()) {
                    try {
                        if (start.getBoundingBox().intersects(targetBlockX, targetBlockZ, targetBlockX + 15, targetBlockZ + 15)) {
                            structureManager.addReferenceForStructure(start.getStructure(), sourceChunkKey, centerChunk);
                        }
                    } catch (Exception e) {
                        CrashReport report = CrashReport.forThrowable(e, "Generating structure reference");
                        CrashReportCategory structure = report.addCategory("Structure");
                        Optional<? extends Registry<Structure>> configuredStructuresRegistry = level.registryAccess().lookup(Registries.STRUCTURE);
                        structure.setDetail("Id", () -> {
                            return (String) configuredStructuresRegistry.map(r -> {
                                return r.getKey(start.getStructure()).toString();
                            }).orElse("UNKNOWN");
                        });
                        structure.setDetail(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG, () -> {
                            return BuiltInRegistries.STRUCTURE_TYPE.getKey(start.getStructure().type()).toString();
                        });
                        structure.setDetail("Class", () -> {
                            return start.getStructure().getClass().getCanonicalName();
                        });
                        throw new ReportedException(report);
                    }
                }
            }
        }
    }

    public int getFirstFreeHeight(final int x, final int z, final Heightmap.Types type, final LevelHeightAccessor heightAccessor, final RandomState randomState) {
        NoiseColumn baseColumn = getBaseColumn(x, z, heightAccessor, randomState);
        switch (type) {
            case WORLD_SURFACE:
            case WORLD_SURFACE_WG:
                return baseColumn.topBlockY() + 1;
            default:
                return baseColumn.findTopSolidBlockY() + 1;
        }
    }

    public int getFirstOccupiedHeight(final int x, final int z, final Heightmap.Types type, final LevelHeightAccessor heightAccessor, final RandomState randomState) {
        return getFirstFreeHeight(x, z, type, heightAccessor, randomState) - 1;
    }

    @Deprecated
    public BiomeGenerationSettings getBiomeGenerationSettings(final Holder<Biome> biome) {
        return this.generationSettingsGetter.apply(biome);
    }
}
