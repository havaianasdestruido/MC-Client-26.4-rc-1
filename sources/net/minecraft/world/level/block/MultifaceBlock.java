package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/MultifaceBlock.class */
public class MultifaceBlock extends Block implements SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION = PipeBlock.PROPERTY_BY_DIRECTION;
    protected static final Direction[] DIRECTIONS = Direction.values();
    private final Function<BlockState, VoxelShape> shapes;
    private final boolean canRotate;
    private final boolean canMirrorX;
    private final boolean canMirrorZ;

    public MultifaceBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(getDefaultMultifaceState(this.stateDefinition));
        this.shapes = makeShapes();
        this.canRotate = Direction.Plane.HORIZONTAL.stream().allMatch(this::isFaceSupported);
        this.canMirrorX = Direction.Plane.HORIZONTAL.stream().filter(Direction.Axis.X).filter(this::isFaceSupported).count() % 2 == 0;
        this.canMirrorZ = Direction.Plane.HORIZONTAL.stream().filter(Direction.Axis.Z).filter(this::isFaceSupported).count() % 2 == 0;
    }

    private Function<BlockState, VoxelShape> makeShapes() {
        Map<Direction, VoxelShape> shapes = Shapes.rotateAll(Block.boxZ(16.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d));
        return getShapeForEachState(state -> {
            VoxelShape shape = Shapes.empty();
            Direction[] arr$ = DIRECTIONS;
            for (Direction direction : arr$) {
                if (hasFace(state, direction)) {
                    shape = Shapes.or(shape, (VoxelShape) shapes.get(direction));
                }
            }
            return shape.isEmpty() ? Shapes.block() : shape;
        }, WATERLOGGED);
    }

    public static Set<Direction> availableFaces(final BlockState state) {
        Direction[] values;
        if (!(state.getBlock() instanceof MultifaceBlock)) {
            return Set.of();
        }
        Set<Direction> faces = EnumSet.noneOf(Direction.class);
        for (Direction direction : Direction.values()) {
            if (hasFace(state, direction)) {
                faces.add(direction);
            }
        }
        return faces;
    }

    public static Set<Direction> unpack(final byte data) {
        Direction[] values;
        Set<Direction> presentDirections = EnumSet.noneOf(Direction.class);
        for (Direction direction : Direction.values()) {
            if ((data & ((byte) (1 << direction.ordinal()))) > 0) {
                presentDirections.add(direction);
            }
        }
        return presentDirections;
    }

    public static byte pack(final Collection<Direction> directions) {
        byte code = 0;
        for (Direction direction : directions) {
            code = (byte) (code | (1 << direction.ordinal()));
        }
        return code;
    }

    protected boolean isFaceSupported(final Direction faceDirection) {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        Direction[] directionArr;
        for (Direction direction : DIRECTIONS) {
            if (isFaceSupported(direction)) {
                builder.add(getFaceProperty(direction));
            }
        }
        builder.add(WATERLOGGED);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (!hasAnyFace(state)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (!hasFace(state, directionToNeighbour) || canAttachTo(level, directionToNeighbour, neighbourPos, neighbourState)) {
            return state;
        }
        return removeFace(state, getFaceProperty(directionToNeighbour));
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
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.shapes.apply(state);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        Direction[] directionArr;
        boolean hasAtLeastOneFace = false;
        for (Direction directionToNeighbour : DIRECTIONS) {
            if (hasFace(state, directionToNeighbour)) {
                if (!canAttachTo(level, pos, directionToNeighbour)) {
                    return false;
                }
                hasAtLeastOneFace = true;
            }
        }
        return hasAtLeastOneFace;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean canBeReplaced(final BlockState state, final BlockPlaceContext context) {
        return !context.getItemInHand().is((ItemStack) asItem()) || hasAnyVacantFace(state);
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos placePos = context.getClickedPos();
        BlockState oldState = level.getBlockState(placePos);
        return (BlockState) Arrays.stream(context.getNearestLookingDirections()).map(direction -> {
            return getStateForPlacement(oldState, level, placePos, direction);
        }).filter((v0) -> {
            return Objects.nonNull(v0);
        }).findFirst().orElse(null);
    }

    public boolean isValidStateForPlacement(final BlockGetter level, final BlockState oldState, final BlockPos placementPos, final Direction placementDirection) {
        if (isFaceSupported(placementDirection)) {
            if (oldState.is((BlockState) this) && hasFace(oldState, placementDirection)) {
                return false;
            }
            BlockPos neighbourPos = placementPos.relative(placementDirection);
            return canAttachTo(level, placementDirection, neighbourPos, level.getBlockState(neighbourPos));
        }
        return false;
    }

    public BlockState getStateForPlacement(final BlockState oldState, final BlockGetter level, final BlockPos placementPos, final Direction placementDirection) {
        BlockState newState;
        if (!isValidStateForPlacement(level, oldState, placementPos, placementDirection)) {
            return null;
        }
        if (oldState.is((BlockState) this)) {
            newState = oldState;
        } else if (oldState.getFluidState().isSourceOfType(Fluids.WATER)) {
            newState = defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true);
        } else {
            newState = defaultBlockState();
        }
        return newState.setValue(getFaceProperty(placementDirection), true);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        if (!this.canRotate) {
            return state;
        }
        Objects.requireNonNull(rotation);
        return mapDirections(state, this::rotate);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        if (mirror == Mirror.FRONT_BACK && !this.canMirrorX) {
            return state;
        }
        if (mirror == Mirror.LEFT_RIGHT && !this.canMirrorZ) {
            return state;
        }
        Objects.requireNonNull(mirror);
        return mapDirections(state, this::mirror);
    }

    private BlockState mapDirections(final BlockState state, final Function<Direction, Direction> mapping) {
        Direction[] directionArr;
        BlockState newState = state;
        for (Direction direction : DIRECTIONS) {
            if (isFaceSupported(direction)) {
                newState = newState.setValue(getFaceProperty(mapping.apply(direction)), (Boolean) state.getValue(getFaceProperty(direction)));
            }
        }
        return newState;
    }

    public static boolean hasFace(final BlockState state, final Direction faceDirection) {
        BooleanProperty property = getFaceProperty(faceDirection);
        return ((Boolean) state.getValueOrElse(property, false)).booleanValue();
    }

    public static boolean canAttachTo(final BlockGetter level, final BlockPos pos, final Direction directionTowardsNeighbour) {
        BlockPos neighbourPos = pos.relative(directionTowardsNeighbour);
        BlockState blockState = level.getBlockState(neighbourPos);
        return canAttachTo(level, directionTowardsNeighbour, neighbourPos, blockState);
    }

    public static boolean canAttachTo(final BlockGetter level, final Direction directionTowardsNeighbour, final BlockPos neighbourPos, final BlockState neighbourState) {
        return Block.isFaceFull(neighbourState.getBlockSupportShape(level, neighbourPos), directionTowardsNeighbour.getOpposite()) || Block.isFaceFull(neighbourState.getCollisionShape(level, neighbourPos), directionTowardsNeighbour.getOpposite());
    }

    private static BlockState removeFace(final BlockState state, final BooleanProperty property) {
        BlockState newState = state.setValue(property, false);
        if (hasAnyFace(newState)) {
            return newState;
        }
        return Blocks.AIR.defaultBlockState();
    }

    public static BooleanProperty getFaceProperty(final Direction faceDirection) {
        return PROPERTY_BY_DIRECTION.get(faceDirection);
    }

    private static BlockState getDefaultMultifaceState(final StateDefinition<Block, BlockState> stateDefinition) {
        BlockState state = stateDefinition.any().setValue(WATERLOGGED, false);
        for (BooleanProperty faceProperty : PROPERTY_BY_DIRECTION.values()) {
            state = state.trySetValue(faceProperty, false);
        }
        return state;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean hasAnyFace(final BlockState state) {
        Direction[] directionArr;
        for (Direction direction : DIRECTIONS) {
            if (hasFace(state, direction)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasAnyVacantFace(final BlockState state) {
        Direction[] directionArr;
        for (Direction direction : DIRECTIONS) {
            if (!hasFace(state, direction)) {
                return true;
            }
        }
        return false;
    }
}
