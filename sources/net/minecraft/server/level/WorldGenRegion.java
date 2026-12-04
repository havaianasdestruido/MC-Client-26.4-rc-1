package net.minecraft.server.level;

import com.mojang.logging.LogUtils;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.DevUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.attribute.EnvironmentAttributeReader;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.blockscan.BlockMatcher;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.status.ChunkDependencies;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.world.level.chunk.status.ChunkType;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.ticks.LevelTickAccess;
import net.minecraft.world.ticks.WorldGenTickAccess;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/level/WorldGenRegion.class */
public class WorldGenRegion implements WorldGenLevel {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Identifier WORLDGEN_REGION_RANDOM = Identifier.withDefaultNamespace("worldgen_region_random");
    private final StaticCache2D<ChunkAccess> cache;
    private final ChunkAccess center;
    private final ServerLevel level;
    private final long seed;
    private final LevelData levelData;
    private final RandomSource random;
    private final DimensionType dimensionType;
    private final ChunkStep generatingStep;
    private Supplier<String> currentlyGenerating;
    private final EnvironmentAttributeSystem environmentAttributes;
    private final int centerChunkX;
    private final int centerChunkZ;
    private final int writeRadius;
    private final WorldGenTickAccess<Block> blockTicks = new WorldGenTickAccess<>(pos -> {
        return getChunk(pos).getBlockTicks();
    });
    private final WorldGenTickAccess<Fluid> fluidTicks = new WorldGenTickAccess<>(pos -> {
        return getChunk(pos).getFluidTicks();
    });
    private final AtomicLong subTickCount = new AtomicLong();

    public WorldGenRegion(final ServerLevel level, final StaticCache2D<GenerationChunkHolder> cache, final ChunkStep generatingStep, final ChunkAccess center) {
        this.generatingStep = generatingStep;
        this.cache = cache.map(holder, x, z -> {
            int distance = center.getPos().getChessboardDistance(x, z);
            ChunkStatus maxAllowedStatus = distance >= generatingStep.directDependencies().size() ? null : generatingStep.directDependencies().get(distance);
            if (maxAllowedStatus == null) {
                return null;
            }
            return holder.getChunkIfPresentUnchecked(maxAllowedStatus);
        });
        this.center = center;
        this.level = level;
        this.seed = level.getSeed();
        this.levelData = level.getLevelData();
        RandomState randomState = level.getChunkSource().randomState();
        this.random = randomState.getOrCreateRandomFactory(WORLDGEN_REGION_RANDOM).at(this.center.getPos().getWorldPosition());
        this.dimensionType = level.dimensionType();
        ChunkPos centerPos = center.getPos();
        this.centerChunkX = centerPos.x();
        this.centerChunkZ = centerPos.z();
        this.writeRadius = generatingStep.blockStateWriteRadius();
        this.environmentAttributes = EnvironmentAttributeSystem.builder().addStaticLayers(this).build();
    }

    public boolean isOldChunkAround(final ChunkPos pos, final int range) {
        return this.level.getChunkSource().chunkMap.isOldChunkAround(pos, range);
    }

    public ChunkPos getCenter() {
        return this.center.getPos();
    }

    @Override // net.minecraft.world.level.WorldGenLevel
    public void setCurrentlyGenerating(final Supplier<String> currentlyGenerating) {
        this.currentlyGenerating = currentlyGenerating;
    }

    @Override // net.minecraft.world.level.LevelReader
    public ChunkAccess getChunk(final int chunkX, final int chunkZ) {
        return getChunk(chunkX, chunkZ, ChunkStatus.EMPTY);
    }

