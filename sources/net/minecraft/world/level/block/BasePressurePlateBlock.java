package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/BasePressurePlateBlock.class */
public abstract class BasePressurePlateBlock extends Block {
    private static final VoxelShape SHAPE_PRESSED = Block.column(14.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.5d);
    private static final VoxelShape SHAPE = Block.column(14.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d);
    protected static final AABB TOUCH_AABB = (AABB) Block.column(14.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 4.0d).toAabbs().getFirst();
    protected final BlockSetType type;

    protected abstract int getSignalStrength(Level level, BlockPos pos);

    protected abstract int getSignalForState(BlockState state);

    protected abstract BlockState setSignalForState(BlockState state, int signal);

    /* JADX INFO: Access modifiers changed from: protected */
    public BasePressurePlateBlock(final BlockBehaviour.Properties properties, final BlockSetType type) {
        super(properties.sound(type.blockSoundSet()));
        this.type = type;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return getSignalForState(state) > 0 ? SHAPE_PRESSED : SHAPE;
    }

    protected int getPressedTime() {
        return 20;
    }

    @Override // net.minecraft.world.level.block.Block
    public boolean isPossibleToRespawnInThis(final BlockState state) {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (directionToNeighbour == Direction.DOWN && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        BlockPos below = pos.below();
        return canSupportRigidBlock(level, below) || canSupportCenter(level, below, Direction.UP);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        int signal = getSignalForState(state);
        if (signal > 0) {
            checkPressed(null, level, pos, state, signal);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean isPrecise) {
        int signal;
        if (!level.isClientSide() && (signal = getSignalForState(state)) == 0) {
            checkPressed(entity, level, pos, state, signal);
        }
    }

    private void checkPressed(final Entity sourceEntity, final Level level, final BlockPos pos, final BlockState state, final int oldSignal) {
        int signal = getSignalStrength(level, pos);
        boolean wasPressed = oldSignal > 0;
        boolean isPressed = signal > 0;
        if (oldSignal != signal) {
            BlockState newState = setSignalForState(state, signal);
            level.setBlock(pos, newState, 2);
            updateNeighbours(level, pos);
            level.setBlocksDirty(pos, state, newState);
        }
        if (!isPressed && wasPressed) {
            level.playSound((Entity) null, pos, this.type.pressurePlateClickOff(), SoundSource.BLOCKS);
            level.gameEvent(sourceEntity, GameEvent.BLOCK_DEACTIVATE, pos);
        } else if (isPressed && !wasPressed) {
            level.playSound((Entity) null, pos, this.type.pressurePlateClickOn(), SoundSource.BLOCKS);
            level.gameEvent(sourceEntity, GameEvent.BLOCK_ACTIVATE, pos);
        }
        if (isPressed) {
            level.scheduleTick(pos, this, getPressedTime());
        }
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        if (!movedByPiston && getSignalForState(state) > 0) {
            updateNeighbours(level, pos);
        }
    }

    protected void updateNeighbours(final Level level, final BlockPos pos) {
        level.updateNeighborsAt(pos, this);
        level.updateNeighborsAt(pos.below(), this);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        if (direction == Direction.UP) {
            return getSignalForState(state);
        }
        return 0;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean isSignalSource(final BlockState state) {
        return true;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int ownSignal(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return getSignalForState(state);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static int getEntityCount(final Level level, final AABB entityDetectionBox, final Class<? extends Entity> entityClass) {
        return level.getEntitiesOfClass(entityClass, entityDetectionBox, EntitySelector.NO_SPECTATORS.and(e -> {
            return !e.isIgnoringBlockTriggers();
        })).size();
    }
}
