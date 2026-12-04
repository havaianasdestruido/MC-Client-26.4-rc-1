package net.minecraft.advancements.predicates.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/advancements/predicates/entity/EntitySubPredicate.class */
public interface EntitySubPredicate {
    public static final EntitySubPredicate ALWAYS_TRUE = entity, serverLevel, vec3 -> {
        return true;
    };

    boolean matches(Entity entity, ServerLevel level, Vec3 position);

    default EntitySubPredicate and(final EntitySubPredicate other) {
        return entity, level, position -> {
            return matches(entity, level, position) && other.matches(entity, level, position);
        };
    }
}