    @Override // net.minecraft.world.level.LevelReader
    public ChunkAccess getChunk(final int chunkX, final int chunkZ, final ChunkStatus targetStatus, final boolean loadOrGenerate) {
        ChunkAccess chunk;
        int distance = this.center.getPos().getChessboardDistance(chunkX, chunkZ);
        ChunkStatus maxAllowedStatus = distance >= this.generatingStep.directDependencies().size() ? null : this.generatingStep.directDependencies().get(distance);
        if (maxAllowedStatus != null) {
            chunk = this.cache.get(chunkX, chunkZ);
            if (chunk != null && targetStatus.isOrBefore(maxAllowedStatus)) {
                return chunk;
            }
        } else {
            chunk = null;
        }
        CrashReport report = CrashReport.forThrowable(new IllegalStateException("Requested chunk unavailable during world generation"), "Exception generating new chunk");
        CrashReportCategory category = report.addCategory("Chunk request details");
        category.setDetail("Requested chunk", String.format(Locale.ROOT, "%d, %d", Integer.valueOf(chunkX), Integer.valueOf(chunkZ)));
        category.setDetail("Generating status", () -> {
            return this.generatingStep.targetStatus().getName();
        });
        Objects.requireNonNull(targetStatus);
        category.setDetail("Requested status", this::getName);
        ChunkAccess chunkAccess = chunk;
        category.setDetail("Actual status", () -> {
            return chunkAccess == null ? "[out of cache bounds]" : chunkAccess.getPersistedStatus().getName();
        });
        category.setDetail("Maximum allowed status", () -> {
            return maxAllowedStatus == null ? "null" : maxAllowedStatus.getName();
        });
        ChunkDependencies directDependencies = this.generatingStep.directDependencies();
        Objects.requireNonNull(directDependencies);
        category.setDetail("Dependencies", this::toString);
        category.setDetail("Requested distance", Integer.valueOf(distance));
        ChunkPos pos = this.center.getPos();
        Objects.requireNonNull(pos);
        category.setDetail("Generating chunk", this::toString);
        throw new ReportedException(report);
    }

    @Override // net.minecraft.world.level.LevelAccessor, net.minecraft.world.level.LevelReader
    public boolean hasChunk(final int chunkX, final int chunkZ) {
        int distance = this.center.getPos().getChessboardDistance(chunkX, chunkZ);
        return distance < this.generatingStep.directDependencies().size();
    }

    @Override // net.minecraft.world.level.BlockGetter
    public BlockState getBlockState(final BlockPos pos) {
        int chunkX = SectionPos.blockToSectionCoord(pos.getX());
        int chunkZ = SectionPos.blockToSectionCoord(pos.getZ());
        warnIfReadOutsideWriteZone(chunkX, chunkZ);
        return getChunk(chunkX, chunkZ).getBlockState(pos);
    }

    @Override // net.minecraft.world.level.BlockGetter
    public FluidState getFluidState(final BlockPos pos) {
        int chunkX = SectionPos.blockToSectionCoord(pos.getX());
        int chunkZ = SectionPos.blockToSectionCoord(pos.getZ());
        warnIfReadOutsideWriteZone(chunkX, chunkZ);
        return getChunk(chunkX, chunkZ).getFluidState(pos);
    }

    @Override // net.minecraft.world.level.EntityGetter
    public Player getNearestPlayer(final double x, final double y, final double z, final double maxDist, final Predicate<Entity> predicate) {
        return null;
    }

    @Override // net.minecraft.world.level.LevelReader
    public int getSkyDarken() {
        return 0;
    }

    @Override // net.minecraft.world.level.LevelReader
    public Holder<Biome> getUncachedBiome(final int x, final int y, final int z) {
        return this.level.getUncachedBiome(x, y, z);
    }

    @Override // net.minecraft.world.level.BlockAndLightGetter
    public LevelLightEngine getLightEngine() {
        return this.level.getLightEngine();
    }

    @Override // net.minecraft.world.level.LevelWriter
    public boolean destroyBlock(final BlockPos pos, final boolean dropResources, final Entity breaker, final int updateLimit) {
        BlockState blockState = getBlockState(pos);
        if (blockState.isAir()) {
            return false;
        }
        return setBlock(pos, Blocks.AIR.defaultBlockState(), 3, updateLimit);
    }

    @Override // net.minecraft.world.level.BlockGetter
    public BlockEntity getBlockEntity(final BlockPos pos) {
        BlockEntity blockEntity;
        ChunkAccess chunk = getChunk(pos);
        BlockEntity blockEntity2 = chunk.getBlockEntity(pos);
        if (blockEntity2 != null) {
            return blockEntity2;
        }
        CompoundTag tag = chunk.getBlockEntityNbt(pos);
        BlockState state = chunk.getBlockState(pos);
        if (tag != null) {
            if ("DUMMY".equals(tag.getStringOr("id", LocalTime.ROOT_LOCALE))) {
                if (!state.hasBlockEntity()) {
                    return null;
                }
                blockEntity = ((EntityBlock) state.getBlock()).newBlockEntity(pos, state);
            } else {
                blockEntity = BlockEntity.loadStatic(pos, state, tag, this.level.registryAccess());
            }
            if (blockEntity != null) {
                chunk.setBlockEntity(blockEntity);
                return blockEntity;
            }
        }
        if (state.hasBlockEntity()) {
            LOGGER.warn("Tried to access a block entity before it was created. {}", pos);
            return null;
        }
        return null;
    }

