package net.minecraft.world.inventory;

import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/inventory/ContainerListener.class */
public interface ContainerListener {
    void slotChanged(AbstractContainerMenu container, int slotIndex, ItemStack itemStack);

    void dataChanged(AbstractContainerMenu container, int id, int value);
}
