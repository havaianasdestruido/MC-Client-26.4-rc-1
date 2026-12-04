package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/OcelotAttackGoal.class */
public class OcelotAttackGoal extends Goal {
    private final Mob mob;
    private LivingEntity target;
    private int attackTime;

    public OcelotAttackGoal(final Mob mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        LivingEntity bestTarget = this.mob.getTarget();
        if (bestTarget == null) {
            return false;
        }
        this.target = bestTarget;
        return true;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canContinueToUse() {
        if (this.target.isAlive() && this.mob.distanceToSqr(this.target) <= 225.0d) {
            return !this.mob.getNavigation().isDone() || canUse();
        }
        return false;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void stop() {
        this.target = null;
        this.mob.getNavigation().stop();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void tick() {
        this.mob.getLookControl().setLookAt(this.target, 30.0f, 30.0f);
        double meleeRadiusSqr = this.mob.getBbWidth() * 2.0f * this.mob.getBbWidth() * 2.0f;
        double distSqr = this.mob.distanceToSqr(this.target.getX(), this.target.getY(), this.target.getZ());
        double speedModifier = 0.8d;
        if (distSqr > meleeRadiusSqr && distSqr < 16.0d) {
            speedModifier = 1.33d;
        } else if (distSqr < 225.0d) {
            speedModifier = 0.6d;
        }
        this.mob.getNavigation().moveTo(this.target, speedModifier);
        this.attackTime = Math.max(this.attackTime - 1, 0);
        if (distSqr > meleeRadiusSqr || this.attackTime > 0) {
            return;
        }
        this.attackTime = 20;
        this.mob.doHurtTarget(getServerLevel(this.mob), this.target);
    }
}
