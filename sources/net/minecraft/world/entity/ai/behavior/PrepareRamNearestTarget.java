package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/PrepareRamNearestTarget.class */
public class PrepareRamNearestTarget<E extends PathfinderMob> extends Behavior<E> {
    public static final int TIME_OUT_DURATION = 160;
    private final ToIntFunction<E> getCooldownOnFail;
    private final int minRamDistance;
    private final int maxRamDistance;
    private final float walkSpeed;
    private final TargetingConditions ramTargeting;
    private final int ramPrepareTime;
    private final Function<E, SoundEvent> getPrepareRamSound;
    private Optional<Long> reachedRamPositionTimestamp;
    private Optional<RamCandidate> ramCandidate;

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public /* bridge */ /* synthetic */ void stop(final ServerLevel level, final LivingEntity body, final long timestamp) {
        stop(level, (ServerLevel) ((PathfinderMob) body), timestamp);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public /* bridge */ /* synthetic */ void tick(final ServerLevel level, final LivingEntity body, final long timestamp) {
        tick(level, (ServerLevel) ((PathfinderMob) body), timestamp);
    }

    public PrepareRamNearestTarget(final ToIntFunction<E> getCooldownOnFail, final int minRamDistance, final int maxRamDistance, final float walkSpeed, final TargetingConditions ramTargeting, final int ramPrepareTime, final Function<E, SoundEvent> getPrepareRamSound) {
        super(ImmutableMap.of(MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED, MemoryModuleType.RAM_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT, MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT, MemoryModuleType.RAM_TARGET, MemoryStatus.VALUE_ABSENT), 160);
        this.reachedRamPositionTimestamp = Optional.empty();
        this.ramCandidate = Optional.empty();
        this.getCooldownOnFail = getCooldownOnFail;
        this.minRamDistance = minRamDistance;
        this.maxRamDistance = maxRamDistance;
        this.walkSpeed = walkSpeed;
        this.ramTargeting = ramTargeting;
        this.ramPrepareTime = ramPrepareTime;
        this.getPrepareRamSound = getPrepareRamSound;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void start(final ServerLevel level, final PathfinderMob body, final long timestamp) {
        Brain<?> brain = body.getBrain();
        brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).flatMap(livingEntities -> {
            return livingEntities.findClosest(entity -> {
                return this.ramTargeting.test(level, body, entity);
            });
        }).ifPresent(livingEntity -> {
            chooseRamPosition(body, livingEntity);
        });
    }

    protected void stop(final ServerLevel level, final E body, final long timestamp) {
        Brain<?> brain = body.getBrain();
        if (!brain.hasMemoryValue(MemoryModuleType.RAM_TARGET)) {
            level.broadcastEntityEvent(body, (byte) 59);
            brain.setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.RAM_COOLDOWN_TICKS, (MemoryModuleType) Integer.valueOf(this.getCooldownOnFail.applyAsInt(body)));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean canStillUse(final ServerLevel level, final PathfinderMob body, final long timestamp) {
        return this.ramCandidate.isPresent() && this.ramCandidate.get().getTarget().isAlive();
    }

    protected void tick(final ServerLevel level, final E body, final long timestamp) {
        if (this.ramCandidate.isEmpty()) {
            return;
        }
        body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.WALK_TARGET, (MemoryModuleType) new WalkTarget(this.ramCandidate.get().getStartPosition(), this.walkSpeed, 0));
        body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.LOOK_TARGET, (MemoryModuleType) new EntityTracker(this.ramCandidate.get().getTarget(), true));
        boolean didTargetMove = !this.ramCandidate.get().getTarget().blockPosition().equals(this.ramCandidate.get().getTargetPosition());
        if (didTargetMove) {
            level.broadcastEntityEvent(body, (byte) 59);
            body.getNavigation().stop();
            chooseRamPosition(body, this.ramCandidate.get().target);
            return;
        }
        BlockPos startRamPos = body.blockPosition();
        if (startRamPos.equals(this.ramCandidate.get().getStartPosition())) {
            level.broadcastEntityEvent(body, (byte) 58);
            if (this.reachedRamPositionTimestamp.isEmpty()) {
                this.reachedRamPositionTimestamp = Optional.of(Long.valueOf(timestamp));
            }
            if (timestamp - this.reachedRamPositionTimestamp.get().longValue() >= this.ramPrepareTime) {
                body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.RAM_TARGET, (MemoryModuleType) getEdgeOfBlock(startRamPos, this.ramCandidate.get().getTargetPosition()));
                level.playSound((Entity) null, body, this.getPrepareRamSound.apply(body), SoundSource.NEUTRAL, 1.0f, body.getVoicePitch());
                this.ramCandidate = Optional.empty();
            }
        }
    }

    private Vec3 getEdgeOfBlock(final BlockPos startRamPos, final BlockPos targetPos) {
        double xOffset = 0.5d * Mth.sign(targetPos.getX() - startRamPos.getX());
        double zOffset = 0.5d * Mth.sign(targetPos.getZ() - startRamPos.getZ());
        return Vec3.atBottomCenterOf(targetPos).add(xOffset, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, zOffset);
    }

    private Optional<BlockPos> calculateRammingStartPosition(final PathfinderMob body, final LivingEntity ramableTarget) {
        BlockPos targetPos = ramableTarget.blockPosition();
        if (!isWalkableBlock(body, targetPos)) {
            return Optional.empty();
        }
        List<BlockPos> possibleRamPositions = new ArrayList<>();
        BlockPos.MutableBlockPos walkablePosFurthestAwayFromTarget = targetPos.mutable();
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction direction = it.next();
            walkablePosFurthestAwayFromTarget.set(targetPos);
            int distance = 0;
            while (true) {
                if (distance >= this.maxRamDistance) {
                    break;
                } else if (isWalkableBlock(body, walkablePosFurthestAwayFromTarget.move(direction))) {
                    distance++;
                } else {
                    walkablePosFurthestAwayFromTarget.move(direction.getOpposite());
                    break;
                }
            }
            if (walkablePosFurthestAwayFromTarget.distManhattan(targetPos) >= this.minRamDistance) {
                possibleRamPositions.add(walkablePosFurthestAwayFromTarget.immutable());
            }
        }
        PathNavigation navigation = body.getNavigation();
        Stream<BlockPos> stream = possibleRamPositions.stream();
        BlockPos blockPosition = body.blockPosition();
        Objects.requireNonNull(blockPosition);
        return stream.sorted(Comparator.comparingDouble((v1) -> {
            return r1.distSqr(v1);
        })).filter(pos -> {
            Path path = navigation.createPath(pos, 0);
            return path != null && path.canReach();
        }).findFirst();
    }

    private boolean isWalkableBlock(final PathfinderMob body, final BlockPos targetPos) {
        return body.getNavigation().isStableDestination(targetPos) && body.getPathfindingMalus(WalkNodeEvaluator.getPathTypeStatic(body, targetPos)) == 0.0f;
    }

    private void chooseRamPosition(final PathfinderMob body, final LivingEntity ramableTarget) {
        this.reachedRamPositionTimestamp = Optional.empty();
        this.ramCandidate = calculateRammingStartPosition(body, ramableTarget).map(pos -> {
            return new RamCandidate(pos, ramableTarget.blockPosition(), ramableTarget);
        });
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/PrepareRamNearestTarget$RamCandidate.class */
    public static class RamCandidate {
        private final BlockPos startPosition;
        private final BlockPos targetPosition;
        private final LivingEntity target;

        public RamCandidate(final BlockPos startPosition, final BlockPos targetPosition, final LivingEntity target) {
            this.startPosition = startPosition;
            this.targetPosition = targetPosition;
            this.target = target;
        }

        public BlockPos getStartPosition() {
            return this.startPosition;
        }

        public BlockPos getTargetPosition() {
            return this.targetPosition;
        }

        public LivingEntity getTarget() {
            return this.target;
        }
    }
}
