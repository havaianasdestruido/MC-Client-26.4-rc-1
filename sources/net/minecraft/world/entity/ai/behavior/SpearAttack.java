package net.minecraft.world.entity.ai.behavior;

import java.util.Map;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.item.component.KineticWeapon;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/SpearAttack.class */
public class SpearAttack extends Behavior<PathfinderMob> {
    public static final int MIN_REPOSITION_DISTANCE = 6;
    public static final int MAX_REPOSITION_DISTANCE = 7;
    private final double speedModifierWhenCharging;
    private final double speedModifierWhenRepositioning;
    private final float targetInRangeRadiusSq;

    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/SpearAttack$SpearStatus.class */
    public enum SpearStatus {
        APPROACH,
        CHARGING,
        RETREAT
    }

    public SpearAttack(final double speedModifierWhenCharging, final double speedModifierWhenRepositioning, final float targetInRangeRadius) {
        super(Map.of(MemoryModuleType.SPEAR_STATUS, MemoryStatus.VALUE_PRESENT));
        this.speedModifierWhenCharging = speedModifierWhenCharging;
        this.speedModifierWhenRepositioning = speedModifierWhenRepositioning;
        this.targetInRangeRadiusSq = targetInRangeRadius * targetInRangeRadius;
    }

    private LivingEntity getTarget(final PathfinderMob mob) {
        return (LivingEntity) mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
    }

    private boolean ableToAttack(final PathfinderMob mob) {
        return getTarget(mob) != null && mob.getMainHandItem().has(DataComponents.KINETIC_WEAPON);
    }

    private int getKineticWeaponUseDuration(final PathfinderMob mob) {
        return ((Integer) Optional.ofNullable((KineticWeapon) mob.getMainHandItem().get(DataComponents.KINETIC_WEAPON)).map((v0) -> {
            return v0.computeDamageUseDuration();
        }).orElse(0)).intValue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean checkExtraStartConditions(final ServerLevel level, final PathfinderMob body) {
        return body.getBrain().getMemory(MemoryModuleType.SPEAR_STATUS).orElse(SpearStatus.APPROACH) == SpearStatus.CHARGING && ableToAttack(body) && !body.isUsingItem();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void start(final ServerLevel level, final PathfinderMob body, final long timestamp) {
        body.setAggressive(true);
        body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.SPEAR_ENGAGE_TIME, (MemoryModuleType) Integer.valueOf(getKineticWeaponUseDuration(body)));
        body.getBrain().eraseMemory(MemoryModuleType.SPEAR_CHARGE_POSITION);
        body.startUsingItem(InteractionHand.MAIN_HAND);
        super.start(level, (ServerLevel) body, timestamp);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean canStillUse(final ServerLevel level, final PathfinderMob body, final long timestamp) {
        return ((Integer) body.getBrain().getMemory(MemoryModuleType.SPEAR_ENGAGE_TIME).orElse(0)).intValue() > 0 && ableToAttack(body);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void tick(final ServerLevel level, final PathfinderMob mob, final long timestamp) {
        LivingEntity target = getTarget(mob);
        double targetDistSqr = mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
        Entity mount = mob.getRootVehicle();
        float speedModifier = 1.0f;
        if (mount instanceof Mob) {
            Mob vehicleMob = (Mob) mount;
            speedModifier = vehicleMob.chargeSpeedModifier();
        }
        int mountDistance = mob.isPassenger() ? 2 : 0;
        mob.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.LOOK_TARGET, (MemoryModuleType) new EntityTracker(target, true));
        mob.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.SPEAR_ENGAGE_TIME, (MemoryModuleType) Integer.valueOf(((Integer) mob.getBrain().getMemory(MemoryModuleType.SPEAR_ENGAGE_TIME).orElse(0)).intValue() - 1));
        Vec3 awayPos = (Vec3) mob.getBrain().getMemory(MemoryModuleType.SPEAR_CHARGE_POSITION).orElse(null);
        if (awayPos != null) {
            mob.getNavigation().moveTo(awayPos.x, awayPos.y, awayPos.z, speedModifier * this.speedModifierWhenRepositioning);
            if (mob.getNavigation().isDone()) {
                mob.getBrain().eraseMemory(MemoryModuleType.SPEAR_CHARGE_POSITION);
                return;
            }
            return;
        }
        mob.getNavigation().moveTo(target, speedModifier * this.speedModifierWhenCharging);
        if (targetDistSqr < this.targetInRangeRadiusSq || mob.getNavigation().isDone()) {
            double distance = Math.sqrt(targetDistSqr);
            Vec3 newAwayPos = LandRandomPos.getPosAway(mob, (6 + mountDistance) - distance, (7 + mountDistance) - distance, 7, target.position());
            mob.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.SPEAR_CHARGE_POSITION, (MemoryModuleType) newAwayPos);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void stop(final ServerLevel level, final PathfinderMob body, final long timestamp) {
        body.getNavigation().stop();
        body.stopUsingItem();
        body.getBrain().eraseMemory(MemoryModuleType.SPEAR_CHARGE_POSITION);
        body.getBrain().eraseMemory(MemoryModuleType.SPEAR_ENGAGE_TIME);
        body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.SPEAR_STATUS, (MemoryModuleType) SpearStatus.RETREAT);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean timedOut(final long timestamp) {
        return false;
    }
}
