package net.minecraft.world.entity.ai.util;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Objects;
import java.util.function.ToDoubleFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/util/LandRandomPos.class */
public class LandRandomPos {
    public static Vec3 getPos(final PathfinderMob mob, final int horizontalDist, final int verticalDist) {
        Objects.requireNonNull(mob);
        return getPos(mob, horizontalDist, verticalDist, this::getWalkTargetValue);
    }

    public static Vec3 getPos(final PathfinderMob mob, final int horizontalDist, final int verticalDist, final ToDoubleFunction<BlockPos> positionWeight) {
        boolean restrict = GoalUtils.mobRestricted(mob, horizontalDist);
        return RandomPos.generateRandomPos(() -> {
            BlockPos direction = RandomPos.generateRandomDirection(mob.getRandom(), horizontalDist, verticalDist);
            BlockPos pos = generateRandomPosTowardDirection(mob, horizontalDist, restrict, direction);
            if (pos == null) {
                return null;
            }
            return movePosUpOutOfSolid(mob, pos);
        }, positionWeight);
    }

    public static Vec3 getPosTowards(final PathfinderMob mob, final int horizontalDist, final int verticalDist, final Vec3 towardsPos) {
        Vec3 dir = towardsPos.subtract(mob.getX(), mob.getY(), mob.getZ());
        boolean restrict = GoalUtils.mobRestricted(mob, horizontalDist);
        return getPosInDirection(mob, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, horizontalDist, verticalDist, dir, restrict);
    }

    public static Vec3 getPosAway(final PathfinderMob mob, final int horizontalDist, final int verticalDist, final Vec3 avoidPos) {
        return getPosAway(mob, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, horizontalDist, verticalDist, avoidPos);
    }

    public static Vec3 getPosAway(final PathfinderMob mob, final double minHorizontalDist, final double maxHorizontalDist, final int verticalDist, final Vec3 avoidPos) {
        Vec3 dirAway = mob.position().subtract(avoidPos);
        if (dirAway.length() == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            dirAway = new Vec3(mob.getRandom().nextDouble() - 0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, mob.getRandom().nextDouble() - 0.5d);
        }
        boolean restrict = GoalUtils.mobRestricted(mob, maxHorizontalDist);
        return getPosInDirection(mob, minHorizontalDist, maxHorizontalDist, verticalDist, dirAway, restrict);
    }

    private static Vec3 getPosInDirection(final PathfinderMob mob, final double minHorizontalDist, final double maxHorizontalDist, final int verticalDist, final Vec3 dir, final boolean restrict) {
        return RandomPos.generateRandomPos(mob, () -> {
            BlockPos pos;
            BlockPos direction = RandomPos.generateRandomDirectionWithinRadians(mob.getRandom(), minHorizontalDist, maxHorizontalDist, verticalDist, 0, dir.x, dir.z, 1.5707963705062866d);
            if (direction == null || (pos = generateRandomPosTowardDirection(mob, maxHorizontalDist, restrict, direction)) == null) {
                return null;
            }
            return movePosUpOutOfSolid(mob, pos);
        });
    }

    public static BlockPos movePosUpOutOfSolid(final PathfinderMob mob, BlockPos pos) {
        BlockPos pos2 = RandomPos.moveUpOutOfSolid(pos, mob.level().getMaxY(), blockPos -> {
            return GoalUtils.isSolid(mob, blockPos);
        });
        if (GoalUtils.isWater(mob, pos2) || GoalUtils.hasMalus(mob, pos2)) {
            return null;
        }
        return pos2;
    }

    public static BlockPos generateRandomPosTowardDirection(final PathfinderMob mob, final double horizontalDist, final boolean restrict, final BlockPos direction) {
        BlockPos pos = RandomPos.generateRandomPosTowardDirection(mob, horizontalDist, mob.getRandom(), direction);
        if (GoalUtils.isOutsideLimits(pos, mob) || GoalUtils.isRestricted(restrict, mob, pos) || GoalUtils.isNotStable(mob.getNavigation(), pos)) {
            return null;
        }
        return pos;
    }
}
