package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/CountDownCooldownTicks.class */
public class CountDownCooldownTicks extends Behavior<LivingEntity> {
    private final MemoryModuleType<Integer> cooldownTicks;

    public CountDownCooldownTicks(final MemoryModuleType<Integer> cooldownTicks) {
        super(ImmutableMap.of(cooldownTicks, MemoryStatus.VALUE_PRESENT));
        this.cooldownTicks = cooldownTicks;
    }

    private Optional<Integer> getCooldownTickMemory(final LivingEntity body) {
        return body.getBrain().getMemory(this.cooldownTicks);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean timedOut(final long timestamp) {
        return false;
    }

    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    protected boolean canStillUse(final ServerLevel level, final LivingEntity body, final long timestamp) {
        Optional<Integer> calmDownTicks = getCooldownTickMemory(body);
        return calmDownTicks.isPresent() && calmDownTicks.get().intValue() > 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void tick(final ServerLevel level, final LivingEntity body, final long timestamp) {
        Optional<Integer> calmDownTicks = getCooldownTickMemory(body);
        body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) this.cooldownTicks, (MemoryModuleType) Integer.valueOf(calmDownTicks.get().intValue() - 1));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void stop(final ServerLevel level, final LivingEntity body, final long timestamp) {
        body.getBrain().eraseMemory(this.cooldownTicks);
    }
}
