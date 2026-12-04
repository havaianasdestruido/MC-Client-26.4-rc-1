package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/TripWireBlock.class */
public class TripWireBlock extends Block {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final BooleanProperty ATTACHED = BlockStateProperties.ATTACHED;
    public static final BooleanProperty DISARMED = BlockStateProperties.DISARMED;
    public static final BooleanProperty NORTH = PipeBlock.NORTH;
    public static final BooleanProperty EAST = PipeBlock.EAST;
    public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
    public static final BooleanProperty WEST = PipeBlock.WEST;
    private static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION = CrossCollisionBlock.PROPERTY_BY_DIRECTION;
    private static final VoxelShape SHAPE_ATTACHED = Block.column(16.0d, 1.0d, 2.5d);
    private static final VoxelShape SHAPE_NOT_ATTACHED = Block.column(16.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 8.0d);
    private static final int RECHECK_PERIOD = 10;
    private final Block hook;

    public TripWireBlock(final Block hook, final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(POWERED, false).setValue(ATTACHED, false).setValue(DISARMED, false).setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false));
        this.hook = hook;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return ((Boolean) state.getValue(ATTACHED)).booleanValue() ? SHAPE_ATTACHED : SHAPE_NOT_ATTACHED;
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        BlockGetter level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        return defaultBlockState().setValue(NORTH, Boolean.valueOf(shouldConnectTo(level.getBlockState(pos.north()), Direction.NORTH))).setValue(EAST, Boolean.valueOf(shouldConnectTo(level.getBlockState(pos.east()), Direction.EAST))).setValue(SOUTH, Boolean.valueOf(shouldConnectTo(level.getBlockState(pos.south()), Direction.SOUTH))).setValue(WEST, Boolean.valueOf(shouldConnectTo(level.getBlockState(pos.west()), Direction.WEST)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (directionToNeighbour.getAxis().isHorizontal()) {
            return state.setValue(PROPERTY_BY_DIRECTION.get(directionToNeighbour), Boolean.valueOf(shouldConnectTo(neighbourState, directionToNeighbour)));
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (oldState.is((BlockState) state.getBlock())) {
            return;
        }
        updateSource(level, pos, state);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        if (!movedByPiston) {
            updateSource(level, pos, state.setValue(POWERED, true));
        }
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
        if (!level.isClientSide() && !player.getMainHandItem().isEmpty() && player.getMainHandItem().is((ItemStack) Items.SHEARS)) {
            level.setBlock(pos, state.setValue(DISARMED, true), 260);
            level.gameEvent(player, GameEvent.SHEAR, pos);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    private void updateSource(final Level level, final BlockPos pos, final BlockState state) {
        Direction[] directionArr;
        for (Direction direction : new Direction[]{Direction.SOUTH, Direction.WEST}) {
            int i = 1;
            while (true) {
                if (i < 42) {
                    BlockPos testPos = pos.relative(direction, i);
                    BlockState block = level.getBlockState(testPos);
                    if (block.is((BlockState) this.hook)) {
                        if (block.getValue(TripWireHookBlock.FACING) == direction.getOpposite()) {
                            TripWireHookBlock.calculateState(level, testPos, block, false, true, i, state);
                        }
                    } else if (!block.is((BlockState) this)) {
                        break;
                    } else {
                        i++;
                    }
                }
            }
        }
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getEntityInsideCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final Entity entity) {
        return state.getShape(level, pos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean isPrecise) {
        if (level.isClientSide() || ((Boolean) state.getValue(POWERED)).booleanValue() || level.getBlockTicks().hasScheduledTick(pos, this)) {
            return;
        }
        checkPressed(level, pos, List.of(entity));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!((Boolean) level.getBlockState(pos).getValue(POWERED)).booleanValue()) {
            return;
        }
        checkPressed(level, pos);
    }

    private void checkPressed(final Level level, final BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        List<? extends Entity> entities = level.getEntities(null, state.getShape(level, pos).bounds().move(pos));
        checkPressed(level, pos, entities);
    }

    private void checkPressed(final Level level, final BlockPos pos, final List<? extends Entity> entities) {
        BlockState state = level.getBlockState(pos);
        boolean wasPressed = ((Boolean) state.getValue(POWERED)).booleanValue();
        boolean shouldBePressed = false;
        if (!entities.isEmpty()) {
            Iterator<? extends Entity> it = entities.iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                Entity entity = it.next();
                if (!entity.isIgnoringBlockTriggers()) {
                    shouldBePressed = true;
                    break;
                }
            }
        }
        if (shouldBePressed != wasPressed) {
            BlockState state2 = state.setValue(POWERED, Boolean.valueOf(shouldBePressed));
            level.setBlockAndUpdate(pos, state2);
            updateSource(level, pos, state2);
        }
        if (shouldBePressed) {
            level.scheduleTick(pos, this, 10);
        } else if (wasPressed) {
            level.scheduleTick(pos, this, 1);
        }
    }

    public boolean shouldConnectTo(final BlockState blockState, final Direction direction) {
        if (blockState.is((BlockState) this.hook)) {
            return blockState.getValue(TripWireHookBlock.FACING) == direction.getOpposite();
        }
        return blockState.is((BlockState) this);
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

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED, ATTACHED, DISARMED, NORTH, EAST, WEST, SOUTH);
    }
}
