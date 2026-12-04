package net.minecraft.world.entity.ai.util;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/util/DefaultRandomPos.class */
public class DefaultRandomPos {
    public static Vec3 getPos(final PathfinderMob mob, final int horizontalDist, final int verticalDist) {
        boolean restrict = GoalUtils.mobRestricted(mob, horizontalDist);
        return RandomPos.generateRandomPos(mob, () -> {
            BlockPos direction = RandomPos.generateRandomDirection(mob.getRandom(), horizontalDist, verticalDist);
            return generateRandomPosTowardDirection(mob, horizontalDist, restrict, direction);
        });
    }

    public static Vec3 getPosTowards(final PathfinderMob mob, final int horizontalDist, final int verticalDist, final Vec3 towardsPos, final double maxXzRadiansFromDir) {
        Vec3 dir = towardsPos.subtract(mob.getX(), mob.getY(), mob.getZ());
        boolean restrict = GoalUtils.mobRestricted(mob, horizontalDist);
        return RandomPos.generateRandomPos(mob, () -> {
            BlockPos direction = RandomPos.generateRandomDirectionWithinRadians(mob.getRandom(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, horizontalDist, verticalDist, 0, dir.x, dir.z, maxXzRadiansFromDir);
            if (direction == null) {
                return null;
            }
            return generateRandomPosTowardDirection(mob, horizontalDist, restrict, direction);
        });
    }

    public static Vec3 getPosAway(final PathfinderMob mob, final int horizontalDist, final int verticalDist, final Vec3 avoidPos) {
        Vec3 dirAway = mob.position().subtract(avoidPos);
        boolean restrict = GoalUtils.mobRestricted(mob, horizontalDist);
        return RandomPos.generateRandomPos(mob, () -> {
            BlockPos direction = RandomPos.generateRandomDirectionWithinRadians(mob.getRandom(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, horizontalDist, verticalDist, 0, dirAway.x, dirAway.z, 1.5707963705062866d);
            if (direction == null) {
                return null;
            }
            return generateRandomPosTowardDirection(mob, horizontalDist, restrict, direction);
        });
    }

    private static BlockPos generateRandomPosTowardDirection(final PathfinderMob mob, final int horizontalDist, final boolean restrict, final BlockPos direction) {
        BlockPos pos = RandomPos.generateRandomPosTowardDirection(mob, horizontalDist, mob.getRandom(), direction);
        if (GoalUtils.isOutsideLimits(pos, mob) || GoalUtils.isRestricted(restrict, mob, pos) || GoalUtils.isNotStable(mob.getNavigation(), pos) || GoalUtils.hasMalus(mob, pos)) {
            return null;
        }
        return pos;
    }
}
