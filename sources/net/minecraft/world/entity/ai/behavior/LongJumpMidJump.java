package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/LongJumpMidJump.class */
public class LongJumpMidJump extends Behavior<Mob> {
    public static final int TIME_OUT_DURATION = 100;
    private final UniformInt timeBetweenLongJumps;
    private final SoundEvent landingSound;

    public LongJumpMidJump(final UniformInt timeBetweenLongJumps, final SoundEvent landingSound) {
        super(ImmutableMap.of(MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED, MemoryModuleType.LONG_JUMP_MID_JUMP, MemoryStatus.VALUE_PRESENT), 100);
        this.timeBetweenLongJumps = timeBetweenLongJumps;
        this.landingSound = landingSound;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean canStillUse(final ServerLevel level, final Mob body, final long timestamp) {
        return !body.onGround();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void start(final ServerLevel level, final Mob body, final long timestamp) {
        body.setDiscardFriction(true);
        body.setPose(Pose.LONG_JUMPING);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void stop(final ServerLevel level, final Mob body, final long timestamp) {
        if (body.onGround()) {
            body.setDeltaMovement(body.getDeltaMovement().multiply(0.10000000149011612d, 1.0d, 0.10000000149011612d));
            level.playSound((Entity) null, body, this.landingSound, SoundSource.NEUTRAL, 2.0f, 1.0f);
        }
        body.setDiscardFriction(false);
        body.setPose(Pose.STANDING);
        body.getBrain().eraseMemory(MemoryModuleType.LONG_JUMP_MID_JUMP);
        body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS, (MemoryModuleType) Integer.valueOf(this.timeBetweenLongJumps.sample(level.getRandom())));
    }
}