    private void warnIfReadOutsideWriteZone(final int chunkX, final int chunkZ) {
        if ((this.centerChunkX != chunkX || this.centerChunkZ != chunkZ) && !isWithinWriteZone(chunkX, chunkZ)) {
            int readDistance = Math.max(Math.abs(this.centerChunkX - chunkX), Math.abs(this.centerChunkZ - chunkZ));
            String warning = "Detected unsafe terrain read during worldgen: reading from chunk [" + chunkX + ", " + chunkZ + "] while generating chunk [" + this.centerChunkX + ", " + this.centerChunkZ + "] (distance: " + readDistance + ", write radius: " + this.writeRadius + "), step: " + this.generatingStep.targetStatus().getName() + (this.currentlyGenerating == null ? LocalTime.ROOT_LOCALE : ", currently generating: " + this.currentlyGenerating.get());
            DevUtil.logAndPauseIfInIde(warning);
        }
    }

    @Override // net.minecraft.world.level.LevelReader
    public BlockMatcher findBlocksIn(final BlockPos from, final BlockPos to) {
        int fromChunkX = SectionPos.blockToSectionCoord(from.getX());
        int fromChunkZ = SectionPos.blockToSectionCoord(from.getZ());
        int toChunkX = SectionPos.blockToSectionCoord(to.getX());
        int toChunkZ = SectionPos.blockToSectionCoord(to.getZ());
        for (int chunkZ = fromChunkZ; chunkZ <= toChunkZ; chunkZ++) {
            for (int chunkX = fromChunkX; chunkX <= toChunkX; chunkX++) {
                warnIfReadOutsideWriteZone(chunkX, chunkZ);
            }
        }
        return super.findBlocksIn(from, to);
    }

    public boolean isWithinWriteZone(final BlockPos pos) {
        int chunkX = SectionPos.blockToSectionCoord(pos.getX());
        int chunkZ = SectionPos.blockToSectionCoord(pos.getZ());
        return isWithinWriteZone(chunkX, chunkZ);
    }

    private boolean isWithinWriteZone(final int chunkX, final int chunkZ) {
        return Math.abs(this.centerChunkX - chunkX) <= this.writeRadius && Math.abs(this.centerChunkZ - chunkZ) <= this.writeRadius;
    }

    @Override // net.minecraft.world.level.WorldGenLevel
    public boolean ensureCanWrite(final BlockPos pos) {
        if (!isWithinWriteZone(pos)) {
            int chunkX = SectionPos.blockToSectionCoord(pos.getX());
            int chunkZ = SectionPos.blockToSectionCoord(pos.getZ());
            DevUtil.logAndPauseIfInIde("Detected setBlock in a far chunk [" + chunkX + ", " + chunkZ + "], pos: " + String.valueOf(pos) + ", status: " + String.valueOf(this.generatingStep.targetStatus()) + (this.currentlyGenerating == null ? LocalTime.ROOT_LOCALE : ", currently generating: " + this.currentlyGenerating.get()));
            return false;
        } else if (this.center.isUpgrading()) {
            LevelHeightAccessor levelHeightAccessor = this.center.getHeightAccessorForGeneration();
            return !levelHeightAccessor.isOutsideBuildHeight(pos.getY());
        } else {
            return true;
        }
    }

