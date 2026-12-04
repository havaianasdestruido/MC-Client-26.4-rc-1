package net.minecraft.world.entity.ai.navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.FlyNodeEvaluator;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/navigation/FlyingPathNavigation.class */
public class FlyingPathNavigation extends PathNavigation {
    public FlyingPathNavigation(final Mob mob, final Level level) {
        super(mob, level);
    }

    @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
    protected PathFinder createPathFinder(final int maxVisitedNodes) {
        this.nodeEvaluator = new FlyNodeEvaluator();
        return new PathFinder(this.nodeEvaluator, maxVisitedNodes);
    }

    @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
    protected boolean canMoveDirectly(final Vec3 startPos, final Vec3 stopPos) {
        return isClearForMovementBetween(this.mob, startPos, stopPos, true);
    }

    @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
    protected boolean canUpdatePath() {
        return (canFloat() && this.mob.isInLiquid()) || !this.mob.isPassenger();
    }

    @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
    protected Vec3 getTempMobPos() {
        return this.mob.position();
    }

    @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
    public Path createPath(final Entity target, final int reachRange) {
        return createPath(target.blockPosition(), reachRange);
    }

    @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
    public void tick() {
        this.tick++;
        if (this.hasDelayedRecomputation) {
            recomputePath();
        }
        if (isDone()) {
            return;
        }
        if (canUpdatePath()) {
            followThePath();
        } else if (this.path != null && !this.path.isDone()) {
            Vec3 pos = this.path.getNextEntityPos(this.mob);
            if (this.mob.getBlockX() == Mth.floor(pos.x) && this.mob.getBlockY() == Mth.floor(pos.y) && this.mob.getBlockZ() == Mth.floor(pos.z)) {
                this.path.advance();
            }
        }
        if (isDone()) {
            return;
        }
        Vec3 target = this.path.getNextEntityPos(this.mob);
        this.mob.getMoveControl().setWantedPosition(target.x, target.y, target.z, this.speedModifier);
    }

    @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
    public boolean isStableDestination(final BlockPos pos) {
        return this.level.getBlockState(pos).entityCanStandOn(this.level, pos, this.mob);
    }

    @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
    public boolean canNavigateGround() {
        return false;
    }
}
