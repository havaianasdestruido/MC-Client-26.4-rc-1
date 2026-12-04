package net.minecraft.world;

import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.StackedContentsCompatible;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/SimpleContainer.class */
public class SimpleContainer implements Container, StackedContentsCompatible {
    private final int size;
    private final NonNullList<ItemStack> items;

    public SimpleContainer(final int size) {
        this.size = size;
        this.items = NonNullList.withSize(size, ItemStack.EMPTY);
    }

    public SimpleContainer(final ItemStack... itemstacks) {
        this.size = itemstacks.length;
        this.items = NonNullList.of(ItemStack.EMPTY, itemstacks);
    }

    @Override // net.minecraft.world.Container
    public ItemStack getItem(final int slot) {
        if (slot < 0 || slot >= this.items.size()) {
            return ItemStack.EMPTY;
        }
        return this.items.get(slot);
    }

    public List<ItemStack> removeAllItems() {
        List<ItemStack> itemsRemoved = (List) this.items.stream().filter(item -> {
            return !item.isEmpty();
        }).collect(Collectors.toList());
        clearContent();
        return itemsRemoved;
    }

    @Override // net.minecraft.world.Container
    public ItemStack removeItem(final int slot, final int count) {
        ItemStack result = ContainerHelper.removeItem(this.items, slot, count);
        if (!result.isEmpty()) {
            setChanged();
        }
        return result;
    }

    public ItemStack removeItemType(final Item itemType, final int count) {
        ItemStack removed = new ItemStack(itemType, 0);
        for (int slot = this.size - 1; slot >= 0; slot--) {
            ItemStack current = getItem(slot);
            if (current.getItem().equals(itemType)) {
                int stillNeeded = count - removed.getCount();
                ItemStack removedFromThisSlot = current.split(stillNeeded);
                removed.grow(removedFromThisSlot.getCount());
                if (removed.getCount() == count) {
                    break;
                }
            }
        }
        if (!removed.isEmpty()) {
            setChanged();
        }
        return removed;
    }

    public ItemStack addItem(final ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack remainingItems = itemStack.copy();
        moveItemToOccupiedSlotsWithSameType(remainingItems);
        if (remainingItems.isEmpty()) {
            return ItemStack.EMPTY;
        }
        moveItemToEmptySlots(remainingItems);
        if (remainingItems.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return remainingItems;
    }

    public boolean canAddItem(final ItemStack itemStack) {
        boolean hasSpace = false;
        Iterator<ItemStack> it = this.items.iterator();
        while (it.hasNext()) {
            ItemStack targetStack = it.next();
            if (targetStack.isEmpty() || (ItemStack.isSameItemSameComponents(targetStack, itemStack) && targetStack.getCount() < targetStack.getMaxStackSize())) {
                hasSpace = true;
                break;
            }
        }
        return hasSpace;
    }

    @Override // net.minecraft.world.Container
    public ItemStack removeItemNoUpdate(final int slot) {
        ItemStack itemStack = this.items.get(slot);
        if (itemStack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        this.items.set(slot, ItemStack.EMPTY);
        return itemStack;
    }

    @Override // net.minecraft.world.Container
    public void setItem(final int slot, final ItemStack itemStack) {
        this.items.set(slot, itemStack);
        itemStack.limitSize(getMaxStackSize(itemStack));
        setChanged();
    }

    @Override // net.minecraft.world.Container
    public void setChanged() {
    }

    @Override // net.minecraft.world.Container
    public int getContainerSize() {
        return this.size;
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
    public boolean stillValid(final Player player) {
        return true;
    }

    @Override // net.minecraft.world.Clearable
    public void clearContent() {
        this.items.clear();
        setChanged();
    }

    @Override // net.minecraft.world.inventory.StackedContentsCompatible
    public void fillStackedContents(final StackedItemContents contents) {
        Iterator<ItemStack> it = this.items.iterator();
        while (it.hasNext()) {
            ItemStack itemStack = it.next();
            contents.accountStack(itemStack);
        }
    }

    public String toString() {
        return this.items.stream().filter(item -> {
            return !item.isEmpty();
        }).toList().toString();
    }

    private void moveItemToEmptySlots(final ItemStack sourceStack) {
        for (int slot = 0; slot < this.size; slot++) {
            ItemStack targetStack = getItem(slot);
            if (targetStack.isEmpty()) {
                setItem(slot, sourceStack.copyAndClear());
                return;
            }
        }
    }

    private void moveItemToOccupiedSlotsWithSameType(final ItemStack sourceStack) {
        for (int slot = 0; slot < this.size; slot++) {
            ItemStack targetStack = getItem(slot);
            if (ItemStack.isSameItemSameComponents(targetStack, sourceStack)) {
                moveItemsBetweenStacks(sourceStack, targetStack);
                if (sourceStack.isEmpty()) {
                    return;
                }
            }
        }
    }

    private void moveItemsBetweenStacks(final ItemStack sourceStack, final ItemStack targetStack) {
        int maxCount = getMaxStackSize(targetStack);
        int diff = Math.min(sourceStack.getCount(), maxCount - targetStack.getCount());
        if (diff > 0) {
            targetStack.grow(diff);
            sourceStack.shrink(diff);
            setChanged();
        }
    }

    public void fromItemList(final ValueInput.TypedInputList<ItemStack> items) {
        clearContent();
        for (ItemStack stack : items) {
            addItem(stack);
        }
    }

    public void storeAsItemList(final ValueOutput.TypedOutputList<ItemStack> output) {
        for (int i = 0; i < getContainerSize(); i++) {
            ItemStack itemStack = getItem(i);
            if (!itemStack.isEmpty()) {
                output.add(itemStack);
            }
        }
    }

    public NonNullList<ItemStack> getItems() {
        return this.items;
    }
}
