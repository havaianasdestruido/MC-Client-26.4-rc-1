package net.minecraft.world.entity.ai.util;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/util/AirAndWaterRandomPos.class */
public class AirAndWaterRandomPos {
    public static Vec3 getPos(final PathfinderMob mob, final int horizontalDist, final int verticalDist, final int flyingHeight, final double xDir, final double zDir, final double maxXzRadiansDifference) {
        boolean restrict = GoalUtils.mobRestricted(mob, horizontalDist);
        return RandomPos.generateRandomPos(mob, () -> {
            return generateRandomPos(mob, horizontalDist, verticalDist, flyingHeight, xDir, zDir, maxXzRadiansDifference, restrict);
        });
    }

    public static BlockPos generateRandomPos(final PathfinderMob mob, final int horizontalDist, final int verticalDist, final int flyingHeight, final double xDir, final double zDir, final double maxXzRadiansDifference, final boolean restrict) {
        BlockPos direction = RandomPos.generateRandomDirectionWithinRadians(mob.getRandom(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, horizontalDist, verticalDist, flyingHeight, xDir, zDir, maxXzRadiansDifference);
        if (direction == null) {
            return null;
        }
        BlockPos pos = RandomPos.generateRandomPosTowardDirection(mob, horizontalDist, mob.getRandom(), direction);
        if (GoalUtils.isOutsideLimits(pos, mob) || GoalUtils.isRestricted(restrict, mob, pos)) {
            return null;
        }
        BlockPos pos2 = RandomPos.moveUpOutOfSolid(pos, mob.level().getMaxY(), blockPos -> {
            return GoalUtils.isSolid(mob, blockPos);
        });
        if (GoalUtils.hasMalus(mob, pos2)) {
            return null;
        }
        return pos2;
    }
}
