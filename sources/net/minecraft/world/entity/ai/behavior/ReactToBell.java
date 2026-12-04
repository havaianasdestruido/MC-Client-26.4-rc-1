package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.schedule.Activity;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/ReactToBell.class */
public class ReactToBell {
    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create(i -> {
            return i.group(i.present(MemoryModuleType.HEARD_BELL_TIME)).apply(i, heartTime -> {
                return level, body, timestamp -> {
                    Raid nearbyRaid = level.getRaidAt(body.blockPosition());
                    if (nearbyRaid == null) {
                        body.getBrain().setActiveActivityIfPossible(Activity.HIDE);
                        return true;
                    }
                    return true;
                };
            });
        });
    }
}
