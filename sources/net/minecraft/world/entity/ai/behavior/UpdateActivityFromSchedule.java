package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/UpdateActivityFromSchedule.class */
public class UpdateActivityFromSchedule {
    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create(i -> {
            return i.point((BehaviorBuilder.Instance) level, body, timestamp -> {
                body.getBrain().updateActivityFromSchedule(level.environmentAttributes(), level.getGameTime(), body.position());
                return true;
            });
        });
    }
}
