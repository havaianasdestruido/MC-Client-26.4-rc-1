package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/KelpBlock.class */
public class KelpBlock extends GrowingPlantHeadBlock implements LiquidBlockContainer {
    private static final double GROW_PER_TICK_PROBABILITY = 0.14d;
    private static final VoxelShape SHAPE = Block.column(16.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 9.0d);

    /* JADX INFO: Access modifiers changed from: protected */
    public KelpBlock(final BlockBehaviour.Properties properties) {
        super(properties, Direction.UP, SHAPE, true, GROW_PER_TICK_PROBABILITY);
    }

    @Override // net.minecraft.world.level.block.GrowingPlantHeadBlock
    protected boolean canGrowInto(final BlockState state) {
        return state.is((BlockState) Blocks.WATER);
    }

    @Override // net.minecraft.world.level.block.GrowingPlantBlock
    protected Block getBodyBlock() {
        return Blocks.KELP_PLANT;
    }

    @Override // net.minecraft.world.level.block.GrowingPlantBlock
    protected boolean canAttachTo(final BlockState state) {
        return !state.is((TagKey) BlockTags.CANNOT_SUPPORT_KELP);
    }

    @Override // net.minecraft.world.level.block.LiquidBlockContainer
    public boolean canPlaceLiquid(final LivingEntity user, final BlockGetter level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
        return false;
    }

    @Override // net.minecraft.world.level.block.LiquidBlockContainer
    public boolean placeLiquid(final LevelAccessor level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
        return false;
    }

    @Override // net.minecraft.world.level.block.GrowingPlantHeadBlock
    protected int getBlocksToGrowWhenBonemealed(final RandomSource random) {
        return 1;
    }

    @Override // net.minecraft.world.level.block.GrowingPlantBlock, net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        FluidState fluidState = context.getClickedFluidState();
        if (fluidState.is((TagKey) FluidTags.WATER) && fluidState.isFull()) {
            return super.getStateForPlacement(context);
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public FluidState getFluidState(final BlockState state) {
        return Fluids.WATER.getSource();
    }
}
