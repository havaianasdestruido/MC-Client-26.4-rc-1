package net.minecraft.world.level.block;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.BlockUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/GrowingPlantBodyBlock.class */
public abstract class GrowingPlantBodyBlock extends GrowingPlantBlock implements BonemealableBlock {
    /* JADX INFO: Access modifiers changed from: protected */
    public GrowingPlantBodyBlock(final BlockBehaviour.Properties properties, final Direction growthDirection, final VoxelShape shape, final boolean scheduleFluidTicks) {
        super(properties, growthDirection, shape, scheduleFluidTicks);
    }

    protected BlockState updateHeadAfterConvertedFromBody(final BlockState bodyState, final BlockState headState) {
        return headState;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (directionToNeighbour == this.growthDirection.getOpposite() && !state.canSurvive(level, pos)) {
            ticks.scheduleTick(pos, this, 1);
        }
        GrowingPlantHeadBlock headBlock = getHeadBlock();
        if (directionToNeighbour == this.growthDirection && !neighbourState.is((BlockState) this) && !neighbourState.is((BlockState) headBlock)) {
            return updateHeadAfterConvertedFromBody(state, headBlock.getStateForPlacement(random));
        }
        if (this.scheduleFluidTicks) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        return new ItemStack(getHeadBlock());
    }

    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
        Optional<BlockPos> headPos = getHeadPos(level, pos, state.getBlock());
        if (headPos.isEmpty()) {
            return false;
        }
        BlockPos growthPos = headPos.get().relative(this.growthDirection);
        return getHeadBlock().canGrowInto(level.getBlockState(growthPos)) && level.isInsideBuildHeight(growthPos);
    }

    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        return true;
    }

    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        Optional<BlockPos> headPos = getHeadPos(level, pos, state.getBlock());
        if (headPos.isPresent()) {
            BlockState forwardState = level.getBlockState(headPos.get());
            ((GrowingPlantHeadBlock) forwardState.getBlock()).performBonemeal(level, random, headPos.get(), forwardState, source);
        }
    }

    private Optional<BlockPos> getHeadPos(final BlockGetter level, final BlockPos pos, final Block bodyBlock) {
        return BlockUtil.getTopConnectedBlock(level, pos, bodyBlock, this.growthDirection, getHeadBlock());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean canBeReplaced(final BlockState state, final BlockPlaceContext context) {
        boolean result = super.canBeReplaced(state, context);
        if (result && context.getItemInHand().is((ItemStack) getHeadBlock().asItem())) {
            return false;
        }
        return result;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.GrowingPlantBlock
    public Block getBodyBlock() {
        return this;
    }
}
