package net.minecraft.world.entity.ai.behavior;

import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.SpearAttack;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/SpearApproach.class */
public class SpearApproach extends Behavior<PathfinderMob> {
    private final double speedModifierWhenRepositioning;
    private final float approachDistanceSq;

    public SpearApproach(final double speedModifierWhenRepositioning, final float approachDistance) {
        super(Map.of(MemoryModuleType.SPEAR_STATUS, MemoryStatus.VALUE_ABSENT));
        this.speedModifierWhenRepositioning = speedModifierWhenRepositioning;
        this.approachDistanceSq = approachDistance * approachDistance;
    }

    private boolean ableToAttack(final PathfinderMob mob) {
        return getTarget(mob) != null && mob.getMainHandItem().has(DataComponents.KINETIC_WEAPON);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean checkExtraStartConditions(final ServerLevel level, final PathfinderMob body) {
        return ableToAttack(body) && !body.isUsingItem();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void start(final ServerLevel level, final PathfinderMob body, final long timestamp) {
        body.setAggressive(true);
        body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.SPEAR_STATUS, (MemoryModuleType) SpearAttack.SpearStatus.APPROACH);
        super.start(level, (ServerLevel) body, timestamp);
    }

    private LivingEntity getTarget(final PathfinderMob mob) {
        return (LivingEntity) mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean canStillUse(final ServerLevel level, final PathfinderMob body, final long timestamp) {
        return ableToAttack(body) && farEnough(body);
    }

    private boolean farEnough(final PathfinderMob mob) {
        LivingEntity target = getTarget(mob);
        double targetDistSqr = mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
        return targetDistSqr > ((double) this.approachDistanceSq);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void tick(final ServerLevel level, final PathfinderMob mob, final long timestamp) {
        LivingEntity target = getTarget(mob);
        Entity mount = mob.getRootVehicle();
        float speedModifier = 1.0f;
        if (mount instanceof Mob) {
            Mob vehicleMob = (Mob) mount;
            speedModifier = vehicleMob.chargeSpeedModifier();
        }
        mob.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.LOOK_TARGET, (MemoryModuleType) new EntityTracker(target, true));
        mob.getNavigation().moveTo(target, speedModifier * this.speedModifierWhenRepositioning);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void stop(final ServerLevel level, final PathfinderMob body, final long timestamp) {
        body.getNavigation().stop();
        body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.SPEAR_STATUS, (MemoryModuleType) SpearAttack.SpearStatus.CHARGING);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean timedOut(final long timestamp) {
        return false;
    }
}
