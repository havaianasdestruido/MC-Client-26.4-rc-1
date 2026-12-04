package net.minecraft.world.level.block.entity;

import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/ChestBlockEntity.class */
public class ChestBlockEntity extends RandomizableContainerBlockEntity implements LidBlockEntity {
    private static final int EVENT_SET_OPEN_COUNT = 1;
    private static final Component DEFAULT_NAME = Component.translatable("container.chest");
    private NonNullList<ItemStack> items;
    private final ContainerOpenersCounter openersCounter;
    private final ChestLidController chestLidController;

    /* JADX INFO: Access modifiers changed from: protected */
    public ChestBlockEntity(final BlockEntityType<?> type, final BlockPos worldPosition, final BlockState blockState) {
        super(type, worldPosition, blockState);
        this.items = NonNullList.withSize(27, ItemStack.EMPTY);
        this.openersCounter = new ContainerOpenersCounter(this) { // from class: net.minecraft.world.level.block.entity.ChestBlockEntity.1
            final /* synthetic */ ChestBlockEntity this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.level.block.entity.ContainerOpenersCounter
            protected void onOpen(final Level level, final BlockPos pos, final BlockState blockState2) {
                Block block = blockState2.getBlock();
                if (block instanceof ChestBlock) {
                    ChestBlock chestBlock = (ChestBlock) block;
                    ChestBlockEntity.playSound(level, pos, blockState2, chestBlock.getOpenChestSound());
                }
            }

            @Override // net.minecraft.world.level.block.entity.ContainerOpenersCounter
            protected void onClose(final Level level, final BlockPos pos, final BlockState blockState2) {
                Block block = blockState2.getBlock();
                if (block instanceof ChestBlock) {
                    ChestBlock chestBlock = (ChestBlock) block;
                    ChestBlockEntity.playSound(level, pos, blockState2, chestBlock.getCloseChestSound());
                }
            }

            @Override // net.minecraft.world.level.block.entity.ContainerOpenersCounter
            protected void openerCountChanged(final Level level, final BlockPos pos, final BlockState blockState2, final int previous, final int current) {
                this.this$0.signalOpenCount(level, pos, blockState2, previous, current);
            }

            @Override // net.minecraft.world.level.block.entity.ContainerOpenersCounter
            public boolean isOwnContainer(final Player player) {
                if (player.containerMenu instanceof ChestMenu) {
                    Container container = ((ChestMenu) player.containerMenu).getContainer();
                    if (container != this.this$0) {
                        if (container instanceof CompoundContainer) {
                            CompoundContainer compoundContainer = (CompoundContainer) container;
                            if (compoundContainer.contains(this.this$0)) {
                            }
                        }
                        return false;
                    }
                    return true;
                }
                return false;
            }
        };
        this.chestLidController = new ChestLidController();
    }

    public ChestBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        this(BlockEntityTypes.CHEST, worldPosition, blockState);
    }

    @Override // net.minecraft.world.Container
    public int getContainerSize() {
        return 27;
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity
    protected Component getDefaultName() {
        return DEFAULT_NAME;
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity, net.minecraft.world.level.block.entity.BlockEntity
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        if (!tryLoadLootTable(input)) {
            ContainerHelper.loadAllItems(input, this.items);
        }
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity, net.minecraft.world.level.block.entity.BlockEntity
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        if (!trySaveLootTable(output)) {
            ContainerHelper.saveAllItems(output, this.items);
        }
    }

    public static void lidAnimateTick(final Level level, final BlockPos pos, final BlockState state, final ChestBlockEntity entity) {
        entity.chestLidController.tickLid();
    }

    private static void playSound(final Level level, final BlockPos worldPosition, final BlockState blockState, final SoundEvent event) {
        ChestType type = (ChestType) blockState.getValue(ChestBlock.TYPE);
        if (type == ChestType.LEFT) {
            return;
        }
        double x = worldPosition.getX() + 0.5d;
        double y = worldPosition.getY() + 0.5d;
        double z = worldPosition.getZ() + 0.5d;
        if (type == ChestType.RIGHT) {
            Direction direction = ChestBlock.getConnectedDirection(blockState);
            x += direction.getStepX() * 0.5d;
            z += direction.getStepZ() * 0.5d;
        }
        level.playSound((Entity) null, x, y, z, event, SoundSource.BLOCKS, 0.5f, (level.getRandom().nextFloat() * 0.1f) + 0.9f);
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public boolean triggerEvent(final int b0, final int b1) {
        if (b0 == 1) {
            this.chestLidController.shouldBeOpen(b1 > 0);
            return true;
        }
        return super.triggerEvent(b0, b1);
    }

    @Override // net.minecraft.world.Container
    public void startOpen(final ContainerUser containerUser) {
        if (!this.remove && !containerUser.getLivingEntity().isSpectator()) {
            this.openersCounter.incrementOpeners(containerUser.getLivingEntity(), getLevel(), getBlockPos(), getBlockState(), containerUser.getContainerInteractionRange());
        }
    }

    @Override // net.minecraft.world.Container
    public void stopOpen(final ContainerUser containerUser) {
        if (!this.remove && !containerUser.getLivingEntity().isSpectator()) {
            this.openersCounter.decrementOpeners(containerUser.getLivingEntity(), getLevel(), getBlockPos(), getBlockState());
        }
    }

    @Override // net.minecraft.world.Container
    public List<ContainerUser> getEntitiesWithContainerOpen() {
        return this.openersCounter.getEntitiesWithContainerOpen(getLevel(), getBlockPos());
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity
    protected void setItems(final NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override // net.minecraft.world.level.block.entity.LidBlockEntity
    public float getOpenNess(final float a) {
        return this.chestLidController.getOpenness(a);
    }

    public static int getOpenCount(final BlockGetter level, final BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.hasBlockEntity()) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof ChestBlockEntity) {
                ChestBlockEntity chestBlockEntity = (ChestBlockEntity) blockEntity;
                return chestBlockEntity.openersCounter.getOpenerCount();
            }
            return 0;
        }
        return 0;
    }

    public static void swapContents(final ChestBlockEntity one, final ChestBlockEntity two) {
        NonNullList<ItemStack> items = one.getItems();
        one.setItems(two.getItems());
        two.setItems(items);
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity
    protected AbstractContainerMenu createMenu(final int containerId, final Inventory inventory) {
        BlockEntity entityBelow = this.level.getBlockEntity(this.worldPosition.below());
        if (entityBelow instanceof JukeboxBlockEntity) {
            JukeboxBlockEntity jukebox = (JukeboxBlockEntity) entityBelow;
            return jukebox.createMenu(containerId, inventory, this);
        }
        return ChestMenu.threeRows(containerId, inventory, this);
    }

    public void recheckOpen() {
        if (!this.remove) {
            this.openersCounter.recheckOpeners(getLevel(), getBlockPos(), getBlockState());
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void signalOpenCount(final Level level, final BlockPos pos, final BlockState blockState, final int previous, final int current) {
        Block block = blockState.getBlock();
        level.blockEvent(pos, block, 1, current);
    }
}
