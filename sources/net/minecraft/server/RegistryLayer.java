package net.minecraft.server;

import java.util.List;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;

/* loaded from: client (1).jar:net/minecraft/server/RegistryLayer.class */
public enum RegistryLayer {
    STATIC,
    WORLD,
    DIMENSIONS,
    RELOADABLE;
    
    private static final List<RegistryLayer> VALUES = List.of((Object[]) values());
    private static final RegistryAccess.Frozen STATIC_ACCESS = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);

    public static LayeredRegistryAccess<RegistryLayer> createRegistryAccess() {
        return new LayeredRegistryAccess(VALUES).replaceFrom((LayeredRegistryAccess) STATIC, STATIC_ACCESS);
    }
}
