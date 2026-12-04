package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.schedule.Activity;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/WakeUp.class */
public class WakeUp {
    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create(i -> {
            return i.point((BehaviorBuilder.Instance) level, body, timestamp -> {
                if (body.getBrain().isActive(Activity.REST) || !body.isSleeping()) {
                    return false;
                }
                body.stopSleeping();
                return true;
            });
        });
    }
}
