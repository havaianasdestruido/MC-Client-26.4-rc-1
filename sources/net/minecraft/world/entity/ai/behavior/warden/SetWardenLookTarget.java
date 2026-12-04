package net.minecraft.world.entity.ai.behavior.warden;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/warden/SetWardenLookTarget.class */
public class SetWardenLookTarget {
    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create(i -> {
            return i.group(i.registered(MemoryModuleType.LOOK_TARGET), i.registered(MemoryModuleType.DISTURBANCE_LOCATION), i.registered(MemoryModuleType.ROAR_TARGET), i.absent(MemoryModuleType.ATTACK_TARGET)).apply(i, lookTarget, disturbance, roarTarget, attackTarget -> {
                return level, body, timestamp -> {
                    Optional<BlockPos> target = i.tryGet(roarTarget).map((v0) -> {
                        return v0.blockPosition();
                    }).or(() -> {
                        return i.tryGet(disturbance);
                    });
                    if (target.isEmpty()) {
                        return false;
                    }
                    lookTarget.set(new BlockPosTracker(target.get()));
                    return true;
                };
            });
        });
    }
}
