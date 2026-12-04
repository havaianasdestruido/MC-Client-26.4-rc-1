package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/sensing/PiglinBruteSpecificSensor.class */
public class PiglinBruteSpecificSensor extends Sensor<LivingEntity> {
    @Override // net.minecraft.world.entity.ai.sensing.Sensor
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryModuleType.NEAREST_VISIBLE_NEMESIS, MemoryModuleType.NEARBY_ADULT_PIGLINS);
    }

    @Override // net.minecraft.world.entity.ai.sensing.Sensor
    protected void doTick(final ServerLevel level, final LivingEntity body) {
        Brain<?> brain = body.getBrain();
        NearestVisibleLivingEntities visibleLivingEntities = (NearestVisibleLivingEntities) brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).orElse(NearestVisibleLivingEntities.empty());
        Optional<LivingEntity> findClosest = visibleLivingEntities.findClosest(entity -> {
            return (entity instanceof WitherSkeleton) || (entity instanceof WitherBoss);
        });
        Objects.requireNonNull(Mob.class);
        Optional map = findClosest.map((v1) -> {
            return r1.cast(v1);
        });
        List<AbstractPiglin> adultPiglins = PiglinAi.findNearbyAdultPiglins(brain);
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_NEMESIS, map);
        brain.setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.NEARBY_ADULT_PIGLINS, (MemoryModuleType) adultPiglins);
    }
}
