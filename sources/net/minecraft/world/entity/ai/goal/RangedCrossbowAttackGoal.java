package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/RangedCrossbowAttackGoal.class */
public class RangedCrossbowAttackGoal<T extends Monster & RangedAttackMob & CrossbowAttackMob> extends Goal {
    public static final UniformInt PATHFINDING_DELAY_RANGE = TimeUtil.rangeOfSeconds(1, 2);
    private final T mob;
    private CrossbowState crossbowState = CrossbowState.UNCHARGED;
    private final double speedModifier;
    private final float attackRadiusSqr;
    private int seeTime;
    private int attackDelay;
    private int updatePathDelay;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/RangedCrossbowAttackGoal$CrossbowState.class */
    public enum CrossbowState {
        UNCHARGED,
        CHARGING,
        CHARGED,
        READY_TO_ATTACK
    }

    public RangedCrossbowAttackGoal(final T mob, final double speedModifier, final float attackRadius) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.attackRadiusSqr = attackRadius * attackRadius;
        setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        return isValidTarget() && isHoldingCrossbow();
    }

    private boolean isHoldingCrossbow() {
        return ((T) this.mob).isHolding(Items.CROSSBOW);
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canContinueToUse() {
        return isValidTarget() && (canUse() || !((T) this.mob).getNavigation().isDone()) && isHoldingCrossbow();
    }

    private boolean isValidTarget() {
        return ((T) this.mob).getTarget() != null && ((T) this.mob).getTarget().isAlive();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void stop() {
        super.stop();
        ((T) this.mob).setAggressive(false);
        ((T) this.mob).setTarget(null);
        this.seeTime = 0;
        if (((T) this.mob).isUsingItem()) {
            ((T) this.mob).stopUsingItem();
            this.mob.setChargingCrossbow(false);
            ((T) this.mob).getUseItem().set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
        }
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void tick() {
        LivingEntity target = ((T) this.mob).getTarget();
        if (target == null) {
            return;
        }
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
        double distanceToSqr = ((T) this.mob).distanceToSqr(target);
        boolean needsToMove = (distanceToSqr > ((double) this.attackRadiusSqr) || this.seeTime < 5) && this.attackDelay == 0;
        if (needsToMove) {
            this.updatePathDelay--;
            if (this.updatePathDelay <= 0) {
                ((T) this.mob).getNavigation().moveTo(target, canRun() ? this.speedModifier : this.speedModifier * 0.5d);
                this.updatePathDelay = PATHFINDING_DELAY_RANGE.sample(((T) this.mob).getRandom());
            }
        } else {
            this.updatePathDelay = 0;
            ((T) this.mob).getNavigation().stop();
        }
        ((T) this.mob).getLookControl().setLookAt(target, 30.0f, 30.0f);
        if (this.crossbowState == CrossbowState.UNCHARGED) {
            if (!needsToMove) {
                ((T) this.mob).startUsingItem(ProjectileUtil.getWeaponHoldingHand((T) this.mob, Items.CROSSBOW));
                this.crossbowState = CrossbowState.CHARGING;
                this.mob.setChargingCrossbow(true);
            }
        } else if (this.crossbowState == CrossbowState.CHARGING) {
            if (!((T) this.mob).isUsingItem()) {
                this.crossbowState = CrossbowState.UNCHARGED;
            }
            int pullTime = ((T) this.mob).getTicksUsingItem();
            ItemStack useItem = ((T) this.mob).getUseItem();
            if (pullTime >= CrossbowItem.getChargeDuration(useItem, (T) this.mob)) {
                ((T) this.mob).releaseUsingItem();
                this.crossbowState = CrossbowState.CHARGED;
                this.attackDelay = 20 + ((T) this.mob).getRandom().nextInt(20);
                this.mob.setChargingCrossbow(false);
            }
        } else if (this.crossbowState == CrossbowState.CHARGED) {
            this.attackDelay--;
            if (this.attackDelay == 0) {
                this.crossbowState = CrossbowState.READY_TO_ATTACK;
            }
        } else if (this.crossbowState == CrossbowState.READY_TO_ATTACK && hasLineOfSight) {
            this.mob.performRangedAttack(target, 1.0f);
            this.crossbowState = CrossbowState.UNCHARGED;
        }
    }

    private boolean canRun() {
        return this.crossbowState == CrossbowState.UNCHARGED;
    }
}
