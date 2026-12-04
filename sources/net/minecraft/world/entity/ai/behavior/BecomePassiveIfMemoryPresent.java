package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/BecomePassiveIfMemoryPresent.class */
public class BecomePassiveIfMemoryPresent {
    public static BehaviorControl<LivingEntity> create(final MemoryModuleType<?> pacifyingMemory, final int pacifyDuration) {
        return BehaviorBuilder.create(i -> {
            return i.group(i.registered(MemoryModuleType.ATTACK_TARGET), i.absent(MemoryModuleType.PACIFIED), i.present(pacifyingMemory)).apply(i, i.point(() -> {
                return "[BecomePassive if " + String.valueOf(pacifyingMemory) + " present]";
            }, attackTarget, pacified, pacifying -> {
                return level, body, timestamp -> {
                    pacified.setWithExpiry(true, pacifyDuration);
                    attackTarget.erase();
                    return true;
                };
            }));
        });
    }
}
