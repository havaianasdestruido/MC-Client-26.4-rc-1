package net.minecraft.world.entity.ai.goal;

import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.ai.goal.Goal;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/GoalSelector.class */
public class GoalSelector {
    private static final WrappedGoal NO_GOAL = new WrappedGoal(Integer.MAX_VALUE, new Goal() { // from class: net.minecraft.world.entity.ai.goal.GoalSelector.1
        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return false;
        }
    }) { // from class: net.minecraft.world.entity.ai.goal.GoalSelector.2
        @Override // net.minecraft.world.entity.ai.goal.WrappedGoal
        public boolean isRunning() {
            return false;
        }
    };
    private final Map<Goal.Flag, WrappedGoal> lockedFlags = new EnumMap(Goal.Flag.class);
    private final Set<WrappedGoal> availableGoals = new ObjectLinkedOpenHashSet();
    private final EnumSet<Goal.Flag> disabledFlags = EnumSet.noneOf(Goal.Flag.class);

    public void addGoal(final int prio, final Goal goal) {
        this.availableGoals.add(new WrappedGoal(prio, goal));
    }

    public void removeAllGoals(final Predicate<Goal> predicate) {
        for (WrappedGoal availableGoal : this.availableGoals) {
            if (predicate.test(availableGoal.getGoal()) && availableGoal.isRunning()) {
                availableGoal.stop();
            }
        }
        this.availableGoals.removeIf(goal -> {
            return predicate.test(goal.getGoal());
        });
    }

    public void removeGoal(final Goal toRemove) {
        removeAllGoals(goal -> {
            return goal == toRemove;
        });
    }

    private static boolean goalContainsAnyFlags(final WrappedGoal goal, final EnumSet<Goal.Flag> disabledFlags) {
        Iterator it = goal.getFlags().iterator();
        while (it.hasNext()) {
            Goal.Flag flag = (Goal.Flag) it.next();
            if (disabledFlags.contains(flag)) {
                return true;
            }
        }
        return false;
    }

    private static boolean goalCanBeReplacedForAllFlags(final WrappedGoal goal, final Map<Goal.Flag, WrappedGoal> lockedFlags) {
        Iterator it = goal.getFlags().iterator();
        while (it.hasNext()) {
            Goal.Flag flag = (Goal.Flag) it.next();
            if (!lockedFlags.getOrDefault(flag, NO_GOAL).canBeReplacedBy(goal)) {
                return false;
            }
        }
        return true;
    }

    public void tick() {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("goalCleanup");
        for (WrappedGoal goal : this.availableGoals) {
            if (goal.isRunning() && (goalContainsAnyFlags(goal, this.disabledFlags) || !goal.canContinueToUse())) {
                goal.stop();
            }
        }
        this.lockedFlags.entrySet().removeIf(entry -> {
            return !((WrappedGoal) entry.getValue()).isRunning();
        });
        profiler.pop();
        profiler.push("goalUpdate");
        for (WrappedGoal goal2 : this.availableGoals) {
            if (!goal2.isRunning() && !goalContainsAnyFlags(goal2, this.disabledFlags) && goalCanBeReplacedForAllFlags(goal2, this.lockedFlags) && goal2.canUse()) {
                Iterator it = goal2.getFlags().iterator();
                while (it.hasNext()) {
                    Goal.Flag flag = (Goal.Flag) it.next();
                    WrappedGoal currentGoal = this.lockedFlags.getOrDefault(flag, NO_GOAL);
                    currentGoal.stop();
                    this.lockedFlags.put(flag, goal2);
                }
                goal2.start();
            }
        }
        profiler.pop();
        tickRunningGoals(true);
    }

    public void tickRunningGoals(final boolean forceTickAllRunningGoals) {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("goalTick");
        for (WrappedGoal goal : this.availableGoals) {
            if (goal.isRunning() && (forceTickAllRunningGoals || goal.requiresUpdateEveryTick())) {
                goal.tick();
            }
        }
        profiler.pop();
    }

    public Set<WrappedGoal> getAvailableGoals() {
        return this.availableGoals;
    }

    public void disableControlFlag(final Goal.Flag flag) {
        this.disabledFlags.add(flag);
    }

    public void enableControlFlag(final Goal.Flag flag) {
        this.disabledFlags.remove(flag);
    }

    public void setControlFlag(final Goal.Flag flag, final boolean enabled) {
        if (enabled) {
            enableControlFlag(flag);
        } else {
            disableControlFlag(flag);
        }
    }
}
