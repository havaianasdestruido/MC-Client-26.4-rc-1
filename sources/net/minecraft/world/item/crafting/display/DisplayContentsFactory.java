package net.minecraft.world.item.crafting.display;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/display/DisplayContentsFactory.class */
public interface DisplayContentsFactory<T> {

    /* loaded from: client (1).jar:net/minecraft/world/item/crafting/display/DisplayContentsFactory$ForRemainders.class */
    public interface ForRemainders<T> extends DisplayContentsFactory<T> {
        T addRemainder(T entry, List<T> remainders);
    }

    /* loaded from: client (1).jar:net/minecraft/world/item/crafting/display/DisplayContentsFactory$ForStacks.class */
    public interface ForStacks<T> extends DisplayContentsFactory<T> {
        T forStack(ItemStack stack);

        default T forStack(final Holder<Item> item) {
            return forStack(new ItemStack(item));
        }

        default T forStack(final Item item) {
            return forStack(new ItemStack(item));
        }
    }
}
