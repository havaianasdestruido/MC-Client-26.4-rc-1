package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/OneShot.class */
public abstract class OneShot<E extends LivingEntity> implements BehaviorControl<E>, Trigger<E> {
    private Behavior.Status status = Behavior.Status.STOPPED;

    @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
    public final Behavior.Status getStatus() {
        return this.status;
    }

    @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
    public final boolean tryStart(final ServerLevel level, final E body, final long timestamp) {
        if (trigger(level, body, timestamp)) {
            this.status = Behavior.Status.RUNNING;
            return true;
        }
        return false;
    }

    @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
    public final void tickOrStop(final ServerLevel level, final E body, final long timestamp) {
        doStop(level, body, timestamp);
    }

    @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
    public final void doStop(final ServerLevel level, final E body, final long timestamp) {
        this.status = Behavior.Status.STOPPED;
    }

    @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
    public String debugString() {
        return getClass().getSimpleName();
    }
}
