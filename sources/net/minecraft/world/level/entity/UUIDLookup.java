package net.minecraft.world.level.entity;

import java.util.UUID;
import net.minecraft.world.level.entity.UniquelyIdentifyable;

/* loaded from: client (1).jar:net/minecraft/world/level/entity/UUIDLookup.class */
public interface UUIDLookup<IdentifiedType extends UniquelyIdentifyable> {
    IdentifiedType lookup(UUID uuid);
}
