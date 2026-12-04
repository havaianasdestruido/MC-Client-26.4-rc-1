package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BambooLeaves;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/BambooStalkBlock.class */
public class BambooStalkBlock extends Block implements BonemealableBlock {
    private static final VoxelShape SHAPE_SMALL = Block.column(6.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 16.0d);
    private static final VoxelShape SHAPE_LARGE = Block.column(10.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 16.0d);
    private static final VoxelShape SHAPE_COLLISION = Block.column(3.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 16.0d);
    public static final IntegerProperty AGE = BlockStateProperties.AGE_1;
    public static final EnumProperty<BambooLeaves> LEAVES = BlockStateProperties.BAMBOO_LEAVES;
    public static final IntegerProperty STAGE = BlockStateProperties.STAGE;
    public static final int MAX_HEIGHT = 16;
    public static final int STAGE_GROWING = 0;
    public static final int STAGE_DONE_GROWING = 1;
    public static final int AGE_THIN_BAMBOO = 0;
    public static final int AGE_THICK_BAMBOO = 1;

    public BambooStalkBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(AGE, 0).setValue(LEAVES, BambooLeaves.NONE).setValue(STAGE, 0));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE, LEAVES, STAGE);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean propagatesSkylightDown(final BlockState state) {
        return true;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        VoxelShape shape = state.getValue(LEAVES) == BambooLeaves.LARGE ? SHAPE_LARGE : SHAPE_SMALL;
        return shape.move(state.getOffset(pos));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean isPathfindable(final BlockState state, final PathComputationType type) {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPE_COLLISION.move(state.getOffset(pos));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean isCollisionShapeFullBlock(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return false;
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        FluidState fluidState = context.getClickedFluidState();
        if (!fluidState.isEmpty()) {
            return null;
        }
        BlockState belowState = context.getLevel().getBlockState(context.getClickedPos().below());
        if (belowState.is((TagKey) BlockTags.SUPPORTS_BAMBOO)) {
            if (belowState.is((BlockState) Blocks.BAMBOO_SAPLING)) {
                return defaultBlockState().setValue(AGE, 0);
            }
            if (belowState.is((BlockState) Blocks.BAMBOO)) {
                int age = ((Integer) belowState.getValue(AGE)).intValue() > 0 ? 1 : 0;
                return defaultBlockState().setValue(AGE, Integer.valueOf(age));
            }
            BlockState aboveState = context.getLevel().getBlockState(context.getClickedPos().above());
            if (aboveState.is((BlockState) Blocks.BAMBOO)) {
                return defaultBlockState().setValue(AGE, (Integer) aboveState.getValue(AGE));
            }
            return Blocks.BAMBOO_SAPLING.defaultBlockState();
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean isRandomlyTicking(final BlockState state) {
        return ((Integer) state.getValue(STAGE)).intValue() == 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        int height;
        if (((Integer) state.getValue(STAGE)).intValue() == 0 && random.nextInt(3) == 0 && level.isEmptyBlock(pos.above()) && level.getRawBrightness(pos.above(), 0) >= 9 && (height = getHeightBelowUpToMax(level, pos) + 1) < 16) {
            growBamboo(state, level, pos, random, height);
        }
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return level.getBlockState(pos.below()).is((TagKey) BlockTags.SUPPORTS_BAMBOO);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            ticks.scheduleTick(pos, this, 1);
        }
        if (directionToNeighbour == Direction.UP && neighbourState.is((BlockState) Blocks.BAMBOO) && ((Integer) neighbourState.getValue(AGE)).intValue() > ((Integer) state.getValue(AGE)).intValue()) {
            return state.cycle(AGE);
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
        int heightAbove = getHeightAboveUpToMax(level, pos);
        int heightBelow = getHeightBelowUpToMax(level, pos);
        BlockPos growthPos = pos.above(heightAbove + 1);
        return (heightAbove + heightBelow) + 1 < 16 && ((Integer) level.getBlockState(pos.above(heightAbove)).getValue(STAGE)).intValue() != 1 && level.isInsideBuildHeight(growthPos) && level.isEmptyBlock(growthPos);
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        return true;
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        int heightAbove = getHeightAboveUpToMax(level, pos);
        int heightBelow = getHeightBelowUpToMax(level, pos);
        int totalHeight = heightAbove + heightBelow + 1;
        int newBamboo = 1 + random.nextInt(2);
        for (int i = 0; i < newBamboo; i++) {
            BlockPos topPos = pos.above(heightAbove);
            BlockState topState = level.getBlockState(topPos);
            BlockPos growthPos = topPos.above();
            if (totalHeight >= 16 || ((Integer) topState.getValue(STAGE)).intValue() == 1 || !level.isEmptyBlock(growthPos) || level.isOutsideBuildHeight(growthPos)) {
                return;
            }
            growBamboo(topState, level, topPos, random, totalHeight);
            heightAbove++;
            totalHeight++;
        }
    }

    protected void growBamboo(final BlockState state, final Level level, final BlockPos pos, final RandomSource random, final int height) {
        BlockState belowState = level.getBlockState(pos.below());
        BlockPos twoBelowPos = pos.below(2);
        BlockState twoBelowState = level.getBlockState(twoBelowPos);
        BambooLeaves leaves = BambooLeaves.NONE;
        if (height >= 1) {
            if (!belowState.is((BlockState) Blocks.BAMBOO) || belowState.getValue(LEAVES) == BambooLeaves.NONE) {
                leaves = BambooLeaves.SMALL;
            } else if (belowState.is((BlockState) Blocks.BAMBOO) && belowState.getValue(LEAVES) != BambooLeaves.NONE) {
                leaves = BambooLeaves.LARGE;
                if (twoBelowState.is((BlockState) Blocks.BAMBOO)) {
                    level.setBlockAndUpdate(pos.below(), belowState.setValue(LEAVES, BambooLeaves.SMALL));
                    level.setBlockAndUpdate(twoBelowPos, twoBelowState.setValue(LEAVES, BambooLeaves.NONE));
                }
            }
        }
        int age = (((Integer) state.getValue(AGE)).intValue() == 1 || twoBelowState.is((BlockState) Blocks.BAMBOO)) ? 1 : 0;
        int stage = ((height < 11 || random.nextFloat() >= 0.25f) && height != 15) ? 0 : 1;
        level.setBlockAndUpdate(pos.above(), defaultBlockState().setValue(AGE, Integer.valueOf(age)).setValue(LEAVES, leaves).setValue(STAGE, Integer.valueOf(stage)));
    }

    protected int getHeightAboveUpToMax(final BlockGetter level, final BlockPos pos) {
        int height = 0;
        while (height < 16 && level.getBlockState(pos.above(height + 1)).is((BlockState) Blocks.BAMBOO)) {
            height++;
        }
        return height;
    }

    protected int getHeightBelowUpToMax(final BlockGetter level, final BlockPos pos) {
        int height = 0;
        while (height < 16 && level.getBlockState(pos.below(height + 1)).is((BlockState) Blocks.BAMBOO)) {
            height++;
        }
        return height;
    }
}
