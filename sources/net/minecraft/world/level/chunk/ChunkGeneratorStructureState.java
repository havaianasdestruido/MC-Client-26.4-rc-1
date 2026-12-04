package net.minecraft.world.level.chunk;

import com.google.common.base.Stopwatch;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/chunk/ChunkGeneratorStructureState.class */
public class ChunkGeneratorStructureState {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final RandomState randomState;
    private final BiomeSource biomeSource;
    private final long levelSeed;
    private final long concentricRingsSeed;
    private final Map<Structure, List<StructurePlacement>> placementsForStructure = new Object2ObjectOpenHashMap();
    private final Map<ConcentricRingsStructurePlacement, CompletableFuture<List<ChunkPos>>> ringPositions = new Object2ObjectArrayMap();
    private boolean hasGeneratedPositions;
    private final ChunkPos origin;
    private final List<Holder<StructureSet>> possibleStructureSets;

    public static ChunkGeneratorStructureState createForFlat(final RandomState randomState, final long levelSeed, final ChunkPos origin, final BiomeSource biomeSource, final Stream<Holder<StructureSet>> structureOverrides) {
        List<Holder<StructureSet>> structures = structureOverrides.filter(structureSet -> {
            return hasBiomesForStructureSet((StructureSet) structureSet.value(), biomeSource);
        }).toList();
        return new ChunkGeneratorStructureState(randomState, biomeSource, levelSeed, origin, 0L, structures);
    }

