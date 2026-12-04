package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/MossyCarpetBlock.class */
public class MossyCarpetBlock extends Block implements BonemealableBlock {
    public static final BooleanProperty BASE = BlockStateProperties.BOTTOM;
    public static final EnumProperty<WallSide> NORTH = BlockStateProperties.NORTH_WALL;
    public static final EnumProperty<WallSide> EAST = BlockStateProperties.EAST_WALL;
    public static final EnumProperty<WallSide> SOUTH = BlockStateProperties.SOUTH_WALL;
    public static final EnumProperty<WallSide> WEST = BlockStateProperties.WEST_WALL;
    public static final Map<Direction, EnumProperty<WallSide>> PROPERTY_BY_DIRECTION = Map.of(Direction.NORTH, NORTH, Direction.EAST, EAST, Direction.SOUTH, SOUTH, Direction.WEST, WEST);
    private final Function<BlockState, VoxelShape> shapes;

    public MossyCarpetBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(BASE, true).setValue(NORTH, WallSide.NONE).setValue(EAST, WallSide.NONE).setValue(SOUTH, WallSide.NONE).setValue(WEST, WallSide.NONE));
        this.shapes = makeShapes();
    }

    public Function<BlockState, VoxelShape> makeShapes() {
        Map<Direction, VoxelShape> low = Shapes.rotateHorizontal(Block.boxZ(16.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 10.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d));
        Map<Direction, VoxelShape> tall = Shapes.rotateAll(Block.boxZ(16.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d));
        return getShapeForEachState(state -> {
            VoxelShape shape = ((Boolean) state.getValue(BASE)).booleanValue() ? (VoxelShape) tall.get(Direction.DOWN) : Shapes.empty();
            for (Map.Entry<Direction, EnumProperty<WallSide>> entry : PROPERTY_BY_DIRECTION.entrySet()) {
                switch ((WallSide) state.getValue(entry.getValue())) {
                    case LOW:
                        shape = Shapes.or(shape, (VoxelShape) low.get(entry.getKey()));
                        break;
                    case TALL:
                        shape = Shapes.or(shape, (VoxelShape) tall.get(entry.getKey()));
                        break;
                }
            }
            return shape.isEmpty() ? Shapes.block() : shape;
        });
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.shapes.apply(state);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return ((Boolean) state.getValue(BASE)).booleanValue() ? this.shapes.apply(defaultBlockState()) : Shapes.empty();
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean propagatesSkylightDown(final BlockState state) {
        return true;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        BlockState belowState = level.getBlockState(pos.below());
        return ((Boolean) state.getValue(BASE)).booleanValue() ? !belowState.isAir() : belowState.is((BlockState) this) && ((Boolean) belowState.getValue(BASE)).booleanValue();
    }

    private static boolean hasFaces(final BlockState blockState) {
        if (((Boolean) blockState.getValue(BASE)).booleanValue()) {
            return true;
        }
        for (EnumProperty<WallSide> property : PROPERTY_BY_DIRECTION.values()) {
            if (blockState.getValue(property) != WallSide.NONE) {
                return true;
            }
        }
        return false;
    }

    private static boolean canSupportAtFace(final BlockGetter level, final BlockPos pos, final Direction direction) {
        if (direction == Direction.UP) {
            return false;
        }
        return MultifaceBlock.canAttachTo(level, pos, direction);
    }

    private static BlockState getUpdatedState(BlockState state, final BlockGetter level, final BlockPos pos, boolean createSides) {
        BlockState aboveState = null;
        BlockState belowState = null;
        boolean createSides2 = createSides | ((Boolean) state.getValue(BASE)).booleanValue();
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction direction = it.next();
            EnumProperty<WallSide> property = getPropertyForFace(direction);
            WallSide side = canSupportAtFace(level, pos, direction) ? createSides2 ? WallSide.LOW : (WallSide) state.getValue(property) : WallSide.NONE;
            if (side == WallSide.LOW) {
                if (aboveState == null) {
                    aboveState = level.getBlockState(pos.above());
                }
                if (aboveState.is((BlockState) Blocks.PALE_MOSS_CARPET) && aboveState.getValue(property) != WallSide.NONE && !((Boolean) aboveState.getValue(BASE)).booleanValue()) {
                    side = WallSide.TALL;
                }
                if (!((Boolean) state.getValue(BASE)).booleanValue()) {
                    if (belowState == null) {
                        belowState = level.getBlockState(pos.below());
                    }
                    if (belowState.is((BlockState) Blocks.PALE_MOSS_CARPET) && belowState.getValue(property) == WallSide.NONE) {
                        side = WallSide.NONE;
                    }
                }
            }
            state = state.setValue(property, side);
        }
        return state;
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return getUpdatedState(defaultBlockState(), context.getLevel(), context.getClickedPos(), true);
    }

    public static void placeAt(final LevelAccessor level, final BlockPos pos, final RandomSource random, final int updateType) {
        BlockState simpleCarpetLayer = Blocks.PALE_MOSS_CARPET.defaultBlockState();
        BlockState adjustedCarpetLayer = getUpdatedState(simpleCarpetLayer, level, pos, true);
        level.setBlock(pos, adjustedCarpetLayer, updateType);
        Objects.requireNonNull(random);
        BlockState state = createTopperWithSideChance(level, pos, this::nextBoolean);
        if (!state.isAir()) {
            level.setBlock(pos.above(), state, updateType);
            BlockState updateBottomCarpet = getUpdatedState(adjustedCarpetLayer, level, pos, true);
            level.setBlock(pos, updateBottomCarpet, updateType);
        }
    }

    @Override // net.minecraft.world.level.block.Block
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity by, final ItemStack itemStack) {
        if (level.isClientSide()) {
            return;
        }
        RandomSource random = level.getRandom();
        Objects.requireNonNull(random);
        BlockState topper = createTopperWithSideChance(level, pos, this::nextBoolean);
        if (!topper.isAir()) {
            level.setBlockAndUpdate(pos.above(), topper);
        }
    }

    private static BlockState createTopperWithSideChance(final BlockGetter level, final BlockPos pos, final BooleanSupplier sideSurvivalTest) {
        BlockPos above = pos.above();
        BlockState abovePreviousState = level.getBlockState(above);
        boolean isMossyCarpetAbove = abovePreviousState.is((BlockState) Blocks.PALE_MOSS_CARPET);
        if ((isMossyCarpetAbove && ((Boolean) abovePreviousState.getValue(BASE)).booleanValue()) || (!isMossyCarpetAbove && !abovePreviousState.canBeReplaced())) {
            return Blocks.AIR.defaultBlockState();
        }
        BlockState noCarpetBaseState = Blocks.PALE_MOSS_CARPET.defaultBlockState().setValue(BASE, false);
        BlockState aboveState = getUpdatedState(noCarpetBaseState, level, pos.above(), true);
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction direction = it.next();
            EnumProperty<WallSide> property = getPropertyForFace(direction);
            if (aboveState.getValue(property) != WallSide.NONE && !sideSurvivalTest.getAsBoolean()) {
                aboveState = aboveState.setValue(property, WallSide.NONE);
            }
        }
        if (hasFaces(aboveState) && aboveState != abovePreviousState) {
            return aboveState;
        }
        return Blocks.AIR.defaultBlockState();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        BlockState blockState = getUpdatedState(state, level, pos, false);
        if (!hasFaces(blockState)) {
            return Blocks.AIR.defaultBlockState();
        }
        return blockState;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BASE, NORTH, EAST, SOUTH, WEST);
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

    public static EnumProperty<WallSide> getPropertyForFace(final Direction direction) {
        return PROPERTY_BY_DIRECTION.get(direction);
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
        return ((Boolean) state.getValue(BASE)).booleanValue() && !createTopperWithSideChance(level, pos, () -> {
            return true;
        }).isAir();
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        return true;
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        BlockState topper = createTopperWithSideChance(level, pos, () -> {
            return true;
        });
        if (!topper.isAir()) {
            level.setBlockAndUpdate(pos.above(), topper);
        }
    }
}
