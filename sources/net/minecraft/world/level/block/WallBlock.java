package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/WallBlock.class */
public class WallBlock extends Block implements SimpleWaterloggedBlock {
    private final Function<BlockState, VoxelShape> shapes;
    private final Function<BlockState, VoxelShape> collisionShapes;
    public static final BooleanProperty UP = BlockStateProperties.UP;
    public static final EnumProperty<WallSide> EAST = BlockStateProperties.EAST_WALL;
    public static final EnumProperty<WallSide> NORTH = BlockStateProperties.NORTH_WALL;
    public static final EnumProperty<WallSide> SOUTH = BlockStateProperties.SOUTH_WALL;
    public static final EnumProperty<WallSide> WEST = BlockStateProperties.WEST_WALL;
    public static final Map<Direction, EnumProperty<WallSide>> PROPERTY_BY_DIRECTION = Map.of(Direction.NORTH, NORTH, Direction.EAST, EAST, Direction.SOUTH, SOUTH, Direction.WEST, WEST);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final VoxelShape TEST_SHAPE_POST = Block.column(2.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 16.0d);
    private static final Map<Direction, VoxelShape> TEST_SHAPES_WALL = Shapes.rotateHorizontal(Block.boxZ(2.0d, 16.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 9.0d));

    public WallBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(UP, true).setValue(NORTH, WallSide.NONE).setValue(EAST, WallSide.NONE).setValue(SOUTH, WallSide.NONE).setValue(WEST, WallSide.NONE).setValue(WATERLOGGED, false));
        this.shapes = makeShapes(16.0f, 14.0f);
        this.collisionShapes = makeShapes(24.0f, 24.0f);
    }

    private Function<BlockState, VoxelShape> makeShapes(final float postHeight, final float wallTop) {
        VoxelShape post = Block.column(8.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, postHeight);
        Map<Direction, VoxelShape> low = Shapes.rotateHorizontal(Block.boxZ(6.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, wallTop, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 11.0d));
        Map<Direction, VoxelShape> tall = Shapes.rotateHorizontal(Block.boxZ(6.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, postHeight, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 11.0d));
        return getShapeForEachState(state -> {
            VoxelShape voxelShape;
            VoxelShape shape = ((Boolean) state.getValue(UP)).booleanValue() ? post : Shapes.empty();
            for (Map.Entry<Direction, EnumProperty<WallSide>> entry : PROPERTY_BY_DIRECTION.entrySet()) {
                VoxelShape voxelShape2 = shape;
                switch ((WallSide) state.getValue(entry.getValue())) {
                    case NONE:
                        voxelShape = Shapes.empty();
                        break;
                    case LOW:
                        voxelShape = (VoxelShape) low.get(entry.getKey());
                        break;
                    case TALL:
                        voxelShape = (VoxelShape) tall.get(entry.getKey());
                        break;
                    default:
                        throw new MatchException((String) null, (Throwable) null);
                }
                shape = Shapes.or(voxelShape2, voxelShape);
            }
            return shape;
        }, WATERLOGGED);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.shapes.apply(state);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.collisionShapes.apply(state);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean isPathfindable(final BlockState state, final PathComputationType type) {
        return false;
    }

    private boolean connectsTo(final BlockState state, final boolean faceSolid, final Direction direction) {
        Block block = state.getBlock();
        boolean connectedFenceGate = (block instanceof FenceGateBlock) && FenceGateBlock.connectsToDirection(state, direction);
        return state.is((TagKey) BlockTags.WALLS) || (!isExceptionForConnection(state) && faceSolid) || (block instanceof IronBarsBlock) || connectedFenceGate;
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        LevelReader level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        FluidState replacedFluidState = context.getClickedFluidState();
        BlockPos northPos = pos.north();
        BlockPos eastPos = pos.east();
        BlockPos southPos = pos.south();
        BlockPos westPos = pos.west();
        BlockPos topPos = pos.above();
        BlockState northState = level.getBlockState(northPos);
        BlockState eastState = level.getBlockState(eastPos);
        BlockState southState = level.getBlockState(southPos);
        BlockState westState = level.getBlockState(westPos);
        BlockState topState = level.getBlockState(topPos);
        boolean north = connectsTo(northState, northState.isFaceSturdy(level, northPos, Direction.SOUTH), Direction.SOUTH);
        boolean east = connectsTo(eastState, eastState.isFaceSturdy(level, eastPos, Direction.WEST), Direction.WEST);
        boolean south = connectsTo(southState, southState.isFaceSturdy(level, southPos, Direction.NORTH), Direction.NORTH);
        boolean west = connectsTo(westState, westState.isFaceSturdy(level, westPos, Direction.EAST), Direction.EAST);
        BlockState state = defaultBlockState().setValue(WATERLOGGED, Boolean.valueOf(replacedFluidState.isSourceOfType(Fluids.WATER)));
        return updateShape(level, state, topPos, topState, north, east, south, west);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (directionToNeighbour == Direction.DOWN) {
            return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
        }
        if (directionToNeighbour == Direction.UP) {
            return topUpdate(level, state, neighbourPos, neighbourState);
        }
        return sideUpdate(level, pos, state, neighbourPos, neighbourState, directionToNeighbour);
    }

    private static boolean isConnected(final BlockState state, final Property<WallSide> northWall) {
        return state.getValue(northWall) != WallSide.NONE;
    }

    private static boolean isCovered(final VoxelShape aboveShape, final VoxelShape testShape) {
        return !Shapes.joinIsNotEmpty(testShape, aboveShape, BooleanOp.ONLY_FIRST);
    }

    private BlockState topUpdate(final LevelReader level, final BlockState state, final BlockPos topPos, final BlockState topNeighbour) {
        boolean north = isConnected(state, NORTH);
        boolean east = isConnected(state, EAST);
        boolean south = isConnected(state, SOUTH);
        boolean west = isConnected(state, WEST);
        return updateShape(level, state, topPos, topNeighbour, north, east, south, west);
    }

    private BlockState sideUpdate(final LevelReader level, final BlockPos pos, final BlockState state, final BlockPos neighbourPos, final BlockState neighbour, final Direction direction) {
        Direction opposite = direction.getOpposite();
        boolean isNorthConnected = direction == Direction.NORTH ? connectsTo(neighbour, neighbour.isFaceSturdy(level, neighbourPos, opposite), opposite) : isConnected(state, NORTH);
        boolean isEastConnected = direction == Direction.EAST ? connectsTo(neighbour, neighbour.isFaceSturdy(level, neighbourPos, opposite), opposite) : isConnected(state, EAST);
        boolean isSouthConnected = direction == Direction.SOUTH ? connectsTo(neighbour, neighbour.isFaceSturdy(level, neighbourPos, opposite), opposite) : isConnected(state, SOUTH);
        boolean isWestConnected = direction == Direction.WEST ? connectsTo(neighbour, neighbour.isFaceSturdy(level, neighbourPos, opposite), opposite) : isConnected(state, WEST);
        BlockPos above = pos.above();
        BlockState aboveState = level.getBlockState(above);
        return updateShape(level, state, above, aboveState, isNorthConnected, isEastConnected, isSouthConnected, isWestConnected);
    }

    private BlockState updateShape(final LevelReader level, final BlockState state, final BlockPos topPos, final BlockState topNeighbour, final boolean north, final boolean east, final boolean south, final boolean west) {
        VoxelShape aboveShape;
        if (topNeighbour.is((TagKey) BlockTags.WALL_SIDE_SHAPE_OVERRIDE)) {
            aboveShape = topNeighbour.getShape(level, topPos);
        } else {
            aboveShape = topNeighbour.getCollisionShape(level, topPos);
        }
        VoxelShape testShape = aboveShape.getFaceShape(Direction.DOWN);
        BlockState sidesUpdatedState = updateSides(state, north, east, south, west, testShape);
        return sidesUpdatedState.setValue(UP, Boolean.valueOf(shouldRaisePost(sidesUpdatedState, topNeighbour, testShape)));
    }

    private boolean shouldRaisePost(final BlockState state, final BlockState topNeighbour, final VoxelShape aboveShape) {
        boolean topNeighbourHasPost = (topNeighbour.getBlock() instanceof WallBlock) && ((Boolean) topNeighbour.getValue(UP)).booleanValue();
        if (topNeighbourHasPost) {
            return true;
        }
        WallSide northWall = (WallSide) state.getValue(NORTH);
        WallSide southWall = (WallSide) state.getValue(SOUTH);
        WallSide eastWall = (WallSide) state.getValue(EAST);
        WallSide westWall = (WallSide) state.getValue(WEST);
        boolean southNone = southWall == WallSide.NONE;
        boolean westNone = westWall == WallSide.NONE;
        boolean eastNone = eastWall == WallSide.NONE;
        boolean northNone = northWall == WallSide.NONE;
        boolean hasCorner = ((!northNone || !southNone || !westNone || !eastNone) && northNone == southNone && westNone == eastNone) ? false : true;
        if (hasCorner) {
            return true;
        }
        boolean hasHighWall = (northWall == WallSide.TALL && southWall == WallSide.TALL) || (eastWall == WallSide.TALL && westWall == WallSide.TALL);
        if (hasHighWall) {
            return false;
        }
        return topNeighbour.is((TagKey) BlockTags.WALL_POST_OVERRIDE) || isCovered(aboveShape, TEST_SHAPE_POST);
    }

    private BlockState updateSides(final BlockState state, final boolean northConnection, final boolean eastConnection, final boolean southConnection, final boolean westConnection, final VoxelShape aboveShape) {
        return state.setValue(NORTH, makeWallState(northConnection, aboveShape, TEST_SHAPES_WALL.get(Direction.NORTH))).setValue(EAST, makeWallState(eastConnection, aboveShape, TEST_SHAPES_WALL.get(Direction.EAST))).setValue(SOUTH, makeWallState(southConnection, aboveShape, TEST_SHAPES_WALL.get(Direction.SOUTH))).setValue(WEST, makeWallState(westConnection, aboveShape, TEST_SHAPES_WALL.get(Direction.WEST)));
    }

    private WallSide makeWallState(final boolean connectsToSide, final VoxelShape aboveShape, final VoxelShape testShape) {
        if (connectsToSide) {
            if (isCovered(aboveShape, testShape)) {
                return WallSide.TALL;
            }
            return WallSide.LOW;
        }
        return WallSide.NONE;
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
    protected boolean propagatesSkylightDown(final BlockState state) {
        return !((Boolean) state.getValue(WATERLOGGED)).booleanValue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(UP, NORTH, EAST, WEST, SOUTH, WATERLOGGED);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        switch (rotation) {
            case CLOCKWISE_180:
                return state.setValue(NORTH, (WallSide) state.getValue(SOUTH)).setValue(EAST, (WallSide) state.getValue(WEST)).setValue(SOUTH, (WallSide) state.getValue(NORTH)).setValue(WEST, (WallSide) state.getValue(EAST));
            case COUNTERCLOCKWISE_90:
                return state.setValue(NORTH, (WallSide) state.getValue(EAST)).setValue(EAST, (WallSide) state.getValue(SOUTH)).setValue(SOUTH, (WallSide) state.getValue(WEST)).setValue(WEST, (WallSide) state.getValue(NORTH));
            case CLOCKWISE_90:
                return state.setValue(NORTH, (WallSide) state.getValue(WEST)).setValue(EAST, (WallSide) state.getValue(NORTH)).setValue(SOUTH, (WallSide) state.getValue(EAST)).setValue(WEST, (WallSide) state.getValue(SOUTH));
            default:
                return state;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        switch (mirror) {
            case LEFT_RIGHT:
                return state.setValue(NORTH, (WallSide) state.getValue(SOUTH)).setValue(SOUTH, (WallSide) state.getValue(NORTH));
            case FRONT_BACK:
                return state.setValue(EAST, (WallSide) state.getValue(WEST)).setValue(WEST, (WallSide) state.getValue(EAST));
            default:
                return super.mirror(state, mirror);
        }
    }
}
