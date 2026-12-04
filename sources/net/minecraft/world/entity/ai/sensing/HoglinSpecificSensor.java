package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import java.util.ArrayList;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.Piglin;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/sensing/HoglinSpecificSensor.class */
public class HoglinSpecificSensor extends Sensor<Hoglin> {
    @Override // net.minecraft.world.entity.ai.sensing.Sensor
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryModuleType.NEAREST_REPELLENT, MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLIN, MemoryModuleType.NEAREST_VISIBLE_ADULT_HOGLINS, MemoryModuleType.VISIBLE_ADULT_PIGLIN_COUNT, MemoryModuleType.VISIBLE_ADULT_HOGLIN_COUNT, new MemoryModuleType[0]);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.sensing.Sensor
    public void doTick(final ServerLevel level, final Hoglin body) {
        Brain<?> brain = body.getBrain();
        brain.setMemory(MemoryModuleType.NEAREST_REPELLENT, (Optional) findNearestRepellent(level, body));
        Optional<Piglin> adultPiglin = Optional.empty();
        int adultPiglinCount = 0;
        ArrayList arrayList = new ArrayList();
        NearestVisibleLivingEntities visibleLivingEntities = (NearestVisibleLivingEntities) brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).orElse(NearestVisibleLivingEntities.empty());
        for (LivingEntity entity : visibleLivingEntities.findAll(entity2 -> {
            return !entity2.isBaby() && ((entity2 instanceof Piglin) || (entity2 instanceof Hoglin));
        })) {
            if (entity instanceof Piglin) {
                Piglin piglin = (Piglin) entity;
                adultPiglinCount++;
                if (adultPiglin.isEmpty()) {
                    adultPiglin = Optional.of(piglin);
                }
            }
            if (entity instanceof Hoglin) {
                Hoglin hoglin = (Hoglin) entity;
                arrayList.add(hoglin);
            }
        }
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLIN, (Optional) adultPiglin);
        brain.setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.NEAREST_VISIBLE_ADULT_HOGLINS, (MemoryModuleType) arrayList);
        brain.setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.VISIBLE_ADULT_PIGLIN_COUNT, (MemoryModuleType) Integer.valueOf(adultPiglinCount));
        brain.setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.VISIBLE_ADULT_HOGLIN_COUNT, (MemoryModuleType) Integer.valueOf(arrayList.size()));
    }

    private Optional<BlockPos> findNearestRepellent(final ServerLevel level, final Hoglin body) {
        return level.findBlocksInBoxByManhattanDistance(body.blockPosition(), 8, 4).filterState(state -> {
            return state.is((TagKey) BlockTags.HOGLIN_REPELLENTS);
        }).findFirst();
    }
}
