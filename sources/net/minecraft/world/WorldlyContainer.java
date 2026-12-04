package net.minecraft.world;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/WorldlyContainer.class */
public interface WorldlyContainer extends Container {
    int[] getSlotsForFace(Direction direction);

    boolean canPlaceItemThroughFace(int slot, ItemStack itemStack, Direction direction);

    boolean canTakeItemThroughFace(int slot, ItemStack itemStack, Direction direction);
}
