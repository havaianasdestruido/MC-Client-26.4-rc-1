package net.minecraft.client.renderer.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;

/* loaded from: client (1).jar:net/minecraft/client/renderer/block/MovingBlockRenderState.class */
public class MovingBlockRenderState implements BlockAndTintGetter {
    public Holder<Biome> biome;
    public BlockPos randomSeedPos = BlockPos.ZERO;
    public BlockPos blockPos = BlockPos.ZERO;
    public BlockState blockState = Blocks.AIR.defaultBlockState();
    public CardinalLighting cardinalLighting = CardinalLighting.DEFAULT;
    public LevelLightEngine lightEngine = LevelLightEngine.EMPTY;

    @Override // net.minecraft.client.renderer.block.BlockAndTintGetter
    public CardinalLighting cardinalLighting() {
        return this.cardinalLighting;
    }

    @Override // net.minecraft.world.level.BlockAndLightGetter
    public LevelLightEngine getLightEngine() {
        return this.lightEngine;
    }

    @Override // net.minecraft.client.renderer.block.BlockAndTintGetter
    public int getBlockTint(final BlockPos pos, final ColorResolver color) {
        if (this.biome == null) {
            return -1;
        }
        return color.getColor(this.biome.value(), pos.getX(), pos.getZ());
    }

    @Override // net.minecraft.world.level.BlockGetter
    public BlockEntity getBlockEntity(final BlockPos pos) {
        return null;
    }

    @Override // net.minecraft.world.level.BlockGetter
    public BlockState getBlockState(final BlockPos pos) {
        if (pos.equals(this.blockPos)) {
            return this.blockState;
        }
        return Blocks.AIR.defaultBlockState();
    }

    @Override // net.minecraft.world.level.BlockGetter
    public FluidState getFluidState(final BlockPos pos) {
        return getBlockState(pos).getFluidState();
    }

    @Override // net.minecraft.world.level.LevelHeightAccessor
    public int getHeight() {
        return 1;
    }

    @Override // net.minecraft.world.level.LevelHeightAccessor
    public int getMinY() {
        return this.blockPos.getY();
    }
}
