package net.minecraft.world.inventory;

import java.util.Iterator;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/inventory/TransientCraftingContainer.class */
public class TransientCraftingContainer implements CraftingContainer {
    private final NonNullList<ItemStack> items;
    private final int width;
    private final int height;
    private final AbstractContainerMenu menu;

    public TransientCraftingContainer(final AbstractContainerMenu menu, final int width, final int height) {
        this(menu, width, height, NonNullList.withSize(width * height, ItemStack.EMPTY));
    }

    private TransientCraftingContainer(final AbstractContainerMenu menu, final int width, final int height, final NonNullList<ItemStack> items) {
        this.items = items;
        this.menu = menu;
        this.width = width;
        this.height = height;
    }

    @Override // net.minecraft.world.Container
    public int getContainerSize() {
        return this.items.size();
    }

    @Override // net.minecraft.world.Container
    public boolean isEmpty() {
        Iterator<ItemStack> it = this.items.iterator();
        while (it.hasNext()) {
            ItemStack itemStack = it.next();
            if (!itemStack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override // net.minecraft.world.Container
    public ItemStack getItem(final int slot) {
        if (slot >= getContainerSize()) {
            return ItemStack.EMPTY;
        }
        return this.items.get(slot);
    }

    @Override // net.minecraft.world.Container
    public ItemStack removeItemNoUpdate(final int slot) {
        return ContainerHelper.takeItem(this.items, slot);
    }

    @Override // net.minecraft.world.Container
    public ItemStack removeItem(final int slot, final int count) {
        ItemStack result = ContainerHelper.removeItem(this.items, slot, count);
        if (!result.isEmpty()) {
            this.menu.slotsChanged(this);
        }
        return result;
    }

    @Override // net.minecraft.world.Container
    public void setItem(final int slot, final ItemStack itemStack) {
        this.items.set(slot, itemStack);
        this.menu.slotsChanged(this);
    }

    @Override // net.minecraft.world.Container
    public void setChanged() {
    }

    @Override // net.minecraft.world.Container
    public boolean stillValid(final Player player) {
        return true;
    }

    @Override // net.minecraft.world.Clearable
    public void clearContent() {
        this.items.clear();
    }

    @Override // net.minecraft.world.inventory.CraftingContainer
    public int getHeight() {
        return this.height;
    }

    @Override // net.minecraft.world.inventory.CraftingContainer
    public int getWidth() {
        return this.width;
    }

    @Override // net.minecraft.world.inventory.CraftingContainer
    /* renamed from: getItems */
    public List<ItemStack> mo4007getItems() {
        return List.copyOf(this.items);
    }

    @Override // net.minecraft.world.inventory.StackedContentsCompatible
    public void fillStackedContents(final StackedItemContents contents) {
        Iterator<ItemStack> it = this.items.iterator();
        while (it.hasNext()) {
            ItemStack itemStack = it.next();
            contents.accountSimpleStack(itemStack);
        }
    }
}
