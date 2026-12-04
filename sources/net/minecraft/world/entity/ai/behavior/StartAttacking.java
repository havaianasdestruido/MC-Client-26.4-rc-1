package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/StartAttacking.class */
public class StartAttacking {

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/StartAttacking$StartAttackingCondition.class */
    public interface StartAttackingCondition<E> {
        boolean test(ServerLevel level, E body);
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/StartAttacking$TargetFinder.class */
    public interface TargetFinder<E> {
        Optional<? extends LivingEntity> get(ServerLevel level, E body);
    }

    public static <E extends Mob> BehaviorControl<E> create(final TargetFinder<E> targetFinderFunction) {
        return create(level, body -> {
            return true;
        }, targetFinderFunction);
    }

    public static <E extends Mob> BehaviorControl<E> create(final StartAttackingCondition<E> canAttackPredicate, final TargetFinder<E> targetFinderFunction) {
        return BehaviorBuilder.create(i -> {
            return i.group(i.absent(MemoryModuleType.ATTACK_TARGET), i.registered(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)).apply(i, attackTarget, cantReachSince -> {
                return level, body, timestamp -> {
                    if (!canAttackPredicate.test(level, body)) {
                        return false;
                    }
                    Optional<? extends LivingEntity> target = targetFinderFunction.get(level, body);
                    if (target.isEmpty()) {
                        return false;
                    }
                    LivingEntity targetEntity = target.get();
                    if (!body.canAttack(targetEntity)) {
                        return false;
                    }
                    attackTarget.set(targetEntity);
                    cantReachSince.erase();
                    return true;
                };
            });
        });
    }
}
