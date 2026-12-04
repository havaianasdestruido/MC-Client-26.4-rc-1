package net.minecraft.core.registries;

import net.minecraft.data.worldgen.BootstrapContext;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/core/registries/SingleRegistryBootstrap.class */
public interface SingleRegistryBootstrap<T> {
    void run(BootstrapContext<T> registry);
}
