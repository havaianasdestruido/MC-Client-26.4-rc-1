package net.minecraft.client.renderer.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/* loaded from: client (1).jar:net/minecraft/client/renderer/block/BlockAndTintGetter.class */
public interface BlockAndTintGetter extends BlockAndLightGetter {
    public static final BlockAndTintGetter EMPTY = new BlockAndTintGetter() { // from class: net.minecraft.client.renderer.block.BlockAndTintGetter.1
        @Override // net.minecraft.client.renderer.block.BlockAndTintGetter
        public CardinalLighting cardinalLighting() {
            return CardinalLighting.DEFAULT;
        }

        @Override // net.minecraft.world.level.BlockAndLightGetter
        public LevelLightEngine getLightEngine() {
            return LevelLightEngine.EMPTY;
        }

        @Override // net.minecraft.client.renderer.block.BlockAndTintGetter
        public int getBlockTint(final BlockPos pos, final ColorResolver color) {
            return -1;
        }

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
        public int getHeight() {
            return 0;
        }

        @Override // net.minecraft.world.level.LevelHeightAccessor
        public int getMinY() {
            return 0;
        }
    };

    CardinalLighting cardinalLighting();

    int getBlockTint(BlockPos pos, ColorResolver color);
}
