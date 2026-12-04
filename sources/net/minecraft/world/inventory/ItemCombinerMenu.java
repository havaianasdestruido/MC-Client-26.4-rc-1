package net.minecraft.world.inventory;

import java.util.Objects;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/inventory/ItemCombinerMenu.class */
public abstract class ItemCombinerMenu extends AbstractContainerMenu {
    private static final int INVENTORY_SLOTS_PER_ROW = 9;
    private static final int INVENTORY_ROWS = 3;
    private static final int INPUT_SLOT_START = 0;
    protected final ContainerLevelAccess access;
    protected final Player player;
    protected final Container inputSlots;
    protected final ResultContainer resultSlots;
    private final int resultSlotIndex;

    protected abstract void onTake(Player player, ItemStack carried);

    protected abstract boolean isValidBlock(BlockState state);

    public abstract void createResult();

    protected boolean mayPickup(final Player player, final boolean hasItem) {
        return true;
    }

    public ItemCombinerMenu(final MenuType<?> menuType, final int containerId, final Inventory inventory, final ContainerLevelAccess access, final ItemCombinerMenuSlotDefinition itemInputSlots) {
        super(menuType, containerId);
        this.resultSlots = new ResultContainer(this) { // from class: net.minecraft.world.inventory.ItemCombinerMenu.1
            final /* synthetic */ ItemCombinerMenu this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.inventory.ResultContainer, net.minecraft.world.Container
            public void setChanged() {
                this.this$0.slotsChanged(this);
            }
        };
        this.access = access;
        this.player = inventory.player;
        this.inputSlots = createContainer(itemInputSlots.getNumOfInputSlots());
        this.resultSlotIndex = itemInputSlots.getResultSlotIndex();
        createInputSlots(itemInputSlots);
        createResultSlot(itemInputSlots);
        addStandardInventorySlots(inventory, 8, 84);
    }

    private void createInputSlots(final ItemCombinerMenuSlotDefinition itemInputSlots) {
        for (final ItemCombinerMenuSlotDefinition.SlotDefinition slot : itemInputSlots.getSlots()) {
            addSlot(new Slot(this, this.inputSlots, slot.slotIndex(), slot.x(), slot.y(), slot.section()) { // from class: net.minecraft.world.inventory.ItemCombinerMenu.2
                {
                    Objects.requireNonNull(this);
                }

                @Override // net.minecraft.world.inventory.Slot
                public boolean mayPlace(final ItemStack itemStack) {
                    return slot.mayPlace().test(itemStack);
                }
            });
        }
    }

    private void createResultSlot(final ItemCombinerMenuSlotDefinition itemInputSlots) {
        addSlot(new Slot(this, this.resultSlots, itemInputSlots.getResultSlot().slotIndex(), itemInputSlots.getResultSlot().x(), itemInputSlots.getResultSlot().y(), itemInputSlots.getResultSlot().section()) { // from class: net.minecraft.world.inventory.ItemCombinerMenu.3
            final /* synthetic */ ItemCombinerMenu this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.inventory.Slot
            public boolean mayPlace(final ItemStack itemStack) {
                return false;
            }

            @Override // net.minecraft.world.inventory.Slot
            public boolean mayPickup(final Player player) {
                return this.this$0.mayPickup(player, hasItem());
            }

            @Override // net.minecraft.world.inventory.Slot
            public void onTake(final Player player, final ItemStack carried) {
                this.this$0.onTake(player, carried);
            }
        });
    }

    private SimpleContainer createContainer(final int size) {
        return new SimpleContainer(this, size) { // from class: net.minecraft.world.inventory.ItemCombinerMenu.4
            final /* synthetic */ ItemCombinerMenu this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.SimpleContainer, net.minecraft.world.Container
            public void setChanged() {
                super.setChanged();
                this.this$0.slotsChanged(this);
            }
        };
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public void slotsChanged(final Container container) {
        super.slotsChanged(container);
        if (container == this.inputSlots) {
            createResult();
        }
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public void removed(final Player player) {
        super.removed(player);
        this.access.execute(level, pos -> {
            clearContainer(player, this.inputSlots);
        });
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public boolean stillValid(final Player player) {
        return ((Boolean) this.access.evaluate(level, pos -> {
            if (!isValidBlock(level.getBlockState(pos))) {
                return false;
            }
            return Boolean.valueOf(player.isWithinBlockInteractionRange(pos, 4.0d));
        }, true)).booleanValue();
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public ItemStack quickMoveStack(final Player player, final int slotIndex) {
        ItemStack clicked = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            clicked = stack.copy();
            int inventorySlotStart = getInventorySlotStart();
            int useRowSlotEnd = getUseRowEnd();
            if (slotIndex == getResultSlot()) {
                if (!moveItemStackTo(stack, inventorySlotStart, useRowSlotEnd, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(stack, clicked);
            } else if (slotIndex >= 0 && slotIndex < getResultSlot()) {
                if (!moveItemStackTo(stack, inventorySlotStart, useRowSlotEnd, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (canMoveIntoInputSlots(stack) && slotIndex >= getInventorySlotStart() && slotIndex < getUseRowEnd()) {
                if (!moveItemStackTo(stack, 0, getResultSlot(), false)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotIndex >= getInventorySlotStart() && slotIndex < getInventorySlotEnd()) {
                if (!moveItemStackTo(stack, getUseRowStart(), getUseRowEnd(), false)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotIndex >= getUseRowStart() && slotIndex < getUseRowEnd() && !moveItemStackTo(stack, getInventorySlotStart(), getInventorySlotEnd(), false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (stack.getCount() == clicked.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, stack);
        }
        return clicked;
    }

    protected boolean canMoveIntoInputSlots(final ItemStack stack) {
        return true;
    }

    public int getResultSlot() {
        return this.resultSlotIndex;
    }

    private int getInventorySlotStart() {
        return getResultSlot() + 1;
    }

    private int getInventorySlotEnd() {
        return getInventorySlotStart() + 27;
    }

    private int getUseRowStart() {
        return getInventorySlotEnd();
    }

    private int getUseRowEnd() {
        return getUseRowStart() + 9;
    }
}
