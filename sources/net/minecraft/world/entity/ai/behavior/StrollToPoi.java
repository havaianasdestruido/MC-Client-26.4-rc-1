package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import org.apache.commons.lang3.mutable.MutableLong;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/StrollToPoi.class */
public class StrollToPoi {
    public static BehaviorControl<PathfinderMob> create(final MemoryModuleType<GlobalPos> memoryType, final float speedModifier, final int closeEnoughDist, final int maxDistanceFromPoi) {
        MutableLong nextOkStartTime = new MutableLong(0L);
        return BehaviorBuilder.create(i -> {
            return i.group(i.registered(MemoryModuleType.WALK_TARGET), i.present(memoryType)).apply(i, walkTarget, memory -> {
                return level, body, timestamp -> {
                    GlobalPos pos = (GlobalPos) i.get(memory);
                    if (level.dimension() != pos.dimension() || !pos.pos().closerToCenterThan(body.position(), maxDistanceFromPoi)) {
                        return false;
                    }
                    if (timestamp <= nextOkStartTime.longValue()) {
                        return true;
                    }
                    walkTarget.set(new WalkTarget(pos.pos(), speedModifier, closeEnoughDist));
                    nextOkStartTime.setValue(timestamp + 80);
                    return true;
                };
            });
        });
    }
}
