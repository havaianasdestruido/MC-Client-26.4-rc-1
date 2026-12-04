package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/sensing/IsInWaterSensor.class */
public class IsInWaterSensor extends Sensor<LivingEntity> {
    @Override // net.minecraft.world.entity.ai.sensing.Sensor
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.IS_IN_WATER);
    }

    @Override // net.minecraft.world.entity.ai.sensing.Sensor
    protected void doTick(final ServerLevel level, final LivingEntity body) {
        if (body.isInWater()) {
            body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.IS_IN_WATER, (MemoryModuleType) Unit.INSTANCE);
        } else {
            body.getBrain().eraseMemory(MemoryModuleType.IS_IN_WATER);
        }
    }
}
