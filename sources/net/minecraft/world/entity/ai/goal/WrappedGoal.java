package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/WrappedGoal.class */
public class WrappedGoal extends Goal {
    private final Goal goal;
    private final int priority;
    private boolean isRunning;

    public WrappedGoal(final int priority, final Goal goal) {
        this.priority = priority;
        this.goal = goal;
    }

    public boolean canBeReplacedBy(final WrappedGoal goal) {
        return isInterruptable() && goal.getPriority() < getPriority();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        return this.goal.canUse();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canContinueToUse() {
        return this.goal.canContinueToUse();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean isInterruptable() {
        return this.goal.isInterruptable();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        if (this.isRunning) {
            return;
        }
        this.isRunning = true;
        this.goal.start();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void stop() {
        if (!this.isRunning) {
            return;
        }
        this.isRunning = false;
        this.goal.stop();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean requiresUpdateEveryTick() {
        return this.goal.requiresUpdateEveryTick();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.goal.Goal
    public int adjustedTickDelay(final int ticks) {
        return this.goal.adjustedTickDelay(ticks);
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void tick() {
        this.goal.tick();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void setFlags(final EnumSet<Goal.Flag> requiredControlFlags) {
        this.goal.setFlags(requiredControlFlags);
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public EnumSet<Goal.Flag> getFlags() {
        return this.goal.getFlags();
    }

    public boolean isRunning() {
        return this.isRunning;
    }

    public int getPriority() {
        return this.priority;
    }

    public Goal getGoal() {
        return this.goal;
    }

    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return this.goal.equals(((WrappedGoal) o).goal);
    }

    public int hashCode() {
        return this.goal.hashCode();
    }
}
