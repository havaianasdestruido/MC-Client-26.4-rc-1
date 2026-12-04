package net.minecraft.world.level.block;

import com.google.common.base.MoreObjects;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/TripWireHookBlock.class */
public class TripWireHookBlock extends Block {
    protected static final int WIRE_DIST_MIN = 1;
    protected static final int WIRE_DIST_MAX = 42;
    private static final int RECHECK_PERIOD = 10;
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final BooleanProperty ATTACHED = BlockStateProperties.ATTACHED;
    private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(Block.boxZ(6.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 10.0d, 10.0d, 16.0d));

    public TripWireHookBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false).setValue(ATTACHED, false));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        Direction direction = (Direction) state.getValue(FACING);
        BlockPos relative = pos.relative(direction.getOpposite());
        BlockState blockState = level.getBlockState(relative);
        return direction.getAxis().isHorizontal() && blockState.isFaceSturdy(level, relative, direction);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (directionToNeighbour.getOpposite() == state.getValue(FACING) && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(POWERED, false).setValue(ATTACHED, false);
        LevelReader level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction[] directions = context.getNearestLookingDirections();
        for (Direction direction : directions) {
            if (direction.getAxis().isHorizontal()) {
                Direction facing = direction.getOpposite();
                state = state.setValue(FACING, facing);
                if (state.canSurvive(level, pos)) {
                    return state;
                }
            }
        }
        return null;
    }

    @Override // net.minecraft.world.level.block.Block
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity by, final ItemStack itemStack) {
        calculateState(level, pos, state, false, false, -1, null);
    }

    public static void calculateState(final Level level, final BlockPos pos, final BlockState state, final boolean isBeingDestroyed, final boolean canUpdate, final int wireSource, final BlockState wireSourceState) {
        Optional<T> optionalValue = state.getOptionalValue(FACING);
        if (!optionalValue.isPresent()) {
            return;
        }
        Direction direction = (Direction) optionalValue.get();
        boolean wasAttached = ((Boolean) state.getOptionalValue(ATTACHED).orElse(false)).booleanValue();
        boolean wasPowered = ((Boolean) state.getOptionalValue(POWERED).orElse(false)).booleanValue();
        Block block = state.getBlock();
        boolean attached = !isBeingDestroyed;
        boolean powered = false;
        int receiverPos = 0;
        BlockState[] wireStates = new BlockState[42];
        int i = 1;
        while (true) {
            if (i >= 42) {
                break;
            }
            BlockState wireState = level.getBlockState(pos.relative(direction, i));
            if (wireState.is((BlockState) Blocks.TRIPWIRE_HOOK)) {
                if (wireState.getValue(FACING) == direction.getOpposite()) {
                    receiverPos = i;
                }
            } else {
                if (wireState.is((BlockState) Blocks.TRIPWIRE) || i == wireSource) {
                    if (i == wireSource) {
                        wireState = (BlockState) MoreObjects.firstNonNull(wireSourceState, wireState);
                    }
                    boolean wireArmed = !((Boolean) wireState.getValue(TripWireBlock.DISARMED)).booleanValue();
                    boolean wirePowered = ((Boolean) wireState.getValue(TripWireBlock.POWERED)).booleanValue();
                    powered |= wireArmed && wirePowered;
                    wireStates[i] = wireState;
                    if (i == wireSource) {
                        level.scheduleTick(pos, block, 10);
                        attached &= wireArmed;
                    }
                } else {
                    wireStates[i] = null;
                    attached = false;
                }
                i++;
            }
        }
        boolean attached2 = attached & (receiverPos > 1);
        boolean powered2 = powered & attached2;
        BlockState newState = block.defaultBlockState().trySetValue(ATTACHED, Boolean.valueOf(attached2)).trySetValue(POWERED, Boolean.valueOf(powered2));
        if (receiverPos > 0) {
            BlockPos testPos = pos.relative(direction, receiverPos);
            Direction opposite = direction.getOpposite();
            level.setBlockAndUpdate(testPos, newState.setValue(FACING, opposite));
            notifyNeighbors(block, level, testPos, opposite);
            if (!level.getBlockState(pos).is((BlockState) Blocks.TRIPWIRE_HOOK)) {
                onRemoved(newState, level, pos);
                return;
            }
            emitState(level, testPos, attached2, powered2, wasAttached, wasPowered);
        }
        emitState(level, pos, attached2, powered2, wasAttached, wasPowered);
        if (!isBeingDestroyed) {
            level.setBlockAndUpdate(pos, newState.setValue(FACING, direction));
            if (canUpdate) {
                notifyNeighbors(block, level, pos, direction);
            }
        }
        if (wasAttached != attached2) {
            for (int i2 = 1; i2 < receiverPos; i2++) {
                BlockPos testPos2 = pos.relative(direction, i2);
                BlockState wireData = wireStates[i2];
                if (wireData != null) {
                    BlockState testPosState = level.getBlockState(testPos2);
                    if (testPosState.is((BlockState) Blocks.TRIPWIRE) || testPosState.is((BlockState) Blocks.TRIPWIRE_HOOK)) {
                        level.setBlockAndUpdate(testPos2, wireData.trySetValue(ATTACHED, Boolean.valueOf(attached2)));
                    }
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        calculateState(level, pos, state, false, true, -1, null);
    }

    private static void emitState(final Level level, final BlockPos pos, final boolean attached, final boolean powered, final boolean wasAttached, final boolean wasPowered) {
        if (powered && !wasPowered) {
            level.playSound((Entity) null, pos, SoundEvents.TRIPWIRE_CLICK_ON, SoundSource.BLOCKS, 0.4f, 0.6f);
            level.gameEvent((Entity) null, GameEvent.BLOCK_ACTIVATE, pos);
        } else if (!powered && wasPowered) {
            level.playSound((Entity) null, pos, SoundEvents.TRIPWIRE_CLICK_OFF, SoundSource.BLOCKS, 0.4f, 0.5f);
            level.gameEvent((Entity) null, GameEvent.BLOCK_DEACTIVATE, pos);
        } else if (attached && !wasAttached) {
            level.playSound((Entity) null, pos, SoundEvents.TRIPWIRE_ATTACH, SoundSource.BLOCKS, 0.4f, 0.7f);
            level.gameEvent((Entity) null, GameEvent.BLOCK_ATTACH, pos);
        } else if (!attached && wasAttached) {
            level.playSound((Entity) null, pos, SoundEvents.TRIPWIRE_DETACH, SoundSource.BLOCKS, 0.4f, 1.2f / ((level.getRandom().nextFloat() * 0.2f) + 0.9f));
            level.gameEvent((Entity) null, GameEvent.BLOCK_DETACH, pos);
        }
    }

    private static void notifyNeighbors(final Block block, final Level level, final BlockPos pos, final Direction direction) {
        Direction front = direction.getOpposite();
        Orientation orientation = ExperimentalRedstoneUtils.initialOrientation(level, front, Direction.UP);
        level.updateNeighborsAt(pos, block, orientation);
        level.updateNeighborsAt(pos.relative(front), block, orientation);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        if (movedByPiston) {
            return;
        }
        onRemoved(state, level, pos);
    }

    private static void onRemoved(final BlockState state, final Level level, final BlockPos pos) {
        boolean attached = ((Boolean) state.getValue(ATTACHED)).booleanValue();
        boolean powered = ((Boolean) state.getValue(POWERED)).booleanValue();
        if (attached || powered) {
            calculateState(level, pos, state, true, false, -1, null);
        }
        if (powered) {
            notifyNeighbors(state.getBlock(), level, pos, (Direction) state.getValue(FACING));
        }
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int ownSignal(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return ((Boolean) state.getValue(POWERED)).booleanValue() ? 15 : 0;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        if (((Boolean) state.getValue(POWERED)).booleanValue() && state.getValue(FACING) == direction) {
            return 15;
        }
        return 0;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean isSignalSource(final BlockState state) {
        return true;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return state.setValue(FACING, rotation.rotate((Direction) state.getValue(FACING)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation((Direction) state.getValue(FACING)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, ATTACHED);
    }
}
