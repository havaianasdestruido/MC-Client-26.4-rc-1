package net.minecraft.world.entity.ai.util;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/util/HoverRandomPos.class */
public class HoverRandomPos {
    public static Vec3 getPos(final PathfinderMob mob, final int horizontalDist, final int verticalDist, final double xDir, final double zDir, final float maxXzRadiansDifference, final int hoverMaxHeight, final int hoverMinHeight) {
        boolean restrict = GoalUtils.mobRestricted(mob, horizontalDist);
        return RandomPos.generateRandomPos(mob, () -> {
            BlockPos pos;
            BlockPos direction = RandomPos.generateRandomDirectionWithinRadians(mob.getRandom(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, horizontalDist, verticalDist, 0, xDir, zDir, maxXzRadiansDifference);
            if (direction == null || (pos = LandRandomPos.generateRandomPosTowardDirection(mob, horizontalDist, restrict, direction)) == null) {
                return null;
            }
            BlockPos pos2 = RandomPos.moveUpToAboveSolid(pos, mob.getRandom().nextInt((hoverMaxHeight - hoverMinHeight) + 1) + hoverMinHeight, mob.level().getMaxY(), blockPos -> {
                return GoalUtils.isSolid(mob, blockPos);
            });
            if (GoalUtils.isWater(mob, pos2) || GoalUtils.hasMalus(mob, pos2)) {
                return null;
            }
            return pos2;
        });
    }
}
