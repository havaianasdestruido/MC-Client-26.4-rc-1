package net.minecraft.world.level.block.entity;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.JukeboxMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.JukeboxSongPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.ticks.ContainerSingleItem;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/JukeboxBlockEntity.class */
public class JukeboxBlockEntity extends BlockEntity implements ContainerSingleItem.BlockContainerSingleItem {
    public static final String SONG_ITEM_TAG_ID = "RecordItem";
    public static final String TICKS_SINCE_SONG_STARTED_TAG_ID = "ticks_since_song_started";
    public static final String PLAYLIST_POSITION = "playlist_position";
    public static final int DATA_PLAYLIST_POS = 0;
    public static final int NUM_DATA = 1;
    public static final int NO_PLAYLIST_POS = -1;
    public final ContainerData dataAccess;
    private ItemStack item;
    private OptionalInt playlistPosition;
    private final JukeboxSongPlayer jukeboxSongPlayer;

    public JukeboxBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.JUKEBOX, worldPosition, blockState);
        this.dataAccess = new ContainerData(this) { // from class: net.minecraft.world.level.block.entity.JukeboxBlockEntity.1
            final /* synthetic */ JukeboxBlockEntity this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.inventory.ContainerData
            public int get(final int dataId) {
                if (dataId == 0) {
                    return this.this$0.playlistPosition.orElse(-1);
                }
                return 0;
            }

            @Override // net.minecraft.world.inventory.ContainerData
            public void set(final int dataId, final int value) {
                if (dataId == 0) {
                    this.this$0.playlistPosition = OptionalInt.of(value);
                }
            }

            @Override // net.minecraft.world.inventory.ContainerData
            public int getCount() {
                return 1;
            }
        };
        this.item = ItemStack.EMPTY;
        this.playlistPosition = OptionalInt.empty();
        this.jukeboxSongPlayer = new JukeboxSongPlayer(this::onSongChanged, getBlockPos(), this::shouldLoop);
    }

    public JukeboxSongPlayer getSongPlayer() {
        return this.jukeboxSongPlayer;
    }

    public void onSongChanged() {
        if (!this.jukeboxSongPlayer.isPlaying() && shouldLoop()) {
            tryToAdvancePlaylist(true);
        }
        this.level.updateNeighborsAt(getBlockPos(), getBlockState().getBlock());
        setChanged();
    }

    private void notifyItemChangedInJukebox(final boolean wasInserted) {
        if (this.level == null || this.level.getBlockState(getBlockPos()) != getBlockState()) {
            return;
        }
        this.level.setBlock(getBlockPos(), getBlockState().setValue(JukeboxBlock.HAS_RECORD, Boolean.valueOf(wasInserted)), 2);
        if (!wasInserted || !isInPlaylistMode(this.level, getBlockPos())) {
            this.level.gameEvent(GameEvent.BLOCK_CHANGE, getBlockPos(), GameEvent.Context.of(getBlockState()));
        }
    }

    public void popOutTheItem() {
        if (this.level == null || this.level.isClientSide()) {
            return;
        }
        BlockPos pos = getBlockPos();
        ItemStack itemBeforePoppingOut = getTheItem();
        if (itemBeforePoppingOut.isEmpty()) {
            return;
        }
        removeTheItem();
        Vec3 itemPos = isInPlaylistMode(this.level, pos) ? Vec3.atBottomCenterOf(pos).add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 2.200000047683716d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) : Vec3.atLowerCornerWithOffset(pos, 0.5d, 1.01d, 0.5d).offsetRandomXZ(this.level.getRandom(), 0.7f);
        ItemStack itemStack = itemBeforePoppingOut.copy();
        ItemEntity entity = new ItemEntity(this.level, itemPos.x(), itemPos.y(), itemPos.z(), itemStack);
        entity.setDefaultPickUpDelay();
        this.level.addFreshEntity(entity);
        onSongChanged();
    }

    public static void tickWithRecord(final Level level, final BlockPos blockPos, final BlockState blockState, final JukeboxBlockEntity jukebox) {
        if (jukebox.jukeboxSongPlayer.isPlaying()) {
            jukebox.jukeboxSongPlayer.tick(level, blockState);
        } else if (jukebox.shouldLoop()) {
            jukebox.tryToAdvancePlaylist(true);
        }
    }

    public static void tickWithoutRecord(final Level level, final BlockPos blockPos, final BlockState blockState, final JukeboxBlockEntity jukebox) {
        jukebox.tryToAdvancePlaylist(false);
    }

    public int getComparatorOutput() {
        return ((Integer) JukeboxSong.fromStack(this.item).map((v0) -> {
            return v0.value();
        }).map((v0) -> {
            return v0.comparatorOutput();
        }).orElse(0)).intValue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        ItemStack newItem = (ItemStack) input.read(SONG_ITEM_TAG_ID, ItemStack.CODEC).orElse(ItemStack.EMPTY);
        if (!this.item.isEmpty() && !ItemStack.isSameItemSameComponents(newItem, this.item)) {
            this.jukeboxSongPlayer.stop(this.level, getBlockState());
        }
        this.item = newItem;
        input.getLong(TICKS_SINCE_SONG_STARTED_TAG_ID).ifPresent(ticksSinceSongStarted -> {
            JukeboxSong.fromStack(this.item).ifPresent(song -> {
                this.jukeboxSongPlayer.setSongWithoutPlaying(song, ticksSinceSongStarted.longValue());
            });
        });
        Optional<Integer> newPlaylistPosition = input.getInt(PLAYLIST_POSITION);
        this.playlistPosition = newPlaylistPosition.isPresent() ? OptionalInt.of(newPlaylistPosition.get().intValue()) : OptionalInt.empty();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        if (!getTheItem().isEmpty()) {
            output.store(SONG_ITEM_TAG_ID, ItemStack.CODEC, getTheItem());
        }
        if (this.jukeboxSongPlayer.getSong() != null) {
            output.putLong(TICKS_SINCE_SONG_STARTED_TAG_ID, this.jukeboxSongPlayer.getTicksSinceSongStarted());
        }
        if (this.playlistPosition.isPresent()) {
            output.putInt(PLAYLIST_POSITION, this.playlistPosition.getAsInt());
        }
    }

    @Override // net.minecraft.world.ticks.ContainerSingleItem
    public ItemStack getTheItem() {
        return this.item;
    }

    @Override // net.minecraft.world.ticks.ContainerSingleItem
    public ItemStack splitTheItem(final int count) {
        ItemStack retrievedItem = this.item;
        setTheItem(ItemStack.EMPTY);
        return retrievedItem;
    }

    @Override // net.minecraft.world.ticks.ContainerSingleItem
    public void setTheItem(final ItemStack itemStack) {
        this.item = itemStack;
        boolean itemWasInserted = !this.item.isEmpty();
        Optional<Holder<JukeboxSong>> maybeSong = JukeboxSong.fromStack(this.item);
        notifyItemChangedInJukebox(itemWasInserted);
        if (itemWasInserted && maybeSong.isPresent()) {
            this.jukeboxSongPlayer.play(this.level, maybeSong.get());
        } else {
            this.jukeboxSongPlayer.stop(this.level, getBlockState());
        }
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void setRemoved() {
        super.setRemoved();
        this.level.gameEvent(GameEvent.JUKEBOX_STOP_PLAY, getBlockPos(), GameEvent.Context.of(getBlockState()));
        this.level.levelEvent(LevelEvent.SOUND_STOP_JUKEBOX_SONG, getBlockPos(), 0);
    }

    @Override // net.minecraft.world.Container
    public int getMaxStackSize() {
        return 1;
    }

    @Override // net.minecraft.world.ticks.ContainerSingleItem.BlockContainerSingleItem
    public BlockEntity getContainerBlockEntity() {
        return this;
    }

    @Override // net.minecraft.world.Container
    public boolean canPlaceItem(final int slot, final ItemStack itemStack) {
        return isMusicDisc(itemStack) && getItem(slot).isEmpty();
    }

    @Override // net.minecraft.world.Container
    public boolean canTakeItem(final Container into, final int slot, final ItemStack itemStack) {
        return into.hasAnyMatching((v0) -> {
            return v0.isEmpty();
        });
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
        popOutTheItem();
    }

    @VisibleForTesting
    public void setSongItemWithoutPlaying(final ItemStack itemStack) {
        this.item = itemStack;
        JukeboxSong.fromStack(itemStack).ifPresent(song -> {
            this.jukeboxSongPlayer.setSongWithoutPlaying(song, 0L);
        });
        this.level.updateNeighborsAt(getBlockPos(), getBlockState().getBlock());
        setChanged();
    }

    @VisibleForTesting
    public void tryForcePlaySong() {
        JukeboxSong.fromStack(getTheItem()).ifPresent(song -> {
            this.jukeboxSongPlayer.play(this.level, song);
        });
    }

    private boolean shouldLoop() {
        return isMusicDisc(this.item) && isInPlaylistMode(this.level, this.worldPosition);
    }

    public static boolean isInPlaylistMode(final LevelReader level, final BlockPos pos) {
        BlockPos above = pos.above();
        BlockState blockAbove = level.getBlockState(above);
        BlockEntity entityAbove = level.getBlockEntity(above);
        return blockAbove.is((TagKey) BlockTags.JUKEBOX_CONTAINERS) && (entityAbove instanceof Container) && (!(blockAbove.getBlock() instanceof ChestBlock) || ChestBlock.getBlockType(blockAbove) == DoubleBlockCombiner.BlockType.SINGLE);
    }

    private static boolean isMusicDisc(final ItemStack item) {
        return item.has(DataComponents.JUKEBOX_PLAYABLE);
    }

    public static OptionalInt findNextPlaylistPosition(final Container container, final int startPosition) {
        int startIndex = Math.clamp(startPosition, -1, container.getContainerSize());
        for (int offset = 1; offset <= container.getContainerSize(); offset++) {
            int slot = (startIndex + offset) % container.getContainerSize();
            if (isMusicDisc(container.getItem(slot))) {
                return OptionalInt.of(slot);
            }
        }
        return OptionalInt.empty();
    }

    private void replayCurrentSong() {
        setTheItem(this.item);
    }

    private void advancePlaylist(final Container container, final int newPosition) {
        ItemStack recordItem = container.getItem(newPosition);
        container.setItem(newPosition, getTheItem());
        setTheItem(recordItem);
    }

    private void tryToAdvancePlaylist(final boolean replayCurrentSongOtherwise) {
        BlockEntity blockEntity = this.level.getBlockEntity(this.worldPosition.above());
        if (blockEntity instanceof Container) {
            Container container = (Container) blockEntity;
            this.playlistPosition = findNextPlaylistPosition(container, this.playlistPosition.orElse(-1));
            this.playlistPosition.ifPresentOrElse(newPosition -> {
                advancePlaylist(container, newPosition);
            }, replayCurrentSongOtherwise ? this::replayCurrentSong : () -> {
            });
        }
    }

    public AbstractContainerMenu createMenu(final int containerId, final Inventory inventory, final Container container) {
        return new JukeboxMenu(containerId, inventory, container, this.dataAccess);
    }
}
