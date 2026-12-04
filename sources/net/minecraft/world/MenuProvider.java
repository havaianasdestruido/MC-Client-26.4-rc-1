package net.minecraft.world;

import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuConstructor;

/* loaded from: client (1).jar:net/minecraft/world/MenuProvider.class */
public interface MenuProvider extends MenuConstructor {
    Component getDisplayName();
}
