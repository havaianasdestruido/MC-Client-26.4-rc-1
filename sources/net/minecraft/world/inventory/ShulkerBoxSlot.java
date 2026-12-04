package net.minecraft.world.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/inventory/ShulkerBoxSlot.class */
public class ShulkerBoxSlot extends Slot {
    public ShulkerBoxSlot(final Container container, final int slot, final int x, final int y) {
        super(container, slot, x, y, Slot.Section.CONTAINER);
    }

    @Override // net.minecraft.world.inventory.Slot
    public boolean mayPlace(final ItemStack itemStack) {
        return itemStack.getItem().canFitInsideContainerItems();
    }
}
