package net.minecraft.data.worldgen;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;

/* loaded from: client (1).jar:net/minecraft/data/worldgen/BootstrapContext.class */
public interface BootstrapContext<T> extends BootstrapContextAccess {
    Holder.Reference<T> register(ResourceKey<T> key, T value);
}
