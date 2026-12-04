package net.minecraft.world.entity.ai.behavior;

import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.item.ItemEntity;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/GoToWantedItem.class */
public class GoToWantedItem {
    public static BehaviorControl<LivingEntity> create(final float speedModifier, final boolean interruptOngoingWalk, final int maxDistToWalk) {
        return create(body -> {
            return true;
        }, speedModifier, interruptOngoingWalk, maxDistToWalk);
    }

    public static <E extends LivingEntity> BehaviorControl<E> create(final Predicate<E> predicate, final float speedModifier, final boolean interruptOngoingWalk, final int maxDistToWalk) {
        return BehaviorBuilder.create(i -> {
            return i.group(i.registered(MemoryModuleType.LOOK_TARGET), interruptOngoingWalk ? i.registered(MemoryModuleType.WALK_TARGET) : i.absent(MemoryModuleType.WALK_TARGET), i.present(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM), i.registered(MemoryModuleType.ITEM_PICKUP_COOLDOWN_TICKS)).apply(i, lookTarget, walkTarget, wantedItem, cooldown -> {
                return level, body, timestamp -> {
                    ItemEntity item = (ItemEntity) i.get(wantedItem);
                    if (i.tryGet(cooldown).isEmpty() && predicate.test(body) && item.closerThan(body, maxDistToWalk) && body.level().getWorldBorder().isWithinBounds(item.blockPosition()) && body.canPickUpLoot()) {
                        WalkTarget target = new WalkTarget(new EntityTracker(item, false), speedModifier, 0);
                        lookTarget.set(new EntityTracker(item, true));
                        walkTarget.set(target);
                        return true;
                    }
                    return false;
                };
            });
        });
    }
}
