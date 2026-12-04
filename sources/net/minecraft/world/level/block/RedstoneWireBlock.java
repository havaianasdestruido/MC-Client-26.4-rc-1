package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.level.redstone.DefaultRedstoneWireEvaluator;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.ExperimentalRedstoneWireEvaluator;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.redstone.RedstoneWireEvaluator;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/RedstoneWireBlock.class */
public class RedstoneWireBlock extends Block {
    public static final EnumProperty<RedstoneSide> NORTH = BlockStateProperties.NORTH_REDSTONE;
    public static final EnumProperty<RedstoneSide> EAST = BlockStateProperties.EAST_REDSTONE;
    public static final EnumProperty<RedstoneSide> SOUTH = BlockStateProperties.SOUTH_REDSTONE;
    public static final EnumProperty<RedstoneSide> WEST = BlockStateProperties.WEST_REDSTONE;
    public static final IntegerProperty POWER = BlockStateProperties.POWER;
    public static final Map<Direction, EnumProperty<RedstoneSide>> PROPERTY_BY_DIRECTION = Map.of(Direction.NORTH, NORTH, Direction.EAST, EAST, Direction.SOUTH, SOUTH, Direction.WEST, WEST);
    private static final int[] COLORS = (int[]) Util.make(new int[16], list -> {
        for (int i = 0; i <= 15; i++) {
            float power = i / 15.0f;
            float red = (power * 0.6f) + (power > 0.0f ? 0.4f : 0.3f);
            float green = Math.clamp(((power * power) * 0.7f) - 0.5f, 0.0f, 1.0f);
            float blue = Math.clamp(((power * power) * 0.6f) - 0.7f, 0.0f, 1.0f);
            list[i] = ARGB.colorFromFloat(1.0f, red, green, blue);
        }
    });
    private static final float PARTICLE_DENSITY = 0.2f;
    private final Function<BlockState, VoxelShape> shapes;
    private final BlockState crossState;
    private final RedstoneWireEvaluator evaluator;
    private boolean shouldSignal;

