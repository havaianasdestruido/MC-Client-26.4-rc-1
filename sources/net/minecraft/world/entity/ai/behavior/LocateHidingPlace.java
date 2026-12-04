package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypeIds;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/LocateHidingPlace.class */
public class LocateHidingPlace {
    public static OneShot<LivingEntity> create(final int radius, final float speedModifier, final int closeEnoughDist) {
        return BehaviorBuilder.create(i -> {
            return i.group(i.absent(MemoryModuleType.WALK_TARGET), i.registered(MemoryModuleType.HOME), i.registered(MemoryModuleType.HIDING_PLACE), i.registered(MemoryModuleType.PATH), i.registered(MemoryModuleType.LOOK_TARGET), i.registered(MemoryModuleType.BREED_TARGET), i.registered(MemoryModuleType.INTERACTION_TARGET)).apply(i, walkTarget, home, hidingPlace, path, lookTarget, breedTarget, interactionTarget -> {
                return level, body, timestamp -> {
                    level.getPoiManager().find(p -> {
                        return p.is(PoiTypeIds.HOME);
                    }, blockPos -> {
                        return true;
                    }, body.blockPosition(), closeEnoughDist + 1, PoiManager.Occupancy.ANY).filter(p2 -> {
                        return p2.closerToCenterThan(body.position(), closeEnoughDist);
                    }).or(() -> {
                        return level.getPoiManager().getRandom(p3 -> {
                            return p3.is(PoiTypeIds.HOME);
                        }, blockPos2 -> {
                            return true;
                        }, PoiManager.Occupancy.ANY, body.blockPosition(), radius, body.getRandom());
                    }).or(() -> {
                        return i.tryGet(home).map((v0) -> {
                            return v0.pos();
                        });
                    }).ifPresent(pos -> {
                        path.erase();
                        lookTarget.erase();
                        breedTarget.erase();
                        interactionTarget.erase();
                        hidingPlace.set(GlobalPos.of(level.dimension(), pos));
                        if (!pos.closerToCenterThan(body.position(), closeEnoughDist)) {
                            walkTarget.set(new WalkTarget(pos, speedModifier, closeEnoughDist));
                        }
                    });
                    return true;
                };
            });
        });
    }
}
