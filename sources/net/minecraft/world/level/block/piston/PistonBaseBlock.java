package net.minecraft.world.level.block.piston;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/piston/PistonBaseBlock.class */
public class PistonBaseBlock extends DirectionalBlock {
    public static final int TRIGGER_EXTEND = 0;
    public static final int TRIGGER_CONTRACT = 1;
    public static final int TRIGGER_DROP = 2;
    public static final int PLATFORM_THICKNESS = 4;
    private final boolean isSticky;
    public static final BooleanProperty EXTENDED = BlockStateProperties.EXTENDED;
    private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateAll(Block.boxZ(16.0d, 4.0d, 16.0d));

    public PistonBaseBlock(final boolean isSticky, final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(EXTENDED, false));
        this.isSticky = isSticky;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        if (((Boolean) state.getValue(EXTENDED)).booleanValue()) {
            return SHAPES.get(state.getValue(FACING));
        }
        return Shapes.block();
    }

    @Override // net.minecraft.world.level.block.Block
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity by, final ItemStack itemStack) {
        if (!level.isClientSide()) {
            checkIfExtend(level, pos, state);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block block, final Orientation orientation, final boolean movedByPiston) {
        if (!level.isClientSide()) {
            checkIfExtend(level, pos, state);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (!oldState.is((BlockState) state.getBlock()) && !level.isClientSide() && level.getBlockEntity(pos) == null) {
            checkIfExtend(level, pos, state);
        }
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite()).setValue(EXTENDED, false);
    }

    private void checkIfExtend(final Level level, final BlockPos pos, final BlockState state) {
        Direction direction = (Direction) state.getValue(FACING);
        boolean extend = getNeighborSignal(level, pos, direction);
        if (extend && !((Boolean) state.getValue(EXTENDED)).booleanValue()) {
            if (new PistonStructureResolver(level, pos, direction, true).resolve()) {
                level.blockEvent(pos, this, 0, direction.get3DDataValue());
            }
        } else if (!extend && ((Boolean) state.getValue(EXTENDED)).booleanValue()) {
            BlockPos pushedPos = pos.relative(direction, 2);
            BlockState pushedState = level.getBlockState(pushedPos);
            int event = 1;
            if (pushedState.is((BlockState) Blocks.MOVING_PISTON) && pushedState.getValue(FACING) == direction) {
                BlockEntity entity = level.getBlockEntity(pushedPos);
                if (entity instanceof PistonMovingBlockEntity) {
                    PistonMovingBlockEntity pistonEntity = (PistonMovingBlockEntity) entity;
                    if (pistonEntity.isExtending() && (pistonEntity.getProgress(0.0f) < 0.5f || level.getGameTime() == pistonEntity.getLastTicked() || ((ServerLevel) level).isHandlingTick())) {
                        event = 2;
                    }
                }
            }
            level.blockEvent(pos, this, event, direction.get3DDataValue());
        }
    }

    private boolean getNeighborSignal(final SignalGetter level, final BlockPos pos, final Direction pushDirection) {
        Direction[] values;
        Direction[] values2;
        for (Direction direction : Direction.values()) {
            if (direction != pushDirection && level.hasSignal(pos.relative(direction), direction)) {
                return true;
            }
        }
        if (level.hasSignal(pos, Direction.DOWN)) {
            return true;
        }
        BlockPos above = pos.above();
        for (Direction direction2 : Direction.values()) {
            if (direction2 != Direction.DOWN && level.hasSignal(above.relative(direction2), direction2)) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean triggerEvent(final BlockState state, final Level level, final BlockPos pos, final int b0, final int b1) {
        Direction direction = (Direction) state.getValue(FACING);
        BlockState extendedState = state.setValue(EXTENDED, true);
        if (!level.isClientSide()) {
            boolean extend = getNeighborSignal(level, pos, direction);
            if (extend && (b0 == 1 || b0 == 2)) {
                level.setBlock(pos, extendedState, 2);
                return false;
            } else if (!extend && b0 == 0) {
                return false;
            }
        }
        RandomSource random = level.getRandom();
        if (b0 == 0) {
            if (moveBlocks(level, pos, direction, true)) {
                level.setBlock(pos, extendedState, 67);
                level.playSound((Entity) null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.5f, (random.nextFloat() * 0.25f) + 0.6f);
                level.gameEvent(GameEvent.BLOCK_ACTIVATE, pos, GameEvent.Context.of(extendedState));
                return true;
            }
            return false;
        } else if (b0 == 1 || b0 == 2) {
            BlockEntity prevBlockEntity = level.getBlockEntity(pos.relative(direction));
            if (prevBlockEntity instanceof PistonMovingBlockEntity) {
                PistonMovingBlockEntity pistonMovingBlockEntity = (PistonMovingBlockEntity) prevBlockEntity;
                pistonMovingBlockEntity.finalTick();
            }
            BlockState movingPistonState = Blocks.MOVING_PISTON.defaultBlockState().setValue(MovingPistonBlock.FACING, direction).setValue(MovingPistonBlock.TYPE, this.isSticky ? PistonType.STICKY : PistonType.DEFAULT);
            level.setBlock(pos, movingPistonState, 276);
            level.setBlockEntity(MovingPistonBlock.newMovingBlockEntity(pos, movingPistonState, defaultBlockState().setValue(FACING, Direction.from3DDataValue(b1 & 7)), direction, false, true));
            level.updateNeighborsAt(pos, movingPistonState.getBlock());
            movingPistonState.updateNeighbourShapes(level, pos, 2);
            if (this.isSticky) {
                BlockPos twoPos = pos.offset(direction.getStepX() * 2, direction.getStepY() * 2, direction.getStepZ() * 2);
                BlockState movingState = level.getBlockState(twoPos);
                boolean pistonPiece = false;
                if (movingState.is((BlockState) Blocks.MOVING_PISTON)) {
                    BlockEntity blockEntity = level.getBlockEntity(twoPos);
                    if (blockEntity instanceof PistonMovingBlockEntity) {
                        PistonMovingBlockEntity entity = (PistonMovingBlockEntity) blockEntity;
                        if (entity.getDirection() == direction && entity.isExtending()) {
                            entity.finalTick();
                            pistonPiece = true;
                        }
                    }
                }
                if (!pistonPiece) {
                    if (b0 == 1 && !movingState.isAir() && isPushable(movingState, level, twoPos, direction.getOpposite(), false, direction) && (movingState.getPistonPushReaction() == PushReaction.PUSH_PULL || movingState.is((BlockState) Blocks.PISTON) || movingState.is((BlockState) Blocks.STICKY_PISTON))) {
                        moveBlocks(level, pos, direction, false);
                    } else {
                        level.removeBlock(pos.relative(direction), false);
                    }
                }
            } else {
                level.removeBlock(pos.relative(direction), false);
            }
            level.playSound((Entity) null, pos, SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 0.5f, (random.nextFloat() * 0.15f) + 0.6f);
            level.gameEvent(GameEvent.BLOCK_DEACTIVATE, pos, GameEvent.Context.of(movingPistonState));
            return true;
        } else {
            return true;
        }
    }

    public static boolean isPushable(final BlockState state, final Level level, final BlockPos pos, final Direction direction, final boolean allowDestroyable, final Direction connectionDirection) {
        if (pos.getY() < level.getMinY() || pos.getY() > level.getMaxY() || !level.getWorldBorder().isWithinBounds(pos)) {
            return false;
        }
        if (state.isAir()) {
            return true;
        }
        if (direction == Direction.DOWN && pos.getY() == level.getMinY()) {
            return false;
        }
        if (direction == Direction.UP && pos.getY() == level.getMaxY()) {
            return false;
        }
        if (state.is((BlockState) Blocks.PISTON) || state.is((BlockState) Blocks.STICKY_PISTON)) {
            if (((Boolean) state.getValue(EXTENDED)).booleanValue()) {
                return false;
            }
        } else if (state.getDestroySpeed(level, pos) == -1.0f) {
            return false;
        } else {
            switch (state.getPistonPushReaction()) {
                case IMMOVEABLE:
                    return false;
                case POPPED:
                    return allowDestroyable;
                case PUSH:
                    return direction == connectionDirection;
            }
        }
        return !state.hasBlockEntity();
    }

    private boolean moveBlocks(final Level level, final BlockPos pistonPos, final Direction direction, final boolean extending) {
        BlockPos armPos = pistonPos.relative(direction);
        if (!extending && level.getBlockState(armPos).is((BlockState) Blocks.PISTON_HEAD)) {
            level.setBlock(armPos, Blocks.AIR.defaultBlockState(), 276);
        }
        PistonStructureResolver resolver = new PistonStructureResolver(level, pistonPos, direction, extending);
        if (!resolver.resolve()) {
            return false;
        }
        Map<BlockPos, BlockState> deleteAfterMove = new HashMap<>();
        List<BlockPos> toPush = resolver.getToPush();
        List<BlockState> toPushShapes = new ArrayList<>();
        for (BlockPos pos : toPush) {
            BlockState state = level.getBlockState(pos);
            toPushShapes.add(state);
            deleteAfterMove.put(pos, state);
        }
        List<BlockPos> toDestroy = resolver.getToDestroy();
        BlockState[] toUpdate = new BlockState[toPush.size() + toDestroy.size()];
        Direction pushDirection = extending ? direction : direction.getOpposite();
        int updateIndex = 0;
        for (int i = toDestroy.size() - 1; i >= 0; i--) {
            BlockPos pos2 = toDestroy.get(i);
            BlockState state2 = level.getBlockState(pos2);
            BlockEntity blockEntity = state2.hasBlockEntity() ? level.getBlockEntity(pos2) : null;
            dropResources(state2, level, pos2, blockEntity);
            if (!state2.is((TagKey) BlockTags.FIRE) && level.isClientSide()) {
                level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_DESTROY_BLOCK, pos2, getId(state2));
            }
            level.setBlock(pos2, Blocks.AIR.defaultBlockState(), 18);
            level.gameEvent(GameEvent.BLOCK_DESTROY, pos2, GameEvent.Context.of(state2));
            int i2 = updateIndex;
            updateIndex++;
            toUpdate[i2] = state2;
        }
        for (int i3 = toPush.size() - 1; i3 >= 0; i3--) {
            BlockPos pos3 = toPush.get(i3);
            BlockState blockState = level.getBlockState(pos3);
            BlockPos pos4 = pos3.relative(pushDirection);
            deleteAfterMove.remove(pos4);
            BlockState actualState = Blocks.MOVING_PISTON.defaultBlockState().setValue(FACING, direction);
            level.setBlock(pos4, actualState, 324);
            level.setBlockEntity(MovingPistonBlock.newMovingBlockEntity(pos4, actualState, toPushShapes.get(i3), direction, extending, false));
            int i4 = updateIndex;
            updateIndex++;
            toUpdate[i4] = blockState;
        }
        if (extending) {
            PistonType type = this.isSticky ? PistonType.STICKY : PistonType.DEFAULT;
            BlockState state3 = Blocks.PISTON_HEAD.defaultBlockState().setValue(PistonHeadBlock.FACING, direction).setValue(PistonHeadBlock.TYPE, type);
            BlockState blockState2 = Blocks.MOVING_PISTON.defaultBlockState().setValue(MovingPistonBlock.FACING, direction).setValue(MovingPistonBlock.TYPE, this.isSticky ? PistonType.STICKY : PistonType.DEFAULT);
            deleteAfterMove.remove(armPos);
            level.setBlock(armPos, blockState2, 324);
            level.setBlockEntity(MovingPistonBlock.newMovingBlockEntity(armPos, blockState2, state3, direction, true, true));
        }
        BlockState air = Blocks.AIR.defaultBlockState();
        for (BlockPos pos5 : deleteAfterMove.keySet()) {
            level.setBlock(pos5, air, 82);
        }
        for (Map.Entry<BlockPos, BlockState> entry : deleteAfterMove.entrySet()) {
            BlockPos pos6 = entry.getKey();
            BlockState oldState = entry.getValue();
            oldState.updateIndirectNeighbourShapes(level, pos6, 2);
            air.updateNeighbourShapes(level, pos6, 2);
            air.updateIndirectNeighbourShapes(level, pos6, 2);
        }
        Orientation orientation = ExperimentalRedstoneUtils.initialOrientation(level, resolver.getPushDirection(), null);
        int updateIndex2 = 0;
        for (int i5 = toDestroy.size() - 1; i5 >= 0; i5--) {
            int i6 = updateIndex2;
            updateIndex2++;
            BlockState state4 = toUpdate[i6];
            BlockPos pos7 = toDestroy.get(i5);
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                state4.affectNeighborsAfterRemoval(serverLevel, pos7, false);
            }
            state4.updateIndirectNeighbourShapes(level, pos7, 2);
            level.updateNeighborsAt(pos7, state4.getBlock(), orientation);
        }
        for (int i7 = toPush.size() - 1; i7 >= 0; i7--) {
            int i8 = updateIndex2;
            updateIndex2++;
            level.updateNeighborsAt(toPush.get(i7), toUpdate[i8].getBlock(), orientation);
        }
        if (extending) {
            level.updateNeighborsAt(armPos, Blocks.PISTON_HEAD, orientation);
            return true;
        }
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
        builder.add(FACING, EXTENDED);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean useShapeForLightOcclusion(final BlockState state) {
        return ((Boolean) state.getValue(EXTENDED)).booleanValue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean isPathfindable(final BlockState state, final PathComputationType type) {
        return false;
    }
}
