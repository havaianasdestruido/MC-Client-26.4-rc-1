package net.minecraft.world.item.slot;

import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/item/slot/TrackingSlotSelector.class */
public class TrackingSlotSelector implements SlotSelector {
    private int selectedCount;

    @Override // net.minecraft.world.item.slot.SlotSelector
    public boolean trySelectSlot(final ItemStack itemInSlot) {
        this.selectedCount++;
        return true;
    }

    public int selectedCount() {
        return this.selectedCount;
    }
}
