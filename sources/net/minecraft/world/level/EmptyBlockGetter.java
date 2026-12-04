package net.minecraft.world.level;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/* loaded from: client (1).jar:net/minecraft/world/level/EmptyBlockGetter.class */
public enum EmptyBlockGetter implements BlockGetter {
    INSTANCE;

    @Override // net.minecraft.world.level.BlockGetter
    public BlockEntity getBlockEntity(final BlockPos pos) {
        return null;
    }

    @Override // net.minecraft.world.level.BlockGetter
    public BlockState getBlockState(final BlockPos pos) {
        return Blocks.AIR.defaultBlockState();
    }

    @Override // net.minecraft.world.level.BlockGetter
    public FluidState getFluidState(final BlockPos pos) {
        return Fluids.EMPTY.defaultFluidState();
    }

    @Override // net.minecraft.world.level.LevelHeightAccessor
    public int getMinY() {
        return 0;
    }

    @Override // net.minecraft.world.level.LevelHeightAccessor
    public int getHeight() {
        return 0;
    }
}
