package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/StopAttackingIfTargetInvalid.class */
public class StopAttackingIfTargetInvalid {
    private static final int TIMEOUT_TO_GET_WITHIN_ATTACK_RANGE = 200;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/StopAttackingIfTargetInvalid$StopAttackCondition.class */
    public interface StopAttackCondition {
        boolean test(ServerLevel level, LivingEntity target);
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/StopAttackingIfTargetInvalid$TargetErasedCallback.class */
    public interface TargetErasedCallback<E> {
        void accept(ServerLevel level, E body, LivingEntity target);
    }

    public static <E extends Mob> BehaviorControl<E> create(final TargetErasedCallback<E> onTargetErased) {
        return create(level, entity -> {
            return false;
        }, onTargetErased, true);
    }

    public static <E extends Mob> BehaviorControl<E> create(final StopAttackCondition stopAttackingWhen) {
        return create(stopAttackingWhen, level, body, target -> {
        }, true);
    }

    public static <E extends Mob> BehaviorControl<E> create() {
        return create(level, entity -> {
            return false;
        }, level2, body, target -> {
        }, true);
    }

    public static <E extends Mob> BehaviorControl<E> create(final StopAttackCondition stopAttackingWhen, final TargetErasedCallback<E> onTargetErased, final boolean canGrowTiredOfTryingToReachTarget) {
        return BehaviorBuilder.create(i -> {
            return i.group(i.present(MemoryModuleType.ATTACK_TARGET), i.registered(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)).apply(i, attackTarget, cantReachSince -> {
                return level, body, timestamp -> {
                    LivingEntity target = (LivingEntity) i.get(attackTarget);
                    if (!body.canAttack(target) || ((canGrowTiredOfTryingToReachTarget && isTiredOfTryingToReachTarget(body, i.tryGet(cantReachSince))) || !target.isAlive() || target.level() != body.level() || stopAttackingWhen.test(level, target))) {
                        onTargetErased.accept(level, body, target);
                        attackTarget.erase();
                        return true;
                    }
                    return true;
                };
            });
        });
    }

    private static boolean isTiredOfTryingToReachTarget(final LivingEntity body, final Optional<Long> cantReachSince) {
        return cantReachSince.isPresent() && body.level().getGameTime() - cantReachSince.get().longValue() > 200;
    }
}