    @Override // net.minecraft.world.level.LevelWriter
    public boolean setBlock(final BlockPos pos, final BlockState blockState, final int updateFlags, final int updateLimit) {
        BlockPos postProcessPos;
        if (!ensureCanWrite(pos)) {
            return false;
        }
        ChunkAccess chunk = getChunk(pos);
        BlockState oldState = chunk.setBlockState(pos, blockState, updateFlags);
        if (oldState != null) {
            this.level.updatePOIOnBlockStateChange(pos, oldState, blockState);
        }
        if (blockState.hasBlockEntity()) {
            if (chunk.getPersistedStatus().getChunkType() == ChunkType.LEVELCHUNK) {
                BlockEntity blockEntity = ((EntityBlock) blockState.getBlock()).newBlockEntity(pos, blockState);
                if (blockEntity != null) {
                    chunk.setBlockEntity(blockEntity);
                } else {
                    chunk.removeBlockEntity(pos);
                }
            } else {
                CompoundTag tag = new CompoundTag();
                tag.putInt("x", pos.getX());
                tag.putInt("y", pos.getY());
                tag.putInt("z", pos.getZ());
                tag.putString("id", "DUMMY");
                chunk.setBlockEntityNbt(tag);
            }
        } else if (oldState != null && oldState.hasBlockEntity()) {
            chunk.removeBlockEntity(pos);
        }
        if ((updateFlags & 16) == 0 && (postProcessPos = blockState.getPostProcessPos(this, pos)) != null) {
            markPosForPostProcessing(postProcessPos);
            return true;
        }
        return true;
    }

    private void markPosForPostProcessing(final BlockPos blockPos) {
        getChunk(blockPos).markPosForPostProcessing(blockPos);
    }

    @Override // net.minecraft.world.level.LevelWriter
    public boolean addFreshEntity(final Entity entity) {
        int xc = SectionPos.blockToSectionCoord(entity.getBlockX());
        int zc = SectionPos.blockToSectionCoord(entity.getBlockZ());
        getChunk(xc, zc).addEntity(entity);
        return true;
    }

    @Override // net.minecraft.world.level.LevelWriter
    public boolean removeBlock(final BlockPos pos, final boolean movedByPiston) {
        return setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
    }

    @Override // net.minecraft.world.level.CollisionGetter
    public WorldBorder getWorldBorder() {
        return this.level.getWorldBorder();
    }

    @Override // net.minecraft.world.level.LevelReader
    public boolean isClientSide() {
        return false;
    }

    @Override // net.minecraft.world.level.ServerLevelAccessor, net.minecraft.server.level.ServerEntityGetter
    @Deprecated
    public ServerLevel getLevel() {
        return this.level;
    }

    @Override // net.minecraft.world.level.LevelReader
    public RegistryAccess registryAccess() {
        return this.level.registryAccess();
    }

    @Override // net.minecraft.world.level.LevelReader
    public FeatureFlagSet enabledFeatures() {
        return this.level.enabledFeatures();
    }

    @Override // net.minecraft.world.level.LevelAccessor
    public LevelData getLevelData() {
        return this.levelData;
    }

