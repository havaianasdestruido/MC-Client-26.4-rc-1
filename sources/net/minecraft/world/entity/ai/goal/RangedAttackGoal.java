package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import java.util.function.IntSupplier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.RangedAttackMob;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/RangedAttackGoal.class */
public class RangedAttackGoal extends Goal {
    private final Mob mob;
    private final RangedAttackMob rangedAttackMob;
    private LivingEntity target;
    private int attackTime;
    private final double speedModifier;
    private int seeTime;
    private final IntSupplier attackIntervalMin;
    private final IntSupplier attackIntervalMax;
    private final float attackRadius;
    private final float attackRadiusSqr;

    public RangedAttackGoal(final RangedAttackMob mob, final double speedModifier, final int attackInterval, final float attackRadius) {
        this(mob, speedModifier, () -> {
            return attackInterval;
        }, () -> {
            return attackInterval;
        }, attackRadius);
    }

    public RangedAttackGoal(final RangedAttackMob mob, final double speedModifier, final IntSupplier attackInterval, final float attackRadius) {
        this(mob, speedModifier, attackInterval, attackInterval, attackRadius);
    }

    public RangedAttackGoal(final RangedAttackMob mob, final double speedModifier, final IntSupplier attackIntervalMin, final IntSupplier attackIntervalMax, final float attackRadius) {
        this.attackTime = -1;
        if (!(mob instanceof LivingEntity)) {
            throw new IllegalArgumentException("ArrowAttackGoal requires Mob implements RangedAttackMob");
        }
        this.rangedAttackMob = mob;
        this.mob = (Mob) mob;
        this.speedModifier = speedModifier;
        this.attackIntervalMin = attackIntervalMin;
        this.attackIntervalMax = attackIntervalMax;
        this.attackRadius = attackRadius;
        this.attackRadiusSqr = attackRadius * attackRadius;
        setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        LivingEntity bestTarget = this.mob.getTarget();
        if (bestTarget == null || !bestTarget.isAlive()) {
            return false;
        }
        this.target = bestTarget;
        return true;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canContinueToUse() {
        return canUse() || (this.target.isAlive() && !this.mob.getNavigation().isDone());
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void stop() {
        this.target = null;
        this.seeTime = 0;
        this.attackTime = -1;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void tick() {
        double targetDistSqr = this.mob.distanceToSqr(this.target.getX(), this.target.getY(), this.target.getZ());
        boolean hasLineOfSight = this.mob.getSensing().hasLineOfSight(this.target);
        if (hasLineOfSight) {
            this.seeTime++;
        } else {
            this.seeTime = 0;
        }
        if (targetDistSqr > this.attackRadiusSqr || this.seeTime < 5 || !stopWhenInRange()) {
            this.mob.getNavigation().moveTo(this.target, this.speedModifier);
        } else {
            this.mob.getNavigation().stop();
        }
        this.mob.getLookControl().setLookAt(this.target, 30.0f, 30.0f);
        int i = this.attackTime - 1;
        this.attackTime = i;
        if (i != 0) {
            if (this.attackTime < 0) {
                this.attackTime = Mth.floor(Mth.lerp(Math.sqrt(targetDistSqr) / this.attackRadius, this.attackIntervalMin.getAsInt(), this.attackIntervalMax.getAsInt()));
            }
        } else if (!hasLineOfSight) {
        } else {
            float dist = ((float) Math.sqrt(targetDistSqr)) / this.attackRadius;
            float power = Math.clamp(dist, 0.1f, 1.0f);
            this.rangedAttackMob.performRangedAttack(this.target, power);
            this.attackTime = Mth.floor((dist * (this.attackIntervalMax.getAsInt() - this.attackIntervalMin.getAsInt())) + this.attackIntervalMin.getAsInt());
        }
    }

    protected boolean stopWhenInRange() {
        return true;
    }
}
