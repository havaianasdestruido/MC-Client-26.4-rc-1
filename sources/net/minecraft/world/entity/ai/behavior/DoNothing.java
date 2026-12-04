package net.minecraft.world.entity.ai.behavior;

import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/DoNothing.class */
public class DoNothing implements BehaviorControl<LivingEntity> {
    private final int minDuration;
    private final int maxDuration;
    private Behavior.Status status = Behavior.Status.STOPPED;
    private long endTimestamp;

    public DoNothing(final int minDuration, final int maxDuration) {
        this.minDuration = minDuration;
        this.maxDuration = maxDuration;
    }

    @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
    public Behavior.Status getStatus() {
        return this.status;
    }

    @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
    public Set<MemoryModuleType<?>> getRequiredMemories() {
        return Set.of();
    }

    @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
    public final boolean tryStart(final ServerLevel level, final LivingEntity body, final long timestamp) {
        this.status = Behavior.Status.RUNNING;
        int duration = this.minDuration + level.getRandom().nextInt((this.maxDuration + 1) - this.minDuration);
        this.endTimestamp = timestamp + duration;
        return true;
    }

    @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
    public final void tickOrStop(final ServerLevel level, final LivingEntity body, final long timestamp) {
        if (timestamp > this.endTimestamp) {
            doStop(level, body, timestamp);
        }
    }

    @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
    public final void doStop(final ServerLevel level, final LivingEntity body, final long timestamp) {
        this.status = Behavior.Status.STOPPED;
    }

    @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
    public String debugString() {
        return getClass().getSimpleName();
    }
}