    @Override // net.minecraft.world.level.ServerLevelAccessor
    public DifficultyInstance getCurrentDifficultyAt(final BlockPos pos) {
        if (!hasChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()))) {
            throw new RuntimeException("We are asking a region for a chunk out of bound");
        }
        return new DifficultyInstance(this.level.getDifficulty(), this.level.getOverworldClockTime(), 0L, this.level.getMoonBrightness(pos));
    }

    @Override // net.minecraft.world.level.LevelAccessor
    public MinecraftServer getServer() {
        return this.level.getServer();
    }

    @Override // net.minecraft.world.level.LevelAccessor
    public ChunkSource getChunkSource() {
        return this.level.getChunkSource();
    }

    @Override // net.minecraft.world.level.WorldGenLevel
    public long getSeed() {
        return this.seed;
    }

    @Override // net.minecraft.world.level.ScheduledTickAccess
    public LevelTickAccess<Block> getBlockTicks() {
        return this.blockTicks;
    }

    @Override // net.minecraft.world.level.ScheduledTickAccess
    public LevelTickAccess<Fluid> getFluidTicks() {
        return this.fluidTicks;
    }

    @Override // net.minecraft.world.level.LevelReader
    public int getSeaLevel() {
        return this.level.getSeaLevel();
    }

    @Override // net.minecraft.world.level.LevelAccessor
    public RandomSource getRandom() {
        return this.random;
    }

    @Override // net.minecraft.world.level.LevelReader
    public int getHeight(final Heightmap.Types type, final int x, final int z) {
        int chunkX = SectionPos.blockToSectionCoord(x);
        int chunkZ = SectionPos.blockToSectionCoord(z);
        warnIfReadOutsideWriteZone(chunkX, chunkZ);
        return getChunk(chunkX, chunkZ).getHeight(type, x & 15, z & 15) + 1;
    }

    @Override // net.minecraft.world.level.LevelReader
    public boolean anyHeightMatches(final Heightmap.Types type, final int minX, final int minZ, final int maxX, final int maxZ, final int requiredMinY, final int requiredMaxY) {
        for (int chunkZ = SectionPos.blockToSectionCoord(minZ); chunkZ <= SectionPos.blockToSectionCoord(maxZ); chunkZ++) {
            int zFrom = Math.max(minZ, SectionPos.sectionToBlockCoord(chunkZ));
            int zTo = Math.min(maxZ, SectionPos.sectionToBlockCoord(chunkZ, 15));
            for (int chunkX = SectionPos.blockToSectionCoord(minX); chunkX <= SectionPos.blockToSectionCoord(maxX); chunkX++) {
                warnIfReadOutsideWriteZone(chunkX, chunkZ);
                ChunkAccess chunk = getChunk(chunkX, chunkZ);
                Heightmap heightmap = chunk.getHeightmap(type);
                int xFrom = Math.max(minX, SectionPos.sectionToBlockCoord(chunkX));
                int xTo = Math.min(maxX, SectionPos.sectionToBlockCoord(chunkX, 15));
                for (int x = xFrom; x <= xTo; x++) {
                    for (int z = zFrom; z <= zTo; z++) {
                        int height = heightmap.getFirstAvailable(x & 15, z & 15);
                        if (height >= requiredMinY && height <= requiredMaxY) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    @Override // net.minecraft.world.level.LevelAccessor
    public void playSound(final Entity except, final BlockPos pos, final SoundEvent sound, final SoundSource source, final float volume, final float pitch) {
    }

    @Override // net.minecraft.world.level.LevelAccessor
    public void addParticle(final ParticleOptions particle, final double x, final double y, final double z, final double xd, final double yd, final double zd) {
    }

    @Override // net.minecraft.world.level.LevelAccessor
    public void levelEvent(final Entity source, final int type, final BlockPos pos, final int data) {
    }

    @Override // net.minecraft.world.level.LevelAccessor
    public void gameEvent(final Holder<GameEvent> gameEvent, final Vec3 position, final GameEvent.Context context) {
    }

    @Override // net.minecraft.world.level.LevelReader
    public DimensionType dimensionType() {
        return this.dimensionType;
    }

    @Override // net.minecraft.world.level.LevelSimulatedReader
    public boolean isStateAtPosition(final BlockPos pos, final Predicate<BlockState> predicate) {
        return predicate.test(getBlockState(pos));
    }

    @Override // net.minecraft.world.level.LevelSimulatedReader
    public boolean isFluidAtPosition(final BlockPos pos, final Predicate<FluidState> predicate) {
        return predicate.test(getFluidState(pos));
    }

    @Override // net.minecraft.world.level.EntityGetter
    public <T extends Entity> List<T> getEntities(final EntityTypeTest<Entity, T> type, final AABB bb, final Predicate<? super T> selector) {
        return Collections.emptyList();
    }

    @Override // net.minecraft.world.level.EntityGetter
    public List<Entity> getEntities(final Entity except, final AABB bb, final Predicate<? super Entity> selector) {
        return Collections.emptyList();
    }

    @Override // net.minecraft.world.level.EntityGetter
    public List<Player> players() {
        return Collections.emptyList();
    }

    @Override // net.minecraft.world.level.LevelReader, net.minecraft.world.level.LevelHeightAccessor
    public int getMinY() {
        return this.level.getMinY();
    }

    @Override // net.minecraft.world.level.LevelReader, net.minecraft.world.level.LevelHeightAccessor
    public int getHeight() {
        return this.level.getHeight();
    }

    @Override // net.minecraft.world.level.LevelAccessor
    public long nextSubTickCount() {
        return this.subTickCount.getAndIncrement();
    }

    @Override // net.minecraft.world.level.LevelReader
    public EnvironmentAttributeReader environmentAttributes() {
        return this.environmentAttributes;
    }
}
