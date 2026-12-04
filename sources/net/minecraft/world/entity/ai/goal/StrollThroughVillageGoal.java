package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/StrollThroughVillageGoal.class */
public class StrollThroughVillageGoal extends Goal {
    private static final int DISTANCE_THRESHOLD = 10;
    private final PathfinderMob mob;
    private final int interval;
    private BlockPos wantedPos;

    public StrollThroughVillageGoal(final PathfinderMob mob, final int interval) {
        this.mob = mob;
        this.interval = reducedTickDelay(interval);
        setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        if (this.mob.hasControllingPassenger() || this.mob.level().isBrightOutside() || this.mob.getRandom().nextInt(this.interval) != 0) {
            return false;
        }
        ServerLevel level = (ServerLevel) this.mob.level();
        BlockPos pos = this.mob.blockPosition();
        if (!level.isCloseToVillage(pos, 6)) {
            return false;
        }
        Vec3 landPos = LandRandomPos.getPos(this.mob, 15, 7, p -> {
            return -level.sectionsToVillage(SectionPos.of(p));
        });
        this.wantedPos = landPos == null ? null : BlockPos.containing(landPos);
        return this.wantedPos != null;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canContinueToUse() {
        return (this.wantedPos == null || this.mob.getNavigation().isDone() || !this.mob.getNavigation().getTargetPos().equals(this.wantedPos)) ? false : true;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void tick() {
        if (this.wantedPos == null) {
            return;
        }
        PathNavigation navigation = this.mob.getNavigation();
        if (navigation.isDone() && !this.wantedPos.closerToCenterThan(this.mob.position(), 10.0d)) {
            Vec3 longDistanceTarget = Vec3.atBottomCenterOf(this.wantedPos);
            Vec3 selfVector = this.mob.position();
            Vec3 distance = selfVector.subtract(longDistanceTarget);
            Vec3 moveTarget = distance.scale(0.4d).add(longDistanceTarget).subtract(selfVector).normalize().scale(10.0d).add(selfVector);
            BlockPos pathTarget = this.mob.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(moveTarget));
            if (!navigation.moveTo(pathTarget.getX(), pathTarget.getY(), pathTarget.getZ(), 1.0d)) {
                moveRandomly();
            }
        }
    }

    private void moveRandomly() {
        RandomSource random = this.mob.getRandom();
        BlockPos pathTarget = this.mob.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.mob.blockPosition().offset((-8) + random.nextInt(16), 0, (-8) + random.nextInt(16)));
        this.mob.getNavigation().moveTo(pathTarget.getX(), pathTarget.getY(), pathTarget.getZ(), 1.0d);
    }
}
