package net.minecraft.world.entity.ai.navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.SwimNodeEvaluator;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/navigation/WaterBoundPathNavigation.class */
public class WaterBoundPathNavigation extends PathNavigation {
    private boolean allowBreaching;

    public WaterBoundPathNavigation(final Mob mob, final Level level) {
        super(mob, level);
    }

    @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
    protected PathFinder createPathFinder(final int maxVisitedNodes) {
        this.allowBreaching = this.mob.is((Mob) EntityTypes.DOLPHIN);
        this.nodeEvaluator = new SwimNodeEvaluator(this.allowBreaching);
        this.nodeEvaluator.setCanPassDoors(false);
        return new PathFinder(this.nodeEvaluator, maxVisitedNodes);
    }

    @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
    protected boolean canUpdatePath() {
        return this.allowBreaching || this.mob.isInLiquid();
    }

    @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
    protected Vec3 getTempMobPos() {
        return new Vec3(this.mob.getX(), this.mob.getY(0.5d), this.mob.getZ());
    }

    @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
    protected double getGroundY(final Vec3 target) {
        return target.y;
    }

    @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
    protected boolean canMoveDirectly(final Vec3 startPos, final Vec3 stopPos) {
        return isClearForMovementBetween(this.mob, startPos, stopPos, false);
    }

    @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
    public boolean isStableDestination(final BlockPos pos) {
        return !this.level.getBlockState(pos).isSolidRender();
    }

    @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
    public void setCanFloat(final boolean canFloat) {
    }

    @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
    public boolean canNavigateGround() {
        return false;
    }

    @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
    public float getMaxVerticalDistanceToWaypoint() {
        return 0.5f;
    }
}
