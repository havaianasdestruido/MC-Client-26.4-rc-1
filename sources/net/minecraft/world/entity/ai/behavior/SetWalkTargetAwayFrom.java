package net.minecraft.world.entity.ai.behavior;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/SetWalkTargetAwayFrom.class */
public class SetWalkTargetAwayFrom {
    public static BehaviorControl<PathfinderMob> pos(final MemoryModuleType<BlockPos> memory, final float speedModifier, final int desiredDistance, final boolean interruptCurrentWalk) {
        return create(memory, speedModifier, desiredDistance, interruptCurrentWalk, (v0) -> {
            return Vec3.atBottomCenterOf(v0);
        });
    }

    public static OneShot<PathfinderMob> entity(final MemoryModuleType<? extends Entity> memory, final float speedModifier, final int desiredDistance, final boolean interruptCurrentWalk) {
        return create(memory, speedModifier, desiredDistance, interruptCurrentWalk, (v0) -> {
            return v0.position();
        });
    }

    private static <T> OneShot<PathfinderMob> create(final MemoryModuleType<T> walkAwayFromMemory, final float speedModifier, final int desiredDistance, final boolean interruptCurrentWalk, final Function<T, Vec3> toPosition) {
        return BehaviorBuilder.create(i -> {
            return i.group(i.registered(MemoryModuleType.WALK_TARGET), i.present(walkAwayFromMemory)).apply(i, walkTarget, walkAwayFrom -> {
                return level, body, timestamp -> {
                    Optional<WalkTarget> target = i.tryGet(walkTarget);
                    if (target.isPresent() && !interruptCurrentWalk) {
                        return false;
                    }
                    Vec3 bodyPosition = body.position();
                    Vec3 avoidPosition = (Vec3) toPosition.apply(i.get(walkAwayFrom));
                    if (!bodyPosition.closerThan(avoidPosition, desiredDistance)) {
                        return false;
                    }
                    if (target.isPresent() && target.get().getSpeedModifier() == speedModifier) {
                        Vec3 currentDirection = target.get().getTarget().currentPosition().subtract(bodyPosition);
                        Vec3 avoidDirection = avoidPosition.subtract(bodyPosition);
                        if (currentDirection.dot(avoidDirection) < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                            return false;
                        }
                    }
                    for (int j = 0; j < 10; j++) {
                        Vec3 fleeToPos = LandRandomPos.getPosAway(body, 16, 7, avoidPosition);
                        if (fleeToPos != null) {
                            walkTarget.set(new WalkTarget(fleeToPos, speedModifier, 0));
                            return true;
                        }
                    }
                    return true;
                };
            });
        });
    }
}
