package net.minecraft.world.level.material;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/* loaded from: client (1).jar:net/minecraft/world/level/material/FluidIds.class */
public class FluidIds {
    public static final ResourceKey<Fluid> EMPTY = create("empty");
    public static final ResourceKey<Fluid> WATER = create("water");
    public static final ResourceKey<Fluid> LAVA = create("lava");

    private static ResourceKey<Fluid> create(final String name) {
        return ResourceKey.create(Registries.FLUID, Identifier.withDefaultNamespace(name));
    }
}
