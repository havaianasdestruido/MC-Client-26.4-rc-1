package net.minecraft.world.level.block.entity;

import java.util.function.Predicate;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/ListBackedContainer.class */
public interface ListBackedContainer extends Container {
    NonNullList<ItemStack> getItems();

    default int count() {
        return (int) getItems().stream().filter(Predicate.not((v0) -> {
            return v0.isEmpty();
        })).count();
    }

    @Override // net.minecraft.world.Container
    default int getContainerSize() {
        return getItems().size();
    }

    @Override // net.minecraft.world.Clearable
    default void clearContent() {
        getItems().clear();
    }

    @Override // net.minecraft.world.Container
    default boolean isEmpty() {
        return getItems().stream().allMatch((v0) -> {
            return v0.isEmpty();
        });
    }

    @Override // net.minecraft.world.Container
    default ItemStack getItem(final int slot) {
        return getItems().get(slot);
    }

    @Override // net.minecraft.world.Container
    default ItemStack removeItem(final int slot, final int count) {
        ItemStack result = ContainerHelper.removeItem(getItems(), slot, count);
        if (!result.isEmpty()) {
            setChanged();
        }
        return result;
    }

    @Override // net.minecraft.world.Container
    default ItemStack removeItemNoUpdate(final int slot) {
        return ContainerHelper.removeItem(getItems(), slot, getMaxStackSize());
    }

    @Override // net.minecraft.world.Container
    default boolean canPlaceItem(final int slot, final ItemStack itemStack) {
        return acceptsItemType(itemStack) && (getItem(slot).isEmpty() || getItem(slot).getCount() < getMaxStackSize(itemStack));
    }

    default boolean acceptsItemType(final ItemStack itemStack) {
        return true;
    }

    @Override // net.minecraft.world.Container
    default void setItem(final int slot, final ItemStack itemStack) {
        setItemNoUpdate(slot, itemStack);
        setChanged();
    }

    default void setItemNoUpdate(final int slot, final ItemStack itemStack) {
        getItems().set(slot, itemStack);
        itemStack.limitSize(getMaxStackSize(itemStack));
    }
}
