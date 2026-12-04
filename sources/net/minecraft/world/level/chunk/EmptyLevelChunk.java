package net.minecraft.world.level.chunk;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/* loaded from: client (1).jar:net/minecraft/world/level/chunk/EmptyLevelChunk.class */
public class EmptyLevelChunk extends LevelChunk {
    private final Holder<Biome> biome;

    public EmptyLevelChunk(final Level level, final ChunkPos pos, final Holder<Biome> biome) {
        super(level, pos);
        this.biome = biome;
    }

    @Override // net.minecraft.world.level.chunk.LevelChunk, net.minecraft.world.level.BlockGetter
    public BlockState getBlockState(final BlockPos pos) {
        return Blocks.VOID_AIR.defaultBlockState();
    }

    @Override // net.minecraft.world.level.chunk.LevelChunk, net.minecraft.world.level.chunk.ChunkAccess
    public BlockState setBlockState(final BlockPos pos, final BlockState state, final int flags) {
        return null;
    }

    @Override // net.minecraft.world.level.chunk.LevelChunk, net.minecraft.world.level.BlockGetter
    public FluidState getFluidState(final BlockPos pos) {
        return Fluids.EMPTY.defaultFluidState();
    }

    @Override // net.minecraft.world.level.BlockGetter
    public int getLightEmission(final BlockPos pos) {
        return 0;
    }

    @Override // net.minecraft.world.level.chunk.LevelChunk
    public BlockEntity getBlockEntity(final BlockPos pos, final LevelChunk.EntityCreationType creationType) {
        return null;
    }

    @Override // net.minecraft.world.level.chunk.LevelChunk
    public void addAndRegisterBlockEntity(final BlockEntity blockEntity) {
    }

    @Override // net.minecraft.world.level.chunk.LevelChunk, net.minecraft.world.level.chunk.ChunkAccess
    public void setBlockEntity(final BlockEntity blockEntity) {
    }

    @Override // net.minecraft.world.level.chunk.LevelChunk, net.minecraft.world.level.chunk.ChunkAccess
    public void removeBlockEntity(final BlockPos pos) {
    }

    @Override // net.minecraft.world.level.chunk.LevelChunk
    public boolean isEmpty() {
        return true;
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess
    public boolean isYSpaceEmpty(final int yStartInclusive, final int yEndInclusive) {
        return true;
    }

    @Override // net.minecraft.world.level.chunk.LevelChunk
    public FullChunkStatus getFullStatus() {
        return FullChunkStatus.FULL;
    }

    @Override // net.minecraft.world.level.chunk.ChunkAccess, net.minecraft.world.level.biome.BiomeResolver
    public Holder<Biome> getBiome(final int x, final int y, final int z) {
        return this.biome;
    }
}
