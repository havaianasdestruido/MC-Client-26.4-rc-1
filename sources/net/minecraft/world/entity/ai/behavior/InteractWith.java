package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.memory.WalkTarget;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/InteractWith.class */
public class InteractWith {
    public static <T extends LivingEntity> BehaviorControl<LivingEntity> of(final EntityType<? extends T> type, final int interactionRange, final MemoryModuleType<T> interactionTarget, final float speedModifier, final int stopDistance) {
        return of(type, interactionRange, mob -> {
            return true;
        }, mob2 -> {
            return true;
        }, interactionTarget, speedModifier, stopDistance);
    }

    public static <E extends LivingEntity, T extends LivingEntity> BehaviorControl<E> of(final EntityType<? extends T> type, final int interactionRange, final Predicate<E> selfFilter, final Predicate<T> targetFilter, final MemoryModuleType<T> interactionTarget, final float speedModifier, final int stopDistance) {
        int interactionRangeSqr = interactionRange * interactionRange;
        Predicate<LivingEntity> isTargetValid = mob -> {
            return mob.is((LivingEntity) type) && targetFilter.test(mob);
        };
        return BehaviorBuilder.create(i -> {
            return i.group(i.registered(interactionTarget), i.registered(MemoryModuleType.LOOK_TARGET), i.absent(MemoryModuleType.WALK_TARGET), i.present(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)).apply(i, target, lookTarget, walkTarget, nearestEntities -> {
                return level, body, timestamp -> {
                    NearestVisibleLivingEntities entities = (NearestVisibleLivingEntities) i.get(nearestEntities);
                    if (selfFilter.test(body) && entities.contains(isTargetValid)) {
                        Optional<LivingEntity> closest = entities.findClosest(mob2 -> {
                            return mob2.distanceToSqr(body) <= ((double) interactionRangeSqr) && isTargetValid.test(mob2);
                        });
                        closest.ifPresent(mob3 -> {
                            target.set(mob3);
                            lookTarget.set(new EntityTracker(mob3, true));
                            walkTarget.set(new WalkTarget(new EntityTracker(mob3, false), speedModifier, stopDistance));
                        });
                        return true;
                    }
                    return false;
                };
            });
        });
    }
}
