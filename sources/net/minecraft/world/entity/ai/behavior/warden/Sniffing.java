package net.minecraft.world.entity.ai.behavior.warden;

import com.google.common.collect.ImmutableMap;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.monster.warden.WardenAi;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/warden/Sniffing.class */
public class Sniffing<E extends Warden> extends Behavior<E> {
    private static final double ANGER_FROM_SNIFFING_MAX_DISTANCE_XZ = 6.0d;
    private static final double ANGER_FROM_SNIFFING_MAX_DISTANCE_Y = 20.0d;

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

    public Sniffing(final int ticks) {
        super(ImmutableMap.of(MemoryModuleType.IS_SNIFFING, MemoryStatus.VALUE_PRESENT, MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED, MemoryModuleType.NEAREST_ATTACKABLE, MemoryStatus.REGISTERED, MemoryModuleType.DISTURBANCE_LOCATION, MemoryStatus.REGISTERED, MemoryModuleType.SNIFF_COOLDOWN, MemoryStatus.REGISTERED), ticks);
    }

    protected boolean canStillUse(final ServerLevel level, final E body, final long timestamp) {
        return true;
    }

    protected void start(final ServerLevel level, final E body, final long timestamp) {
        body.playSound(SoundEvents.WARDEN_SNIFF, 5.0f, 1.0f);
    }

    protected void stop(final ServerLevel level, final E body, final long timestamp) {
        if (body.hasPose(Pose.SNIFFING)) {
            body.setPose(Pose.STANDING);
        }
        body.getBrain().eraseMemory(MemoryModuleType.IS_SNIFFING);
        Optional<U> memory = body.getBrain().getMemory(MemoryModuleType.NEAREST_ATTACKABLE);
        Objects.requireNonNull(body);
        memory.filter((v1) -> {
            return r1.canTargetEntity(v1);
        }).ifPresent(entity -> {
            if (body.closerThan(entity, 6.0d, 20.0d)) {
                body.increaseAngerAt(entity);
            }
            if (!body.getBrain().hasMemoryValue(MemoryModuleType.DISTURBANCE_LOCATION)) {
                WardenAi.setDisturbanceLocation(body, entity.blockPosition());
            }
        });
    }
}
