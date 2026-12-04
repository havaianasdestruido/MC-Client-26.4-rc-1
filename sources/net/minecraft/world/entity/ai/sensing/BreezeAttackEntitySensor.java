package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Iterables;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.breeze.Breeze;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/sensing/BreezeAttackEntitySensor.class */
public class BreezeAttackEntitySensor extends NearestLivingEntitySensor<Breeze> {
    @Override // net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor, net.minecraft.world.entity.ai.sensing.Sensor
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.copyOf(Iterables.concat(super.requires(), List.of(MemoryModuleType.NEAREST_ATTACKABLE)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor, net.minecraft.world.entity.ai.sensing.Sensor
    public void doTick(final ServerLevel level, final Breeze breeze) {
        super.doTick(level, (ServerLevel) breeze);
        breeze.getBrain().getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES).stream().flatMap((v0) -> {
            return v0.stream();
        }).filter(EntitySelector.NO_CREATIVE_OR_SPECTATOR).filter(entity -> {
            return Sensor.isEntityAttackable(level, breeze, entity);
        }).findFirst().ifPresentOrElse(entity2 -> {
            breeze.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.NEAREST_ATTACKABLE, (MemoryModuleType) entity2);
        }, () -> {
            breeze.getBrain().eraseMemory(MemoryModuleType.NEAREST_ATTACKABLE);
        });
    }
}
