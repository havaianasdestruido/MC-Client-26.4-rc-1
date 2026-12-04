package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/SeaPickleBlock.class */
public class SeaPickleBlock extends VegetationBlock implements SimpleWaterloggedBlock, BonemealableBlock {
    public static final int MAX_PICKLES = 4;
    public static final IntegerProperty PICKLES = BlockStateProperties.PICKLES;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final VoxelShape SHAPE_ONE = Block.column(4.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 6.0d);
    private static final VoxelShape SHAPE_TWO = Block.column(10.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 6.0d);
    private static final VoxelShape SHAPE_THREE = Block.column(12.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 6.0d);
    private static final VoxelShape SHAPE_FOUR = Block.column(12.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 7.0d);

    /* JADX INFO: Access modifiers changed from: protected */
    public SeaPickleBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(PICKLES, 1).setValue(WATERLOGGED, true));
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        BlockState state = context.getClickedBlockState();
        if (state.is((BlockState) this)) {
            return state.setValue(PICKLES, Integer.valueOf(Math.min(4, ((Integer) state.getValue(PICKLES)).intValue() + 1)));
        }
        FluidState replacedFluidState = context.getClickedFluidState();
        boolean isWaterSource = replacedFluidState.isSourceOfType(Fluids.WATER);
        return super.getStateForPlacement(context).setValue(WATERLOGGED, Boolean.valueOf(isWaterSource));
    }

    public static boolean isDead(final BlockState state) {
        return !((Boolean) state.getValue(WATERLOGGED)).booleanValue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.VegetationBlock
    public boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return !state.getCollisionShape(level, pos).getFaceShape(Direction.UP).isEmpty() || state.isFaceSturdy(level, pos, Direction.UP);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.VegetationBlock, net.minecraft.world.level.block.state.BlockBehaviour
    public boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        BlockPos belowPos = pos.below();
        return mayPlaceOn(level.getBlockState(belowPos), level, belowPos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.VegetationBlock, net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean canBeReplaced(final BlockState state, final BlockPlaceContext context) {
        if (!context.isSecondaryUseActive() && context.getItemInHand().is((ItemStack) asItem()) && ((Integer) state.getValue(PICKLES)).intValue() < 4) {
            return true;
        }
        return super.canBeReplaced(state, context);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        switch (((Integer) state.getValue(PICKLES)).intValue()) {
            case 2:
                return SHAPE_TWO;
            case 3:
                return SHAPE_THREE;
            case 4:
                return SHAPE_FOUR;
            default:
                return SHAPE_ONE;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public FluidState getFluidState(final BlockState state) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            return Fluids.WATER.getSource();
        }
        return super.getFluidState(state);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PICKLES, WATERLOGGED);
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
        return !isDead(state) && level.getBlockState(pos.below()).is((TagKey) BlockTags.CORAL_BLOCKS);
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        return true;
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        int zSpan = 1;
        int count = 0;
        int xStart = pos.getX() - 2;
        int zOffSet = 0;
        for (int x = 0; x < 5; x++) {
            for (int z = 0; z < zSpan; z++) {
                int endY = (2 + pos.getY()) - 1;
                for (int startY = endY - 2; startY < endY; startY++) {
                    BlockPos position = new BlockPos(xStart + x, startY, (pos.getZ() - zOffSet) + z);
                    if (!position.equals(pos) && random.nextInt(6) == 0 && level.getBlockState(position).is((BlockState) Blocks.WATER)) {
                        BlockState belowState = level.getBlockState(position.below());
                        if (belowState.is((TagKey) BlockTags.CORAL_BLOCKS)) {
                            level.setBlockAndUpdate(position, Blocks.SEA_PICKLE.defaultBlockState().setValue(PICKLES, Integer.valueOf(random.nextInt(4) + 1)));
                        }
                    }
                }
            }
            if (count < 2) {
                zSpan += 2;
                zOffSet++;
            } else {
                zSpan -= 2;
                zOffSet--;
            }
            count++;
        }
        level.setBlock(pos, state.setValue(PICKLES, 4), 2);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.VegetationBlock, net.minecraft.world.level.block.state.BlockBehaviour
    public boolean isPathfindable(final BlockState state, final PathComputationType type) {
        return false;
    }
}
