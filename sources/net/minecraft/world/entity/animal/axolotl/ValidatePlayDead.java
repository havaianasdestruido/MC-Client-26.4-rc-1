package net.minecraft.world.entity.animal.axolotl;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/axolotl/ValidatePlayDead.class */
public class ValidatePlayDead {
    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create(i -> {
            return i.group(i.present(MemoryModuleType.PLAY_DEAD_TICKS), i.registered(MemoryModuleType.HURT_BY_ENTITY)).apply(i, playDeadTicks, hurtBy -> {
                return level, body, timestamp -> {
                    int ticks = ((Integer) i.get(playDeadTicks)).intValue();
                    if (ticks <= 0) {
                        playDeadTicks.erase();
                        hurtBy.erase();
                        body.getBrain().useDefaultActivity();
                        return true;
                    }
                    playDeadTicks.set(Integer.valueOf(ticks - 1));
                    return true;
                };
            });
        });
    }
}
