package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/sensing/VillagerHostilesSensor.class */
public class VillagerHostilesSensor extends NearestVisibleLivingEntitySensor {
    private static final ImmutableMap<EntityType<?>, Float> ACCEPTABLE_DISTANCE_FROM_HOSTILES = ImmutableMap.builder().put(EntityTypes.DROWNED, Float.valueOf(8.0f)).put(EntityTypes.EVOKER, Float.valueOf(12.0f)).put(EntityTypes.FROSTBITE, Float.valueOf(8.0f)).put(EntityTypes.HUSK, Float.valueOf(8.0f)).put(EntityTypes.ILLUSIONER, Float.valueOf(12.0f)).put(EntityTypes.PILLAGER, Float.valueOf(15.0f)).put(EntityTypes.RAVAGER, Float.valueOf(12.0f)).put(EntityTypes.VEX, Float.valueOf(8.0f)).put(EntityTypes.VINDICATOR, Float.valueOf(10.0f)).put(EntityTypes.ZOGLIN, Float.valueOf(10.0f)).put(EntityTypes.ZOMBIE, Float.valueOf(8.0f)).put(EntityTypes.ZOMBIE_VILLAGER, Float.valueOf(8.0f)).build();

    @Override // net.minecraft.world.entity.ai.sensing.NearestVisibleLivingEntitySensor
    protected boolean isMatchingEntity(final ServerLevel level, final LivingEntity body, final LivingEntity mob) {
        return isHostile(mob) && isClose(body, mob);
    }

    private boolean isClose(final LivingEntity body, final LivingEntity mob) {
        float distThreshold = ((Float) ACCEPTABLE_DISTANCE_FROM_HOSTILES.get(mob.getType())).floatValue();
        return mob.distanceToSqr(body) <= ((double) (distThreshold * distThreshold));
    }

    @Override // net.minecraft.world.entity.ai.sensing.NearestVisibleLivingEntitySensor
    protected MemoryModuleType<LivingEntity> getMemoryToSet() {
        return MemoryModuleType.NEAREST_HOSTILE;
    }

    private boolean isHostile(final LivingEntity entity) {
        return ACCEPTABLE_DISTANCE_FROM_HOSTILES.containsKey(entity.getType());
    }
}
