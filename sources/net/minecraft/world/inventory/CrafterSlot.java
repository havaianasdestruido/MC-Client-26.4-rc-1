package net.minecraft.world.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/inventory/CrafterSlot.class */
public class CrafterSlot extends Slot {
    private final CrafterMenu menu;

    public CrafterSlot(final Container container, final int slot, final int x, final int y, final CrafterMenu menu) {
        super(container, slot, x, y, Slot.Section.INPUT);
        this.menu = menu;
    }

    @Override // net.minecraft.world.inventory.Slot
    public boolean mayPlace(final ItemStack itemStack) {
        return !this.menu.isSlotDisabled(this.index) && super.mayPlace(itemStack);
    }

    @Override // net.minecraft.world.inventory.Slot
    public void setChanged() {
        super.setChanged();
        this.menu.slotsChanged(this.container);
    }

    public boolean isDisabled() {
        return this.menu.isSlotDisabled(this.index);
    }
}
