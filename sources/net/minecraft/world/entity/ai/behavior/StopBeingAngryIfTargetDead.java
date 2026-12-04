package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.gamerules.GameRules;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/StopBeingAngryIfTargetDead.class */
public class StopBeingAngryIfTargetDead {
    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create(i -> {
            return i.group(i.present(MemoryModuleType.ANGRY_AT)).apply(i, angryAt -> {
                return level, body, timestamp -> {
                    Optional.ofNullable(level.getEntity((UUID) i.get(angryAt))).map(entity -> {
                        if (entity instanceof LivingEntity) {
                            LivingEntity livingEntity = (LivingEntity) entity;
                            return livingEntity;
                        }
                        return null;
                    }).filter((v0) -> {
                        return v0.isDeadOrDying();
                    }).filter(angerTarget -> {
                        return !angerTarget.is((LivingEntity) EntityTypes.PLAYER) || ((Boolean) level.getGameRules().get(GameRules.FORGIVE_DEAD_PLAYERS)).booleanValue();
                    }).ifPresent(angerTarget2 -> {
                        angryAt.erase();
                    });
                    return true;
                };
            });
        });
    }
}
