package net.minecraft.world.inventory;

import java.util.Optional;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/inventory/NonInteractiveResultSlot.class */
public class NonInteractiveResultSlot extends Slot {
    public NonInteractiveResultSlot(final Container container, final int id, final int x, final int y) {
        super(container, id, x, y, Slot.Section.RESULT);
    }

    @Override // net.minecraft.world.inventory.Slot
    public void onQuickCraft(final ItemStack picked, final ItemStack original) {
    }

    @Override // net.minecraft.world.inventory.Slot
    public boolean mayPickup(final Player player) {
        return false;
    }

    @Override // net.minecraft.world.inventory.Slot
    public Optional<ItemStack> tryRemove(final int amount, final int maxAmount, final Player player) {
        return Optional.empty();
    }

    @Override // net.minecraft.world.inventory.Slot
    public ItemStack safeTake(final int amount, final int maxAmount, final Player player) {
        return ItemStack.EMPTY;
    }

    @Override // net.minecraft.world.inventory.Slot
    public ItemStack safeInsert(final ItemStack stack) {
        return stack;
    }

    @Override // net.minecraft.world.inventory.Slot
    public ItemStack safeInsert(final ItemStack inputStack, final int inputAmount) {
        return safeInsert(inputStack);
    }

    @Override // net.minecraft.world.inventory.Slot
    public boolean allowModification(final Player player) {
        return false;
    }

    @Override // net.minecraft.world.inventory.Slot
    public boolean mayPlace(final ItemStack itemStack) {
        return false;
    }

    @Override // net.minecraft.world.inventory.Slot
    public ItemStack remove(final int amount) {
        return ItemStack.EMPTY;
    }

    @Override // net.minecraft.world.inventory.Slot
    public void onTake(final Player player, final ItemStack carried) {
    }

    @Override // net.minecraft.world.inventory.Slot
    public boolean isHighlightable() {
        return false;
    }

    @Override // net.minecraft.world.inventory.Slot
    public boolean isFake() {
        return true;
    }
}
