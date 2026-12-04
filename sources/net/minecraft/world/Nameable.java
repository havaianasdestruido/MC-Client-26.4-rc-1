package net.minecraft.world;

import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/world/Nameable.class */
public interface Nameable {
    Component getName();

    default String getPlainTextName() {
        return getName().getString();
    }

    default boolean hasCustomName() {
        return getCustomName() != null;
    }

    default Component getDisplayName() {
        return getName();
    }

    default Component getCustomName() {
        return null;
    }
}
