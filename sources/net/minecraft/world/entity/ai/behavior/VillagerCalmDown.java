package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/VillagerCalmDown.class */
public class VillagerCalmDown {
    private static final int SAFE_DISTANCE_FROM_DANGER = 36;

    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create(i -> {
            return i.group(i.registered(MemoryModuleType.HURT_BY), i.registered(MemoryModuleType.HURT_BY_ENTITY), i.registered(MemoryModuleType.NEAREST_HOSTILE)).apply(i, hurtBy, hurtByEntity, nearestHostile -> {
                return level, body, timestamp -> {
                    boolean feelScared = i.tryGet(hurtBy).isPresent() || i.tryGet(nearestHostile).isPresent() || i.tryGet(hurtByEntity).filter(entity -> {
                        return entity.distanceToSqr(body) <= 36.0d;
                    }).isPresent();
                    if (!feelScared) {
                        hurtBy.erase();
                        hurtByEntity.erase();
                        body.getBrain().updateActivityFromSchedule(level.environmentAttributes(), level.getGameTime(), body.position());
                        return true;
                    }
                    return true;
                };
            });
        });
    }
}
