package net.minecraft.world.entity.ai.sensing;

import java.util.Optional;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/sensing/NearestVisibleLivingEntitySensor.class */
public abstract class NearestVisibleLivingEntitySensor extends Sensor<LivingEntity> {
    protected abstract boolean isMatchingEntity(final ServerLevel level, LivingEntity body, LivingEntity mob);

    protected abstract MemoryModuleType<LivingEntity> getMemoryToSet();

    @Override // net.minecraft.world.entity.ai.sensing.Sensor
    public Set<MemoryModuleType<?>> requires() {
        return Set.of(getMemoryToSet(), MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
    }

    @Override // net.minecraft.world.entity.ai.sensing.Sensor
    protected void doTick(final ServerLevel level, final LivingEntity body) {
        body.getBrain().setMemory((MemoryModuleType) getMemoryToSet(), (Optional) getNearestEntity(level, body));
    }

    private Optional<LivingEntity> getNearestEntity(final ServerLevel level, final LivingEntity body) {
        return getVisibleEntities(body).flatMap(livingEntities -> {
            return livingEntities.findClosest(mob -> {
                return isMatchingEntity(level, body, mob);
            });
        });
    }

    protected Optional<NearestVisibleLivingEntities> getVisibleEntities(final LivingEntity body) {
        return body.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
    }
}
