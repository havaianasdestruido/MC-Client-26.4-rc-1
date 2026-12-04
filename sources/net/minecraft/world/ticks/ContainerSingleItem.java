package net.minecraft.world.ticks;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/* loaded from: client (1).jar:net/minecraft/world/ticks/ContainerSingleItem.class */
public interface ContainerSingleItem extends Container {
    ItemStack getTheItem();

    void setTheItem(final ItemStack itemStack);

    default ItemStack splitTheItem(final int count) {
        return getTheItem().split(count);
    }

    default ItemStack removeTheItem() {
        return splitTheItem(getMaxStackSize());
    }

    @Override // net.minecraft.world.Container
    default int getContainerSize() {
        return 1;
    }

    @Override // net.minecraft.world.Container
    default boolean isEmpty() {
        return getTheItem().isEmpty();
    }

    @Override // net.minecraft.world.Clearable
    default void clearContent() {
        removeTheItem();
    }

    @Override // net.minecraft.world.Container
    default ItemStack removeItemNoUpdate(final int slot) {
        return removeItem(slot, getMaxStackSize());
    }

    @Override // net.minecraft.world.Container
    default ItemStack getItem(final int slot) {
        return slot == 0 ? getTheItem() : ItemStack.EMPTY;
    }

    @Override // net.minecraft.world.Container
    default ItemStack removeItem(final int slot, final int count) {
        if (slot != 0) {
            return ItemStack.EMPTY;
        }
        return splitTheItem(count);
    }

    @Override // net.minecraft.world.Container
    default void setItem(final int slot, final ItemStack itemStack) {
        if (slot == 0) {
            setTheItem(itemStack);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/ticks/ContainerSingleItem$BlockContainerSingleItem.class */
    public interface BlockContainerSingleItem extends ContainerSingleItem {
        BlockEntity getContainerBlockEntity();

        @Override // net.minecraft.world.Container
        default boolean stillValid(final Player player) {
            return Container.stillValidBlockEntity(getContainerBlockEntity(), player);
        }
    }
}
