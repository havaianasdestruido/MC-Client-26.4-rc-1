package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/GrowingPlantHeadBlock.class */
public abstract class GrowingPlantHeadBlock extends GrowingPlantBlock implements BonemealableBlock {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_25;
    public static final int MAX_AGE = 25;
    private final double growPerTickProbability;

    protected abstract int getBlocksToGrowWhenBonemealed(final RandomSource random);

    /* JADX INFO: Access modifiers changed from: protected */
    public abstract boolean canGrowInto(final BlockState state);

    /* JADX INFO: Access modifiers changed from: protected */
    public GrowingPlantHeadBlock(final BlockBehaviour.Properties properties, final Direction growthDirection, final VoxelShape shape, final boolean scheduleFluidTicks, final double growPerTickProbability) {
        super(properties, growthDirection, shape, scheduleFluidTicks);
        this.growPerTickProbability = growPerTickProbability;
        registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
    }

    @Override // net.minecraft.world.level.block.GrowingPlantBlock
    public BlockState getStateForPlacement(final RandomSource random) {
        return defaultBlockState().setValue(AGE, Integer.valueOf(random.nextInt(25)));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean isRandomlyTicking(final BlockState state) {
        return ((Integer) state.getValue(AGE)).intValue() < 25;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (((Integer) state.getValue(AGE)).intValue() < 25 && random.nextDouble() < this.growPerTickProbability) {
            BlockPos growthPos = pos.relative(this.growthDirection);
            if (canGrowInto(level.getBlockState(growthPos))) {
                level.setBlockAndUpdate(growthPos, getGrowIntoState(state, level.getRandom()));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BlockState getGrowIntoState(final BlockState growFromState, final RandomSource random) {
        return growFromState.cycle(AGE);
    }

    public BlockState getMaxAgeState(final BlockState fromState) {
        return fromState.setValue(AGE, 25);
    }

    public boolean isMaxAge(final BlockState state) {
        return ((Integer) state.getValue(AGE)).intValue() == 25;
    }

    protected BlockState updateBodyAfterConvertedFromHead(final BlockState headState, final BlockState bodyState) {
        return bodyState;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (directionToNeighbour == this.growthDirection.getOpposite()) {
            if (!state.canSurvive(level, pos)) {
                ticks.scheduleTick(pos, this, 1);
            } else {
                BlockState neighborInGrowthDirection = level.getBlockState(pos.relative(this.growthDirection));
                if (neighborInGrowthDirection.is((BlockState) this) || neighborInGrowthDirection.is((BlockState) getBodyBlock())) {
                    return updateBodyAfterConvertedFromHead(state, getBodyBlock().defaultBlockState());
                }
            }
        }
        if (directionToNeighbour == this.growthDirection && (neighbourState.is((BlockState) this) || neighbourState.is((BlockState) getBodyBlock()))) {
            return updateBodyAfterConvertedFromHead(state, getBodyBlock().defaultBlockState());
        }
        if (this.scheduleFluidTicks) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
        BlockPos growthPos = pos.relative(this.growthDirection);
        return canGrowInto(level.getBlockState(growthPos)) && level.isInsideBuildHeight(growthPos);
    }

    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        return true;
    }

    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        BlockPos forwardPos = pos.relative(this.growthDirection);
        int nextAge = Math.min(((Integer) state.getValue(AGE)).intValue() + 1, 25);
        int blocksToGrow = getBlocksToGrowWhenBonemealed(random);
        for (int i = 0; i < blocksToGrow && canGrowInto(level.getBlockState(forwardPos)) && !level.isOutsideBuildHeight(forwardPos); i++) {
            level.setBlockAndUpdate(forwardPos, state.setValue(AGE, Integer.valueOf(nextAge)));
            forwardPos = forwardPos.relative(this.growthDirection);
            nextAge = Math.min(nextAge + 1, 25);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.GrowingPlantBlock
    public GrowingPlantHeadBlock getHeadBlock() {
        return this;
    }
}
