package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.ticks.TickPriority;

/* loaded from: client (1).jar:net/minecraft/world/level/block/DiodeBlock.class */
public abstract class DiodeBlock extends HorizontalDirectionalBlock {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final VoxelShape SHAPE = Block.column(16.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 2.0d);

    protected abstract int getDelay(BlockState state);

    /* JADX INFO: Access modifiers changed from: protected */
    public DiodeBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPE;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        BlockPos belowPos = pos.below();
        return canSurviveOn(level, belowPos, level.getBlockState(belowPos));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean canSurviveOn(final LevelReader level, final BlockPos neightborPos, final BlockState neighborState) {
        return neighborState.isFaceSturdy(level, neightborPos, Direction.UP, SupportType.RIGID);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (isLocked(level, pos, state)) {
            return;
        }
        boolean on = ((Boolean) state.getValue(POWERED)).booleanValue();
        boolean shouldTurnOn = shouldTurnOn(level, pos, state);
        if (on && !shouldTurnOn) {
            level.setBlock(pos, state.setValue(POWERED, false), 2);
        } else if (!on) {
            level.setBlock(pos, state.setValue(POWERED, true), 2);
            if (!shouldTurnOn) {
                level.scheduleTick(pos, this, getDelay(state), TickPriority.VERY_HIGH);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block block, final Orientation orientation, final boolean movedByPiston) {
        Direction[] values;
        if (!level.getBlockState(pos).is((BlockState) this)) {
            return;
        }
        if (state.canSurvive(level, pos)) {
            checkTickOnNeighbor(level, pos, state);
            return;
        }
        BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
        dropResources(state, level, pos, blockEntity);
        level.removeBlock(pos, false);
        for (Direction direction : Direction.values()) {
            level.updateNeighborsAt(pos.relative(direction), this);
        }
    }

    protected void checkTickOnNeighbor(final Level level, final BlockPos pos, final BlockState state) {
        if (isLocked(level, pos, state)) {
            return;
        }
        boolean on = ((Boolean) state.getValue(POWERED)).booleanValue();
        boolean shouldTurnOn = shouldTurnOn(level, pos, state);
        if (on != shouldTurnOn && !level.getBlockTicks().willTickThisTick(pos, this)) {
            TickPriority priority = TickPriority.HIGH;
            if (shouldPrioritize(level, pos, state)) {
                priority = TickPriority.EXTREMELY_HIGH;
            } else if (on) {
                priority = TickPriority.VERY_HIGH;
            }
            level.scheduleTick(pos, this, getDelay(state), priority);
        }
    }

    public boolean isLocked(final LevelReader level, final BlockPos pos, final BlockState state) {
        return false;
    }

    protected boolean shouldTurnOn(final Level level, final BlockPos pos, final BlockState state) {
        return getInputSignal(level, pos, state) > 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getInputSignal(final Level level, final BlockPos pos, final BlockState state) {
        Direction direction = (Direction) state.getValue(FACING);
        BlockPos targetPos = pos.relative(direction);
        int input = level.getSignal(targetPos, direction);
        if (input >= 15) {
            return input;
        }
        BlockState targetBlockState = level.getBlockState(targetPos);
        return Math.max(input, targetBlockState.is((BlockState) Blocks.REDSTONE_WIRE) ? ((Integer) targetBlockState.getValue(RedstoneWireBlock.POWER)).intValue() : 0);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getAlternateSignal(final SignalGetter level, final BlockPos pos, final BlockState state) {
        Direction direction = (Direction) state.getValue(FACING);
        Direction clockWise = direction.getClockWise();
        Direction counterClockWise = direction.getCounterClockWise();
        boolean sideInputDiodesOnly = sideInputDiodesOnly();
        return Math.max(level.getControlInputSignal(pos.relative(clockWise), clockWise, sideInputDiodesOnly), level.getControlInputSignal(pos.relative(counterClockWise), counterClockWise, sideInputDiodesOnly));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean isSignalSource(final BlockState state) {
        return true;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int ownSignal(final BlockState state, final BlockGetter level, final BlockPos pos) {
        if (((Boolean) state.getValue(POWERED)).booleanValue()) {
            return getOutputSignal(level, pos, state);
        }
        return 0;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        return state.getSignal(level, pos, direction);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        if (state.getValue(FACING) == direction) {
            return ownSignal(state, level, pos);
        }
        return 0;
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override // net.minecraft.world.level.block.Block
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity by, final ItemStack itemStack) {
        if (shouldTurnOn(level, pos, state)) {
            level.scheduleTick(pos, this, 1);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        updateNeighborsInFront(level, pos, state);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        if (!movedByPiston) {
            updateNeighborsInFront(level, pos, state);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void updateNeighborsInFront(final Level level, final BlockPos pos, final BlockState state) {
        Direction direction = (Direction) state.getValue(FACING);
        BlockPos oppositePos = pos.relative(direction.getOpposite());
        Orientation orientation = ExperimentalRedstoneUtils.initialOrientation(level, direction.getOpposite(), Direction.UP);
        level.neighborChanged(oppositePos, this, orientation);
        level.updateNeighborsAtExceptFromFacing(oppositePos, this, direction, orientation);
    }

    protected boolean sideInputDiodesOnly() {
        return false;
    }

    protected int getOutputSignal(final BlockGetter level, final BlockPos pos, final BlockState state) {
        return 15;
    }

    public static boolean isDiode(final BlockState state) {
        return state.getBlock() instanceof DiodeBlock;
    }

    public boolean shouldPrioritize(final BlockGetter level, final BlockPos pos, final BlockState state) {
        Direction direction = ((Direction) state.getValue(FACING)).getOpposite();
        BlockState oppositeState = level.getBlockState(pos.relative(direction));
        return isDiode(oppositeState) && oppositeState.getValue(FACING) != direction;
    }
}
