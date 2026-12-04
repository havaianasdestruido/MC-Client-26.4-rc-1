package net.minecraft.world.item.equipment;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.world.entity.EntityType;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/world/item/equipment/AllowedEntitiesProvider.class */
public interface AllowedEntitiesProvider {
    HolderSet<EntityType<?>> get(HolderGetter<EntityType<?>> entityGetter);
}
