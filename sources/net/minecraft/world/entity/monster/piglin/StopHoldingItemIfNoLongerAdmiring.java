package net.minecraft.world.entity.monster.piglin;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/piglin/StopHoldingItemIfNoLongerAdmiring.class */
public class StopHoldingItemIfNoLongerAdmiring {
    public static BehaviorControl<Piglin> create() {
        return BehaviorBuilder.create(i -> {
            return i.group(i.absent(MemoryModuleType.ADMIRING_ITEM)).apply(i, admiring -> {
                return level, body, timestamp -> {
                    if (body.getOffhandItem().isEmpty() || body.getOffhandItem().has(DataComponents.BLOCKS_ATTACKS)) {
                        return false;
                    }
                    PiglinAi.stopHoldingOffHandItem(level, body, true);
                    return true;
                };
            });
        });
    }
}
