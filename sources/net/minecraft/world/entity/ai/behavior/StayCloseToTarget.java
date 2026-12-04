package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/StayCloseToTarget.class */
public class StayCloseToTarget {
    public static BehaviorControl<LivingEntity> create(final Function<LivingEntity, Optional<PositionTracker>> targetPositionGetter, final Predicate<LivingEntity> shouldRunPredicate, final int closeEnough, final int tooFar, final float speedModifier) {
        return BehaviorBuilder.create(i -> {
            return i.group(i.registered(MemoryModuleType.LOOK_TARGET), i.registered(MemoryModuleType.WALK_TARGET)).apply(i, lookTarget, walkTarget -> {
                return level, body, timestamp -> {
                    Optional<PositionTracker> targetPosition = (Optional) targetPositionGetter.apply(body);
                    if (targetPosition.isEmpty() || !shouldRunPredicate.test(body)) {
                        return false;
                    }
                    PositionTracker positionTracker = targetPosition.get();
                    if (body.position().closerThan(positionTracker.currentPosition(), tooFar)) {
                        return false;
                    }
                    PositionTracker target = targetPosition.get();
                    lookTarget.set(target);
                    walkTarget.set(new WalkTarget(target, speedModifier, closeEnough));
                    return true;
                };
            });
        });
    }
}
