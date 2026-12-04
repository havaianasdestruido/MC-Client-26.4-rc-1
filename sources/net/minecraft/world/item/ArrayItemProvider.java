package net.minecraft.world.item;

import java.util.NoSuchElementException;
import java.util.function.Predicate;

/* loaded from: client (1).jar:net/minecraft/world/item/ArrayItemProvider.class */
public class ArrayItemProvider implements ItemProvider {
    protected final ItemStack[] items;
    protected int position;
    private ItemStack peekedItem;

    public ArrayItemProvider(final ItemStack[] items) {
        this.items = items;
    }

    @Override // net.minecraft.world.item.ItemProvider
    public boolean hasNext() {
        return this.position < this.items.length;
    }

    @Override // net.minecraft.world.item.ItemProvider
    public void restart() {
        setPosition(0);
    }

    @Override // net.minecraft.world.item.ItemProvider
    public final ItemStack next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        ItemStack next = this.peekedItem != null ? this.peekedItem : computeNextItem();
        this.peekedItem = null;
        this.position++;
        return next;
    }

    @Override // net.minecraft.world.item.ItemProvider
    public final ItemStack peek() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        if (this.peekedItem == null) {
            this.peekedItem = computeNextItem();
        }
        return this.peekedItem;
    }

    protected ItemStack computeNextItem() {
        return this.items[this.position].copy();
    }

    @Override // net.minecraft.world.item.ItemProvider
    public boolean findNext(final Predicate<ItemStack> predicate) {
        for (int i = this.position; i < this.items.length; i++) {
            if (predicate.test(this.items[i])) {
                setPosition(i);
                return true;
            }
        }
        return false;
    }

    protected void setPosition(final int newPosition) {
        if (this.position != newPosition) {
            this.position = newPosition;
            this.peekedItem = null;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/item/ArrayItemProvider$Cycled.class */
    public static class Cycled extends ArrayItemProvider {
        public Cycled(final ItemStack[] items) {
            super(items);
        }

        @Override // net.minecraft.world.item.ArrayItemProvider, net.minecraft.world.item.ItemProvider
        public boolean hasNext() {
            return this.items.length > 0;
        }

        @Override // net.minecraft.world.item.ArrayItemProvider
        protected ItemStack computeNextItem() {
            return this.items[this.position % this.items.length].copy();
        }

        @Override // net.minecraft.world.item.ArrayItemProvider, net.minecraft.world.item.ItemProvider
        public boolean findNext(final Predicate<ItemStack> predicate) {
            for (int offset = 0; offset < this.items.length; offset++) {
                int index = (this.position + offset) % this.items.length;
                if (predicate.test(this.items[index])) {
                    setPosition(this.position + offset);
                    return true;
                }
            }
            return false;
        }
    }
}
