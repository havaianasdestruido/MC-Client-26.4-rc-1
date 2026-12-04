package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/sensing/VillagerBabiesSensor.class */
public class VillagerBabiesSensor extends Sensor<LivingEntity> {
    @Override // net.minecraft.world.entity.ai.sensing.Sensor
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.VISIBLE_VILLAGER_BABIES);
    }

    @Override // net.minecraft.world.entity.ai.sensing.Sensor
    protected void doTick(final ServerLevel level, final LivingEntity body) {
        body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.VISIBLE_VILLAGER_BABIES, (MemoryModuleType) getNearestVillagerBabies(body));
    }

    private List<LivingEntity> getNearestVillagerBabies(final LivingEntity myBody) {
        return ImmutableList.copyOf(getVisibleEntities(myBody).findAll(this::isVillagerBaby));
    }

    private boolean isVillagerBaby(final LivingEntity entity) {
        return entity.is((LivingEntity) EntityTypes.VILLAGER) && entity.isBaby();
    }

    private NearestVisibleLivingEntities getVisibleEntities(final LivingEntity myBody) {
        return (NearestVisibleLivingEntities) myBody.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).orElse(NearestVisibleLivingEntities.empty());
    }
}
