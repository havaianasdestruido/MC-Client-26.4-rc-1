package net.minecraft.world.level.block;

import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.FellFromLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/TrapDoorBlock.class */
public class TrapDoorBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock {
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateAll(Block.boxZ(16.0d, 13.0d, 16.0d));
    private final BlockSetType type;

    /* JADX INFO: Access modifiers changed from: protected */
    public TrapDoorBlock(final BlockSetType type, final BlockBehaviour.Properties properties) {
        super(properties.sound(type.blockSoundSet()));
        this.type = type;
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(OPEN, false).setValue(HALF, Half.BOTTOM).setValue(POWERED, false).setValue(WATERLOGGED, false));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        Object obj;
        Map<Direction, VoxelShape> map = SHAPES;
        if (((Boolean) state.getValue(OPEN)).booleanValue()) {
            obj = state.getValue(FACING);
        } else {
            obj = state.getValue(HALF) == Half.TOP ? Direction.DOWN : Direction.UP;
        }
        return map.get(obj);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean isPathfindable(final BlockState state, final PathComputationType type) {
        switch (type) {
            case LAND:
                return ((Boolean) state.getValue(OPEN)).booleanValue();
            case WATER:
                return ((Boolean) state.getValue(WATERLOGGED)).booleanValue();
            case AIR:
                return ((Boolean) state.getValue(OPEN)).booleanValue();
            default:
                return false;
        }
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected FellFromLocation getFellFromLocation(final BlockState state, final Level level, final BlockPos pos, final LivingEntity mob) {
        return FellFromLocation.LADDER;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (!this.type.canOpenByHand()) {
            return InteractionResult.PASS;
        }
        toggle(state, level, pos, player);
        return InteractionResult.SUCCESS;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void onExplosionHit(final BlockState state, final ServerLevel level, final BlockPos pos, final Explosion explosion, final BiConsumer<ItemStack, BlockPos> onHit) {
        if (explosion.canTriggerBlocks() && this.type.canOpenByWindCharge() && !((Boolean) state.getValue(POWERED)).booleanValue()) {
            toggle(state, level, pos, null);
        }
        super.onExplosionHit(state, level, pos, explosion, onHit);
    }

    private void toggle(final BlockState state, final Level level, final BlockPos pos, final Player player) {
        BlockState updated = state.cycle(OPEN);
        level.setBlock(pos, updated, 2);
        if (((Boolean) updated.getValue(WATERLOGGED)).booleanValue()) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        playSound(player, level, pos, ((Boolean) updated.getValue(OPEN)).booleanValue());
    }

    protected void playSound(final Player player, final Level level, final BlockPos pos, final boolean opening) {
        level.playSound(player, pos, opening ? this.type.trapdoorOpen() : this.type.trapdoorClose(), SoundSource.BLOCKS, 1.0f, (level.getRandom().nextFloat() * 0.1f) + 0.9f);
        level.gameEvent(player, opening ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void neighborChanged(BlockState state, final Level level, final BlockPos pos, final Block block, final Orientation orientation, final boolean movedByPiston) {
        boolean signal;
        if (!level.isClientSide() && (signal = level.hasNeighborSignal(pos)) != ((Boolean) state.getValue(POWERED)).booleanValue()) {
            if (((Boolean) state.getValue(OPEN)).booleanValue() != signal) {
                state = state.setValue(OPEN, Boolean.valueOf(signal));
                playSound(null, level, pos, signal);
            }
            level.setBlock(pos, state.setValue(POWERED, Boolean.valueOf(signal)), 2);
            if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
                level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
            }
        }
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        BlockState state;
        BlockState state2 = defaultBlockState();
        FluidState replacedFluidState = context.getClickedFluidState();
        Direction clickedFace = context.getClickedFace();
        if (context.replacingClickedOnBlock() || !clickedFace.getAxis().isHorizontal()) {
            state = state2.setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(HALF, clickedFace == Direction.UP ? Half.BOTTOM : Half.TOP);
        } else {
            state = state2.setValue(FACING, clickedFace).setValue(HALF, context.getClickLocation().y - ((double) context.getClickedPos().getY()) > 0.5d ? Half.TOP : Half.BOTTOM);
        }
        if (context.getLevel().hasNeighborSignal(context.getClickedPos())) {
            state = state.setValue(OPEN, true).setValue(POWERED, true);
        }
        return state.setValue(WATERLOGGED, Boolean.valueOf(replacedFluidState.isSourceOfType(Fluids.WATER)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN, HALF, POWERED, WATERLOGGED);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public FluidState getFluidState(final BlockState state) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            return Fluids.WATER.getSource();
        }
        return super.getFluidState(state);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    protected BlockSetType getType() {
        return this.type;
    }
}
