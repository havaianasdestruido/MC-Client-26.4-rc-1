package net.minecraft.world.inventory;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.block.CrafterBlock;

/* loaded from: client (1).jar:net/minecraft/world/inventory/CrafterMenu.class */
public class CrafterMenu extends AbstractContainerMenu implements ContainerListener {
    protected static final int SLOT_COUNT = 9;
    private static final int INV_SLOT_START = 9;
    private static final int INV_SLOT_END = 36;
    private static final int USE_ROW_SLOT_START = 36;
    private static final int USE_ROW_SLOT_END = 45;
    private final ResultContainer resultContainer;
    private final ContainerData containerData;
    private final Player player;
    private final CraftingContainer container;

    public CrafterMenu(final int containerId, final Inventory inventory) {
        super(MenuType.CRAFTER_3x3, containerId);
        this.resultContainer = new ResultContainer();
        this.player = inventory.player;
        this.containerData = new SimpleContainerData(10);
        this.container = new TransientCraftingContainer(this, 3, 3);
        addSlots(inventory);
    }

    public CrafterMenu(final int containerId, final Inventory inventory, final CraftingContainer container, final ContainerData containerData) {
        super(MenuType.CRAFTER_3x3, containerId);
        this.resultContainer = new ResultContainer();
        this.player = inventory.player;
        this.containerData = containerData;
        this.container = container;
        checkContainerSize(container, 9);
        container.startOpen(inventory.player);
        addSlots(inventory);
        addSlotListener(this);
    }

    private void addSlots(final Inventory inventory) {
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                int slot = x + (y * 3);
                addSlot(new CrafterSlot(this.container, slot, 26 + (x * 18), 17 + (y * 18), this));
            }
        }
        addStandardInventorySlots(inventory, 8, 84);
        addSlot(new NonInteractiveResultSlot(this.resultContainer, 0, 134, 35));
        addDataSlots(this.containerData);
        refreshRecipeResult();
    }

    public void setSlotState(final int slotId, final boolean isEnabled) {
        CrafterSlot slot = (CrafterSlot) getSlot(slotId);
        this.containerData.set(slot.index, isEnabled ? 0 : 1);
        broadcastChanges();
    }

    public boolean isSlotDisabled(final int slotId) {
        return slotId > -1 && slotId < 9 && this.containerData.get(slotId) == 1;
    }

    public boolean isPowered() {
        return this.containerData.get(9) == 1;
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public ItemStack quickMoveStack(final Player player, final int slotIndex) {
        ItemStack clicked = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            clicked = stack.copy();
            if (slotIndex < 9) {
                if (!moveItemStackTo(stack, 9, 45, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!moveItemStackTo(stack, 0, 9, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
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

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public boolean stillValid(final Player player) {
        return this.container.stillValid(player);
    }

    private void refreshRecipeResult() {
        Player player = this.player;
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer) player;
            ServerLevel level = serverPlayer.level();
            CraftingInput craftInput = this.container.asCraftInput();
            ItemStack result = (ItemStack) CrafterBlock.getPotentialResults(level, craftInput).map(recipe -> {
                return ((CraftingRecipe) recipe.value()).assemble(craftInput);
            }).orElse(ItemStack.EMPTY);
            this.resultContainer.setItem(0, result);
        }
    }

    public Container getContainer() {
        return this.container;
    }

    @Override // net.minecraft.world.inventory.ContainerListener
    public void slotChanged(final AbstractContainerMenu container, final int slotIndex, final ItemStack itemStack) {
        refreshRecipeResult();
    }

    @Override // net.minecraft.world.inventory.ContainerListener
    public void dataChanged(final AbstractContainerMenu container, final int id, final int value) {
    }
}
