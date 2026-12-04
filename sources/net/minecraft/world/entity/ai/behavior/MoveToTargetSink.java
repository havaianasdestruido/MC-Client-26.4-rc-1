package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/MoveToTargetSink.class */
public class MoveToTargetSink extends Behavior<Mob> {
    private static final int MAX_COOLDOWN_BEFORE_RETRYING = 40;
    private int remainingCooldown;
    private Path path;
    private BlockPos lastTargetPos;
    private float speedModifier;

    public MoveToTargetSink() {
        this(150, 250);
    }

    public MoveToTargetSink(final int minTimeout, final int maxTimeout) {
        super(ImmutableMap.of(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryStatus.REGISTERED, MemoryModuleType.PATH, MemoryStatus.VALUE_ABSENT, MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_PRESENT), minTimeout, maxTimeout);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean checkExtraStartConditions(final ServerLevel level, final Mob body) {
        if (this.remainingCooldown > 0) {
            this.remainingCooldown--;
            return false;
        }
        Brain<?> brain = body.getBrain();
        WalkTarget walkTarget = (WalkTarget) brain.getMemory(MemoryModuleType.WALK_TARGET).get();
        boolean reachedTarget = reachedTarget(body, walkTarget);
        if (!reachedTarget && tryComputePath(body, walkTarget, level.getGameTime())) {
            this.lastTargetPos = walkTarget.getTarget().currentBlockPosition();
            return true;
        }
        brain.eraseMemory(MemoryModuleType.WALK_TARGET);
        if (reachedTarget) {
            brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
            return false;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean canStillUse(final ServerLevel level, final Mob body, final long timestamp) {
        if (this.path == null || this.lastTargetPos == null) {
            return false;
        }
        Optional<U> memory = body.getBrain().getMemory(MemoryModuleType.WALK_TARGET);
        boolean isSpectator = ((Boolean) memory.map(MoveToTargetSink::isWalkTargetSpectator).orElse(false)).booleanValue();
        PathNavigation navigation = body.getNavigation();
        return (navigation.isDone() || !memory.isPresent() || reachedTarget(body, (WalkTarget) memory.get()) || isSpectator) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void stop(final ServerLevel level, final Mob body, final long timestamp) {
        if (body.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET) && !reachedTarget(body, (WalkTarget) body.getBrain().getMemory(MemoryModuleType.WALK_TARGET).get()) && body.getNavigation().isStuck()) {
            this.remainingCooldown = level.getRandom().nextInt(40);
        }
        body.getNavigation().stop();
        body.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        body.getBrain().eraseMemory(MemoryModuleType.PATH);
        this.path = null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void start(final ServerLevel level, final Mob body, final long timestamp) {
        body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.PATH, (MemoryModuleType) this.path);
        body.getNavigation().moveTo(this.path, this.speedModifier);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void tick(final ServerLevel level, final Mob body, final long timestamp) {
        Path newPath = body.getNavigation().getPath();
        Brain<?> brain = body.getBrain();
        if (this.path != newPath) {
            this.path = newPath;
            brain.setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.PATH, (MemoryModuleType) newPath);
        }
        if (newPath == null || this.lastTargetPos == null) {
            return;
        }
        WalkTarget walkTarget = (WalkTarget) brain.getMemory(MemoryModuleType.WALK_TARGET).get();
        if (walkTarget.getTarget().currentBlockPosition().distSqr(this.lastTargetPos) > 4.0d && tryComputePath(body, walkTarget, level.getGameTime())) {
            this.lastTargetPos = walkTarget.getTarget().currentBlockPosition();
            start(level, body, timestamp);
        }
    }

    private boolean tryComputePath(final Mob body, final WalkTarget walkTarget, final long timestamp) {
        BlockPos targetPos = walkTarget.getTarget().currentBlockPosition();
        this.path = body.getNavigation().createPath(targetPos, 0);
        this.speedModifier = walkTarget.getSpeedModifier();
        Brain<?> brain = body.getBrain();
        if (reachedTarget(body, walkTarget)) {
            brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
            return false;
        }
        boolean canReach = this.path != null && this.path.canReach();
        if (canReach) {
            brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
        } else if (!brain.hasMemoryValue(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)) {
            brain.setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, (MemoryModuleType) Long.valueOf(timestamp));
        }
        if (this.path != null) {
            return true;
        }
        Vec3 partialStep = DefaultRandomPos.getPosTowards((PathfinderMob) body, 10, 7, Vec3.atBottomCenterOf(targetPos), 1.5707963705062866d);
        if (partialStep != null) {
            this.path = body.getNavigation().createPath(partialStep.x, partialStep.y, partialStep.z, 0);
            return this.path != null;
        }
        return false;
    }

    private boolean reachedTarget(final Mob body, final WalkTarget walkTarget) {
        return walkTarget.getTarget().currentBlockPosition().distManhattan(body.blockPosition()) <= walkTarget.getCloseEnoughDist();
    }

    private static boolean isWalkTargetSpectator(final WalkTarget walkTarget) {
        PositionTracker target = walkTarget.getTarget();
        if (target instanceof EntityTracker) {
            EntityTracker entityTracker = (EntityTracker) target;
            return entityTracker.getEntity().isSpectator();
        }
        return false;
    }
}
