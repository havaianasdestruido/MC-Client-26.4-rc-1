package net.minecraft.world.entity.ai.navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.AmphibiousNodeEvaluator;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/navigation/AmphibiousPathNavigation.class */
public class AmphibiousPathNavigation extends PathNavigation {
    public AmphibiousPathNavigation(final Mob mob, final Level level) {
        super(mob, level);
    }

    @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
    protected PathFinder createPathFinder(final int maxVisitedNodes) {
        this.nodeEvaluator = new AmphibiousNodeEvaluator(false);
        return new PathFinder(this.nodeEvaluator, maxVisitedNodes);
    }

    @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
    protected boolean canUpdatePath() {
        return true;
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
        if (this.mob.isInLiquid()) {
            return isClearForMovementBetween(this.mob, startPos, stopPos, false);
        }
        return false;
    }

    @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
    public boolean isStableDestination(final BlockPos pos) {
        return !this.level.getBlockState(pos.below()).isAir();
    }

    @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
    public void setCanFloat(final boolean canFloat) {
    }

    @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
    public boolean canNavigateGround() {
        return true;
    }
}
