package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/SitWhenOrderedToGoal.class */
public class SitWhenOrderedToGoal extends Goal {
    private final TamableAnimal mob;

    public SitWhenOrderedToGoal(final TamableAnimal mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Goal.Flag.JUMP, Goal.Flag.MOVE));
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canContinueToUse() {
        return this.mob.isOrderedToSit();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        boolean orderedToSit = this.mob.isOrderedToSit();
        if ((!orderedToSit && !this.mob.isTame()) || this.mob.isInWater() || !this.mob.onGround()) {
            return false;
        }
        LivingEntity owner = this.mob.getOwner();
        if (owner == null || owner.level() != this.mob.level()) {
            return true;
        }
        if (this.mob.distanceToSqr(owner) < 144.0d && owner.getLastHurtByMob() != null) {
            return false;
        }
        return orderedToSit;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        this.mob.getNavigation().stop();
        this.mob.setInSittingPose(true);
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void stop() {
        this.mob.setInSittingPose(false);
    }
}
