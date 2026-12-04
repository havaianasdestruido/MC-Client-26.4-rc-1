package net.minecraft.world.level;

import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributeReader;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.blockscan.BlockMatcher;
import net.minecraft.world.level.blockscan.BoxBlockMatcher;
import net.minecraft.world.level.blockscan.OrderedBlockMatcher;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

/* loaded from: client (1).jar:net/minecraft/world/level/LevelReader.class */
public interface LevelReader extends BlockAndLightGetter, CollisionGetter, SignalGetter, BiomeResolver {
    ChunkAccess getChunk(final int chunkX, final int chunkZ, final ChunkStatus targetStatus, final boolean loadOrGenerate);

    @Deprecated
    boolean hasChunk(int chunkX, int chunkZ);

    int getHeight(Heightmap.Types type, int x, int z);

    int getSkyDarken();

    Holder<Biome> getUncachedBiome(int x, int y, int z);

    boolean isClientSide();

    int getSeaLevel();

    DimensionType dimensionType();

    RegistryAccess registryAccess();

    FeatureFlagSet enabledFeatures();

    EnvironmentAttributeReader environmentAttributes();

    default int getHeight(final Heightmap.Types type, final BlockPos pos) {
        return getHeight(type, pos.getX(), pos.getZ());
    }

    default boolean anyHeightMatches(final Heightmap.Types type, final int minX, final int minZ, final int maxX, final int maxZ, final int requiredMinY, final int requiredMaxY) {
        for (int xprobe = minX; xprobe <= maxX; xprobe++) {
            for (int zprobe = minZ; zprobe <= maxZ; zprobe++) {
                int height = getHeight(type, xprobe, zprobe);
                if (height >= requiredMinY && height <= requiredMaxY) {
                    return true;
                }
            }
        }
        return false;
    }

    default Stream<BlockState> getBlockStatesIfLoaded(final AABB box) {
        int x0 = Mth.floor(box.minX);
        int x1 = Mth.floor(box.maxX);
        int y0 = Mth.floor(box.minY);
        int y1 = Mth.floor(box.maxY);
        int z0 = Mth.floor(box.minZ);
        int z1 = Mth.floor(box.maxZ);
        if (hasChunksAt(x0, y0, z0, x1, y1, z1)) {
            return getBlockStates(box);
        }
        return Stream.empty();
    }

