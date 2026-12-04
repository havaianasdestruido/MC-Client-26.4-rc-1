package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/JumpOnBed.class */
public class JumpOnBed extends Behavior<Mob> {
    private static final int MAX_TIME_TO_REACH_BED = 100;
    private static final int MIN_JUMPS = 3;
    private static final int MAX_JUMPS = 6;
    private static final int COOLDOWN_BETWEEN_JUMPS = 5;
    private final float speedModifier;
    private BlockPos targetBed;
    private int remainingTimeToReachBed;
    private int remainingJumps;
    private int remainingCooldownUntilNextJump;

    public JumpOnBed(final float speedModifier) {
        super(ImmutableMap.of(MemoryModuleType.NEAREST_BED, MemoryStatus.VALUE_PRESENT, MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT));
        this.speedModifier = speedModifier;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean checkExtraStartConditions(final ServerLevel level, final Mob body) {
        return body.isBaby() && nearBed(level, body);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void start(final ServerLevel level, final Mob body, final long timestamp) {
        super.start(level, (ServerLevel) body, timestamp);
        getNearestBed(body).ifPresent(targetBed -> {
            this.targetBed = targetBed;
            this.remainingTimeToReachBed = 100;
            this.remainingJumps = 3 + level.getRandom().nextInt(4);
            this.remainingCooldownUntilNextJump = 0;
            startWalkingTowardsBed(body, targetBed);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void stop(final ServerLevel level, final Mob body, final long timestamp) {
        super.stop(level, (ServerLevel) body, timestamp);
        this.targetBed = null;
        this.remainingTimeToReachBed = 0;
        this.remainingJumps = 0;
        this.remainingCooldownUntilNextJump = 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean canStillUse(final ServerLevel level, final Mob body, final long timestamp) {
        return (!body.isBaby() || this.targetBed == null || !isJumpable(level, this.targetBed) || tiredOfWalking(level, body) || tiredOfJumping(level, body)) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean timedOut(final long timestamp) {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void tick(final ServerLevel level, final Mob body, final long timestamp) {
        if (!onOrOverBed(level, body)) {
            this.remainingTimeToReachBed--;
        } else if (this.remainingCooldownUntilNextJump > 0) {
            this.remainingCooldownUntilNextJump--;
        } else if (onBedSurface(level, body)) {
            body.getJumpControl().jump();
            this.remainingJumps--;
            this.remainingCooldownUntilNextJump = 5;
        }
    }

    private void startWalkingTowardsBed(final Mob body, final BlockPos bedPos) {
        body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.WALK_TARGET, (MemoryModuleType) new WalkTarget(bedPos, this.speedModifier, 0));
    }

    private boolean nearBed(final ServerLevel level, final Mob body) {
        return onOrOverBed(level, body) || getNearestBed(body).isPresent();
    }

    private boolean onOrOverBed(final ServerLevel level, final Mob body) {
        BlockPos bodyPos = body.blockPosition();
        BlockPos oneBelow = bodyPos.below();
        return isJumpable(level, bodyPos) || isJumpable(level, oneBelow);
    }

    private boolean onBedSurface(final ServerLevel level, final Mob body) {
        return isJumpable(level, body.blockPosition());
    }

    private boolean isJumpable(final ServerLevel level, final BlockPos bodyPos) {
        return level.getBlockState(bodyPos).is((TagKey) BlockTags.VILLAGER_BABIES_CAN_JUMP_ON_BED);
    }

    private Optional<BlockPos> getNearestBed(final Mob body) {
        return body.getBrain().getMemory(MemoryModuleType.NEAREST_BED);
    }

    private boolean tiredOfWalking(final ServerLevel level, final Mob body) {
        return !onOrOverBed(level, body) && this.remainingTimeToReachBed <= 0;
    }

    private boolean tiredOfJumping(final ServerLevel level, final Mob body) {
        return onOrOverBed(level, body) && this.remainingJumps <= 0;
    }
}
