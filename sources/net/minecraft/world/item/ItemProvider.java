package net.minecraft.world.item;

import java.util.Collection;
import java.util.NoSuchElementException;
import java.util.function.Predicate;
import net.minecraft.world.item.ArrayItemProvider;

/* loaded from: client (1).jar:net/minecraft/world/item/ItemProvider.class */
public interface ItemProvider {
    boolean hasNext();

    void restart();

    ItemStack next() throws NoSuchElementException;

    ItemStack peek() throws NoSuchElementException;

    boolean findNext(Predicate<ItemStack> predicate);

    default boolean findNextNonEmpty() {
        return findNext(s -> {
            return !s.isEmpty();
        });
    }

    default ItemProvider orElseProvide(final ItemStack fallbackItem) {
        return new FallbackItemProvider(this, fallbackItem);
    }

    static ItemProvider of(final ItemStack... items) {
        return new ArrayItemProvider(items);
    }

    static ItemProvider of(final Collection<ItemStack> items) {
        return of((ItemStack[]) items.toArray(new ItemStack[0]));
    }

    static ItemProvider cycle(final ItemStack... items) {
        return new ArrayItemProvider.Cycled(items);
    }

    static ItemProvider cycle(final Collection<ItemStack> items) {
        return cycle((ItemStack[]) items.toArray(new ItemStack[0]));
    }

    /* loaded from: client (1).jar:net/minecraft/world/item/ItemProvider$FallbackItemProvider.class */
    public static class FallbackItemProvider implements ItemProvider {
        private final ItemProvider itemProvider;
        private final ItemStack fallbackItem;
        private boolean isUsingFallback;

        public FallbackItemProvider(final ItemProvider itemProvider, final ItemStack fallbackItem) {
            this.itemProvider = itemProvider;
            this.fallbackItem = fallbackItem;
        }

        @Override // net.minecraft.world.item.ItemProvider
        public boolean hasNext() {
            return true;
        }

        @Override // net.minecraft.world.item.ItemProvider
        public void restart() {
            this.itemProvider.restart();
            this.isUsingFallback = false;
        }

        @Override // net.minecraft.world.item.ItemProvider
        public ItemProvider orElseProvide(final ItemStack fallbackItem) {
            return this;
        }

        @Override // net.minecraft.world.item.ItemProvider
        public ItemStack peek() {
            if (!this.isUsingFallback) {
                if (this.itemProvider.hasNext()) {
                    return this.itemProvider.peek();
                }
                this.isUsingFallback = true;
            }
            return this.fallbackItem.copy();
        }

        @Override // net.minecraft.world.item.ItemProvider
        public ItemStack next() {
            if (!this.isUsingFallback) {
                if (this.itemProvider.hasNext()) {
                    return this.itemProvider.next();
                }
                this.isUsingFallback = true;
            }
            return this.fallbackItem.copy();
        }

        @Override // net.minecraft.world.item.ItemProvider
        public boolean findNext(final Predicate<ItemStack> predicate) {
            if (this.isUsingFallback) {
                return predicate.test(this.fallbackItem);
            }
            if (this.itemProvider.findNext(predicate)) {
                return true;
            }
            if (predicate.test(this.fallbackItem)) {
                this.isUsingFallback = true;
                return true;
            }
            return false;
        }
    }
}
