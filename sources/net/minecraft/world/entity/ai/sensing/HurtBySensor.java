package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/sensing/HurtBySensor.class */
public class HurtBySensor extends Sensor<LivingEntity> {
    @Override // net.minecraft.world.entity.ai.sensing.Sensor
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.HURT_BY, MemoryModuleType.HURT_BY_ENTITY);
    }

    @Override // net.minecraft.world.entity.ai.sensing.Sensor
    protected void doTick(final ServerLevel level, final LivingEntity body) {
        Brain<?> brain = body.getBrain();
        DamageSource damageSource = body.getLastDamageSource();
        if (damageSource != null) {
            brain.setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.HURT_BY, (MemoryModuleType) body.getLastDamageSource());
            Entity entitySource = damageSource.getEntity();
            if (entitySource instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) entitySource;
                brain.setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.HURT_BY_ENTITY, (MemoryModuleType) livingEntity);
            }
        } else {
            brain.eraseMemory(MemoryModuleType.HURT_BY);
        }
        brain.getMemory(MemoryModuleType.HURT_BY_ENTITY).ifPresent(hurtByEntity -> {
            if (!hurtByEntity.isAlive() || hurtByEntity.level() != level) {
                brain.eraseMemory(MemoryModuleType.HURT_BY_ENTITY);
            }
        });
    }
}
