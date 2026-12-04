package net.minecraft.world.level.chunk;

import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.ticks.BlackholeTickAccess;
import net.minecraft.world.ticks.TickContainerAccess;

/* loaded from: client (1).jar:net/minecraft/world/level/chunk/ImposterProtoChunk.class */
public class ImposterProtoChunk extends ProtoChunk {
    private final LevelChunk wrapped;

    public ImposterProtoChunk(final LevelChunk wrapped) {
        super(wrapped.getPos(), UpgradeData.EMPTY, wrapped.levelHeightAccessor, wrapped.getLevel().palettedContainerFactory(), wrapped.getBlendingData());
        this.wrapped = wrapped;
    }

    @Override // net.minecraft.world.level.chunk.ProtoChunk, net.minecraft.world.level.BlockGetter
    public BlockEntity getBlockEntity(final BlockPos pos) {
        return this.wrapped.getBlockEntity(pos);
    }

    @Override // net.minecraft.world.level.chunk.ProtoChunk, net.minecraft.world.level.BlockGetter
    public BlockState getBlockState(final BlockPos pos) {
        return this.wrapped.getBlockState(pos);
    }

    @Override // net.minecraft.world.level.chunk.ProtoChunk, net.minecraft.world.level.BlockGetter
    public FluidState getFluidState(final BlockPos pos) {
        return this.wrapped.getFluidState(pos);
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public LevelChunkSection getSection(final int sectionIndex) {
        return super.getSection(sectionIndex);
    }

    @Override // net.minecraft.world.level.chunk.ProtoChunk, net.minecraft.world.level.chunk.ChunkAccess
    public BlockState setBlockState(final BlockPos pos, final BlockState state, final int flags) {
        return null;
    }

    @Override // net.minecraft.world.level.chunk.ProtoChunk, net.minecraft.world.level.chunk.ChunkAccess
    public void setBlockEntity(final BlockEntity blockEntity) {
    }

    @Override // net.minecraft.world.level.chunk.ProtoChunk, net.minecraft.world.level.chunk.ChunkAccess
    public void addEntity(final Entity entity) {
    }

    @Override // net.minecraft.world.level.chunk.ProtoChunk
    public void setPersistedStatus(final ChunkStatus status) {
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public LevelChunkSection[] getSections() {
        return this.wrapped.getSections();
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public void setHeightmap(final Heightmap.Types key, final long[] data) {
    }

    private Heightmap.Types fixType(final Heightmap.Types type) {
        if (type == Heightmap.Types.WORLD_SURFACE_WG) {
            return Heightmap.Types.WORLD_SURFACE;
        }
        if (type == Heightmap.Types.OCEAN_FLOOR_WG) {
            return Heightmap.Types.OCEAN_FLOOR;
        }
        return type;
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public Heightmap getOrCreateHeightmapUnprimed(final Heightmap.Types type) {
        return this.wrapped.getOrCreateHeightmapUnprimed(type);
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public Heightmap getHeightmap(final Heightmap.Types type) {
        return this.wrapped.getHeightmap(fixType(type));
    }

    @Override // net.minecraft.world.level.chunk.ProtoChunk, net.minecraft.world.level.chunk.ChunkAccess, net.minecraft.world.level.biome.BiomeResolver
    public Holder<Biome> getBiome(final int x, final int y, final int z) {
        return this.wrapped.getBiome(x, y, z);
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public ChunkPos getPos() {
        return this.wrapped.getPos();
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess, net.minecraft.world.level.chunk.StructureAccess
    public StructureStart getStartForStructure(final Structure structure) {
        return this.wrapped.getStartForStructure(structure);
    }

    @Override // net.minecraft.world.level.chunk.ProtoChunk, net.minecraft.world.level.chunk.ChunkAccess, net.minecraft.world.level.chunk.StructureAccess
    public void setStartForStructure(final Structure structure, final StructureStart structureStart) {
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public Map<Structure, StructureStart> getAllStarts() {
        return this.wrapped.getAllStarts();
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public void setAllStarts(final Map<Structure, StructureStart> starts) {
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess, net.minecraft.world.level.chunk.StructureAccess
    public LongSet getReferencesForStructure(final Structure structure) {
        return this.wrapped.getReferencesForStructure(structure);
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess, net.minecraft.world.level.chunk.StructureAccess
    public void addReferenceForStructure(final Structure structure, final long reference) {
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess, net.minecraft.world.level.chunk.StructureAccess
    public Map<Structure, LongSet> getAllReferences() {
        return this.wrapped.getAllReferences();
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess, net.minecraft.world.level.chunk.StructureAccess
    public void setAllReferences(final Map<Structure, LongSet> data) {
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public void markUnsaved() {
        this.wrapped.markUnsaved();
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public boolean canBeSerialized() {
        return false;
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public boolean tryMarkSaved() {
        return false;
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public boolean isUnsaved() {
        return false;
    }

    @Override // net.minecraft.world.level.chunk.ProtoChunk, net.minecraft.world.level.chunk.ChunkAccess
    public ChunkStatus getPersistedStatus() {
        return this.wrapped.getPersistedStatus();
    }

    @Override // net.minecraft.world.level.chunk.ProtoChunk, net.minecraft.world.level.chunk.ChunkAccess
    public void removeBlockEntity(final BlockPos pos) {
    }

    @Override // net.minecraft.world.level.chunk.ProtoChunk, net.minecraft.world.level.chunk.ChunkAccess
    public void markPosForPostProcessing(final BlockPos blockPos) {
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public void setBlockEntityNbt(final CompoundTag entityTag) {
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public CompoundTag getBlockEntityNbt(final BlockPos blockPos) {
        return this.wrapped.getBlockEntityNbt(blockPos);
    }

    @Override // net.minecraft.world.level.chunk.ProtoChunk, net.minecraft.world.level.chunk.ChunkAccess
    public CompoundTag getBlockEntityNbtForSaving(final BlockPos blockPos, final HolderLookup.Provider registryAccess) {
        return this.wrapped.getBlockEntityNbtForSaving(blockPos, registryAccess);
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public void findBlocks(final Predicate<BlockState> predicate, final BiConsumer<BlockPos, BlockState> consumer) {
        this.wrapped.findBlocks(predicate, consumer);
    }

    @Override // net.minecraft.world.level.chunk.ProtoChunk, net.minecraft.world.level.chunk.ChunkAccess
    public TickContainerAccess<Block> getBlockTicks() {
        return BlackholeTickAccess.emptyContainer();
    }

    @Override // net.minecraft.world.level.chunk.ProtoChunk, net.minecraft.world.level.chunk.ChunkAccess
    public TickContainerAccess<Fluid> getFluidTicks() {
        return BlackholeTickAccess.emptyContainer();
    }

    @Override // net.minecraft.world.level.chunk.ProtoChunk, net.minecraft.world.level.chunk.ChunkAccess
    public ChunkAccess.PackedTicks getTicksForSerialization(final long currentTick) {
        return this.wrapped.getTicksForSerialization(currentTick);
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public BlendingData getBlendingData() {
        return this.wrapped.getBlendingData();
    }

    public LevelChunk getWrapped() {
        return this.wrapped;
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public boolean isLightCorrect() {
        return this.wrapped.isLightCorrect();
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public void setLightCorrect(final boolean isLightCorrect) {
        this.wrapped.setLightCorrect(isLightCorrect);
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public void fillBiomes(final BiomeResolver biomeResolver) {
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public void initializeLightSources() {
        this.wrapped.initializeLightSources();
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess, net.minecraft.world.level.chunk.LightChunk
    public ChunkSkyLightSources getSkyLightSources() {
        return this.wrapped.getSkyLightSources();
    }
}
