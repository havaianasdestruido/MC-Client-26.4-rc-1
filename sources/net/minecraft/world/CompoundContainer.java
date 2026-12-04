package net.minecraft.world;

import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/CompoundContainer.class */
public class CompoundContainer implements Container {
    private final Container container1;
    private final Container container2;

    public CompoundContainer(final Container container1, final Container container2) {
        this.container1 = container1;
        this.container2 = container2;
    }

    @Override // net.minecraft.world.Container
    public int getContainerSize() {
        return this.container1.getContainerSize() + this.container2.getContainerSize();
    }

    @Override // net.minecraft.world.Container
    public boolean isEmpty() {
        return this.container1.isEmpty() && this.container2.isEmpty();
    }

    public boolean contains(final Container container) {
        return this.container1 == container || this.container2 == container;
    }

    @Override // net.minecraft.world.Container
    public ItemStack getItem(final int slot) {
        if (slot >= this.container1.getContainerSize()) {
            return this.container2.getItem(slot - this.container1.getContainerSize());
        }
        return this.container1.getItem(slot);
    }

    @Override // net.minecraft.world.Container
    public ItemStack removeItem(final int slot, final int count) {
        if (slot >= this.container1.getContainerSize()) {
            return this.container2.removeItem(slot - this.container1.getContainerSize(), count);
        }
        return this.container1.removeItem(slot, count);
    }

    @Override // net.minecraft.world.Container
    public ItemStack removeItemNoUpdate(final int slot) {
        if (slot >= this.container1.getContainerSize()) {
            return this.container2.removeItemNoUpdate(slot - this.container1.getContainerSize());
        }
        return this.container1.removeItemNoUpdate(slot);
    }

    @Override // net.minecraft.world.Container
    public void setItem(final int slot, final ItemStack itemStack) {
        if (slot >= this.container1.getContainerSize()) {
            this.container2.setItem(slot - this.container1.getContainerSize(), itemStack);
        } else {
            this.container1.setItem(slot, itemStack);
        }
    }

    @Override // net.minecraft.world.Container
    public int getMaxStackSize() {
        return this.container1.getMaxStackSize();
    }

    @Override // net.minecraft.world.Container
    public void setChanged() {
        this.container1.setChanged();
        this.container2.setChanged();
    }

    @Override // net.minecraft.world.Container
    public boolean stillValid(final Player player) {
        return this.container1.stillValid(player) && this.container2.stillValid(player);
    }

    @Override // net.minecraft.world.Container
    public void startOpen(final ContainerUser containerUser) {
        this.container1.startOpen(containerUser);
        this.container2.startOpen(containerUser);
    }

    @Override // net.minecraft.world.Container
    public void stopOpen(final ContainerUser containerUser) {
        this.container1.stopOpen(containerUser);
        this.container2.stopOpen(containerUser);
    }

    @Override // net.minecraft.world.Container
    public boolean canPlaceItem(final int slot, final ItemStack itemStack) {
        if (slot >= this.container1.getContainerSize()) {
            return this.container2.canPlaceItem(slot - this.container1.getContainerSize(), itemStack);
        }
        return this.container1.canPlaceItem(slot, itemStack);
    }

    @Override // net.minecraft.world.Clearable
    public void clearContent() {
        this.container1.clearContent();
        this.container2.clearContent();
    }
}
