package net.minecraft.world.entity.ai.sensing;

import java.util.Optional;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/sensing/AdultSensorAnyType.class */
public class AdultSensorAnyType extends AdultSensor {
    @Override // net.minecraft.world.entity.ai.sensing.AdultSensor
    protected void setNearestVisibleAdult(final LivingEntity body, final NearestVisibleLivingEntities visibleLivingEntities) {
        Optional<LivingEntity> adult = visibleLivingEntities.findClosest(entity -> {
            return entity.is((TagKey) EntityTypeTags.FOLLOWABLE_FRIENDLY_MOBS) && !entity.isBaby();
        });
        body.getBrain().setMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT, (Optional) adult);
    }
}
