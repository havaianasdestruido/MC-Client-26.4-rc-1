package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.entity.PotentSulfurBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.PotentSulfurState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/* loaded from: client (1).jar:net/minecraft/world/level/block/PotentSulfurBlock.class */
public class PotentSulfurBlock extends BaseEntityBlock {
    public static final int ALLOWED_WATER_BLOCKS_ABOVE = 4;
    public static final EnumProperty<PotentSulfurState> STATE = BlockStateProperties.POTENT_SULFUR_STATE;

    public PotentSulfurBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(STATE, PotentSulfurState.DRY));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STATE);
    }

    @Override // net.minecraft.world.level.block.EntityBlock
    public BlockEntity newBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        return new PotentSulfurBlockEntity(worldPosition, blockState);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        return validBlockState(state, level, pos);
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return validBlockState(defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    private static BlockState validBlockState(final BlockState state, final LevelReader level, final BlockPos pos) {
        if (!level.getFluidState(pos.above()).isSourceOfType(Fluids.WATER)) {
            return state.setValue(STATE, PotentSulfurState.DRY);
        }
        BlockState belowState = level.getBlockState(pos.below());
        if (belowState.is((TagKey) BlockTags.CAUSES_CONTINUOUS_GEYSER_ERUPTIONS) && isSourceIfFluid(belowState)) {
            return state.setValue(STATE, PotentSulfurState.CONTINUOUS);
        }
        if (belowState.is((TagKey) BlockTags.CAUSES_PERIODIC_GEYSER_ERUPTIONS) && isSourceIfFluid(belowState)) {
            boolean isGeyser = state.getValue(STATE) == PotentSulfurState.ERUPTING || state.getValue(STATE) == PotentSulfurState.DORMANT;
            if (!isGeyser) {
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof PotentSulfurBlockEntity) {
                    PotentSulfurBlockEntity potentSulfurEntity = (PotentSulfurBlockEntity) blockEntity;
                    potentSulfurEntity.resetCountdown();
                }
            }
            if (state.getValue(STATE) == PotentSulfurState.ERUPTING) {
                return state;
            }
            return state.setValue(STATE, PotentSulfurState.DORMANT);
        }
        return state.setValue(STATE, PotentSulfurState.WET);
    }

    private static boolean isSourceIfFluid(final BlockState belowState) {
        FluidState fluidState = belowState.getFluidState();
        return fluidState.isEmpty() || fluidState.isSource();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (state.getValue(STATE) == PotentSulfurState.ERUPTING || state.getValue(STATE) == PotentSulfurState.CONTINUOUS) {
            level.blockEvent(pos, this, 0, 0);
            level.playSound((Entity) null, pos, state.getValue(STATE) == PotentSulfurState.CONTINUOUS ? SoundEvents.GEYSER_CONTINUOUS_START : SoundEvents.GEYSER_ERUPTION_START, SoundSource.BLOCKS);
            level.gameEvent(GameEvent.BLOCK_ACTIVATE, pos, GameEvent.Context.of(state));
        }
    }

    @Override // net.minecraft.world.level.block.Block
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (state.getValue(STATE) == PotentSulfurState.DRY || !level.getFluidState(pos.above()).isSourceOfType(Fluids.WATER)) {
            return;
        }
        spawnBubbleParticlesAt(level, random, pos.getX(), pos.getY() + 1, pos.getZ());
        spawnBubbleParticlesAt(level, random, pos.getX(), pos.getY() + 1, pos.getZ());
        if (random.nextInt(10) == 0) {
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), SoundEvents.NOXIOUS_GAS, SoundSource.AMBIENT, 1.0f, 1.0f, false);
        }
    }

    private static void spawnBubbleParticlesAt(final Level level, final RandomSource random, final double x, final double y, final double z) {
        level.addAlwaysVisibleParticle(ParticleTypes.SULFUR_BUBBLES, x + random.nextFloat(), y + random.nextFloat(), z + random.nextFloat(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.BaseEntityBlock, net.minecraft.world.level.block.state.BlockBehaviour
    public boolean triggerEvent(final BlockState state, final Level level, final BlockPos pos, final int b0, final int b1) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof PotentSulfurBlockEntity) {
            PotentSulfurBlockEntity entity = (PotentSulfurBlockEntity) blockEntity;
            entity.eruptionTick = level.getGameTime();
            return true;
        }
        return true;
    }

    @Override // net.minecraft.world.level.block.EntityBlock
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState blockState, final BlockEntityType<T> type) {
        BlockEntityTicker<PotentSulfurBlockEntity> blockEntityTicker;
        boolean client = level.isClientSide();
        BlockEntityType<PotentSulfurBlockEntity> blockEntityType = BlockEntityTypes.POTENT_SULFUR;
        switch ((PotentSulfurState) blockState.getValue(STATE)) {
            case DRY:
                blockEntityTicker = null;
                break;
            case WET:
                if (!client) {
                    blockEntityTicker = PotentSulfurBlockEntity.SERVER_NAUSEA_EFFECT_TICKER;
                    break;
                } else {
                    blockEntityTicker = PotentSulfurBlockEntity.CLIENT_NOXIOUS_GAS_TICKER;
                    break;
                }
            case DORMANT:
                if (!client) {
                    blockEntityTicker = PotentSulfurBlockEntity.SERVER_WAITING_COUNTDOWN_TICKER.andThen(PotentSulfurBlockEntity.SERVER_NAUSEA_EFFECT_TICKER);
                    break;
                } else {
                    blockEntityTicker = PotentSulfurBlockEntity.CLIENT_NOXIOUS_GAS_TICKER;
                    break;
                }
            case ERUPTING:
                if (!client) {
                    blockEntityTicker = PotentSulfurBlockEntity.LAUNCH_ENTITY_TICKER.andThen(PotentSulfurBlockEntity.SERVER_WAITING_COUNTDOWN_TICKER);
                    break;
                } else {
                    blockEntityTicker = PotentSulfurBlockEntity.CLIENT_GEYSER_PLUME_TICKER.apply(SoundEvents.GEYSER_ERUPTION_ACTIVE).andThen(PotentSulfurBlockEntity.LAUNCH_ENTITY_TICKER);
                    break;
                }
            case CONTINUOUS:
                if (!client) {
                    blockEntityTicker = PotentSulfurBlockEntity.LAUNCH_ENTITY_TICKER;
                    break;
                } else {
                    blockEntityTicker = PotentSulfurBlockEntity.CLIENT_GEYSER_PLUME_TICKER.apply(SoundEvents.GEYSER_CONTINUOUS_ACTIVE).andThen(PotentSulfurBlockEntity.LAUNCH_ENTITY_TICKER);
                    break;
                }
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        return createTickerHelper(type, blockEntityType, blockEntityTicker);
    }
}
