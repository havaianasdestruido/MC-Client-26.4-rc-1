package net.minecraft.world.level.block;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ComparatorBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ComparatorMode;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.ticks.TickPriority;

/* loaded from: client (1).jar:net/minecraft/world/level/block/ComparatorBlock.class */
public class ComparatorBlock extends DiodeBlock implements EntityBlock {
    public static final EnumProperty<ComparatorMode> MODE = BlockStateProperties.MODE_COMPARATOR;

    public ComparatorBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false).setValue(MODE, ComparatorMode.COMPARE));
    }

    @Override // net.minecraft.world.level.block.DiodeBlock
    protected int getDelay(final BlockState state) {
        return 2;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (directionToNeighbour == Direction.DOWN && !canSurviveOn(level, neighbourPos, neighbourState)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override // net.minecraft.world.level.block.DiodeBlock
    protected int getOutputSignal(final BlockGetter level, final BlockPos pos, final BlockState state) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof ComparatorBlockEntity) {
            ComparatorBlockEntity comparatorBlockEntity = (ComparatorBlockEntity) blockEntity;
            return comparatorBlockEntity.getOutputSignal();
        }
        return 0;
    }

    private int calculateOutputSignal(final Level level, final BlockPos pos, final BlockState state) {
        int alternateSignal;
        int inputSignal = getInputSignal(level, pos, state);
        if (inputSignal == 0 || (alternateSignal = getAlternateSignal(level, pos, state)) > inputSignal) {
            return 0;
        }
        if (state.getValue(MODE) == ComparatorMode.SUBTRACT) {
            return inputSignal - alternateSignal;
        }
        return inputSignal;
    }

    @Override // net.minecraft.world.level.block.DiodeBlock
    protected boolean shouldTurnOn(final Level level, final BlockPos pos, final BlockState state) {
        int input = getInputSignal(level, pos, state);
        if (input == 0) {
            return false;
        }
        int sideInput = getAlternateSignal(level, pos, state);
        if (input > sideInput) {
            return true;
        }
        return input == sideInput && state.getValue(MODE) == ComparatorMode.COMPARE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.DiodeBlock
    public int getInputSignal(final Level level, final BlockPos pos, final BlockState state) {
        int resultSignal = super.getInputSignal(level, pos, state);
        Direction direction = (Direction) state.getValue(FACING);
        BlockPos targetPos = pos.relative(direction);
        BlockState targetState = level.getBlockState(targetPos);
        if (targetState.hasAnalogOutputSignal()) {
            resultSignal = targetState.getAnalogOutputSignal(level, targetPos, direction.getOpposite());
        } else if (resultSignal < 15 && targetState.isRedstoneConductor(level, targetPos)) {
            BlockPos targetPos2 = targetPos.relative(direction);
            BlockState targetState2 = level.getBlockState(targetPos2);
            ItemFrame itemFrame = getItemFrame(level, direction, targetPos2);
            int itemFrameOrBlockSignal = Math.max(itemFrame == null ? ChunkSkyLightSources.NEGATIVE_INFINITY : itemFrame.getAnalogOutput(), targetState2.hasAnalogOutputSignal() ? targetState2.getAnalogOutputSignal(level, targetPos2, direction.getOpposite()) : ChunkSkyLightSources.NEGATIVE_INFINITY);
            if (itemFrameOrBlockSignal != Integer.MIN_VALUE) {
                resultSignal = itemFrameOrBlockSignal;
            }
        }
        return resultSignal;
    }

    private ItemFrame getItemFrame(final Level level, final Direction direction, final BlockPos tPos) {
        List<ItemFrame> itemFrames = level.getEntitiesOfClass(ItemFrame.class, new AABB(tPos.getX(), tPos.getY(), tPos.getZ(), tPos.getX() + 1, tPos.getY() + 1, tPos.getZ() + 1), entity -> {
            return entity.getDirection() == direction;
        });
        if (itemFrames.size() == 1) {
            return itemFrames.get(0);
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useWithoutItem(BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (!player.getAbilities().mayBuild) {
            return InteractionResult.PASS;
        }
        BlockState state2 = state.cycle(MODE);
        float pitch = state2.getValue(MODE) == ComparatorMode.SUBTRACT ? 0.55f : 0.5f;
        level.playSound(player, pos, SoundEvents.COMPARATOR_CLICK, SoundSource.BLOCKS, 0.3f, pitch);
        level.setBlock(pos, state2, 2);
        if (level.getBlockState(pos).is((BlockState) this)) {
            refreshOutputState(level, pos, state2);
        }
        return InteractionResult.SUCCESS;
    }

    @Override // net.minecraft.world.level.block.DiodeBlock
    protected void checkTickOnNeighbor(final Level level, final BlockPos pos, final BlockState state) {
        int i;
        if (level.getBlockTicks().willTickThisTick(pos, this)) {
            return;
        }
        int outputValue = calculateOutputSignal(level, pos, state);
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof ComparatorBlockEntity) {
            ComparatorBlockEntity comparatorBlockEntity = (ComparatorBlockEntity) blockEntity;
            i = comparatorBlockEntity.getOutputSignal();
        } else {
            i = 0;
        }
        int oldValue = i;
        if (outputValue != oldValue || ((Boolean) state.getValue(POWERED)).booleanValue() != shouldTurnOn(level, pos, state)) {
            TickPriority priority = shouldPrioritize(level, pos, state) ? TickPriority.HIGH : TickPriority.NORMAL;
            level.scheduleTick(pos, this, 2, priority);
        }
    }

    private void refreshOutputState(final Level level, final BlockPos pos, final BlockState state) {
        int outputValue = calculateOutputSignal(level, pos, state);
        BlockEntity blockEntity = level.getBlockEntity(pos);
        int oldValue = 0;
        if (blockEntity instanceof ComparatorBlockEntity) {
            ComparatorBlockEntity comparatorBlockEntity = (ComparatorBlockEntity) blockEntity;
            oldValue = comparatorBlockEntity.getOutputSignal();
            comparatorBlockEntity.setOutputSignal(outputValue);
        }
        if (oldValue != outputValue || state.getValue(MODE) == ComparatorMode.COMPARE) {
            boolean sourceOn = shouldTurnOn(level, pos, state);
            boolean isOn = ((Boolean) state.getValue(POWERED)).booleanValue();
            if (isOn && !sourceOn) {
                level.setBlock(pos, state.setValue(POWERED, false), 2);
            } else if (!isOn && sourceOn) {
                level.setBlock(pos, state.setValue(POWERED, true), 2);
            }
            updateNeighborsInFront(level, pos, state);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.DiodeBlock, net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        refreshOutputState(level, pos, state);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean triggerEvent(final BlockState state, final Level level, final BlockPos pos, final int b0, final int b1) {
        super.triggerEvent(state, level, pos, b0, b1);
        BlockEntity blockEntity = level.getBlockEntity(pos);
        return blockEntity != null && blockEntity.triggerEvent(b0, b1);
    }

    @Override // net.minecraft.world.level.block.EntityBlock
    public BlockEntity newBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        return new ComparatorBlockEntity(worldPosition, blockState);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, MODE, POWERED);
    }
}
