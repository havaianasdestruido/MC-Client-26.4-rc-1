package net.minecraft.world.level.block.entity;

import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.Iterator;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.CrafterMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CrafterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/CrafterBlockEntity.class */
public class CrafterBlockEntity extends RandomizableContainerBlockEntity implements CraftingContainer {
    public static final int CONTAINER_WIDTH = 3;
    public static final int CONTAINER_HEIGHT = 3;
    public static final int CONTAINER_SIZE = 9;
    public static final int SLOT_DISABLED = 1;
    public static final int SLOT_ENABLED = 0;
    public static final int DATA_TRIGGERED = 9;
    public static final int NUM_DATA = 10;
    private static final int DEFAULT_CRAFTING_TICKS_REMAINING = 0;
    private static final int DEFAULT_TRIGGERED = 0;
    private static final Component DEFAULT_NAME = Component.translatable("container.crafter");
    private NonNullList<ItemStack> items;
    private int craftingTicksRemaining;
    protected final ContainerData containerData;

    public CrafterBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.CRAFTER, worldPosition, blockState);
        this.items = NonNullList.withSize(9, ItemStack.EMPTY);
        this.craftingTicksRemaining = 0;
        this.containerData = new ContainerData(this) { // from class: net.minecraft.world.level.block.entity.CrafterBlockEntity.1
            private final int[] slotStates;
            private int triggered;

            {
                Objects.requireNonNull(this);
                this.slotStates = new int[9];
                this.triggered = 0;
            }

            @Override // net.minecraft.world.inventory.ContainerData
            public int get(final int dataId) {
                return dataId == 9 ? this.triggered : this.slotStates[dataId];
            }

            @Override // net.minecraft.world.inventory.ContainerData
            public void set(final int dataId, final int value) {
                if (dataId == 9) {
                    this.triggered = value;
                } else {
                    this.slotStates[dataId] = value;
                }
            }

            @Override // net.minecraft.world.inventory.ContainerData
            public int getCount() {
                return 10;
            }
        };
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity
    protected Component getDefaultName() {
        return DEFAULT_NAME;
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity
    protected AbstractContainerMenu createMenu(final int containerId, final Inventory inventory) {
        return new CrafterMenu(containerId, inventory, this, this.containerData);
    }

    public void setSlotState(final int slotId, final boolean enabled) {
        if (!slotCanBeDisabled(slotId)) {
            return;
        }
        this.containerData.set(slotId, enabled ? 0 : 1);
        setChanged();
    }

    public boolean isSlotDisabled(final int slotId) {
        return slotId >= 0 && slotId < 9 && this.containerData.get(slotId) == 1;
    }

    @Override // net.minecraft.world.Container
    public boolean canPlaceItem(final int slot, final ItemStack itemStack) {
        ItemStack slotStack;
        int currentStackSize;
        if (this.containerData.get(slot) != 1 && (currentStackSize = (slotStack = this.items.get(slot)).getCount()) < slotStack.getMaxStackSize()) {
            return slotStack.isEmpty() || !smallerStackExist(currentStackSize, slotStack, slot);
        }
        return false;
    }

    private boolean smallerStackExist(final int baseSize, final ItemStack baseItem, final int baseSlot) {
        for (int i = baseSlot + 1; i < 9; i++) {
            if (!isSlotDisabled(i)) {
                ItemStack slotStack = getItem(i);
                if (slotStack.isEmpty()) {
                    return true;
                }
                if (slotStack.getCount() < baseSize && ItemStack.isSameItemSameComponents(slotStack, baseItem)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity, net.minecraft.world.level.block.entity.BlockEntity
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.craftingTicksRemaining = input.getIntOr("crafting_ticks_remaining", 0);
        this.items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        if (!tryLoadLootTable(input)) {
            ContainerHelper.loadAllItems(input, this.items);
        }
        for (int i = 0; i < 9; i++) {
            this.containerData.set(i, 0);
        }
        input.getIntArray("disabled_slots").ifPresent(disabledSlots -> {
            for (int i2 : disabledSlots) {
                if (slotCanBeDisabled(i2)) {
                    this.containerData.set(i2, 1);
                }
            }
        });
        this.containerData.set(9, input.getIntOr("triggered", 0));
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity, net.minecraft.world.level.block.entity.BlockEntity
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("crafting_ticks_remaining", this.craftingTicksRemaining);
        if (!trySaveLootTable(output)) {
            ContainerHelper.saveAllItems(output, this.items);
        }
        addDisabledSlots(output);
        addTriggered(output);
    }

    @Override // net.minecraft.world.Container
    public int getContainerSize() {
        return 9;
    }

    @Override // net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity, net.minecraft.world.level.block.entity.BaseContainerBlockEntity, net.minecraft.world.Container
    public boolean isEmpty() {
        Iterator<ItemStack> it = this.items.iterator();
        while (it.hasNext()) {
            ItemStack is = it.next();
            if (!is.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override // net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity, net.minecraft.world.level.block.entity.BaseContainerBlockEntity, net.minecraft.world.Container
    public ItemStack getItem(final int slot) {
        return this.items.get(slot);
    }

    @Override // net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity, net.minecraft.world.level.block.entity.BaseContainerBlockEntity, net.minecraft.world.Container
    public void setItem(final int slot, final ItemStack itemStack) {
        if (isSlotDisabled(slot)) {
            setSlotState(slot, true);
        }
        super.setItem(slot, itemStack);
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity, net.minecraft.world.Container
    public boolean stillValid(final Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override // net.minecraft.world.inventory.CraftingContainer
    /* renamed from: getItems */
    public NonNullList<ItemStack> mo4007getItems() {
        return this.items;
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity
    protected void setItems(final NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override // net.minecraft.world.inventory.CraftingContainer
    public int getWidth() {
        return 3;
    }

    @Override // net.minecraft.world.inventory.CraftingContainer
    public int getHeight() {
        return 3;
    }

    @Override // net.minecraft.world.inventory.StackedContentsCompatible
    public void fillStackedContents(final StackedItemContents contents) {
        Iterator<ItemStack> it = this.items.iterator();
        while (it.hasNext()) {
            ItemStack itemStack = it.next();
            contents.accountSimpleStack(itemStack);
        }
    }

    private void addDisabledSlots(final ValueOutput output) {
        IntArrayList intArrayList = new IntArrayList();
        for (int i = 0; i < 9; i++) {
            if (isSlotDisabled(i)) {
                intArrayList.add(i);
            }
        }
        output.putIntArray("disabled_slots", intArrayList.toIntArray());
    }

    private void addTriggered(final ValueOutput output) {
        output.putInt("triggered", this.containerData.get(9));
    }

    public void setTriggered(final boolean value) {
        this.containerData.set(9, value ? 1 : 0);
    }

    @VisibleForTesting
    public boolean isTriggered() {
        return this.containerData.get(9) == 1;
    }

    public static void serverTick(final Level level, final BlockPos blockPos, final BlockState blockState, final CrafterBlockEntity entity) {
        int craftingTicksRemaining = entity.craftingTicksRemaining - 1;
        if (craftingTicksRemaining < 0) {
            return;
        }
        entity.craftingTicksRemaining = craftingTicksRemaining;
        if (craftingTicksRemaining == 0) {
            level.setBlockAndUpdate(blockPos, blockState.setValue(CrafterBlock.CRAFTING, false));
        }
    }

    public void setCraftingTicksRemaining(final int maxCraftingTicks) {
        this.craftingTicksRemaining = maxCraftingTicks;
    }

    public int getRedstoneSignal() {
        int count = 0;
        for (int i = 0; i < getContainerSize(); i++) {
            ItemStack itemStack = getItem(i);
            if (!itemStack.isEmpty() || isSlotDisabled(i)) {
                count++;
            }
        }
        return count;
    }

    private boolean slotCanBeDisabled(final int slotId) {
        return slotId > -1 && slotId < 9 && this.items.get(slotId).isEmpty();
    }
}
