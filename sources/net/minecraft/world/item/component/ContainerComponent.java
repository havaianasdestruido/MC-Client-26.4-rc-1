package net.minecraft.world.item.component;

import java.util.stream.Stream;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ContainerComponent;
import net.minecraft.world.item.slot.SlotCollection;

/* loaded from: client (1).jar:net/minecraft/world/item/component/ContainerComponent.class */
public interface ContainerComponent<T extends ContainerComponent<T>> {

    /* loaded from: client (1).jar:net/minecraft/world/item/component/ContainerComponent$Mutable.class */
    public interface Mutable<T> extends SlotCollection {
        T toImmutable();
    }

    Stream<ItemStack> itemCopies();

    int size();

    T copyWithContents(Stream<ItemStack> newContents);

    Mutable<T> asMutable();
}
