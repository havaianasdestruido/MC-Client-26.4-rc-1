package net.minecraft.core;

/* loaded from: client (1).jar:net/minecraft/core/HolderOwner.class */
public interface HolderOwner<T> {
    default boolean canSerialize(final HolderOwner<T> owner) {
        return owner == this;
    }
}
