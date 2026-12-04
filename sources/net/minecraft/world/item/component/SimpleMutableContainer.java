package net.minecraft.world.item.component;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.item.ItemProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ContainerComponent;
import net.minecraft.world.item.slot.SlotSelector;

/* loaded from: client (1).jar:net/minecraft/world/item/component/SimpleMutableContainer.class */
public abstract class SimpleMutableContainer<T> implements ContainerComponent.Mutable<T> {
    protected final List<ItemStack> items;

    public SimpleMutableContainer(final List<ItemStack> items) {
        this.items = items;
    }

    @Override // net.minecraft.world.item.slot.SlotCollection
    public Stream<ItemStack> itemCopies() {
        return this.items.stream().map((v0) -> {
            return v0.copy();
        });
    }

    @Override // net.minecraft.world.item.slot.SlotCollection
    public int size() {
        return this.items.size();
    }

    @Override // net.minecraft.world.item.slot.SlotCollection
    public int replaceSlotItems(final ItemProvider newItems, final SlotSelector slotSelector) {
        int successCount = 0;
        for (int index = 0; index < this.items.size() && newItems.hasNext(); index++) {
            ItemStack currentItem = this.items.get(index);
            if (slotSelector.trySelectSlot(currentItem)) {
                boolean success = setItem(index, newItems.next());
                if (success) {
                    successCount++;
                }
            }
        }
        return successCount;
    }

    @Override // net.minecraft.world.item.slot.SlotCollection
    public void modifySlots(final Consumer<? super SlotAccess> consumer, final SlotSelector slotSelector) {
        for (int i = 0; i < this.items.size(); i++) {
            ItemStack currentItem = this.items.get(i);
            if (slotSelector.trySelectSlot(currentItem)) {
                int slot = i;
                consumer.accept(SlotAccess.of(() -> {
                    return this.items.get(slot);
                }, stack -> {
                    setItem(slot, stack);
                }));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean setItem(final int slot, final ItemStack itemStack) {
        this.items.set(slot, itemStack);
        return true;
    }
}
