package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.world.entity.ai.util.GoalUtils;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/RandomStroll.class */
public class RandomStroll {
    private static final int MAX_XZ_DIST = 10;
    private static final int MAX_Y_DIST = 7;
    private static final int[][] SWIM_XY_DISTANCE_TIERS = {new int[]{1, 1}, new int[]{3, 3}, new int[]{5, 5}, new int[]{6, 5}, new int[]{7, 7}, new int[]{10, 7}};

    public static OneShot<PathfinderMob> stroll(final float speedModifier) {
        return stroll(speedModifier, true);
    }

    public static OneShot<PathfinderMob> stroll(final float speedModifier, final boolean mayStrollFromWater) {
        return strollFlyOrSwim(speedModifier, body -> {
            return LandRandomPos.getPos(body, 10, 7);
        }, mayStrollFromWater ? b -> {
            return true;
        } : b2 -> {
            return !b2.isInWater();
        });
    }

    public static BehaviorControl<PathfinderMob> stroll(final float speedModifier, final int maxHorizontalDistance, final int maxVerticalDistance) {
        return strollFlyOrSwim(speedModifier, body -> {
            return LandRandomPos.getPos(body, maxHorizontalDistance, maxVerticalDistance);
        }, b -> {
            return true;
        });
    }

    public static BehaviorControl<PathfinderMob> fly(final float speedModifier) {
        return strollFlyOrSwim(speedModifier, body -> {
            return getTargetFlyPos(body, 10, 7);
        }, b -> {
            return true;
        });
    }

    public static BehaviorControl<PathfinderMob> swim(final float speedModifier) {
        return strollFlyOrSwim(speedModifier, RandomStroll::getTargetSwimPos, (v0) -> {
            return v0.isInWater();
        });
    }

    private static OneShot<PathfinderMob> strollFlyOrSwim(final float speedModifier, final Function<PathfinderMob, Vec3> fetchTargetPos, final Predicate<PathfinderMob> canRun) {
        return BehaviorBuilder.create(i -> {
            return i.group(i.absent(MemoryModuleType.WALK_TARGET)).apply(i, walkTarget -> {
                return level, body, timestamp -> {
                    if (!canRun.test(body)) {
                        return false;
                    }
                    Optional<Vec3> pathGoalPos = Optional.ofNullable((Vec3) fetchTargetPos.apply(body));
                    walkTarget.setOrErase(pathGoalPos.map(pos -> {
                        return new WalkTarget(pos, speedModifier, 0);
                    }));
                    return true;
                };
            });
        });
    }

    private static Vec3 getTargetSwimPos(final PathfinderMob body) {
        int[][] iArr;
        Vec3 fallback = null;
        Vec3 targetPos = null;
        for (int[] distance : SWIM_XY_DISTANCE_TIERS) {
            if (fallback == null) {
                targetPos = BehaviorUtils.getRandomSwimmablePos(body, distance[0], distance[1]);
            } else {
                targetPos = body.position().add(body.position().vectorTo(fallback).normalize().multiply(distance[0], distance[1], distance[0]));
            }
            boolean restrict = GoalUtils.mobRestricted(body, distance[0]);
            if (targetPos == null || body.level().getFluidState(BlockPos.containing(targetPos)).isEmpty() || GoalUtils.isRestricted(restrict, body, targetPos)) {
                return fallback;
            }
            fallback = targetPos;
        }
        return targetPos;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Vec3 getTargetFlyPos(final PathfinderMob body, final int maxHorizontalDistance, final int maxVerticalDistance) {
        Vec3 wanderDirection = body.getViewVector(0.0f);
        return AirAndWaterRandomPos.getPos(body, maxHorizontalDistance, maxVerticalDistance, -2, wanderDirection.x, wanderDirection.z, 1.5707963705062866d);
    }
}
