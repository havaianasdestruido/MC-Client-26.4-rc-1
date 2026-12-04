package net.minecraft.world.inventory;

import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/* loaded from: client (1).jar:net/minecraft/world/inventory/FurnaceFuelSlot.class */
public class FurnaceFuelSlot extends Slot {
    private final AbstractFurnaceMenu menu;

    public FurnaceFuelSlot(final AbstractFurnaceMenu menu, final Container container, final int slot, final int x, final int y) {
        super(container, slot, x, y, Slot.Section.FUEL);
        this.menu = menu;
    }

    @Override // net.minecraft.world.inventory.Slot
    public boolean mayPlace(final ItemStack itemStack) {
        return this.menu.isFuel(itemStack) || isBucket(itemStack);
    }

    @Override // net.minecraft.world.inventory.Slot
    public Component getNarrationName() {
        return Component.translatable("narration.slot.name.fuel");
    }

    @Override // net.minecraft.world.inventory.Slot
    public int getMaxStackSize(final ItemStack itemStack) {
        if (isBucket(itemStack)) {
            return 1;
        }
        return super.getMaxStackSize(itemStack);
    }

    public static boolean isBucket(final ItemStack itemStack) {
        return itemStack.is((ItemStack) Items.BUCKET);
    }
}