    @Override // net.minecraft.world.level.biome.BiomeResolver
    default Holder<Biome> getBiome(final int x, final int y, final int z) {
        ChunkAccess chunk = getChunk(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z), ChunkStatus.BIOMES, false);
        if (chunk != null) {
            return chunk.getBiome(x, y, z);
        }
        return getUncachedBiome(x, y, z);
    }

    @Override // net.minecraft.world.level.LevelHeightAccessor
    default int getMinY() {
        return dimensionType().minY();
    }

    @Override // net.minecraft.world.level.LevelHeightAccessor
    default int getHeight() {
        return dimensionType().height();
    }

    default BlockPos getHeightmapPos(final Heightmap.Types type, final BlockPos pos) {
        return new BlockPos(pos.getX(), getHeight(type, pos.getX(), pos.getZ()), pos.getZ());
    }

    default boolean isEmptyBlock(final BlockPos pos) {
        return getBlockState(pos).isAir();
    }

    default boolean canSeeSkyFromBelowWater(final BlockPos pos) {
        if (pos.getY() >= getSeaLevel()) {
            return canSeeSky(pos);
        }
        BlockPos scanPoint = new BlockPos(pos.getX(), getSeaLevel(), pos.getZ());
        if (!canSeeSky(scanPoint)) {
            return false;
        }
        BlockPos below = scanPoint.below();
        while (true) {
            BlockPos scanPoint2 = below;
            if (scanPoint2.getY() > pos.getY()) {
                BlockState state = getBlockState(scanPoint2);
                if (state.getLightDampening() > 0 && !state.liquid()) {
                    return false;
                }
                below = scanPoint2.below();
            } else {
                return true;
            }
        }
    }

    default float getPathfindingCostFromLightLevels(final BlockPos pos) {
        return getLightLevelDependentMagicValue(pos) - 0.5f;
    }

    @Deprecated
    default float getLightLevelDependentMagicValue(final BlockPos pos) {
        float v = getMaxLocalRawBrightness(pos) / 15.0f;
        float curvedV = v / (4.0f - (3.0f * v));
        return Mth.lerp(dimensionType().ambientLight(), curvedV, 1.0f);
    }

    default ChunkAccess getChunk(final BlockPos pos) {
        return getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
    }

    default ChunkAccess getChunk(final int chunkX, final int chunkZ) {
        return getChunk(chunkX, chunkZ, ChunkStatus.FULL, true);
    }

    default ChunkAccess getChunk(final int chunkX, final int chunkZ, final ChunkStatus status) {
        return getChunk(chunkX, chunkZ, status, true);
    }

    default BlockGetter getChunkForCollisions(final int chunkX, final int chunkZ) {
        return getChunk(chunkX, chunkZ, ChunkStatus.EMPTY, false);
    }

    default boolean isWaterAt(final BlockPos pos) {
        return getFluidState(pos).is((TagKey) FluidTags.WATER);
    }

    default boolean containsAnyLiquid(final AABB box) {
        return findBlocksIn(box).filterState(state -> {
            return !state.getFluidState().isEmpty();
        }).anyMatched();
    }

    default int getMaxLocalRawBrightness(final BlockPos pos) {
        return getMaxLocalRawBrightness(pos, getSkyDarken());
    }

    default int getMaxLocalRawBrightness(final BlockPos pos, final int skyDarkening) {
        if (pos.getX() < -30000000 || pos.getZ() < -30000000 || pos.getX() >= 30000000 || pos.getZ() >= 30000000) {
            return 15;
        }
        return getRawBrightness(pos, skyDarkening);
    }

    default int getEffectiveSkyBrightness(final BlockPos pos) {
        return Math.max(getBrightness(LightLayer.SKY, pos) - getSkyDarken(), 0);
    }

    default BlockMatcher findBlocksIn(final AABB box) {
        return findBlocksIn(BlockPos.containing(box.getMinPosition()), BlockPos.containing(box.getMaxPosition()));
    }

    default BlockMatcher findBlocksIn(final BlockPos from, final BlockPos to) {
        return new BoxBlockMatcher(this, from, to);
    }

    default OrderedBlockMatcher findBlocksIn(final Iterable<BlockPos> positions) {
        return new OrderedBlockMatcher(this, positions);
    }

    default OrderedBlockMatcher findBlocksInBoxByManhattanDistance(final BlockPos origin, final int range) {
        return findBlocksIn(BlockPos.withinBoxByManhattanDistance(origin, range, range, range));
    }

    default OrderedBlockMatcher findBlocksInBoxByManhattanDistance(final BlockPos origin, final int rangeXZ, final int rangeY) {
        return findBlocksIn(BlockPos.withinBoxByManhattanDistance(origin, rangeXZ, rangeY, rangeXZ));
    }

    default OrderedBlockMatcher findBlocksInManhattan(final BlockPos origin, final int range) {
        return findBlocksIn(BlockPos.withinManhattan(origin, range));
    }

    @Deprecated
    default boolean hasChunkAt(final int blockX, final int blockZ) {
        return hasChunk(SectionPos.blockToSectionCoord(blockX), SectionPos.blockToSectionCoord(blockZ));
    }

    @Deprecated
    default boolean hasChunkAt(final BlockPos pos) {
        return hasChunkAt(pos.getX(), pos.getZ());
    }

    @Deprecated
    default boolean hasChunksAt(final BlockPos pos0, final BlockPos pos1) {
        return hasChunksAt(pos0.getX(), pos0.getY(), pos0.getZ(), pos1.getX(), pos1.getY(), pos1.getZ());
    }

    @Deprecated
    default boolean hasChunksAt(final int x0, final int y0, final int z0, final int x1, final int y1, final int z1) {
        if (y1 < getMinY() || y0 > getMaxY()) {
            return false;
        }
        return hasChunksAt(x0, z0, x1, z1);
    }

    @Deprecated
    default boolean hasChunksAt(final int x0, final int z0, final int x1, final int z1) {
        int chunkX0 = SectionPos.blockToSectionCoord(x0);
        int chunkX1 = SectionPos.blockToSectionCoord(x1);
        int chunkZ0 = SectionPos.blockToSectionCoord(z0);
        int chunkZ1 = SectionPos.blockToSectionCoord(z1);
        for (int chunkX = chunkX0; chunkX <= chunkX1; chunkX++) {
            for (int chunkZ = chunkZ0; chunkZ <= chunkZ1; chunkZ++) {
                if (!hasChunk(chunkX, chunkZ)) {
                    return false;
                }
            }
        }
        return true;
    }

    default <T> HolderLookup<T> holderLookup(final ResourceKey<? extends Registry<? extends T>> key) {
        Registry<T> registry = registryAccess().lookupOrThrow((ResourceKey) key);
        return registry.filterFeatures(enabledFeatures());
    }
}
