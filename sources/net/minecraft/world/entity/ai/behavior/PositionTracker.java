package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/PositionTracker.class */
public interface PositionTracker {
    Vec3 currentPosition();

    BlockPos currentBlockPosition();

    boolean isVisibleBy(final LivingEntity body);
}