    public static ChunkGeneratorStructureState createForNormal(final RandomState randomState, final long levelSeed, final ChunkPos origin, final BiomeSource biomeSource, final HolderLookup<StructureSet> allStructures) {
        List<Holder<StructureSet>> structures = (List) allStructures.listElements().filter(structureSet -> {
            return hasBiomesForStructureSet((StructureSet) structureSet.value(), biomeSource);
        }).collect(Collectors.toUnmodifiableList());
        return new ChunkGeneratorStructureState(randomState, biomeSource, levelSeed, origin, levelSeed, structures);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean hasBiomesForStructureSet(final StructureSet structureSet, final BiomeSource biomeSource) {
        Stream<R> flatMap = structureSet.structures().stream().flatMap(entry -> {
            Structure structure = entry.structure().value();
            return structure.biomes().stream();
        });
        Set<Holder<Biome>> possibleBiomes = biomeSource.possibleBiomes();
        Objects.requireNonNull(possibleBiomes);
        return flatMap.anyMatch((v1) -> {
            return r1.contains(v1);
        });
    }

    private ChunkGeneratorStructureState(final RandomState randomState, final BiomeSource biomeSource, final long levelSeed, final ChunkPos origin, final long concentricRingsSeed, final List<Holder<StructureSet>> possibleStructureSets) {
        this.randomState = randomState;
        this.levelSeed = levelSeed;
        this.origin = origin;
        this.biomeSource = biomeSource;
        this.concentricRingsSeed = concentricRingsSeed;
        this.possibleStructureSets = possibleStructureSets;
    }

    public List<Holder<StructureSet>> possibleStructureSets() {
        return this.possibleStructureSets;
    }

    private void generatePositions() {
        Set<Holder<Biome>> possibleBiomes = this.biomeSource.possibleBiomes();
        possibleStructureSets().forEach(setHolder -> {
            StructureSet set = (StructureSet) setHolder.value();
            boolean hasAnyPlaceableStructures = false;
            for (StructureSet.StructureSelectionEntry entry : set.structures()) {
                Structure structure = entry.structure().value();
                Stream<Holder<Biome>> stream = structure.biomes().stream();
                Objects.requireNonNull(possibleBiomes);
                if (stream.anyMatch((v1) -> {
                    return r1.contains(v1);
                })) {
                    this.placementsForStructure.computeIfAbsent(structure, s -> {
                        return new ArrayList();
                    }).add(set.placement());
                    hasAnyPlaceableStructures = true;
                }
            }
            if (hasAnyPlaceableStructures) {
                StructurePlacement patt0$temp = set.placement();
                if (patt0$temp instanceof ConcentricRingsStructurePlacement) {
                    ConcentricRingsStructurePlacement ringsPlacement = (ConcentricRingsStructurePlacement) patt0$temp;
                    this.ringPositions.put(ringsPlacement, generateRingPositions(setHolder, ringsPlacement));
                }
            }
        });
    }

    private CompletableFuture<List<ChunkPos>> generateRingPositions(final Holder<StructureSet> structureSet, final ConcentricRingsStructurePlacement placement) {
        if (placement.count() == 0) {
            return CompletableFuture.completedFuture(List.of());
        }
        Stopwatch stopwatch = Stopwatch.createStarted(Util.TICKER);
        int distance = placement.distance();
        int count = placement.count();
        List<CompletableFuture<ChunkPos>> tasks = new ArrayList<>(count);
        int spread = placement.spread();
        HolderSet<Biome> preferredBiomes = placement.preferredBiomes();
        RandomSource random = RandomSource.create();
        random.setSeed(this.concentricRingsSeed);
        double angle = random.nextDouble() * 3.141592653589793d * 2.0d;
        int positionInCircle = 0;
        int circle = 0;
        for (int i = 0; i < count; i++) {
            double dist = (4 * distance) + (distance * circle * 6) + ((random.nextDouble() - 0.5d) * distance * 2.5d);
            int initialX = (int) Math.round(Math.cos(angle) * dist);
            int initialZ = (int) Math.round(Math.sin(angle) * dist);
            RandomSource biomeSearchGenerator = random.fork();
            tasks.add(CompletableFuture.supplyAsync(() -> {
                BiomeSource biomeSource = this.biomeSource;
                int sectionToBlockCoord = SectionPos.sectionToBlockCoord(initialX, 8);
                int sectionToBlockCoord2 = SectionPos.sectionToBlockCoord(initialZ, 8);
                Objects.requireNonNull(preferredBiomes);
                Pair<BlockPos, Holder<Biome>> closestBiome = biomeSource.findBiomeHorizontal(sectionToBlockCoord, 0, sectionToBlockCoord2, InputConstants.KEY_F21, this::contains, biomeSearchGenerator, this.randomState);
                if (closestBiome != null) {
                    BlockPos position = (BlockPos) closestBiome.getFirst();
                    return new ChunkPos(SectionPos.blockToSectionCoord(position.getX()), SectionPos.blockToSectionCoord(position.getZ()));
                }
                return new ChunkPos(initialX, initialZ);
            }, Util.backgroundExecutor().forName("structureRings")));
            angle += 6.283185307179586d / spread;
            positionInCircle++;
            if (positionInCircle == spread) {
                circle++;
                positionInCircle = 0;
                spread = Math.min(spread + ((2 * spread) / (circle + 1)), count - i);
                angle += random.nextDouble() * 3.141592653589793d * 2.0d;
            }
        }
        return Util.sequence(tasks).thenApply(ringPositions -> {
            double elapsedSeconds = stopwatch.stop().elapsed(TimeUnit.MILLISECONDS) / 1000.0d;
            LOGGER.debug("Calculation for {} took {}s", structureSet, Double.valueOf(elapsedSeconds));
            return ringPositions;
        });
    }

    public ChunkPos getDimensionOrigin() {
        return this.origin;
    }

    public void ensureStructuresGenerated() {
        if (!this.hasGeneratedPositions) {
            generatePositions();
            this.hasGeneratedPositions = true;
        }
    }

    public List<ChunkPos> getRingPositionsFor(final ConcentricRingsStructurePlacement placement) {
        ensureStructuresGenerated();
        CompletableFuture<List<ChunkPos>> result = this.ringPositions.get(placement);
        if (result != null) {
            return result.join();
        }
        return null;
    }

    public List<StructurePlacement> getPlacementsForStructure(final Holder<Structure> structure) {
        ensureStructuresGenerated();
        return this.placementsForStructure.getOrDefault(structure.value(), List.of());
    }

    public RandomState randomState() {
        return this.randomState;
    }

    public boolean hasStructureChunkInRange(final Holder<StructureSet> structureSet, final int sourceX, final int sourceZ, final int range) {
        StructurePlacement placement = structureSet.value().placement();
        for (int testX = sourceX - range; testX <= sourceX + range; testX++) {
            for (int testZ = sourceZ - range; testZ <= sourceZ + range; testZ++) {
                if (placement.isStructureChunk(this, testX, testZ)) {
                    return true;
                }
            }
        }
        return false;
    }

    public long getLevelSeed() {
        return this.levelSeed;
    }
}
