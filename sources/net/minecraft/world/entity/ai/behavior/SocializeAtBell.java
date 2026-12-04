package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.memory.WalkTarget;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/SocializeAtBell.class */
public class SocializeAtBell {
    private static final float SPEED_MODIFIER = 0.3f;

    public static OneShot<LivingEntity> create() {
        return BehaviorBuilder.create(i -> {
            return i.group(i.registered(MemoryModuleType.WALK_TARGET), i.registered(MemoryModuleType.LOOK_TARGET), i.present(MemoryModuleType.MEETING_POINT), i.present(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES), i.absent(MemoryModuleType.INTERACTION_TARGET)).apply(i, walkTarget, lookTarget, meetingPoint, nearestEntities, interactionTarget -> {
                return level, body, timestamp -> {
                    GlobalPos memory = (GlobalPos) i.get(meetingPoint);
                    NearestVisibleLivingEntities visibleEntities = (NearestVisibleLivingEntities) i.get(nearestEntities);
                    if (level.getRandom().nextInt(100) == 0 && level.dimension() == memory.dimension() && memory.pos().closerToCenterThan(body.position(), 4.0d) && visibleEntities.contains(mob -> {
                        return mob.is((LivingEntity) EntityTypes.VILLAGER);
                    })) {
                        visibleEntities.findClosest(mob2 -> {
                            return mob2.is((LivingEntity) EntityTypes.VILLAGER) && mob2.distanceToSqr(body) <= 32.0d;
                        }).ifPresent(mob3 -> {
                            interactionTarget.set(mob3);
                            lookTarget.set(new EntityTracker(mob3, true));
                            walkTarget.set(new WalkTarget(new EntityTracker(mob3, false), 0.3f, 1));
                        });
                        return true;
                    }
                    return false;
                };
            });
        });
    }
}
