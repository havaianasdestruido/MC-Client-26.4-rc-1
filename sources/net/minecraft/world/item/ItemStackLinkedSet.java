package net.minecraft.world.item;

import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenCustomHashSet;
import java.util.Set;

/* loaded from: client (1).jar:net/minecraft/world/item/ItemStackLinkedSet.class */
public class ItemStackLinkedSet {
    private static final Hash.Strategy<? super ItemStack> TYPE_AND_TAG = new Hash.Strategy<ItemStack>() { // from class: net.minecraft.world.item.ItemStackLinkedSet.1
        public int hashCode(final ItemStack item) {
            return ItemStack.hashItemAndComponents(item);
        }

        public boolean equals(final ItemStack a, final ItemStack b) {
            return a == b || (a != null && b != null && a.isEmpty() == b.isEmpty() && ItemStack.isSameItemSameComponents(a, b));
        }
    };

    public static Set<ItemStack> createTypeAndComponentsSet() {
        return new ObjectLinkedOpenCustomHashSet(TYPE_AND_TAG);
    }
}
