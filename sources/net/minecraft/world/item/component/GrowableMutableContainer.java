package net.minecraft.world.item.component;

import java.util.List;
import net.minecraft.world.item.ItemProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.slot.SlotSelector;

/* loaded from: client (1).jar:net/minecraft/world/item/component/GrowableMutableContainer.class */
public abstract class GrowableMutableContainer<T> extends SimpleMutableContainer<T> {
    public abstract boolean canInsertNewSlots();

    public GrowableMutableContainer(final List<ItemStack> items) {
        super(items);
    }

    @Override // net.minecraft.world.item.component.SimpleMutableContainer, net.minecraft.world.item.slot.SlotCollection
    public int replaceSlotItems(final ItemProvider newItems, final SlotSelector slotSelector) {
        int successCount = super.replaceSlotItems(newItems, slotSelector);
        while (newItems.hasNext() && canInsertNewSlots() && slotSelector.trySelectSlot(ItemStack.EMPTY) && addSlotWithItem(newItems)) {
            successCount++;
        }
        return successCount;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean addSlotWithItem(final ItemProvider newItems) {
        this.items.add(newItems.next());
        return true;
    }
}
