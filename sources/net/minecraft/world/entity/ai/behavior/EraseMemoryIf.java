package net.minecraft.world.entity.ai.behavior;

import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/EraseMemoryIf.class */
public class EraseMemoryIf {
    public static <E extends LivingEntity> BehaviorControl<E> create(final Predicate<E> predicate, final MemoryModuleType<?> memoryType) {
        return BehaviorBuilder.create(i -> {
            return i.group(i.present(memoryType)).apply(i, memory -> {
                return level, body, timestamp -> {
                    if (predicate.test(body)) {
                        memory.erase();
                        return true;
                    }
                    return false;
                };
            });
        });
    }
}
