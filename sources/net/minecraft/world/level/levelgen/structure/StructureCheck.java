package net.minecraft.world.level.levelgen.structure;

import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.Long2BooleanMap;
import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.storage.ChunkScanAccess;
import net.minecraft.world.level.chunk.storage.ChunkStructureScanner;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/StructureCheck.class */
public class StructureCheck {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int NO_STRUCTURE = -1;
    private static final int MAX_CHUNKS_WITHOUT_STORED_STARTS = 131072;
    private final ChunkStructureScanner storageScanner;
    private final HolderGetter.Provider registryAccess;
    private final StructureTemplateManager structureTemplateManager;
    private final ChunkGenerator chunkGenerator;
    private final RandomState randomState;
    private final LevelHeightAccessor heightAccessor;
    private final Climate.Sampler climateSampler;
    private final BiomeSource biomeSource;
    private final long seed;
    private final Long2ObjectMap<Object2IntMap<Structure>> loadedChunks = new Long2ObjectOpenHashMap();
    private final Map<Structure, Long2BooleanMap> featureChecks = new HashMap();
    private final LongSet chunksWithoutStartsInStorage = new LongOpenHashSet();

    public StructureCheck(final ChunkScanAccess storageAccess, final HolderGetter.Provider registryAccess, final StructureTemplateManager structureTemplateManager, final ResourceKey<Level> dimension, final ChunkGenerator chunkGenerator, final RandomState randomState, final LevelHeightAccessor heightAccessor, final BiomeSource biomeSource, final long seed, final DataFixer fixerUpper) {
        this.storageScanner = new ChunkStructureScanner(storageAccess, registryAccess, seed, fixerUpper, dimension, chunkGenerator.getTypeNameForDataFixer());
        this.registryAccess = registryAccess;
        this.structureTemplateManager = structureTemplateManager;
        this.chunkGenerator = chunkGenerator;
        this.randomState = randomState;
        this.heightAccessor = heightAccessor;
        this.biomeSource = biomeSource;
        this.climateSampler = randomState.createClimateSampler(SamplerContext.builder().enableCaches().build());
        this.seed = seed;
    }

    public StructureCheckResult checkStart(final ChunkPos pos, final Structure structure, final StructurePlacement placement, final boolean requireUnreferenced) {
        long posKey = pos.pack();
        Object2IntMap<Structure> cachedResult = (Object2IntMap) this.loadedChunks.get(posKey);
        if (cachedResult != null) {
            return checkStructureInfo(cachedResult, structure, requireUnreferenced);
        }
        if (!this.chunksWithoutStartsInStorage.contains(posKey)) {
            StructureCheckResult storageCheckResult = tryLoadFromStorage(pos, structure, requireUnreferenced);
            if (storageCheckResult != null) {
                return storageCheckResult;
            }
            if (this.chunksWithoutStartsInStorage.size() >= 131072) {
                this.chunksWithoutStartsInStorage.clear();
            }
            this.chunksWithoutStartsInStorage.add(posKey);
        }
        if (!placement.applyAdditionalChunkRestrictions(pos.x(), pos.z(), this.seed)) {
            return StructureCheckResult.START_NOT_PRESENT;
        }
        boolean isFeatureChunk = this.featureChecks.computeIfAbsent(structure, k -> {
            return new Long2BooleanOpenHashMap();
        }).computeIfAbsent(posKey, k2 -> {
            return canCreateStructure(pos, structure);
        });
        if (!isFeatureChunk) {
            return StructureCheckResult.START_NOT_PRESENT;
        }
        return StructureCheckResult.CHUNK_LOAD_NEEDED;
    }

    private boolean canCreateStructure(final ChunkPos pos, final Structure structure) {
        HolderGetter.Provider provider = this.registryAccess;
        ChunkGenerator chunkGenerator = this.chunkGenerator;
        BiomeSource biomeSource = this.biomeSource;
        Climate.Sampler sampler = this.climateSampler;
        RandomState randomState = this.randomState;
        StructureTemplateManager structureTemplateManager = this.structureTemplateManager;
        long j = this.seed;
        LevelHeightAccessor levelHeightAccessor = this.heightAccessor;
        HolderSet<Biome> biomes = structure.biomes();
        Objects.requireNonNull(biomes);
        return structure.findValidGenerationPoint(new Structure.GenerationContext(provider, chunkGenerator, biomeSource, sampler, randomState, structureTemplateManager, j, pos, levelHeightAccessor, this::contains)).isPresent();
    }

    private StructureCheckResult tryLoadFromStorage(final ChunkPos pos, final Structure structure, final boolean requireUnreferenced) {
        Object2IntMap<Structure> knownStarts;
        try {
            SerializableChunkData.StructureData structureData = this.storageScanner.scanStructures(pos).join();
            if (structureData == null || (knownStarts = structureData.parseStructureStartsWithReferenceCount()) == null) {
                return null;
            }
            storeFullResults(pos.pack(), knownStarts);
            return checkStructureInfo(knownStarts, structure, requireUnreferenced);
        } catch (Exception e) {
            LOGGER.warn("Failed to read chunk {}", pos, e);
            return StructureCheckResult.CHUNK_LOAD_NEEDED;
        }
    }

    private static Object2IntMap<Structure> deduplicateEmptyMap(final Object2IntMap<Structure> map) {
        return map.isEmpty() ? Object2IntMaps.emptyMap() : map;
    }

    private StructureCheckResult checkStructureInfo(final Object2IntMap<Structure> cachedResult, final Structure structure, final boolean requireUnreferenced) {
        int referenceCount = cachedResult.getOrDefault(structure, -1);
        return (referenceCount == -1 || (requireUnreferenced && referenceCount != 0)) ? StructureCheckResult.START_NOT_PRESENT : StructureCheckResult.START_PRESENT;
    }

    public void onStructureLoad(final ChunkPos pos, final Map<Structure, StructureStart> starts) {
        long posKey = pos.pack();
        Object2IntOpenHashMap object2IntOpenHashMap = new Object2IntOpenHashMap();
        starts.forEach(structure, structureStart -> {
            object2IntOpenHashMap.put(structure, structureStart.getReferences());
        });
        storeFullResults(posKey, object2IntOpenHashMap);
    }

    private void storeFullResults(final long posKey, final Object2IntMap<Structure> starts) {
        this.loadedChunks.put(posKey, deduplicateEmptyMap(starts));
        this.featureChecks.values().forEach(m -> {
            m.remove(posKey);
        });
        this.chunksWithoutStartsInStorage.remove(posKey);
    }

    public void incrementReference(final ChunkPos chunkPos, final Structure structure) {
        long posKey = chunkPos.pack();
        this.loadedChunks.compute(posKey, key, counts -> {
            if (counts == null || counts.isEmpty()) {
                counts = new Object2IntOpenHashMap();
            }
            counts.computeInt(structure, k, value -> {
                return Integer.valueOf(value == null ? 1 : value.intValue() + 1);
            });
            return counts;
        });
        this.chunksWithoutStartsInStorage.remove(posKey);
    }
}
