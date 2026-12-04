package net.minecraft.world.inventory;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/world/inventory/MenuConstructor.class */
public interface MenuConstructor {
    AbstractContainerMenu createMenu(int containerId, Inventory inventory, final Player player);
}
