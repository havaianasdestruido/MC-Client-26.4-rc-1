package net.minecraft.world.waypoints;

import net.minecraft.world.entity.Entity;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/world/waypoints/PartialTickSupplier.class */
public interface PartialTickSupplier {
    float apply(Entity entity);
}
