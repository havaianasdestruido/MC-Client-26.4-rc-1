package net.minecraft.world.inventory;

import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/inventory/Slot.class */
public class Slot {
    private final int slot;
    public final Container container;
    public int index;
    public final int x;
    public final int y;
    private final Section section;

    /* loaded from: client (1).jar:net/minecraft/world/inventory/Slot$Section.class */
    public enum Section {
        EQUIPMENT,
        CONTAINER,
        INPUT,
        SECOND_INPUT,
        FUEL,
        RESULT,
        INVENTORY,
        HOTBAR,
        DESTROY_ITEM
    }

    public Slot(final Container container, final int slot, final int x, final int y, final Section section) {
        this.container = container;
        this.slot = slot;
        this.x = x;
        this.y = y;
        this.section = section;
    }

    public void onQuickCraft(final ItemStack picked, final ItemStack original) {
        int count = original.getCount() - picked.getCount();
        if (count > 0) {
            onQuickCraft(original, count);
        }
    }

    protected void onQuickCraft(final ItemStack picked, final int count) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onSwapCraft(final int count) {
    }

    protected void checkTakeAchievements(final ItemStack carried) {
    }

    public void onTake(final Player player, final ItemStack carried) {
        setChanged();
    }

    public boolean mayPlace(final ItemStack itemStack) {
        return true;
    }

    public ItemStack getItem() {
        return this.container.getItem(this.slot);
    }

    public boolean hasItem() {
        return !getItem().isEmpty();
    }

    public void setByPlayer(final ItemStack itemStack) {
        setByPlayer(itemStack, getItem());
    }

    public void setByPlayer(final ItemStack itemStack, final ItemStack previous) {
        set(itemStack);
    }

    public void set(final ItemStack itemStack) {
        this.container.setItem(this.slot, itemStack);
        setChanged();
    }

    public void setChanged() {
        this.container.setChanged();
    }

    public int getMaxStackSize() {
        return this.container.getMaxStackSize();
    }

    public int getMaxStackSize(final ItemStack itemStack) {
        return Math.min(getMaxStackSize(), itemStack.getMaxStackSize());
    }

    public Identifier getNoItemIcon() {
        return null;
    }

    public Component getNarrationName() {
        return null;
    }

    public ItemStack remove(final int amount) {
        return this.container.removeItem(this.slot, amount);
    }

    public boolean mayPickup(final Player player) {
        return true;
    }

    public boolean isActive() {
        return true;
    }

    public Section getSection() {
        return this.section;
    }

    public Optional<ItemStack> tryRemove(int amount, final int maxAmount, final Player player) {
        if (!mayPickup(player)) {
            return Optional.empty();
        }
        if (!allowModification(player) && maxAmount < getItem().getCount()) {
            return Optional.empty();
        }
        ItemStack result = remove(Math.min(amount, maxAmount));
        if (result.isEmpty()) {
            return Optional.empty();
        }
        if (getItem().isEmpty()) {
            setByPlayer(ItemStack.EMPTY, result);
        }
        return Optional.of(result);
    }

    public ItemStack safeTake(final int amount, final int maxAmount, final Player player) {
        Optional<ItemStack> result = tryRemove(amount, maxAmount, player);
        result.ifPresent(item -> {
            onTake(player, item);
        });
        return result.orElse(ItemStack.EMPTY);
    }

    public ItemStack safeClone(final Player player) {
        ItemStack item = getItem();
        return item.copyWithCount(item.getMaxStackSize());
    }

    public ItemStack safeInsert(final ItemStack stack) {
        return safeInsert(stack, stack.getCount());
    }

    public ItemStack safeInsert(final ItemStack inputStack, final int inputAmount) {
        if (inputStack.isEmpty() || !mayPlace(inputStack)) {
            return inputStack;
        }
        ItemStack slotStack = getItem();
        int transferableItemCount = Math.min(Math.min(inputAmount, inputStack.getCount()), getMaxStackSize(inputStack) - slotStack.getCount());
        if (transferableItemCount <= 0) {
            return inputStack;
        }
        if (slotStack.isEmpty()) {
            setByPlayer(inputStack.split(transferableItemCount));
        } else if (ItemStack.isSameItemSameComponents(slotStack, inputStack)) {
            inputStack.shrink(transferableItemCount);
            slotStack.grow(transferableItemCount);
            setByPlayer(slotStack);
        }
        return inputStack;
    }

    public boolean allowModification(final Player player) {
        return mayPickup(player) && mayPlace(getItem());
    }

    public int getContainerSlot() {
        return this.slot;
    }

    public boolean isHighlightable() {
        return true;
    }

    public boolean isFake() {
        return false;
    }
}
