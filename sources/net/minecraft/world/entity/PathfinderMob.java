package net.minecraft.world.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/PathfinderMob.class */
public abstract class PathfinderMob extends Mob {
    protected static final float DEFAULT_WALK_TARGET_VALUE = 0.0f;

    /* JADX INFO: Access modifiers changed from: protected */
    public PathfinderMob(final EntityType<? extends PathfinderMob> type, final Level level) {
        super(type, level);
    }

    public float getWalkTargetValue(final BlockPos pos) {
        return getWalkTargetValue(pos, level());
    }

    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        return 0.0f;
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean checkSpawnRules(final LevelAccessor level, final EntitySpawnReason spawnReason) {
        return getWalkTargetValue(blockPosition(), level) >= 0.0f;
    }

    public boolean isPathFinding() {
        return !getNavigation().isDone();
    }

    public boolean isPanicking() {
        if (!this.brain.isBrainDead() && this.brain.hasMemoryValue(MemoryModuleType.IS_PANICKING)) {
            return this.brain.getMemory(MemoryModuleType.IS_PANICKING).isPresent();
        }
        for (WrappedGoal wrappedGoal : this.goalSelector.getAvailableGoals()) {
            if (wrappedGoal.isRunning() && (wrappedGoal.getGoal() instanceof PanicGoal)) {
                return true;
            }
        }
        return false;
    }

    protected boolean shouldStayCloseToLeashHolder() {
        return true;
    }

    @Override // net.minecraft.world.entity.Leashable
    public void closeRangeLeashBehaviour(final Entity leashHolder) {
        super.closeRangeLeashBehaviour(leashHolder);
        if (shouldStayCloseToLeashHolder() && !isPanicking()) {
            this.goalSelector.enableControlFlag(Goal.Flag.MOVE);
            float distanceTo = distanceTo(leashHolder);
            Vec3 delta = new Vec3(leashHolder.getX() - getX(), leashHolder.getY() - getY(), leashHolder.getZ() - getZ()).normalize().scale(Math.max(distanceTo - 2.0f, 0.0f));
            getNavigation().moveTo(getX() + delta.x, getY() + delta.y, getZ() + delta.z, followLeashSpeed());
        }
    }

    @Override // net.minecraft.world.entity.Leashable
    public void whenLeashedTo(final Entity leashHolder) {
        setHomeTo(leashHolder.blockPosition(), ((int) leashElasticDistance()) - 1);
        super.whenLeashedTo(leashHolder);
    }

    protected double followLeashSpeed() {
        return 1.0d;
    }
}
