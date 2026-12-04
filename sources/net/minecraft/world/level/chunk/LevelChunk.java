package net.minecraft.world.level.chunk;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.shorts.ShortList;
import it.unimi.dsi.fastutil.shorts.ShortListIterator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReportUtil;
import net.minecraft.ReportedException;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.debug.DebugStructureInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.gameevent.EuclideanGameEventListenerRegistry;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.GameEventListenerRegistry;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.lighting.LightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.TickContainerAccess;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/chunk/LevelChunk.class */
public class LevelChunk extends ChunkAccess implements DebugValueSource {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final TickingBlockEntity NULL_TICKER = new TickingBlockEntity() { // from class: net.minecraft.world.level.chunk.LevelChunk.1
        @Override // net.minecraft.world.level.block.entity.TickingBlockEntity
        public void tick() {
        }

        @Override // net.minecraft.world.level.block.entity.TickingBlockEntity
        public boolean isRemoved() {
            return true;
        }

        @Override // net.minecraft.world.level.block.entity.TickingBlockEntity
        public BlockPos getPos() {
            return BlockPos.ZERO;
        }

        @Override // net.minecraft.world.level.block.entity.TickingBlockEntity
        public String getType() {
            return "<null>";
        }
    };
    private final Map<BlockPos, RebindableTickingBlockEntityWrapper> tickersInLevel;
    private boolean loaded;
    private final Level level;
    private Supplier<FullChunkStatus> fullStatus;
    private PostLoadProcessor postLoad;
    private final Int2ObjectMap<GameEventListenerRegistry> gameEventListenerRegistrySections;
    private final LevelChunkTicks<Block> blockTicks;
    private final LevelChunkTicks<Fluid> fluidTicks;
    private UnsavedListener unsavedListener;

    /* loaded from: client (1).jar:net/minecraft/world/level/chunk/LevelChunk$EntityCreationType.class */
    public enum EntityCreationType {
        IMMEDIATE,
        QUEUED,
        CHECK
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/chunk/LevelChunk$PostLoadProcessor.class */
    public interface PostLoadProcessor {
        void run(LevelChunk levelChunk);
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/chunk/LevelChunk$UnsavedListener.class */
    public interface UnsavedListener {
        void setUnsaved(ChunkPos chunkPos);
    }

    public LevelChunk(final Level level, final ChunkPos pos) {
        this(level, pos, UpgradeData.EMPTY, new LevelChunkTicks(), new LevelChunkTicks(), 0L, null, null, null);
    }

    public LevelChunk(final Level level, final ChunkPos pos, final UpgradeData upgradeData, final LevelChunkTicks<Block> blockTicks, final LevelChunkTicks<Fluid> fluidTicks, final long inhabitedTime, final LevelChunkSection[] sections, final PostLoadProcessor postLoad, final BlendingData blendingData) {
        super(pos, upgradeData, level, level.palettedContainerFactory(), inhabitedTime, sections, blendingData);
        Heightmap.Types[] values;
        this.tickersInLevel = new HashMap();
        this.unsavedListener = chunkPos -> {
        };
        this.level = level;
        this.gameEventListenerRegistrySections = new Int2ObjectOpenHashMap();
        for (Heightmap.Types type : Heightmap.Types.values()) {
            if (ChunkStatus.FULL.heightmapsAfter().contains(type)) {
                this.heightmaps.put(type, new Heightmap(this, type));
            }
        }
        this.postLoad = postLoad;
        this.blockTicks = blockTicks;
        this.fluidTicks = fluidTicks;
    }

