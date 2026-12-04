package net.minecraft.world.entity.ai.behavior.warden;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.monster.warden.Warden;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/warden/Emerging.class */
public class Emerging<E extends Warden> extends Behavior<E> {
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

    public Emerging(final int ticks) {
        super(ImmutableMap.of(MemoryModuleType.IS_EMERGING, MemoryStatus.VALUE_PRESENT, MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED), ticks);
    }

    protected boolean canStillUse(final ServerLevel level, final E body, final long timestamp) {
        return true;
    }

    protected void start(final ServerLevel level, final E body, final long timestamp) {
        body.setPose(Pose.EMERGING);
        body.playSound(SoundEvents.WARDEN_EMERGE, 5.0f, 1.0f);
    }

    protected void stop(final ServerLevel level, final E body, final long timestamp) {
        if (body.hasPose(Pose.EMERGING)) {
            body.setPose(Pose.STANDING);
        }
    }
}
