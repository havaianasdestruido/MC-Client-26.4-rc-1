package net.minecraft.world.entity.ai.behavior.declarative;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/declarative/Trigger.class */
public interface Trigger<E extends LivingEntity> {
    boolean trigger(final ServerLevel level, final E body, final long timestamp);
}
