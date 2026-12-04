package net.minecraft.world.entity.ai.behavior.warden;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.monster.warden.Warden;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/warden/Digging.class */
public class Digging<E extends Warden> extends Behavior<E> {
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    protected /* bridge */ /* synthetic */ boolean checkExtraStartConditions(final ServerLevel level, final LivingEntity body) {
        return checkExtraStartConditions(level, (ServerLevel) ((Warden) body));
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    protected /* bridge */ /* synthetic */ boolean canStillUse(final ServerLevel level, final LivingEntity body, final long timestamp) {
        return canStillUse(level, (ServerLevel) ((Warden) body), timestamp);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public /* bridge */ /* synthetic */ void stop(final ServerLevel level, final LivingEntity body, final long timestamp) {
        stop(level, (ServerLevel) ((Warden) body), timestamp);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public /* bridge */ /* synthetic */ void start(final ServerLevel level, final LivingEntity body, final long timestamp) {
        start(level, (ServerLevel) ((Warden) body), timestamp);
    }

    public Digging(final int ticks) {
        super(ImmutableMap.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT), ticks);
    }

    protected boolean canStillUse(final ServerLevel level, final E body, final long timestamp) {
        return body.getRemovalReason() == null;
    }

    protected boolean checkExtraStartConditions(final ServerLevel level, final E body) {
        return body.onGround() || body.isInLiquid();
    }

    protected void start(final ServerLevel level, final E body, final long timestamp) {
        if (body.onGround()) {
            body.setPose(Pose.DIGGING);
            body.playSound(SoundEvents.WARDEN_DIG, 5.0f, 1.0f);
            return;
        }
        body.playSound(SoundEvents.WARDEN_AGITATED, 5.0f, 1.0f);
        stop(level, (ServerLevel) body, timestamp);
    }

    protected void stop(final ServerLevel level, final E body, final long timestamp) {
        if (body.getRemovalReason() == null) {
            body.remove(Entity.RemovalReason.DISCARDED);
        }
    }
}
