package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.damagesource.FellFromLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/VineBlock.class */
public class VineBlock extends Block {
    private static final int SEARCH_RADIUS = 4;
    private static final int MAX_NEIGHBORS_TO_GROW = 4;
    public static final BooleanProperty UP = PipeBlock.UP;
    public static final BooleanProperty NORTH = PipeBlock.NORTH;
    public static final BooleanProperty EAST = PipeBlock.EAST;
    public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
    public static final BooleanProperty WEST = PipeBlock.WEST;
    public static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION = (Map) PipeBlock.PROPERTY_BY_DIRECTION.entrySet().stream().filter(e -> {
        return e.getKey() != Direction.DOWN;
    }).collect(Util.toMap());
    private final Function<BlockState, VoxelShape> shapes;

    public VineBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(UP, false).setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false));
        this.shapes = makeShapes();
    }

    private Function<BlockState, VoxelShape> makeShapes() {
        Map<Direction, VoxelShape> shapes = Shapes.rotateAll(Block.boxZ(16.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d));
        return getShapeForEachState(state -> {
            VoxelShape shape = Shapes.empty();
            for (Map.Entry<Direction, BooleanProperty> entry : PROPERTY_BY_DIRECTION.entrySet()) {
                if (((Boolean) state.getValue(entry.getValue())).booleanValue()) {
                    shape = Shapes.or(shape, (VoxelShape) shapes.get(entry.getKey()));
                }
            }
            return shape.isEmpty() ? Shapes.block() : shape;
        });
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.shapes.apply(state);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean propagatesSkylightDown(final BlockState state) {
        return true;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected FellFromLocation getFellFromLocation(final BlockState state, final Level level, final BlockPos pos, final LivingEntity mob) {
        return FellFromLocation.VINES;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return hasFaces(getUpdatedState(state, level, pos));
    }

    private boolean hasFaces(final BlockState blockState) {
        return countFaces(blockState) > 0;
    }

    private int countFaces(final BlockState blockState) {
        int count = 0;
        for (BooleanProperty property : PROPERTY_BY_DIRECTION.values()) {
            if (((Boolean) blockState.getValue(property)).booleanValue()) {
                count++;
            }
        }
        return count;
    }

    private boolean canSupportAtFace(final BlockGetter level, final BlockPos pos, final Direction direction) {
        if (direction == Direction.DOWN) {
            return false;
        }
        BlockPos relative = pos.relative(direction);
        if (isAcceptableNeighbour(level, relative, direction)) {
            return true;
        }
        if (direction.getAxis() != Direction.Axis.Y) {
            BooleanProperty property = PROPERTY_BY_DIRECTION.get(direction);
            BlockState aboveState = level.getBlockState(pos.above());
            return aboveState.is((BlockState) this) && ((Boolean) aboveState.getValue(property)).booleanValue();
        }
        return false;
    }

    public static boolean isAcceptableNeighbour(final BlockGetter level, final BlockPos neighbourPos, final Direction directionToNeighbour) {
        return MultifaceBlock.canAttachTo(level, directionToNeighbour, neighbourPos, level.getBlockState(neighbourPos));
    }

    private BlockState getUpdatedState(BlockState state, final BlockGetter level, final BlockPos pos) {
        BlockPos abovePos = pos.above();
        if (((Boolean) state.getValue(UP)).booleanValue()) {
            state = state.setValue(UP, Boolean.valueOf(isAcceptableNeighbour(level, abovePos, Direction.DOWN)));
        }
        BlockState aboveState = null;
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction direction = it.next();
            BooleanProperty property = getPropertyForFace(direction);
            if (((Boolean) state.getValue(property)).booleanValue()) {
                boolean canSupport = canSupportAtFace(level, pos, direction);
                if (!canSupport) {
                    if (aboveState == null) {
                        aboveState = level.getBlockState(abovePos);
                    }
                    canSupport = aboveState.is((BlockState) this) && ((Boolean) aboveState.getValue(property)).booleanValue();
                }
                state = state.setValue(property, Boolean.valueOf(canSupport));
            }
        }
        return state;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (directionToNeighbour == Direction.DOWN) {
            return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
        }
        BlockState blockState = getUpdatedState(state, level, pos);
        if (!hasFaces(blockState)) {
            return Blocks.AIR.defaultBlockState();
        }
        return blockState;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!((Boolean) level.getGameRules().get(GameRules.SPREAD_VINES)).booleanValue() || random.nextInt(4) != 0) {
            return;
        }
        Direction testDirection = Direction.getRandom(random);
        BlockPos abovePos = pos.above();
        if (testDirection.getAxis().isHorizontal() && !((Boolean) state.getValue(getPropertyForFace(testDirection))).booleanValue()) {
            if (!canSpread(level, pos)) {
                return;
            }
            BlockPos testPos = pos.relative(testDirection);
            BlockState edgeState = level.getBlockState(testPos);
            if (!edgeState.isAir()) {
                if (isAcceptableNeighbour(level, testPos, testDirection)) {
                    level.setBlock(pos, state.setValue(getPropertyForFace(testDirection), true), 2);
                    return;
                }
                return;
            }
            Direction cwDirection = testDirection.getClockWise();
            Direction ccwDirection = testDirection.getCounterClockWise();
            boolean cwHasConnectingFace = ((Boolean) state.getValue(getPropertyForFace(cwDirection))).booleanValue();
            boolean ccwHasConnectingFace = ((Boolean) state.getValue(getPropertyForFace(ccwDirection))).booleanValue();
            BlockPos cwTestPos = testPos.relative(cwDirection);
            BlockPos ccwTestPos = testPos.relative(ccwDirection);
            if (cwHasConnectingFace && isAcceptableNeighbour(level, cwTestPos, cwDirection)) {
                level.setBlock(testPos, defaultBlockState().setValue(getPropertyForFace(cwDirection), true), 2);
                return;
            } else if (ccwHasConnectingFace && isAcceptableNeighbour(level, ccwTestPos, ccwDirection)) {
                level.setBlock(testPos, defaultBlockState().setValue(getPropertyForFace(ccwDirection), true), 2);
                return;
            } else {
                Direction opposite = testDirection.getOpposite();
                if (cwHasConnectingFace && level.isEmptyBlock(cwTestPos) && isAcceptableNeighbour(level, pos.relative(cwDirection), opposite)) {
                    level.setBlock(cwTestPos, defaultBlockState().setValue(getPropertyForFace(opposite), true), 2);
                    return;
                } else if (ccwHasConnectingFace && level.isEmptyBlock(ccwTestPos) && isAcceptableNeighbour(level, pos.relative(ccwDirection), opposite)) {
                    level.setBlock(ccwTestPos, defaultBlockState().setValue(getPropertyForFace(opposite), true), 2);
                    return;
                } else if (random.nextFloat() < 0.05d && isAcceptableNeighbour(level, testPos.above(), Direction.UP)) {
                    level.setBlock(testPos, defaultBlockState().setValue(UP, true), 2);
                    return;
                } else {
                    return;
                }
            }
        }
        if (testDirection == Direction.UP && pos.getY() < level.getMaxY()) {
            if (canSupportAtFace(level, pos, testDirection)) {
                level.setBlock(pos, state.setValue(UP, true), 2);
                return;
            } else if (level.isEmptyBlock(abovePos)) {
                if (!canSpread(level, pos)) {
                    return;
                }
                BlockState aboveState = state;
                Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
                while (it.hasNext()) {
                    Direction direction = it.next();
                    if (random.nextBoolean() || !isAcceptableNeighbour(level, abovePos.relative(direction), direction)) {
                        aboveState = aboveState.setValue(getPropertyForFace(direction), false);
                    }
                }
                if (hasHorizontalConnection(aboveState)) {
                    level.setBlock(abovePos, aboveState, 2);
                    return;
                }
                return;
            }
        }
        if (pos.getY() > level.getMinY()) {
            BlockPos belowPos = pos.below();
            BlockState belowState = level.getBlockState(belowPos);
            if (belowState.isAir() || belowState.is((BlockState) this)) {
                BlockState before = belowState.isAir() ? defaultBlockState() : belowState;
                BlockState after = copyRandomFaces(state, before, random);
                if (before != after && hasHorizontalConnection(after)) {
                    level.setBlock(belowPos, after, 2);
                }
            }
        }
    }

    private BlockState copyRandomFaces(final BlockState from, BlockState to, final RandomSource random) {
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction direction = it.next();
            if (random.nextBoolean()) {
                BooleanProperty propertyForFace = getPropertyForFace(direction);
                if (((Boolean) from.getValue(propertyForFace)).booleanValue()) {
                    to = to.setValue(propertyForFace, true);
                }
            }
        }
        return to;
    }

    private boolean hasHorizontalConnection(final BlockState state) {
        return ((Boolean) state.getValue(NORTH)).booleanValue() || ((Boolean) state.getValue(EAST)).booleanValue() || ((Boolean) state.getValue(SOUTH)).booleanValue() || ((Boolean) state.getValue(WEST)).booleanValue();
    }

    private boolean canSpread(final LevelReader level, final BlockPos pos) {
        BlockPos minPos = pos.offset(-4, -1, -4);
        BlockPos maxPos = pos.offset(4, 1, 4);
        return level.findBlocksIn(minPos, maxPos).filterState(state -> {
            return state.is((BlockState) this);
        }).atMostMatched(4);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean canBeReplaced(final BlockState state, final BlockPlaceContext context) {
        BlockState clickedState = context.getClickedBlockState();
        if (clickedState.is((BlockState) this)) {
            return countFaces(clickedState) < PROPERTY_BY_DIRECTION.size();
        }
        return super.canBeReplaced(state, context);
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        Direction[] nearestLookingDirections;
        BlockState clickedState = context.getClickedBlockState();
        boolean clickedVine = clickedState.is((BlockState) this);
        BlockState result = clickedVine ? clickedState : defaultBlockState();
        for (Direction direction : context.getNearestLookingDirections()) {
            if (direction != Direction.DOWN) {
                BooleanProperty face = getPropertyForFace(direction);
                boolean faceOccupied = clickedVine && ((Boolean) clickedState.getValue(face)).booleanValue();
                if (!faceOccupied && canSupportAtFace(context.getLevel(), context.getClickedPos(), direction)) {
                    return result.setValue(face, true);
                }
            }
        }
        if (clickedVine) {
            return result;
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(UP, NORTH, EAST, SOUTH, WEST);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        switch (rotation) {
            case CLOCKWISE_180:
                return state.setValue(NORTH, (Boolean) state.getValue(SOUTH)).setValue(EAST, (Boolean) state.getValue(WEST)).setValue(SOUTH, (Boolean) state.getValue(NORTH)).setValue(WEST, (Boolean) state.getValue(EAST));
            case COUNTERCLOCKWISE_90:
                return state.setValue(NORTH, (Boolean) state.getValue(EAST)).setValue(EAST, (Boolean) state.getValue(SOUTH)).setValue(SOUTH, (Boolean) state.getValue(WEST)).setValue(WEST, (Boolean) state.getValue(NORTH));
            case CLOCKWISE_90:
                return state.setValue(NORTH, (Boolean) state.getValue(WEST)).setValue(EAST, (Boolean) state.getValue(NORTH)).setValue(SOUTH, (Boolean) state.getValue(EAST)).setValue(WEST, (Boolean) state.getValue(SOUTH));
            default:
                return state;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        switch (mirror) {
            case LEFT_RIGHT:
                return state.setValue(NORTH, (Boolean) state.getValue(SOUTH)).setValue(SOUTH, (Boolean) state.getValue(NORTH));
            case FRONT_BACK:
                return state.setValue(EAST, (Boolean) state.getValue(WEST)).setValue(WEST, (Boolean) state.getValue(EAST));
            default:
                return super.mirror(state, mirror);
        }
    }

    public static BooleanProperty getPropertyForFace(final Direction direction) {
        return PROPERTY_BY_DIRECTION.get(direction);
    }
}
