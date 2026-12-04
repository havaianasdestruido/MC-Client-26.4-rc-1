package net.minecraft.world.entity.ai.goal.target;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.scores.Team;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/target/TargetGoal.class */
public abstract class TargetGoal extends Goal {
    private static final int EMPTY_REACH_CACHE = 0;
    private static final int CAN_REACH_CACHE = 1;
    private static final int CANT_REACH_CACHE = 2;
    protected final Mob mob;
    protected final boolean mustSee;
    private final boolean mustReach;
    private int reachCache;
    private int reachCacheTime;
    private int unseenTicks;
    protected LivingEntity targetMob;
    protected int unseenMemoryTicks;

    public TargetGoal(final Mob mob, final boolean mustSee) {
        this(mob, mustSee, false);
    }

    public TargetGoal(final Mob mob, final boolean mustSee, final boolean mustReach) {
        this.unseenMemoryTicks = 60;
        this.mob = mob;
        this.mustSee = mustSee;
        this.mustReach = mustReach;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canContinueToUse() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) {
            target = this.targetMob;
        }
        if (target == null || !this.mob.canAttack(target)) {
            return false;
        }
        Team mobTeam = this.mob.getTeam();
        Team targetTeam = target.getTeam();
        if (mobTeam != null && targetTeam == mobTeam) {
            return false;
        }
        double within = getFollowDistance();
        if (this.mob.distanceToSqr(target) > within * within) {
            return false;
        }
        if (this.mustSee) {
            if (this.mob.getSensing().hasLineOfSight(target)) {
                this.unseenTicks = 0;
            } else {
                int i = this.unseenTicks + 1;
                this.unseenTicks = i;
                if (i > reducedTickDelay(this.unseenMemoryTicks)) {
                    return false;
                }
            }
        }
        this.mob.setTarget(target);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public double getFollowDistance() {
        return this.mob.getAttributeValue(Attributes.FOLLOW_RANGE);
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        this.reachCache = 0;
        this.reachCacheTime = 0;
        this.unseenTicks = 0;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void stop() {
        this.mob.setTarget(null);
        this.targetMob = null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean canAttack(final LivingEntity target, final TargetingConditions targetConditions) {
        if (target == null || !targetConditions.test(getServerLevel(this.mob), this.mob, target) || !this.mob.isWithinHome(target.blockPosition())) {
            return false;
        }
        if (this.mustReach) {
            int i = this.reachCacheTime - 1;
            this.reachCacheTime = i;
            if (i <= 0) {
                this.reachCache = 0;
            }
            if (this.reachCache == 0) {
                this.reachCache = canReach(target) ? 1 : 2;
            }
            if (this.reachCache == 2) {
                return false;
            }
            return true;
        }
        return true;
    }

    private boolean canReach(final LivingEntity target) {
        Node last;
        this.reachCacheTime = reducedTickDelay(10 + this.mob.getRandom().nextInt(5));
        Path path = this.mob.getNavigation().createPath(target, 0);
        if (path == null || (last = path.getEndNode()) == null) {
            return false;
        }
        int xx = last.x - target.getBlockX();
        int zz = last.z - target.getBlockZ();
        return ((double) ((xx * xx) + (zz * zz))) <= 2.25d;
    }

    public TargetGoal setUnseenMemoryTicks(final int unseenMemoryTicks) {
        this.unseenMemoryTicks = unseenMemoryTicks;
        return this;
    }
}
