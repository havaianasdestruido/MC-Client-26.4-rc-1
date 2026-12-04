package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Items;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/RangedBowAttackGoal.class */
public class RangedBowAttackGoal<T extends Monster & RangedAttackMob> extends Goal {
    private final T mob;
    private final double speedModifier;
    private int attackIntervalMin;
    private final float attackRadiusSqr;
    private int seeTime;
    private boolean strafingClockwise;
    private boolean strafingBackwards;
    private int attackTime = -1;
    private int strafingTime = -1;

    public RangedBowAttackGoal(final T mob, final double speedModifier, final int attackIntervalMin, final float attackRadius) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.attackIntervalMin = attackIntervalMin;
        this.attackRadiusSqr = attackRadius * attackRadius;
        setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    public void setMinAttackInterval(final int ticks) {
        this.attackIntervalMin = ticks;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        if (((T) this.mob).getTarget() == null) {
            return false;
        }
        return isHoldingBow();
    }

    protected boolean isHoldingBow() {
        return ((T) this.mob).isHolding(Items.BOW);
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canContinueToUse() {
        return (canUse() || !((T) this.mob).getNavigation().isDone()) && isHoldingBow();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        super.start();
        ((T) this.mob).setAggressive(true);
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void stop() {
        super.stop();
        ((T) this.mob).setAggressive(false);
        this.seeTime = 0;
        this.attackTime = -1;
        ((T) this.mob).stopUsingItem();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void tick() {
        int pullTime;
        LivingEntity target = ((T) this.mob).getTarget();
        if (target == null) {
            return;
        }
        double targetDistSqr = ((T) this.mob).distanceToSqr(target.getX(), target.getY(), target.getZ());
        boolean hasLineOfSight = ((T) this.mob).getSensing().hasLineOfSight(target);
        boolean hadLineOfSight = this.seeTime > 0;
        if (hasLineOfSight != hadLineOfSight) {
            this.seeTime = 0;
        }
        if (hasLineOfSight) {
            this.seeTime++;
        } else {
            this.seeTime--;
        }
        if (targetDistSqr > this.attackRadiusSqr || this.seeTime < 20) {
            ((T) this.mob).getNavigation().moveTo(target, this.speedModifier);
            this.strafingTime = -1;
        } else {
            ((T) this.mob).getNavigation().stop();
            this.strafingTime++;
        }
        if (this.strafingTime >= 20) {
            if (((T) this.mob).getRandom().nextFloat() < 0.3d) {
                this.strafingClockwise = !this.strafingClockwise;
            }
            if (((T) this.mob).getRandom().nextFloat() < 0.3d) {
                this.strafingBackwards = !this.strafingBackwards;
            }
            this.strafingTime = 0;
        }
        if (this.strafingTime > -1) {
            if (targetDistSqr > this.attackRadiusSqr * 0.75f) {
                this.strafingBackwards = false;
            } else if (targetDistSqr < this.attackRadiusSqr * 0.25f) {
                this.strafingBackwards = true;
            }
            ((T) this.mob).getMoveControl().strafe(this.strafingBackwards ? -0.5f : 0.5f, this.strafingClockwise ? 0.5f : -0.5f);
            Entity controlledVehicle = ((T) this.mob).getControlledVehicle();
            if (controlledVehicle instanceof Mob) {
                Mob vehicle = (Mob) controlledVehicle;
                vehicle.lookAt(target, 30.0f, 30.0f);
            }
            ((T) this.mob).lookAt(target, 30.0f, 30.0f);
        } else {
            ((T) this.mob).getLookControl().setLookAt(target, 30.0f, 30.0f);
        }
        if (((T) this.mob).isUsingItem()) {
            if (!hasLineOfSight && this.seeTime < -60) {
                ((T) this.mob).stopUsingItem();
                return;
            } else if (hasLineOfSight && (pullTime = ((T) this.mob).getTicksUsingItem()) >= 20) {
                ((T) this.mob).stopUsingItem();
                this.mob.performRangedAttack(target, BowItem.getPowerForTime(pullTime));
                this.attackTime = this.attackIntervalMin;
                return;
            } else {
                return;
            }
        }
        int i = this.attackTime - 1;
        this.attackTime = i;
        if (i <= 0 && this.seeTime >= -60) {
            ((T) this.mob).startUsingItem(ProjectileUtil.getWeaponHoldingHand((T) this.mob, Items.BOW));
        }
    }
}
