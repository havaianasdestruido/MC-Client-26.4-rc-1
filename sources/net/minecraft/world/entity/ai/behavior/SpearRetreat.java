package net.minecraft.world.entity.ai.behavior;

import com.mojang.blaze3d.systems.RenderSystem;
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
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/SpearRetreat.class */
public class SpearRetreat extends Behavior<PathfinderMob> {
    public static final int MIN_COOLDOWN_DISTANCE = 9;
    public static final int MAX_COOLDOWN_DISTANCE = 11;
    public static final int MAX_FLEEING_TIME = 100;
    private final double speedModifierWhenRepositioning;

    public SpearRetreat(final double speedModifierWhenRepositioning) {
        super(Map.of(MemoryModuleType.SPEAR_STATUS, MemoryStatus.VALUE_PRESENT), 100);
        this.speedModifierWhenRepositioning = speedModifierWhenRepositioning;
    }

    private LivingEntity getTarget(final PathfinderMob mob) {
        return (LivingEntity) mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
    }

    private boolean ableToAttack(final PathfinderMob mob) {
        return getTarget(mob) != null && mob.getMainHandItem().has(DataComponents.KINETIC_WEAPON);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean checkExtraStartConditions(final ServerLevel level, final PathfinderMob body) {
        if (!ableToAttack(body) || body.isUsingItem() || body.getBrain().getMemory(MemoryModuleType.SPEAR_STATUS).orElse(SpearAttack.SpearStatus.APPROACH) != SpearAttack.SpearStatus.RETREAT) {
            return false;
        }
        LivingEntity target = getTarget(body);
        double targetDistSqr = body.distanceToSqr(target.getX(), target.getY(), target.getZ());
        int mountDistance = body.isPassenger() ? 2 : 0;
        double distance = Math.sqrt(targetDistSqr);
        Vec3 awayPos = LandRandomPos.getPosAway(body, Math.max((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, (9 + mountDistance) - distance), Math.max(1.0d, (11 + mountDistance) - distance), 7, target.position());
        if (awayPos == null) {
            return false;
        }
        body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.SPEAR_FLEEING_POSITION, (MemoryModuleType) awayPos);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void start(final ServerLevel level, final PathfinderMob body, final long timestamp) {
        body.setAggressive(true);
        body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.SPEAR_FLEEING_TIME, (MemoryModuleType) 0);
        super.start(level, (ServerLevel) body, timestamp);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean canStillUse(final ServerLevel level, final PathfinderMob body, final long timestamp) {
        return ((Integer) body.getBrain().getMemory(MemoryModuleType.SPEAR_FLEEING_TIME).orElse(100)).intValue() < 100 && body.getBrain().getMemory(MemoryModuleType.SPEAR_FLEEING_POSITION).isPresent() && !body.getNavigation().isDone() && ableToAttack(body);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void tick(final ServerLevel level, final PathfinderMob mob, final long timestamp) {
        float f;
        LivingEntity target = getTarget(mob);
        Entity mount = mob.getRootVehicle();
        if (mount instanceof Mob) {
            Mob vehicleMob = (Mob) mount;
            f = vehicleMob.chargeSpeedModifier();
        } else {
            f = 1.0f;
        }
        float speedModifier = f;
        mob.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.LOOK_TARGET, (MemoryModuleType) new EntityTracker(target, true));
        mob.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.SPEAR_FLEEING_TIME, (MemoryModuleType) Integer.valueOf(((Integer) mob.getBrain().getMemory(MemoryModuleType.SPEAR_FLEEING_TIME).orElse(0)).intValue() + 1));
        mob.getBrain().getMemory(MemoryModuleType.SPEAR_FLEEING_POSITION).ifPresent(fleePos -> {
            mob.getNavigation().moveTo(fleePos.x, fleePos.y, fleePos.z, speedModifier * this.speedModifierWhenRepositioning);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void stop(final ServerLevel level, final PathfinderMob body, final long timestamp) {
        body.getNavigation().stop();
        body.setAggressive(false);
        body.stopUsingItem();
        body.getBrain().eraseMemory(MemoryModuleType.SPEAR_FLEEING_TIME);
        body.getBrain().eraseMemory(MemoryModuleType.SPEAR_FLEEING_POSITION);
        body.getBrain().eraseMemory(MemoryModuleType.SPEAR_STATUS);
    }
}
