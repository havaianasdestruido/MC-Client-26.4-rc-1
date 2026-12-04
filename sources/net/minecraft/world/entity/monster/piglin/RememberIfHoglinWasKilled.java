package net.minecraft.world.entity.monster.piglin;

import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/piglin/RememberIfHoglinWasKilled.class */
public class RememberIfHoglinWasKilled {
    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create(i -> {
            return i.group(i.present(MemoryModuleType.ATTACK_TARGET), i.registered(MemoryModuleType.HUNTED_RECENTLY)).apply(i, attackTarget, huntedRecently -> {
                return level, body, timestamp -> {
                    LivingEntity target = (LivingEntity) i.get(attackTarget);
                    if (target.is((LivingEntity) EntityTypes.HOGLIN) && target.isDeadOrDying()) {
                        huntedRecently.setWithExpiry(true, PiglinAi.TIME_BETWEEN_HUNTS.sample(body.level().getRandom()));
                        return true;
                    }
                    return true;
                };
            });
        });
    }
}
