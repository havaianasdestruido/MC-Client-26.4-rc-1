package net.minecraft.world.item.slot;

import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/item/slot/CountingModifier.class */
public class CountingModifier implements Consumer<SlotAccess> {
    private final UnaryOperator<ItemStack> modifier;
    private int updatedCount;

    public CountingModifier(final UnaryOperator<ItemStack> modifier) {
        this.modifier = modifier;
    }

    @Override // java.util.function.Consumer
    public void accept(final SlotAccess slot) {
        boolean success = slot.set((ItemStack) this.modifier.apply(slot.get().copy()));
        if (success) {
            this.updatedCount++;
        }
    }

    public int updatedCount() {
        return this.updatedCount;
    }
}
