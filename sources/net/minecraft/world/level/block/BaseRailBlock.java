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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/BaseRailBlock.class */
public abstract class BaseRailBlock extends Block implements SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final VoxelShape SHAPE_FLAT = Block.column(16.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 2.0d);
    private static final VoxelShape SHAPE_SLOPE = Block.column(16.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 8.0d);
    private final boolean isStraight;

    public abstract Property<RailShape> getShapeProperty();

    public static boolean isRail(final Level level, final BlockPos pos) {
        return isRail(level.getBlockState(pos));
    }

    public static boolean isRail(final BlockState state) {
        return state.is((TagKey) BlockTags.RAILS) && (state.getBlock() instanceof BaseRailBlock);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BaseRailBlock(final boolean isStraight, final BlockBehaviour.Properties properties) {
        super(properties);
        this.isStraight = isStraight;
    }

    public boolean isStraight() {
        return this.isStraight;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return ((RailShape) state.getValue(getShapeProperty())).isSlope() ? SHAPE_SLOPE : SHAPE_FLAT;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return canSupportRigidBlock(level, pos.below());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (oldState.is((BlockState) state.getBlock())) {
            return;
        }
        updateState(state, level, pos, movedByPiston);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BlockState updateState(BlockState state, final Level level, final BlockPos pos, final boolean movedByPiston) {
        BlockState state2 = updateDir(level, pos, state, true);
        if (this.isStraight) {
            level.neighborChanged(state2, pos, this, null, movedByPiston);
        }
        return state2;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block block, final Orientation orientation, final boolean movedByPiston) {
        if (level.isClientSide() || !level.getBlockState(pos).is((BlockState) this)) {
            return;
        }
        RailShape shape = (RailShape) state.getValue(getShapeProperty());
        if (shouldBeRemoved(pos, level, shape)) {
            dropResources(state, level, pos);
            level.removeBlock(pos, movedByPiston);
            return;
        }
        updateState(state, level, pos, block);
    }

    private static boolean shouldBeRemoved(final BlockPos pos, final Level level, final RailShape shape) {
        if (!canSupportRigidBlock(level, pos.below())) {
            return true;
        }
        switch (shape) {
            case ASCENDING_EAST:
                return !canSupportRigidBlock(level, pos.east());
            case ASCENDING_WEST:
                return !canSupportRigidBlock(level, pos.west());
            case ASCENDING_NORTH:
                return !canSupportRigidBlock(level, pos.north());
            case ASCENDING_SOUTH:
                return !canSupportRigidBlock(level, pos.south());
            default:
                return false;
        }
    }

    protected void updateState(final BlockState state, final Level level, final BlockPos pos, final Block block) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BlockState updateDir(final Level level, final BlockPos pos, final BlockState state, final boolean first) {
        if (level.isClientSide()) {
            return state;
        }
        RailShape current = (RailShape) state.getValue(getShapeProperty());
        return new RailState(level, pos, state).place(level.hasNeighborSignal(pos), first, current).getState();
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        if (movedByPiston) {
            return;
        }
        if (((RailShape) state.getValue(getShapeProperty())).isSlope()) {
            level.updateNeighborsAt(pos.above(), this);
        }
        if (this.isStraight) {
            level.updateNeighborsAt(pos, this);
            level.updateNeighborsAt(pos.below(), this);
        }
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        FluidState replacedFluidState = context.getClickedFluidState();
        boolean isWaterSource = replacedFluidState.isSourceOfType(Fluids.WATER);
        BlockState state = super.defaultBlockState();
        Direction direction = context.getHorizontalDirection();
        boolean isEastWest = direction == Direction.EAST || direction == Direction.WEST;
        return state.setValue(getShapeProperty(), isEastWest ? RailShape.EAST_WEST : RailShape.NORTH_SOUTH).setValue(WATERLOGGED, Boolean.valueOf(isWaterSource));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public RailShape rotate(final RailShape shape, final Rotation rotation) {
        switch (rotation) {
            case CLOCKWISE_180:
                switch (shape) {
                    case ASCENDING_EAST:
                        return RailShape.ASCENDING_WEST;
                    case ASCENDING_WEST:
                        return RailShape.ASCENDING_EAST;
                    case ASCENDING_NORTH:
                        return RailShape.ASCENDING_SOUTH;
                    case ASCENDING_SOUTH:
                        return RailShape.ASCENDING_NORTH;
                    case NORTH_SOUTH:
                        return RailShape.NORTH_SOUTH;
                    case EAST_WEST:
                        return RailShape.EAST_WEST;
                    case SOUTH_EAST:
                        return RailShape.NORTH_WEST;
                    case SOUTH_WEST:
                        return RailShape.NORTH_EAST;
                    case NORTH_WEST:
                        return RailShape.SOUTH_EAST;
                    case NORTH_EAST:
                        return RailShape.SOUTH_WEST;
                    default:
                        throw new MatchException((String) null, (Throwable) null);
                }
            case COUNTERCLOCKWISE_90:
                switch (shape) {
                    case ASCENDING_EAST:
                        return RailShape.ASCENDING_NORTH;
                    case ASCENDING_WEST:
                        return RailShape.ASCENDING_SOUTH;
                    case ASCENDING_NORTH:
                        return RailShape.ASCENDING_WEST;
                    case ASCENDING_SOUTH:
                        return RailShape.ASCENDING_EAST;
                    case NORTH_SOUTH:
                        return RailShape.EAST_WEST;
                    case EAST_WEST:
                        return RailShape.NORTH_SOUTH;
                    case SOUTH_EAST:
                        return RailShape.NORTH_EAST;
                    case SOUTH_WEST:
                        return RailShape.SOUTH_EAST;
                    case NORTH_WEST:
                        return RailShape.SOUTH_WEST;
                    case NORTH_EAST:
                        return RailShape.NORTH_WEST;
                    default:
                        throw new MatchException((String) null, (Throwable) null);
                }
            case CLOCKWISE_90:
                switch (shape) {
                    case ASCENDING_EAST:
                        return RailShape.ASCENDING_SOUTH;
                    case ASCENDING_WEST:
                        return RailShape.ASCENDING_NORTH;
                    case ASCENDING_NORTH:
                        return RailShape.ASCENDING_EAST;
                    case ASCENDING_SOUTH:
                        return RailShape.ASCENDING_WEST;
                    case NORTH_SOUTH:
                        return RailShape.EAST_WEST;
                    case EAST_WEST:
                        return RailShape.NORTH_SOUTH;
                    case SOUTH_EAST:
                        return RailShape.SOUTH_WEST;
                    case SOUTH_WEST:
                        return RailShape.NORTH_WEST;
                    case NORTH_WEST:
                        return RailShape.NORTH_EAST;
                    case NORTH_EAST:
                        return RailShape.SOUTH_EAST;
                    default:
                        throw new MatchException((String) null, (Throwable) null);
                }
            default:
                return shape;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public RailShape mirror(final RailShape shape, final Mirror mirror) {
        switch (mirror) {
            case LEFT_RIGHT:
                switch (shape) {
                    case ASCENDING_NORTH:
                        return RailShape.ASCENDING_SOUTH;
                    case ASCENDING_SOUTH:
                        return RailShape.ASCENDING_NORTH;
                    case NORTH_SOUTH:
                    case EAST_WEST:
                    default:
                        return shape;
                    case SOUTH_EAST:
                        return RailShape.NORTH_EAST;
                    case SOUTH_WEST:
                        return RailShape.NORTH_WEST;
                    case NORTH_WEST:
                        return RailShape.SOUTH_WEST;
                    case NORTH_EAST:
                        return RailShape.SOUTH_EAST;
                }
            case FRONT_BACK:
                switch (shape) {
                    case ASCENDING_EAST:
                        return RailShape.ASCENDING_WEST;
                    case ASCENDING_WEST:
                        return RailShape.ASCENDING_EAST;
                    case ASCENDING_NORTH:
                    case ASCENDING_SOUTH:
                    case NORTH_SOUTH:
                    case EAST_WEST:
                    default:
                        return shape;
                    case SOUTH_EAST:
                        return RailShape.SOUTH_WEST;
                    case SOUTH_WEST:
                        return RailShape.SOUTH_EAST;
                    case NORTH_WEST:
                        return RailShape.NORTH_EAST;
                    case NORTH_EAST:
                        return RailShape.NORTH_WEST;
                }
            default:
                return shape;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public FluidState getFluidState(final BlockState state) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            return Fluids.WATER.getSource();
        }
        return super.getFluidState(state);
    }
}