    public LevelChunk(final ServerLevel level, final ProtoChunk protoChunk, final PostLoadProcessor postLoad) {
        this(level, protoChunk.getPos(), protoChunk.getUpgradeData(), protoChunk.unpackBlockTicks(), protoChunk.unpackFluidTicks(), protoChunk.getInhabitedTime(), protoChunk.getSections(), postLoad, protoChunk.getBlendingData());
        if (!Collections.disjoint(protoChunk.pendingBlockEntities.keySet(), protoChunk.blockEntities.keySet())) {
            LOGGER.error("Chunk at {} contains duplicated block entities", protoChunk.getPos());
        }
        for (BlockEntity blockEntity : protoChunk.getBlockEntities().values()) {
            setBlockEntity(blockEntity);
        }
        this.pendingBlockEntities.putAll(protoChunk.getBlockEntityNbts());
        for (int i = 0; i < protoChunk.getPostProcessing().length; i++) {
            this.postProcessing[i] = protoChunk.getPostProcessing()[i];
        }
        setAllStarts(protoChunk.getAllStarts());
        setAllReferences(protoChunk.getAllReferences());
        for (Map.Entry<Heightmap.Types, Heightmap> entry : protoChunk.getHeightmaps()) {
            if (ChunkStatus.FULL.heightmapsAfter().contains(entry.getKey())) {
                setHeightmap(entry.getKey(), entry.getValue().getRawData());
            }
        }
        this.skyLightSources = protoChunk.skyLightSources;
        setLightCorrect(protoChunk.isLightCorrect());
        markUnsaved();
    }

