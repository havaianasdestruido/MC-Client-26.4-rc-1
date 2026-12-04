package net.minecraft.world.entity.ai.goal;

import java.util.List;
import net.minecraft.world.entity.animal.Animal;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/FollowParentGoal.class */
public class FollowParentGoal extends Goal {
    public static final int HORIZONTAL_SCAN_RANGE = 8;
    public static final int VERTICAL_SCAN_RANGE = 4;
    public static final int DONT_FOLLOW_IF_CLOSER_THAN = 3;
    private final Animal animal;
    private Animal parent;
    private final double speedModifier;
    private int timeToRecalcPath;

    public FollowParentGoal(final Animal animal, final double speedModifier) {
        this.animal = animal;
        this.speedModifier = speedModifier;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        if (this.animal.getAge() >= 0) {
            return false;
        }
        List<? extends Animal> parents = this.animal.level().getEntitiesOfClass(this.animal.getClass(), this.animal.getBoundingBox().inflate(8.0d, 4.0d, 8.0d));
        Animal closest = null;
        double closestDistSqr = Double.MAX_VALUE;
        for (Animal parent : parents) {
            if (parent.getAge() >= 0) {
                double distSqr = this.animal.distanceToSqr(parent);
                if (distSqr <= closestDistSqr) {
                    closestDistSqr = distSqr;
                    closest = parent;
                }
            }
        }
        if (closest == null || closestDistSqr < 9.0d) {
            return false;
        }
        this.parent = closest;
        return true;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canContinueToUse() {
        if (this.animal.getAge() >= 0 || !this.parent.isAlive()) {
            return false;
        }
        double distSqr = this.animal.distanceToSqr(this.parent);
        if (distSqr < 9.0d || distSqr > 256.0d) {
            return false;
        }
        return true;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        this.timeToRecalcPath = 0;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void stop() {
        this.parent = null;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void tick() {
        int i = this.timeToRecalcPath - 1;
        this.timeToRecalcPath = i;
        if (i > 0) {
            return;
        }
        this.timeToRecalcPath = adjustedTickDelay(10);
        this.animal.getNavigation().moveTo(this.parent, this.speedModifier);
    }
}
