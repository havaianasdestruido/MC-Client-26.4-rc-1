package net.minecraft.core.registries;

import java.util.Set;
import net.minecraft.core.Registry;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;

/* loaded from: client (1).jar:net/minecraft/core/registries/MultiRegistryBootstrap.class */
public interface MultiRegistryBootstrap {

    /* loaded from: client (1).jar:net/minecraft/core/registries/MultiRegistryBootstrap$BootstrapGetter.class */
    public interface BootstrapGetter {
        <T> BootstrapContext<T> get(ResourceKey<? extends Registry<T>> key);
    }

    Set<ResourceKey<? extends Registry<?>>> requestedRegistries();

    void run(BootstrapGetter registries);
}
