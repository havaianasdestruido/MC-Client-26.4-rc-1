package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/sensing/AxolotlAttackablesSensor.class */
public class AxolotlAttackablesSensor extends NearestVisibleLivingEntitySensor {
    public static final float TARGET_DETECTION_DISTANCE = 8.0f;

    @Override // net.minecraft.world.entity.ai.sensing.NearestVisibleLivingEntitySensor
    protected boolean isMatchingEntity(final ServerLevel level, final LivingEntity body, final LivingEntity mob) {
        return isClose(body, mob) && mob.isInWater() && (isHostileTarget(mob) || isHuntTarget(body, mob)) && Sensor.isEntityAttackable(level, body, mob);
    }

    private boolean isHuntTarget(final LivingEntity body, final LivingEntity mob) {
        return !body.getBrain().hasMemoryValue(MemoryModuleType.HAS_HUNTING_COOLDOWN) && mob.is((TagKey) EntityTypeTags.AXOLOTL_HUNT_TARGETS);
    }

    private boolean isHostileTarget(final LivingEntity mob) {
        return mob.is((TagKey) EntityTypeTags.AXOLOTL_ALWAYS_HOSTILES);
    }

    private boolean isClose(final LivingEntity body, final LivingEntity mob) {
        return mob.distanceToSqr(body) <= 64.0d;
    }

    @Override // net.minecraft.world.entity.ai.sensing.NearestVisibleLivingEntitySensor
    protected MemoryModuleType<LivingEntity> getMemoryToSet() {
        return MemoryModuleType.NEAREST_ATTACKABLE;
    }

    @Override // net.minecraft.world.entity.ai.sensing.NearestVisibleLivingEntitySensor, net.minecraft.world.entity.ai.sensing.Sensor
    public Set<MemoryModuleType<?>> requires() {
        return Sets.union(super.requires(), Set.of(MemoryModuleType.HAS_HUNTING_COOLDOWN));
    }
}