    public void setUnsavedListener(final UnsavedListener unsavedListener) {
        this.unsavedListener = unsavedListener;
        if (isUnsaved()) {
            unsavedListener.setUnsaved(this.chunkPos);
        }
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public void markUnsaved() {
        boolean wasUnsaved = isUnsaved();
        super.markUnsaved();
        if (!wasUnsaved) {
            this.unsavedListener.setUnsaved(this.chunkPos);
        }
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public TickContainerAccess<Block> getBlockTicks() {
        return this.blockTicks;
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public TickContainerAccess<Fluid> getFluidTicks() {
        return this.fluidTicks;
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public ChunkAccess.PackedTicks getTicksForSerialization(final long currentTick) {
        return new ChunkAccess.PackedTicks(this.blockTicks.pack(currentTick), this.fluidTicks.pack(currentTick));
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public GameEventListenerRegistry getListenerRegistry(final int section) {
        Level level = this.level;
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            return (GameEventListenerRegistry) this.gameEventListenerRegistrySections.computeIfAbsent(section, key -> {
                return new EuclideanGameEventListenerRegistry(serverLevel, section, this::removeGameEventListenerRegistry);
            });
        }
        return super.getListenerRegistry(section);
    }

    @Override // net.minecraft.world.level.BlockGetter
    public BlockState getBlockState(final BlockPos pos) {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        try {
            int sectionIndex = getSectionIndex(y);
            if (sectionIndex >= 0 && sectionIndex < this.sections.length) {
                LevelChunkSection currentSection = this.sections[sectionIndex];
                if (!currentSection.hasOnlyAir()) {
                    return currentSection.getBlockState(x & 15, y & 15, z & 15);
                }
            }
            return Blocks.AIR.defaultBlockState();
        } catch (Throwable t) {
            CrashReport report = CrashReport.forThrowable(t, "Getting block state");
            CrashReportCategory category = report.addCategory("Block being got");
            category.setDetail("Location", () -> {
                return CrashReportUtil.formatLocation((LevelHeightAccessor) this, x, y, z);
            });
            throw new ReportedException(report);
        }
    }

    @Override // net.minecraft.world.level.BlockGetter
    public FluidState getFluidState(final BlockPos pos) {
        return getFluidState(pos.getX(), pos.getY(), pos.getZ());
    }

    public FluidState getFluidState(final int x, final int y, final int z) {
        try {
            int sectionIndex = getSectionIndex(y);
            if (sectionIndex >= 0 && sectionIndex < this.sections.length) {
                LevelChunkSection currentSection = this.sections[sectionIndex];
                if (!currentSection.hasOnlyAir()) {
                    return currentSection.getFluidState(x & 15, y & 15, z & 15);
                }
            }
            return Fluids.EMPTY.defaultFluidState();
        } catch (Throwable t) {
            CrashReport report = CrashReport.forThrowable(t, "Getting fluid state");
            CrashReportCategory category = report.addCategory("Block being got");
            category.setDetail("Location", () -> {
                return CrashReportUtil.formatLocation((LevelHeightAccessor) this, x, y, z);
            });
            throw new ReportedException(report);
        }
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public BlockState setBlockState(final BlockPos pos, final BlockState state, final int flags) {
        int localX;
        int localY;
        int localZ;
        BlockState oldState;
        BlockEntity blockEntity;
        int y = pos.getY();
        LevelChunkSection section = getSection(getSectionIndex(y));
        boolean wasEmpty = section.hasOnlyAir();
        if ((wasEmpty && state.isAir()) || (oldState = section.setBlockState((localX = pos.getX() & 15), (localY = y & 15), (localZ = pos.getZ() & 15), state)) == state) {
            return null;
        }
        Block newBlock = state.getBlock();
        this.heightmaps.get(Heightmap.Types.MOTION_BLOCKING).update(localX, y, localZ, state);
        this.heightmaps.get(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES).update(localX, y, localZ, state);
        this.heightmaps.get(Heightmap.Types.OCEAN_FLOOR).update(localX, y, localZ, state);
        this.heightmaps.get(Heightmap.Types.WORLD_SURFACE).update(localX, y, localZ, state);
        boolean isEmpty = section.hasOnlyAir();
        if (wasEmpty != isEmpty) {
            this.level.getChunkSource().getLightEngine().updateSectionStatus(pos, isEmpty);
            this.level.getChunkSource().onSectionEmptinessChanged(this.chunkPos.x(), SectionPos.blockToSectionCoord(y), this.chunkPos.z(), isEmpty);
        }
        if (LightEngine.hasDifferentLightProperties(oldState, state)) {
            ProfilerFiller profiler = Profiler.get();
            profiler.push("updateSkyLightSources");
            this.skyLightSources.update(this, localX, y, localZ);
            profiler.popPush("queueCheckLight");
            this.level.getChunkSource().getLightEngine().checkBlock(pos);
            profiler.pop();
        }
        boolean blockChanged = !oldState.is((BlockState) newBlock);
        boolean movedByPiston = (flags & 64) != 0;
        boolean sideEffects = (flags & 256) == 0;
        if (blockChanged && oldState.hasBlockEntity() && !state.shouldChangedStateKeepBlockEntity(oldState)) {
            if (!this.level.isClientSide() && sideEffects && (blockEntity = this.level.getBlockEntity(pos)) != null) {
                blockEntity.preRemoveSideEffects(pos, oldState);
            }
            removeBlockEntity(pos);
        }
        if (blockChanged || (newBlock instanceof BaseRailBlock)) {
            Level level = this.level;
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                if ((flags & 1) != 0 || movedByPiston) {
                    oldState.affectNeighborsAfterRemoval(serverLevel, pos, movedByPiston);
                }
            }
        }
        if (!section.getBlockState(localX, localY, localZ).is((BlockState) newBlock)) {
            return null;
        }
        if (!this.level.isClientSide() && (flags & 512) == 0) {
            state.onPlace(this.level, pos, oldState, movedByPiston);
        }
        if (state.hasBlockEntity() && section.getBlockState(localX, localY, localZ).is((BlockState) newBlock)) {
            BlockEntity blockEntity2 = getBlockEntity(pos, EntityCreationType.CHECK);
            if (blockEntity2 != null && !blockEntity2.isValidBlockState(state)) {
                LOGGER.warn("Found mismatched block entity @ {}: type = {}, state = {}", new Object[]{pos, blockEntity2.typeHolder().getRegisteredName(), state});
                removeBlockEntity(pos);
                blockEntity2 = null;
            }
            if (blockEntity2 == null) {
                BlockEntity blockEntity3 = ((EntityBlock) newBlock).newBlockEntity(pos, state);
                if (blockEntity3 != null) {
                    addAndRegisterBlockEntity(blockEntity3);
                }
            } else {
                blockEntity2.setBlockState(state);
                updateBlockEntityTicker(blockEntity2);
            }
        }
        markUnsaved();
        return oldState;
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    @Deprecated
    public void addEntity(final Entity entity) {
    }

    private BlockEntity createBlockEntity(final BlockPos pos) {
        BlockState state = getBlockState(pos);
        if (!state.hasBlockEntity()) {
            return null;
        }
        return ((EntityBlock) state.getBlock()).newBlockEntity(pos, state);
    }

    @Override // net.minecraft.world.level.BlockGetter
    public BlockEntity getBlockEntity(final BlockPos pos) {
        return getBlockEntity(pos, EntityCreationType.CHECK);
    }

    public BlockEntity getBlockEntity(final BlockPos pos, final EntityCreationType creationType) {
        CompoundTag tag;
        BlockEntity promoted;
        BlockEntity blockEntity = this.blockEntities.get(pos);
        if (blockEntity == null && (tag = this.pendingBlockEntities.remove(pos)) != null && (promoted = promotePendingBlockEntity(pos, tag)) != null) {
            return promoted;
        }
        if (blockEntity == null) {
            if (creationType == EntityCreationType.IMMEDIATE) {
                blockEntity = createBlockEntity(pos);
                if (blockEntity != null) {
                    addAndRegisterBlockEntity(blockEntity);
                }
            }
        } else if (blockEntity.isRemoved()) {
            this.blockEntities.remove(pos);
            return null;
        }
        return blockEntity;
    }

    public void addAndRegisterBlockEntity(final BlockEntity blockEntity) {
        setBlockEntity(blockEntity);
        if (isInLevel()) {
            Level level = this.level;
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                addGameEventListener(blockEntity, serverLevel);
            }
            this.level.onBlockEntityAdded(blockEntity);
            updateBlockEntityTicker(blockEntity);
        }
    }

    private boolean isInLevel() {
        return this.loaded || this.level.isClientSide();
    }

    private boolean isTicking(final BlockPos pos) {
        if (!this.level.getWorldBorder().isWithinBounds(pos)) {
            return false;
        }
        Level level = this.level;
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            return getFullStatus().isOrAfter(FullChunkStatus.BLOCK_TICKING) && serverLevel.areEntitiesLoaded(ChunkPos.pack(pos));
        }
        return true;
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public void setBlockEntity(final BlockEntity blockEntity) {
        BlockPos pos = blockEntity.getBlockPos();
        BlockState blockState = getBlockState(pos);
        if (!blockState.hasBlockEntity()) {
            LOGGER.warn("Trying to set block entity {} at position {}, but state {} does not allow it", new Object[]{blockEntity, pos, blockState});
            return;
        }
        BlockState cachedBlockState = blockEntity.getBlockState();
        if (blockState != cachedBlockState) {
            if (!blockEntity.getType().isValid(blockState)) {
                LOGGER.warn("Trying to set block entity {} at position {}, but state {} does not allow it", new Object[]{blockEntity, pos, blockState});
                return;
            }
            if (blockState.getBlock() != cachedBlockState.getBlock()) {
                LOGGER.warn("Block state mismatch on block entity {} in position {}, {} != {}, updating", new Object[]{blockEntity, pos, blockState, cachedBlockState});
            }
            blockEntity.setBlockState(blockState);
        }
        blockEntity.setLevel(this.level);
        blockEntity.clearRemoved();
        BlockEntity previousEntry = this.blockEntities.put(pos.immutable(), blockEntity);
        if (previousEntry != null && previousEntry != blockEntity) {
            previousEntry.setRemoved();
        }
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public CompoundTag getBlockEntityNbtForSaving(final BlockPos blockPos, final HolderLookup.Provider registryAccess) {
        BlockEntity blockEntity = getBlockEntity(blockPos);
        if (blockEntity != null && !blockEntity.isRemoved()) {
            CompoundTag result = blockEntity.saveWithFullMetadata(this.level.registryAccess());
            result.putBoolean("keepPacked", false);
            return result;
        }
        CompoundTag result2 = this.pendingBlockEntities.get(blockPos);
        if (result2 != null) {
            result2 = result2.copy();
            result2.putBoolean("keepPacked", true);
        }
        return result2;
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public void removeBlockEntity(final BlockPos pos) {
        BlockEntity removeThis;
        if (isInLevel() && (removeThis = this.blockEntities.remove(pos)) != null) {
            Level level = this.level;
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                removeGameEventListener(removeThis, serverLevel);
                serverLevel.debugSynchronizers().dropBlockEntity(pos);
            }
            removeThis.setRemoved();
        }
        removeBlockEntityTicker(pos);
    }

    private <T extends BlockEntity> void removeGameEventListener(final T blockEntity, final ServerLevel level) {
        Block block = blockEntity.getBlockState().getBlock();
        if (block instanceof EntityBlock) {
            EntityBlock entityBlock = (EntityBlock) block;
            GameEventListener listener = entityBlock.getListener(level, blockEntity);
            if (listener != null) {
                int section = SectionPos.blockToSectionCoord(blockEntity.getBlockPos().getY());
                GameEventListenerRegistry listenerRegistry = getListenerRegistry(section);
                listenerRegistry.unregister(listener);
            }
        }
    }

    private void removeGameEventListenerRegistry(final int sectionY) {
        this.gameEventListenerRegistrySections.remove(sectionY);
    }

    private void removeBlockEntityTicker(final BlockPos pos) {
        RebindableTickingBlockEntityWrapper ticker = this.tickersInLevel.remove(pos);
        if (ticker != null) {
            ticker.rebind(NULL_TICKER);
        }
    }

    public void runPostLoad() {
        if (this.postLoad != null) {
            this.postLoad.run(this);
            this.postLoad = null;
        }
    }

    public boolean isEmpty() {
        return false;
    }

    public void replaceWithPacketData(final int chunkX, final int chunkZ, final ClientboundLevelChunkPacketData chunkData) {
        LevelChunkSection[] levelChunkSectionArr;
        FriendlyByteBuf buffer = chunkData.getReadBuffer();
        Map<Heightmap.Types, long[]> heightmaps = chunkData.getHeightmaps();
        clearAllBlockEntities();
        for (LevelChunkSection section : this.sections) {
            section.read(buffer);
        }
        heightmaps.forEach(this::setHeightmap);
        initializeLightSources();
        ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(problemPath(), LOGGER);
        try {
            chunkData.forEachBlockEntityTag(chunkX, chunkZ, pos, type, tag -> {
                BlockEntity blockEntity = getBlockEntity(pos, EntityCreationType.IMMEDIATE);
                if (blockEntity != null && tag != null && blockEntity.getType() == type) {
                    blockEntity.loadWithComponents(TagValueInput.create(reporter.forChild(blockEntity.problemPath()), this.level.registryAccess(), tag));
                }
            });
            reporter.close();
        } catch (Throwable th) {
            try {
                reporter.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public void replaceBiomes(final FriendlyByteBuf buffer) {
        LevelChunkSection[] levelChunkSectionArr;
        for (LevelChunkSection section : this.sections) {
            section.readBiomes(buffer);
        }
    }

    public void setLoaded(final boolean loaded) {
        this.loaded = loaded;
    }

    public Level getLevel() {
        return this.level;
    }

    public Map<BlockPos, BlockEntity> getBlockEntities() {
        return this.blockEntities;
    }

    public void postProcessGeneration(final ServerLevel level) {
        ChunkPos chunkPos = getPos();
        for (int sectionIndex = 0; sectionIndex < this.postProcessing.length; sectionIndex++) {
            ShortList postProcessingSection = this.postProcessing[sectionIndex];
            if (postProcessingSection != null) {
                ShortListIterator it = postProcessingSection.iterator();
                while (it.hasNext()) {
                    Short packedOffset = (Short) it.next();
                    BlockPos blockPos = ProtoChunk.unpackOffsetCoordinates(packedOffset.shortValue(), getSectionYFromSectionIndex(sectionIndex), chunkPos);
                    BlockState blockState = getBlockState(blockPos);
                    FluidState fluidState = blockState.getFluidState();
                    if (!fluidState.isEmpty()) {
                        fluidState.tick(level, blockPos, blockState);
                    }
                    if (blockState.getBlock() instanceof LiquidBlock) {
                        blockState.tick(level, blockPos, level.getRandom());
                    } else {
                        BlockState blockStateNew = Block.updateFromNeighbourShapes(blockState, level, blockPos);
                        if (blockStateNew != blockState) {
                            level.setBlock(blockPos, blockStateNew, 276);
                        }
                    }
                }
                postProcessingSection.clear();
            }
        }
        UnmodifiableIterator it2 = ImmutableList.copyOf(this.pendingBlockEntities.keySet()).iterator();
        while (it2.hasNext()) {
            BlockPos pos = (BlockPos) it2.next();
            getBlockEntity(pos);
        }
        this.pendingBlockEntities.clear();
        this.upgradeData.upgrade(this);
    }

    private BlockEntity promotePendingBlockEntity(final BlockPos pos, final CompoundTag tag) {
        BlockEntity blockEntity;
        BlockState state = getBlockState(pos);
        if ("DUMMY".equals(tag.getStringOr("id", LocalTime.ROOT_LOCALE))) {
            if (state.hasBlockEntity()) {
                blockEntity = ((EntityBlock) state.getBlock()).newBlockEntity(pos, state);
            } else {
                blockEntity = null;
                LOGGER.warn("Tried to load a DUMMY block entity @ {} but found not block entity block {} at location", pos, state);
            }
        } else {
            blockEntity = BlockEntity.loadStatic(pos, state, tag, this.level.registryAccess());
        }
        if (blockEntity != null) {
            blockEntity.setLevel(this.level);
            addAndRegisterBlockEntity(blockEntity);
        } else {
            LOGGER.warn("Tried to load a block entity for block {} but failed at location {}", state, pos);
        }
        return blockEntity;
    }

    public void unpackTicks(final long currentTick) {
        this.blockTicks.unpack(currentTick);
        this.fluidTicks.unpack(currentTick);
    }

    public void registerTickContainerInLevel(final ServerLevel level) {
        level.getBlockTicks().addContainer(this.chunkPos, this.blockTicks);
        level.getFluidTicks().addContainer(this.chunkPos, this.fluidTicks);
    }

    public void unregisterTickContainerFromLevel(final ServerLevel level) {
        level.getBlockTicks().removeContainer(this.chunkPos);
        level.getFluidTicks().removeContainer(this.chunkPos);
    }

    @Override // net.minecraft.util.debug.DebugValueSource
    public void registerDebugValues(final ServerLevel level, final DebugValueSource.Registration registration) {
        if (!getAllStarts().isEmpty()) {
            registration.register(DebugSubscriptions.STRUCTURES, () -> {
                List<DebugStructureInfo> structures = new ArrayList<>();
                for (StructureStart start : getAllStarts().values()) {
                    BoundingBox boundingBox = start.getBoundingBox();
                    List<StructurePiece> pieces = start.getPieces();
                    List<DebugStructureInfo.Piece> pieceInfos = new ArrayList<>(pieces.size());
                    int i = 0;
                    while (i < pieces.size()) {
                        boolean isStart = i == 0;
                        pieceInfos.add(new DebugStructureInfo.Piece(pieces.get(i).getBoundingBox(), isStart));
                        i++;
                    }
                    structures.add(new DebugStructureInfo(boundingBox, pieceInfos));
                }
                return structures;
            });
        }
        registration.register(DebugSubscriptions.RAIDS, () -> {
            return level.getRaids().getRaidCentersInChunk(this.chunkPos);
        });
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public ChunkStatus getPersistedStatus() {
        return ChunkStatus.FULL;
    }

    public FullChunkStatus getFullStatus() {
        if (this.fullStatus == null) {
            return FullChunkStatus.FULL;
        }
        return this.fullStatus.get();
    }

    public void setFullStatus(final Supplier<FullChunkStatus> fullStatus) {
        this.fullStatus = fullStatus;
    }

    public void clearAllBlockEntities() {
        this.blockEntities.values().forEach((v0) -> {
            v0.setRemoved();
        });
        this.blockEntities.clear();
        this.tickersInLevel.values().forEach(ticker -> {
            ticker.rebind(NULL_TICKER);
        });
        this.tickersInLevel.clear();
    }

    public void registerAllBlockEntitiesAfterLevelLoad() {
        this.blockEntities.values().forEach(blockEntity -> {
            Level patt0$temp = this.level;
            if (patt0$temp instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) patt0$temp;
                addGameEventListener(blockEntity, serverLevel);
            }
            this.level.onBlockEntityAdded(blockEntity);
            updateBlockEntityTicker(blockEntity);
        });
    }

    private <T extends BlockEntity> void addGameEventListener(final T blockEntity, final ServerLevel level) {
        Block block = blockEntity.getBlockState().getBlock();
        if (block instanceof EntityBlock) {
            EntityBlock entityBlock = (EntityBlock) block;
            GameEventListener listener = entityBlock.getListener(level, blockEntity);
            if (listener != null) {
                getListenerRegistry(SectionPos.blockToSectionCoord(blockEntity.getBlockPos().getY())).register(listener);
            }
        }
    }

    private <T extends BlockEntity> void updateBlockEntityTicker(final T blockEntity) {
        BlockState state = blockEntity.getBlockState();
        BlockEntityTicker<T> ticker = state.getTicker(this.level, blockEntity.getType());
        if (ticker == null) {
            removeBlockEntityTicker(blockEntity.getBlockPos());
        } else {
            this.tickersInLevel.compute(blockEntity.getBlockPos(), blockPos, existingTicker -> {
                TickingBlockEntity actualTicker = createTicker(blockEntity, ticker);
                if (existingTicker != null) {
                    existingTicker.rebind(actualTicker);
                    return existingTicker;
                } else if (isInLevel()) {
                    RebindableTickingBlockEntityWrapper result = new RebindableTickingBlockEntityWrapper(actualTicker);
                    this.level.addBlockEntityTicker(result);
                    return result;
                } else {
                    return null;
                }
            });
        }
    }

    private <T extends BlockEntity> TickingBlockEntity createTicker(final T blockEntity, final BlockEntityTicker<T> ticker) {
        return new BoundTickingBlockEntity(this, blockEntity, ticker);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/chunk/LevelChunk$BoundTickingBlockEntity.class */
    public class BoundTickingBlockEntity<T extends BlockEntity> implements TickingBlockEntity {
        private final T blockEntity;
        private final BlockEntityTicker<T> ticker;
        private boolean loggedInvalidBlockState;
        final /* synthetic */ LevelChunk this$0;

        private BoundTickingBlockEntity(final LevelChunk this$0, final T blockEntity, final BlockEntityTicker<T> ticker) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.blockEntity = blockEntity;
            this.ticker = ticker;
        }

        @Override // net.minecraft.world.level.block.entity.TickingBlockEntity
        public void tick() {
            if (!this.blockEntity.isRemoved() && this.blockEntity.hasLevel()) {
                BlockPos pos = this.blockEntity.getBlockPos();
                if (this.this$0.isTicking(pos)) {
                    try {
                        ProfilerFiller profiler = Profiler.get();
                        profiler.push(this::getType);
                        BlockState blockState = this.this$0.getBlockState(pos);
                        if (this.blockEntity.getType().isValid(blockState)) {
                            this.ticker.tick(this.this$0.level, this.blockEntity.getBlockPos(), blockState, this.blockEntity);
                            this.loggedInvalidBlockState = false;
                        } else if (!this.loggedInvalidBlockState) {
                            this.loggedInvalidBlockState = true;
                            LevelChunk.LOGGER.warn("Block entity {} @ {} state {} invalid for ticking:", new Object[]{LogUtils.defer(this::getType), LogUtils.defer(this::getPos), blockState});
                        }
                        profiler.pop();
                    } catch (Throwable t) {
                        CrashReport report = CrashReport.forThrowable(t, "Ticking block entity");
                        CrashReportCategory category = report.addCategory("Block entity being ticked");
                        this.blockEntity.fillCrashReportCategory(category);
                        throw new ReportedException(report);
                    }
                }
            }
        }

        @Override // net.minecraft.world.level.block.entity.TickingBlockEntity
        public boolean isRemoved() {
            return this.blockEntity.isRemoved();
        }

        @Override // net.minecraft.world.level.block.entity.TickingBlockEntity
        public BlockPos getPos() {
            return this.blockEntity.getBlockPos();
        }

        @Override // net.minecraft.world.level.block.entity.TickingBlockEntity
        public String getType() {
            return this.blockEntity.typeHolder().getRegisteredName();
        }

        public String toString() {
            return "Level ticker for " + getType() + "@" + String.valueOf(getPos());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/chunk/LevelChunk$RebindableTickingBlockEntityWrapper.class */
    public static class RebindableTickingBlockEntityWrapper implements TickingBlockEntity {
        private TickingBlockEntity ticker;

        private RebindableTickingBlockEntityWrapper(final TickingBlockEntity ticker) {
            this.ticker = ticker;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void rebind(final TickingBlockEntity ticker) {
            this.ticker = ticker;
        }

        @Override // net.minecraft.world.level.block.entity.TickingBlockEntity
        public void tick() {
            this.ticker.tick();
        }

        @Override // net.minecraft.world.level.block.entity.TickingBlockEntity
        public boolean isRemoved() {
            return this.ticker.isRemoved();
        }

        @Override // net.minecraft.world.level.block.entity.TickingBlockEntity
        public BlockPos getPos() {
            return this.ticker.getPos();
        }

        @Override // net.minecraft.world.level.block.entity.TickingBlockEntity
        public String getType() {
            return this.ticker.getType();
        }

        public String toString() {
            return String.valueOf(this.ticker) + " <wrapped>";
        }
    }
}
