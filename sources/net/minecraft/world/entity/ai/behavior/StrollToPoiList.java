package net.minecraft.world.entity.ai.behavior;

import java.util.List;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.villager.Villager;
import org.apache.commons.lang3.mutable.MutableLong;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/StrollToPoiList.class */
public class StrollToPoiList {
    public static BehaviorControl<Villager> create(final MemoryModuleType<List<GlobalPos>> strollToMemoryType, final float speedModifier, final int closeEnoughDist, final int maxDistanceFromPoi, final MemoryModuleType<GlobalPos> mustBeCloseToMemoryType) {
        MutableLong nextOkStartTime = new MutableLong(0L);
        return BehaviorBuilder.create(i -> {
            return i.group(i.registered(MemoryModuleType.WALK_TARGET), i.present(strollToMemoryType), i.present(mustBeCloseToMemoryType)).apply(i, walkTarget, strollToMemory, mustBeCloseToMemory -> {
                return level, body, timestamp -> {
                    GlobalPos targetPos;
                    List<GlobalPos> strollTo = (List) i.get(strollToMemory);
                    GlobalPos stayCloseTo = (GlobalPos) i.get(mustBeCloseToMemory);
                    if (strollTo.isEmpty() || (targetPos = strollTo.get(level.getRandom().nextInt(strollTo.size()))) == null || level.dimension() != targetPos.dimension() || !stayCloseTo.pos().closerToCenterThan(body.position(), maxDistanceFromPoi)) {
                        return false;
                    }
                    if (timestamp > nextOkStartTime.longValue()) {
                        walkTarget.set(new WalkTarget(targetPos.pos(), speedModifier, closeEnoughDist));
                        nextOkStartTime.setValue(timestamp + 100);
                        return true;
                    }
                    return true;
                };
            });
        });
    }
}