    public RedstoneWireBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        this.evaluator = new DefaultRedstoneWireEvaluator(this);
        this.shouldSignal = true;
        registerDefaultState(this.stateDefinition.any().setValue(NORTH, RedstoneSide.NONE).setValue(EAST, RedstoneSide.NONE).setValue(SOUTH, RedstoneSide.NONE).setValue(WEST, RedstoneSide.NONE).setValue(POWER, 0));
        this.shapes = makeShapes();
        this.crossState = defaultBlockState().setValue(NORTH, RedstoneSide.SIDE).setValue(EAST, RedstoneSide.SIDE).setValue(SOUTH, RedstoneSide.SIDE).setValue(WEST, RedstoneSide.SIDE);
    }

    private Function<BlockState, VoxelShape> makeShapes() {
        VoxelShape dot = Block.column(10.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d);
        Map<Direction, VoxelShape> floor = Shapes.rotateHorizontal(Block.boxZ(10.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 8.0d));
        Map<Direction, VoxelShape> up = Shapes.rotateHorizontal(Block.boxZ(10.0d, 16.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d));
        return getShapeForEachState(state -> {
            VoxelShape voxelShape;
            VoxelShape shape = dot;
            for (Map.Entry<Direction, EnumProperty<RedstoneSide>> entry : PROPERTY_BY_DIRECTION.entrySet()) {
                switch ((RedstoneSide) state.getValue(entry.getValue())) {
                    case UP:
                        voxelShape = Shapes.or(shape, (VoxelShape) floor.get(entry.getKey()), (VoxelShape) up.get(entry.getKey()));
                        break;
                    case SIDE:
                        voxelShape = Shapes.or(shape, (VoxelShape) floor.get(entry.getKey()));
                        break;
                    case NONE:
                        voxelShape = shape;
                        break;
                    default:
                        throw new MatchException((String) null, (Throwable) null);
                }
                shape = voxelShape;
            }
            return shape;
        }, POWER);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.shapes.apply(state);
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return getConnectionState(context.getLevel(), this.crossState, context.getClickedPos());
    }

    private BlockState getConnectionState(final BlockGetter level, BlockState state, final BlockPos pos) {
        boolean wasDot = isDot(state);
        BlockState state2 = getMissingConnections(level, defaultBlockState().setValue(POWER, (Integer) state.getValue(POWER)), pos);
        if (wasDot && isDot(state2)) {
            return state2;
        }
        boolean north = ((RedstoneSide) state2.getValue(NORTH)).isConnected();
        boolean south = ((RedstoneSide) state2.getValue(SOUTH)).isConnected();
        boolean east = ((RedstoneSide) state2.getValue(EAST)).isConnected();
        boolean west = ((RedstoneSide) state2.getValue(WEST)).isConnected();
        boolean northSouthEmpty = (north || south) ? false : true;
        boolean eastWestEmpty = (east || west) ? false : true;
        if (!west && northSouthEmpty) {
            state2 = state2.setValue(WEST, RedstoneSide.SIDE);
        }
        if (!east && northSouthEmpty) {
            state2 = state2.setValue(EAST, RedstoneSide.SIDE);
        }
        if (!north && eastWestEmpty) {
            state2 = state2.setValue(NORTH, RedstoneSide.SIDE);
        }
        if (!south && eastWestEmpty) {
            state2 = state2.setValue(SOUTH, RedstoneSide.SIDE);
        }
        return state2;
    }

    private BlockState getMissingConnections(final BlockGetter level, BlockState state, final BlockPos pos) {
        boolean canConnectUp = !level.getBlockState(pos.above()).isRedstoneConductor(level, pos);
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction direction = it.next();
            if (!((RedstoneSide) state.getValue(PROPERTY_BY_DIRECTION.get(direction))).isConnected()) {
                RedstoneSide sideConnection = getConnectingSide(level, pos, direction, canConnectUp);
                state = state.setValue(PROPERTY_BY_DIRECTION.get(direction), sideConnection);
            }
        }
        return state;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (directionToNeighbour == Direction.DOWN) {
            if (!canSurviveOn(level, neighbourPos, neighbourState)) {
                return Blocks.AIR.defaultBlockState();
            }
            return state;
        } else if (directionToNeighbour == Direction.UP) {
            return getConnectionState(level, state, pos);
        } else {
            RedstoneSide sideConnection = getConnectingSide(level, pos, directionToNeighbour);
            if (sideConnection.isConnected() == ((RedstoneSide) state.getValue(PROPERTY_BY_DIRECTION.get(directionToNeighbour))).isConnected() && !isCross(state)) {
                return state.setValue(PROPERTY_BY_DIRECTION.get(directionToNeighbour), sideConnection);
            }
            return getConnectionState(level, this.crossState.setValue(POWER, (Integer) state.getValue(POWER)).setValue(PROPERTY_BY_DIRECTION.get(directionToNeighbour), sideConnection), pos);
        }
    }

    private static boolean isCross(final BlockState state) {
        return ((RedstoneSide) state.getValue(NORTH)).isConnected() && ((RedstoneSide) state.getValue(SOUTH)).isConnected() && ((RedstoneSide) state.getValue(EAST)).isConnected() && ((RedstoneSide) state.getValue(WEST)).isConnected();
    }

    private static boolean isDot(final BlockState state) {
        return (((RedstoneSide) state.getValue(NORTH)).isConnected() || ((RedstoneSide) state.getValue(SOUTH)).isConnected() || ((RedstoneSide) state.getValue(EAST)).isConnected() || ((RedstoneSide) state.getValue(WEST)).isConnected()) ? false : true;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected void updateIndirectNeighbourShapes(final BlockState state, final LevelAccessor level, final BlockPos pos, final int updateFlags, final int updateLimit) {
        BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction direction = it.next();
            RedstoneSide value = (RedstoneSide) state.getValue(PROPERTY_BY_DIRECTION.get(direction));
            if (value != RedstoneSide.NONE && !level.getBlockState(blockPos.setWithOffset(pos, direction)).is((BlockState) this)) {
                blockPos.move(Direction.DOWN);
                BlockState blockStateDown = level.getBlockState(blockPos);
                if (blockStateDown.is((BlockState) this)) {
                    BlockPos neighborPos = blockPos.relative(direction.getOpposite());
                    level.neighborShapeChanged(direction.getOpposite(), blockPos, neighborPos, level.getBlockState(neighborPos), updateFlags, updateLimit);
                }
                blockPos.setWithOffset(pos, direction).move(Direction.UP);
                BlockState blockStateUp = level.getBlockState(blockPos);
                if (blockStateUp.is((BlockState) this)) {
                    BlockPos neighborPos2 = blockPos.relative(direction.getOpposite());
                    level.neighborShapeChanged(direction.getOpposite(), blockPos, neighborPos2, level.getBlockState(neighborPos2), updateFlags, updateLimit);
                }
            }
        }
    }

    private RedstoneSide getConnectingSide(final BlockGetter level, final BlockPos pos, final Direction direction) {
        return getConnectingSide(level, pos, direction, !level.getBlockState(pos.above()).isRedstoneConductor(level, pos));
    }

    private RedstoneSide getConnectingSide(final BlockGetter level, final BlockPos pos, final Direction direction, final boolean canConnectUp) {
        BlockPos relativePos = pos.relative(direction);
        BlockState relativeState = level.getBlockState(relativePos);
        if (canConnectUp) {
            boolean isPlaceableAbove = (relativeState.getBlock() instanceof TrapDoorBlock) || canSurviveOn(level, relativePos, relativeState);
            if (isPlaceableAbove && shouldConnectTo(level, relativePos.above())) {
                if (relativeState.isFaceSturdy(level, relativePos, direction.getOpposite())) {
                    return RedstoneSide.UP;
                }
                return RedstoneSide.SIDE;
            }
        }
        if (shouldConnectTo(relativeState, level, relativePos, direction) || (!relativeState.isRedstoneConductor(level, relativePos) && shouldConnectTo(level, relativePos.below()))) {
            return RedstoneSide.SIDE;
        }
        return RedstoneSide.NONE;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        return canSurviveOn(level, below, belowState);
    }

    private boolean canSurviveOn(final BlockGetter level, final BlockPos relativePos, final BlockState relativeState) {
        return relativeState.isFaceSturdy(level, relativePos, Direction.UP) || relativeState.is((BlockState) Blocks.HOPPER);
    }

    private void updatePowerStrength(final Level level, final BlockPos pos, final BlockState state, final Orientation orientation, final boolean shapeUpdateWiresAroundInitialPosition) {
        if (useExperimentalEvaluator(level)) {
            new ExperimentalRedstoneWireEvaluator(this).updatePowerStrength(level, pos, state, orientation, shapeUpdateWiresAroundInitialPosition);
        } else {
            this.evaluator.updatePowerStrength(level, pos, state, orientation, shapeUpdateWiresAroundInitialPosition);
        }
    }

    public int getBlockSignal(final Level level, final BlockPos pos) {
        this.shouldSignal = false;
        int blockSignal = level.getBestNeighborSignal(pos);
        this.shouldSignal = true;
        return blockSignal;
    }

    private void checkCornerChangeAt(final Level level, final BlockPos pos) {
        Direction[] values;
        if (!level.getBlockState(pos).is((BlockState) this)) {
            return;
        }
        level.updateNeighborsAt(pos, this);
        for (Direction direction : Direction.values()) {
            level.updateNeighborsAt(pos.relative(direction), this);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (oldState.is((BlockState) state.getBlock()) || level.isClientSide()) {
            return;
        }
        updatePowerStrength(level, pos, state, null, true);
        Iterator<Direction> it = Direction.Plane.VERTICAL.iterator();
        while (it.hasNext()) {
            Direction direction = it.next();
            level.updateNeighborsAt(pos.relative(direction), this);
        }
        updateNeighborsOfNeighboringWires(level, pos);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        Direction[] values;
        if (movedByPiston) {
            return;
        }
        for (Direction direction : Direction.values()) {
            level.updateNeighborsAt(pos.relative(direction), this);
        }
        updatePowerStrength(level, pos, state, null, false);
        updateNeighborsOfNeighboringWires(level, pos);
    }

    private void updateNeighborsOfNeighboringWires(final Level level, final BlockPos pos) {
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction direction = it.next();
            checkCornerChangeAt(level, pos.relative(direction));
        }
        Iterator<Direction> it2 = Direction.Plane.HORIZONTAL.iterator();
        while (it2.hasNext()) {
            Direction direction2 = it2.next();
            BlockPos target = pos.relative(direction2);
            if (level.getBlockState(target).isRedstoneConductor(level, target)) {
                checkCornerChangeAt(level, target.above());
            } else {
                checkCornerChangeAt(level, target.below());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block block, final Orientation orientation, final boolean movedByPiston) {
        if (level.isClientSide()) {
            return;
        }
        if (block == this && useExperimentalEvaluator(level)) {
            return;
        }
        if (state.canSurvive(level, pos)) {
            updatePowerStrength(level, pos, state, orientation, false);
            return;
        }
        dropResources(state, level, pos);
        level.removeBlock(pos, false);
    }

    private static boolean useExperimentalEvaluator(final Level level) {
        return level.enabledFeatures().contains(FeatureFlags.REDSTONE_EXPERIMENTS);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        if (!this.shouldSignal) {
            return 0;
        }
        return state.getSignal(level, pos, direction);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        int power;
        if (!this.shouldSignal || direction == Direction.DOWN || (power = ownSignal(state, level, pos)) == 0) {
            return 0;
        }
        if (direction == Direction.UP || ((RedstoneSide) getConnectionState(level, state, pos).getValue(PROPERTY_BY_DIRECTION.get(direction.getOpposite()))).isConnected()) {
            return power;
        }
        return 0;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int ownSignal(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return ((Integer) state.getValue(POWER)).intValue();
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean shouldRedstoneWireConnectTo(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        return true;
    }

    protected static boolean shouldConnectTo(final BlockGetter level, final BlockPos pos) {
        return shouldConnectTo(level.getBlockState(pos), level, pos, null);
    }

    protected static boolean shouldConnectTo(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        return state.shouldRedstoneWireConnectTo(level, pos, direction);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean isSignalSource(final BlockState state) {
        return this.shouldSignal;
    }

    public static int getColorForPower(final int power) {
        return COLORS[power];
    }

    private static void spawnParticlesAlongLine(final Level level, final RandomSource random, final BlockPos pos, final int color, final Direction side, final Direction along, final float from, final float to) {
        float span = to - from;
        if (random.nextFloat() >= 0.2f * span) {
            return;
        }
        float positionOnLine = from + (span * random.nextFloat());
        double x = 0.5d + (0.4375f * side.getStepX()) + (positionOnLine * along.getStepX());
        double y = 0.5d + (0.4375f * side.getStepY()) + (positionOnLine * along.getStepY());
        double z = 0.5d + (0.4375f * side.getStepZ()) + (positionOnLine * along.getStepZ());
        level.addParticle(new DustParticleOptions(color, 1.0f), pos.getX() + x, pos.getY() + y, pos.getZ() + z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    @Override // net.minecraft.world.level.block.Block
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        int power = ((Integer) state.getValue(POWER)).intValue();
        if (power == 0) {
            return;
        }
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction horizontal = it.next();
            RedstoneSide connection = (RedstoneSide) state.getValue(PROPERTY_BY_DIRECTION.get(horizontal));
            switch (connection) {
                case UP:
                    spawnParticlesAlongLine(level, random, pos, COLORS[power], horizontal, Direction.UP, -0.5f, 0.5f);
                    break;
                case SIDE:
                    break;
                case NONE:
                default:
                    spawnParticlesAlongLine(level, random, pos, COLORS[power], Direction.DOWN, horizontal, 0.0f, 0.3f);
                    continue;
            }
            spawnParticlesAlongLine(level, random, pos, COLORS[power], Direction.DOWN, horizontal, 0.0f, 0.5f);
        }
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        switch (rotation) {
            case CLOCKWISE_180:
                return state.setValue(NORTH, (RedstoneSide) state.getValue(SOUTH)).setValue(EAST, (RedstoneSide) state.getValue(WEST)).setValue(SOUTH, (RedstoneSide) state.getValue(NORTH)).setValue(WEST, (RedstoneSide) state.getValue(EAST));
            case COUNTERCLOCKWISE_90:
                return state.setValue(NORTH, (RedstoneSide) state.getValue(EAST)).setValue(EAST, (RedstoneSide) state.getValue(SOUTH)).setValue(SOUTH, (RedstoneSide) state.getValue(WEST)).setValue(WEST, (RedstoneSide) state.getValue(NORTH));
            case CLOCKWISE_90:
                return state.setValue(NORTH, (RedstoneSide) state.getValue(WEST)).setValue(EAST, (RedstoneSide) state.getValue(NORTH)).setValue(SOUTH, (RedstoneSide) state.getValue(EAST)).setValue(WEST, (RedstoneSide) state.getValue(SOUTH));
            default:
                return state;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        switch (mirror) {
            case LEFT_RIGHT:
                return state.setValue(NORTH, (RedstoneSide) state.getValue(SOUTH)).setValue(SOUTH, (RedstoneSide) state.getValue(NORTH));
            case FRONT_BACK:
                return state.setValue(EAST, (RedstoneSide) state.getValue(WEST)).setValue(WEST, (RedstoneSide) state.getValue(EAST));
            default:
                return super.mirror(state, mirror);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, POWER);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (!player.getAbilities().mayBuild) {
            return InteractionResult.PASS;
        }
        if (isCross(state) || isDot(state)) {
            BlockState newState = getConnectionState(level, (isCross(state) ? defaultBlockState() : this.crossState).setValue(POWER, (Integer) state.getValue(POWER)), pos);
            if (newState != state) {
                level.setBlockAndUpdate(pos, newState);
                updatesOnShapeChange(level, pos, state, newState);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    private void updatesOnShapeChange(final Level level, final BlockPos pos, final BlockState oldState, final BlockState newState) {
        Orientation orientation = ExperimentalRedstoneUtils.initialOrientation(level, null, Direction.UP);
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction direction = it.next();
            BlockPos relativePos = pos.relative(direction);
            if (((RedstoneSide) oldState.getValue(PROPERTY_BY_DIRECTION.get(direction))).isConnected() != ((RedstoneSide) newState.getValue(PROPERTY_BY_DIRECTION.get(direction))).isConnected() && level.getBlockState(relativePos).isRedstoneConductor(level, relativePos)) {
                level.updateNeighborsAtExceptFromFacing(relativePos, newState.getBlock(), direction.getOpposite(), ExperimentalRedstoneUtils.withFront(orientation, direction));
            }
        }
    }
}
