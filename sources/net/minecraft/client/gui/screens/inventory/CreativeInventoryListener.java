package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/CreativeInventoryListener.class */
public class CreativeInventoryListener implements ContainerListener {
    private final Minecraft minecraft;

    public CreativeInventoryListener(final Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override // net.minecraft.world.inventory.ContainerListener
    public void slotChanged(final AbstractContainerMenu container, final int slotIndex, final ItemStack itemStack) {
        this.minecraft.gameMode.handleCreativeModeItemAdd(itemStack, slotIndex);
    }

    @Override // net.minecraft.world.inventory.ContainerListener
    public void dataChanged(final AbstractContainerMenu container, final int id, final int value) {
    }
}
