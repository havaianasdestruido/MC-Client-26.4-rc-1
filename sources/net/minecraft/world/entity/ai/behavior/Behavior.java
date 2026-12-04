package net.minecraft.world.entity.ai.behavior;

import java.util.Map;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/Behavior.class */
public abstract class Behavior<E extends LivingEntity> implements BehaviorControl<E> {
    public static final int DEFAULT_DURATION = 60;
    protected final Map<MemoryModuleType<?>, MemoryStatus> entryCondition;
    private Status status;
    private long endTimestamp;
    private final int minDuration;
    private final int maxDuration;

    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/Behavior$Status.class */
    public enum Status {
        STOPPED,
        RUNNING
    }

    public Behavior(final Map<MemoryModuleType<?>, MemoryStatus> entryCondition) {
        this(entryCondition, 60);
    }

    public Behavior(final Map<MemoryModuleType<?>, MemoryStatus> entryCondition, final int timeOutDuration) {
        this(entryCondition, timeOutDuration, timeOutDuration);
    }

    public Behavior(final Map<MemoryModuleType<?>, MemoryStatus> entryCondition, final int minDuration, final int maxDuration) {
        this.status = Status.STOPPED;
        this.minDuration = minDuration;
        this.maxDuration = maxDuration;
        this.entryCondition = entryCondition;
    }

    @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
    public Status getStatus() {
        return this.status;
    }

    @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
    public Set<MemoryModuleType<?>> getRequiredMemories() {
        return this.entryCondition.keySet();
    }

    @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
    public final boolean tryStart(final ServerLevel level, final E body, final long timestamp) {
        if (hasRequiredMemories(body) && checkExtraStartConditions(level, body)) {
            this.status = Status.RUNNING;
            int duration = this.minDuration + level.getRandom().nextInt((this.maxDuration + 1) - this.minDuration);
            this.endTimestamp = timestamp + duration;
            start(level, body, timestamp);
            return true;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void start(final ServerLevel level, final E body, final long timestamp) {
    }

    @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
    public final void tickOrStop(final ServerLevel level, final E body, final long timestamp) {
        if (!timedOut(timestamp) && canStillUse(level, body, timestamp)) {
            tick(level, body, timestamp);
        } else {
            doStop(level, body, timestamp);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void tick(final ServerLevel level, final E body, final long timestamp) {
    }

    @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
    public final void doStop(final ServerLevel level, final E body, final long timestamp) {
        this.status = Status.STOPPED;
        stop(level, body, timestamp);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void stop(final ServerLevel level, final E body, final long timestamp) {
    }

    protected boolean canStillUse(final ServerLevel level, final E body, final long timestamp) {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean timedOut(final long timestamp) {
        return timestamp > this.endTimestamp;
    }

    protected boolean checkExtraStartConditions(final ServerLevel level, final E body) {
        return true;
    }

    @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
    public String debugString() {
        return getClass().getSimpleName();
    }

    protected boolean hasRequiredMemories(final E body) {
        for (Map.Entry<MemoryModuleType<?>, MemoryStatus> entry : this.entryCondition.entrySet()) {
            MemoryModuleType<?> memoryType = entry.getKey();
            MemoryStatus requiredStatus = entry.getValue();
            if (!body.getBrain().checkMemory(memoryType, requiredStatus)) {
                return false;
            }
        }
        return true;
    }
}
