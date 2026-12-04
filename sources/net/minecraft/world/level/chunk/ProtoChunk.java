package net.minecraft.world.level.chunk;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.NoiseBiomeChunk;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RetroGen;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.lighting.LightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.ProtoChunkTicks;
import net.minecraft.world.ticks.TickContainerAccess;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/chunk/ProtoChunk.class */
public class ProtoChunk extends ChunkAccess {
    private static final Logger LOGGER = LogUtils.getLogger();
    private volatile LevelLightEngine lightEngine;
    private volatile ChunkStatus status;
    private final List<CompoundTag> entities;
    private RetroGen retroGen;
    private NoiseBiomeChunk noiseBiomeChunk;
    private final ProtoChunkTicks<Block> blockTicks;
    private final ProtoChunkTicks<Fluid> fluidTicks;

    public ProtoChunk(final ChunkPos chunkPos, final UpgradeData upgradeData, final LevelHeightAccessor levelHeightAccessor, final PalettedContainerFactory containerFactory, final BlendingData blendingData) {
        this(chunkPos, upgradeData, null, new ProtoChunkTicks(), new ProtoChunkTicks(), levelHeightAccessor, containerFactory, blendingData);
    }

    public ProtoChunk(final ChunkPos chunkPos, final UpgradeData upgradeData, final LevelChunkSection[] sections, final ProtoChunkTicks<Block> blockTicks, final ProtoChunkTicks<Fluid> fluidTicks, final LevelHeightAccessor levelHeightAccessor, final PalettedContainerFactory containerFactory, final BlendingData blendingData) {
        super(chunkPos, upgradeData, levelHeightAccessor, containerFactory, 0L, sections, blendingData);
        this.status = ChunkStatus.EMPTY;
        this.entities = new ArrayList();
        this.blockTicks = blockTicks;
        this.fluidTicks = fluidTicks;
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

    @Override // net.minecraft.world.level.BlockGetter
    public BlockState getBlockState(final BlockPos pos) {
        int y = pos.getY();
        if (isOutsideBuildHeight(y)) {
            return Blocks.VOID_AIR.defaultBlockState();
        }
        LevelChunkSection section = getSection(getSectionIndex(y));
        if (section.hasOnlyAir()) {
            return Blocks.AIR.defaultBlockState();
        }
        return section.getBlockState(pos.getX() & 15, y & 15, pos.getZ() & 15);
    }

    @Override // net.minecraft.world.level.BlockGetter
    public FluidState getFluidState(final BlockPos pos) {
        int y = pos.getY();
        if (isOutsideBuildHeight(y)) {
            return Fluids.EMPTY.defaultFluidState();
        }
        LevelChunkSection section = getSection(getSectionIndex(y));
        if (section.hasOnlyAir()) {
            return Fluids.EMPTY.defaultFluidState();
        }
        return section.getFluidState(pos.getX() & 15, y & 15, pos.getZ() & 15);
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public BlockState setBlockState(final BlockPos pos, final BlockState state, final int flags) {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        if (isOutsideBuildHeight(y)) {
            return Blocks.VOID_AIR.defaultBlockState();
        }
        int sectionIndex = getSectionIndex(y);
        LevelChunkSection section = getSection(sectionIndex);
        boolean wasEmpty = section.hasOnlyAir();
        if (wasEmpty && state.is((BlockState) Blocks.AIR)) {
            return state;
        }
        int localX = SectionPos.sectionRelative(x);
        int localY = SectionPos.sectionRelative(y);
        int localZ = SectionPos.sectionRelative(z);
        BlockState oldState = section.setBlockState(localX, localY, localZ, state);
        if (this.status.isOrAfter(ChunkStatus.INITIALIZE_LIGHT)) {
            boolean isEmpty = section.hasOnlyAir();
            if (isEmpty != wasEmpty) {
                this.lightEngine.updateSectionStatus(pos, isEmpty);
            }
            if (LightEngine.hasDifferentLightProperties(oldState, state)) {
                this.skyLightSources.update(this, localX, y, localZ);
                this.lightEngine.checkBlock(pos);
            }
        }
        EnumSet<Heightmap.Types> heightmapsAfter = getPersistedStatus().heightmapsAfter();
        EnumSet<Heightmap.Types> toPrime = null;
        Iterator it = heightmapsAfter.iterator();
        while (it.hasNext()) {
            Heightmap.Types type = (Heightmap.Types) it.next();
            Heightmap heightmap = this.heightmaps.get(type);
            if (heightmap == null) {
                if (toPrime == null) {
                    toPrime = EnumSet.noneOf(Heightmap.Types.class);
                }
                toPrime.add(type);
            } else {
                heightmap.update(localX, y, localZ, state);
            }
        }
        if (toPrime != null) {
            Heightmap.primeHeightmaps(this, toPrime);
        }
        return oldState;
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public void setBlockEntity(final BlockEntity blockEntity) {
        this.pendingBlockEntities.remove(blockEntity.getBlockPos());
        this.blockEntities.put(blockEntity.getBlockPos(), blockEntity);
    }

    @Override // net.minecraft.world.level.BlockGetter
    public BlockEntity getBlockEntity(final BlockPos pos) {
        return this.blockEntities.get(pos);
    }

    public Map<BlockPos, BlockEntity> getBlockEntities() {
        return this.blockEntities;
    }

    public void addEntity(final CompoundTag tag) {
        this.entities.add(tag);
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public void addEntity(final Entity entity) {
        if (entity.isPassenger()) {
            return;
        }
        ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(entity.problemPath(), LOGGER);
        try {
            TagValueOutput output = TagValueOutput.createWithContext(reporter, entity.registryAccess());
            entity.save(output);
            addEntity(output.buildResult());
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

    @Override // net.minecraft.world.level.chunk.ChunkAccess, net.minecraft.world.level.chunk.StructureAccess
    public void setStartForStructure(final Structure structure, final StructureStart structureStart) {
        RetroGen retroGen = getRetroGen();
        if (retroGen != null) {
            BoundingBox boundingBox = structureStart.getBoundingBox();
            LevelHeightAccessor heightAccessor = getHeightAccessorForGeneration();
            if (boundingBox.minY() < heightAccessor.getMinY() || boundingBox.maxY() > heightAccessor.getMaxY()) {
                return;
            }
        }
        super.setStartForStructure(structure, structureStart);
    }

    public List<CompoundTag> getEntities() {
        return this.entities;
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public ChunkStatus getPersistedStatus() {
        return this.status;
    }

    public void setPersistedStatus(final ChunkStatus status) {
        this.status = status;
        markUnsaved();
    }

    public ChunkStatus updateRetroGenStatus(final ChunkStatus status) {
        if (this.retroGen != null) {
            ChunkStatus nextStatus = this.retroGen.getNextStatus(status);
            if (nextStatus.isOrAfter(this.retroGen.targetStatus())) {
                setRetroGen(null);
                markUnsaved();
            }
            return nextStatus;
        }
        return status;
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess, net.minecraft.world.level.biome.BiomeResolver
    public Holder<Biome> getBiome(final int x, final int y, final int z) {
        if (getHighestGeneratedStatus().isOrAfter(ChunkStatus.BIOMES)) {
            return super.getBiome(x, y, z);
        }
        throw new IllegalStateException("Asking for biomes before we have biomes");
    }

    public static short packOffsetCoordinates(final BlockPos pos) {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        int dx = x & 15;
        int dy = y & 15;
        int dz = z & 15;
        return (short) (dx | (dy << 4) | (dz << 8));
    }

    public static BlockPos unpackOffsetCoordinates(final short packedData, final int sectionY, final ChunkPos chunkPos) {
        int posX = SectionPos.sectionToBlockCoord(chunkPos.x(), packedData & 15);
        int posY = SectionPos.sectionToBlockCoord(sectionY, (packedData >>> 4) & 15);
        int posZ = SectionPos.sectionToBlockCoord(chunkPos.z(), (packedData >>> 8) & 15);
        return new BlockPos(posX, posY, posZ);
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public void markPosForPostProcessing(final BlockPos blockPos) {
        if (isInsideBuildHeight(blockPos)) {
            ChunkAccess.getOrCreateOffsetList(this.postProcessing, getSectionIndex(blockPos.getY())).add(packOffsetCoordinates(blockPos));
        }
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public void addPackedPostProcess(final ShortList packedOffsets, final int sectionIndex) {
        ChunkAccess.getOrCreateOffsetList(this.postProcessing, sectionIndex).addAll(packedOffsets);
    }

    public Map<BlockPos, CompoundTag> getBlockEntityNbts() {
        return Collections.unmodifiableMap(this.pendingBlockEntities);
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public CompoundTag getBlockEntityNbtForSaving(final BlockPos blockPos, final HolderLookup.Provider registryAccess) {
        BlockEntity blockEntity = getBlockEntity(blockPos);
        if (blockEntity != null) {
            return blockEntity.saveWithFullMetadata(registryAccess);
        }
        return this.pendingBlockEntities.get(blockPos);
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public void removeBlockEntity(final BlockPos pos) {
        this.blockEntities.remove(pos);
        this.pendingBlockEntities.remove(pos);
    }

    public void setLightEngine(final LevelLightEngine lightEngine) {
        this.lightEngine = lightEngine;
    }

    public void setRetroGen(final RetroGen retroGen) {
        this.retroGen = retroGen;
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public RetroGen getRetroGen() {
        return this.retroGen;
    }

    private static <T> LevelChunkTicks<T> unpackTicks(final ProtoChunkTicks<T> ticks) {
        return new LevelChunkTicks<>(ticks.scheduledTicks());
    }

    public LevelChunkTicks<Block> unpackBlockTicks() {
        return unpackTicks(this.blockTicks);
    }

    public LevelChunkTicks<Fluid> unpackFluidTicks() {
        return unpackTicks(this.fluidTicks);
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public LevelHeightAccessor getHeightAccessorForGeneration() {
        if (isUpgrading()) {
            return RetroGen.UPGRADE_HEIGHT_ACCESSOR;
        }
        return this;
    }

    public NoiseBiomeChunk getNoiseBiomeChunk() {
        return this.noiseBiomeChunk;
    }

    public void setNoiseBiomeChunk(final NoiseBiomeChunk noiseBiomeChunk) {
        this.noiseBiomeChunk = noiseBiomeChunk;
    }

    public void fillNoiseBiomesFromNoise(final PalettedContainerFactory containerFactory, final NoiseBiomeResolver noiseBiomeResolver) {
        if (this.noiseBiomeChunk == null) {
            this.noiseBiomeChunk = new NoiseBiomeChunk(this, getPos(), containerFactory);
        }
        this.noiseBiomeChunk.fillSections(containerFactory, noiseBiomeResolver, getHeightAccessorForGeneration());
    }
}
