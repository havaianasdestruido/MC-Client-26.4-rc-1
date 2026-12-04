package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.FellFromLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/ScaffoldingBlock.class */
public class ScaffoldingBlock extends Block implements SimpleWaterloggedBlock {
    private static final int TICK_DELAY = 1;
    public static final int STABILITY_MAX_DISTANCE = 7;
    private static final VoxelShape SHAPE_STABLE = Shapes.or(Block.column(16.0d, 14.0d, 16.0d), Shapes.rotateHorizontal(Block.box(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 2.0d, 16.0d, 2.0d)).values().stream().reduce(Shapes.empty(), Shapes::or));
    private static final VoxelShape SHAPE_UNSTABLE_BOTTOM = Block.column(16.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 2.0d);
    private static final VoxelShape SHAPE_UNSTABLE = Shapes.or(SHAPE_STABLE, SHAPE_UNSTABLE_BOTTOM, Shapes.rotateHorizontal(Block.boxZ(16.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 2.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 2.0d)).values().stream().reduce(Shapes.empty(), Shapes::or));
    private static final VoxelShape SHAPE_BELOW_BLOCK = Shapes.block().move(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -1.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE).optimize();
    public static final IntegerProperty DISTANCE = BlockStateProperties.STABILITY_DISTANCE;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty BOTTOM = BlockStateProperties.BOTTOM;

    /* JADX INFO: Access modifiers changed from: protected */
    public ScaffoldingBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(DISTANCE, 7).setValue(WATERLOGGED, false).setValue(BOTTOM, false));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DISTANCE, WATERLOGGED, BOTTOM);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        if (context.isHoldingItem(state.getBlock().asItem())) {
            return Shapes.block();
        }
        return ((Boolean) state.getValue(BOTTOM)).booleanValue() ? SHAPE_UNSTABLE : SHAPE_STABLE;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getInteractionShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return Shapes.block();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean canBeReplaced(final BlockState state, final BlockPlaceContext context) {
        return context.getItemInHand().is((ItemStack) asItem());
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        int distance = getDistance(level, pos);
        return defaultBlockState().setValue(WATERLOGGED, Boolean.valueOf(level.getFluidState(pos).isSourceOfType(Fluids.WATER))).setValue(DISTANCE, Integer.valueOf(distance)).setValue(BOTTOM, Boolean.valueOf(isBottom(level, pos, distance)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (!level.isClientSide()) {
            level.scheduleTick(pos, this, 1);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (!level.isClientSide()) {
            ticks.scheduleTick(pos, this, 1);
        }
        return state;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        int distance = getDistance(level, pos);
        BlockState newState = state.setValue(DISTANCE, Integer.valueOf(distance)).setValue(BOTTOM, Boolean.valueOf(isBottom(level, pos, distance)));
        if (((Integer) newState.getValue(DISTANCE)).intValue() == 7) {
            if (((Integer) state.getValue(DISTANCE)).intValue() == 7) {
                FallingBlockEntity.fall(level, pos, newState);
            } else {
                level.destroyBlock(pos, true);
            }
        } else if (state != newState) {
            level.setBlockAndUpdate(pos, newState);
        }
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return getDistance(level, pos) < 7;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        if (context.isPlacement()) {
            return Shapes.empty();
        }
        if (!context.isAbove(Shapes.block(), pos, true) || context.isDescending()) {
            if (((Integer) state.getValue(DISTANCE)).intValue() != 0 && ((Boolean) state.getValue(BOTTOM)).booleanValue() && context.isAbove(SHAPE_BELOW_BLOCK, pos, true)) {
                return SHAPE_UNSTABLE_BOTTOM;
            }
            return Shapes.empty();
        }
        return SHAPE_STABLE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public FluidState getFluidState(final BlockState state) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            return Fluids.WATER.getSource();
        }
        return super.getFluidState(state);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected FellFromLocation getFellFromLocation(final BlockState state, final Level level, final BlockPos pos, final LivingEntity mob) {
        return FellFromLocation.SCAFFOLDING;
    }

    private boolean isBottom(final BlockGetter level, final BlockPos pos, final int distance) {
        return distance > 0 && !level.getBlockState(pos.below()).is((BlockState) this);
    }

    public static int getDistance(final BlockGetter level, final BlockPos pos) {
        BlockPos.MutableBlockPos relativePos = pos.mutable().move(Direction.DOWN);
        BlockState belowState = level.getBlockState(relativePos);
        int distance = 7;
        if (belowState.is((BlockState) Blocks.SCAFFOLDING)) {
            distance = ((Integer) belowState.getValue(DISTANCE)).intValue();
        } else if (belowState.isFaceSturdy(level, relativePos, Direction.UP)) {
            return 0;
        }
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction direction = it.next();
            BlockState relativeState = level.getBlockState(relativePos.setWithOffset(pos, direction));
            if (relativeState.is((BlockState) Blocks.SCAFFOLDING)) {
                distance = Math.min(distance, ((Integer) relativeState.getValue(DISTANCE)).intValue() + 1);
                if (distance == 1) {
                    break;
                }
            }
        }
        return distance;
    }
}
