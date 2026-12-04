package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;

/* loaded from: client (1).jar:net/minecraft/world/level/block/NoteBlock.class */
public class NoteBlock extends Block {
    public static final NoteBlockInstrument DEFAULT_INSTRUMENT = NoteBlockInstrument.HARP;
    public static final EnumProperty<NoteBlockInstrument> INSTRUMENT = BlockStateProperties.NOTEBLOCK_INSTRUMENT;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final IntegerProperty NOTE = BlockStateProperties.NOTE;
    public static final int NOTE_VOLUME = 3;

    public NoteBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(INSTRUMENT, DEFAULT_INSTRUMENT).setValue(NOTE, 0).setValue(POWERED, false));
    }

    private BlockState setInstrument(final LevelReader level, final BlockPos position, final BlockState state) {
        NoteBlockInstrument instrumentAbove = level.getBlockState(position.above()).instrument();
        if (instrumentAbove.worksAboveNoteBlock()) {
            return state.setValue(INSTRUMENT, instrumentAbove);
        }
        NoteBlockInstrument instrumentBelow = level.getBlockState(position.below()).instrument();
        NoteBlockInstrument newBelow = instrumentBelow.worksAboveNoteBlock() ? DEFAULT_INSTRUMENT : instrumentBelow;
        return state.setValue(INSTRUMENT, newBelow);
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return setInstrument(context.getLevel(), context.getClickedPos(), defaultBlockState());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        boolean neighborDirectionSetsInstrument = directionToNeighbour.getAxis() == Direction.Axis.Y;
        if (neighborDirectionSetsInstrument) {
            return setInstrument(level, pos, state);
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block block, final Orientation orientation, final boolean movedByPiston) {
        boolean signal = level.hasNeighborSignal(pos);
        if (signal != ((Boolean) state.getValue(POWERED)).booleanValue()) {
            if (signal) {
                playNote(null, state, level, pos);
            }
            level.setBlockAndUpdate(pos, state.setValue(POWERED, Boolean.valueOf(signal)));
        }
    }

    private void playNote(final Entity source, final BlockState state, final Level level, final BlockPos pos) {
        if (((NoteBlockInstrument) state.getValue(INSTRUMENT)).worksAboveNoteBlock() || level.getBlockState(pos.above()).isAir()) {
            level.blockEvent(pos, this, 0, 0);
            level.gameEvent(source, GameEvent.NOTE_BLOCK_PLAY, pos);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useItemOn(final ItemStack itemStack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        if (itemStack.is((TagKey) ItemTags.NOTE_BLOCK_TOP_INSTRUMENTS) && hitResult.getDirection() == Direction.UP) {
            return InteractionResult.PASS;
        }
        return super.useItemOn(itemStack, state, level, pos, player, hand, hitResult);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useWithoutItem(BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            BlockState state2 = state.cycle(NOTE);
            level.setBlockAndUpdate(pos, state2);
            playNote(player, state2, level, pos);
            player.awardStat(Stats.TUNE_NOTEBLOCK);
        }
        return InteractionResult.SUCCESS;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void attack(final BlockState state, final Level level, final BlockPos pos, final Player player) {
        if (level.isClientSide()) {
            return;
        }
        playNote(player, state, level, pos);
        player.awardStat(Stats.PLAY_NOTEBLOCK);
    }

    public static float getPitchFromNote(final int twoOctaveRangeNote) {
        return (float) Math.pow(2.0d, (twoOctaveRangeNote - 12) / 12.0d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean triggerEvent(final BlockState state, final Level level, final BlockPos pos, final int b0, final int b1) {
        float pitch;
        Holder<SoundEvent> soundEvent;
        NoteBlockInstrument instrument = (NoteBlockInstrument) state.getValue(INSTRUMENT);
        if (instrument.isTunable()) {
            int note = ((Integer) state.getValue(NOTE)).intValue();
            pitch = getPitchFromNote(note);
            level.addParticle(ParticleTypes.NOTE, pos.getX() + 0.5d, pos.getY() + 1.2d, pos.getZ() + 0.5d, note / 24.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        } else {
            pitch = 1.0f;
        }
        if (instrument.hasCustomSound()) {
            Identifier soundId = getCustomSoundId(level, pos);
            if (soundId == null) {
                return false;
            }
            soundEvent = Holder.direct(SoundEvent.createVariableRangeEvent(soundId));
        } else {
            soundEvent = instrument.getSoundEvent();
        }
        level.playSeededSound((Entity) null, pos.getX() + 0.5d, pos.getY() + 0.5d, pos.getZ() + 0.5d, soundEvent, SoundSource.RECORDS, 3.0f, pitch, level.getRandom().nextLong());
        return true;
    }

    private Identifier getCustomSoundId(final Level level, final BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos.above());
        if (blockEntity instanceof SkullBlockEntity) {
            SkullBlockEntity head = (SkullBlockEntity) blockEntity;
            return head.getNoteBlockSound();
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(INSTRUMENT, POWERED, NOTE);
    }
}
