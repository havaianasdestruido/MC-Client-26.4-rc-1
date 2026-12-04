package net.minecraft.world.entity.ai.behavior;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.blockscan.OrderedBlockMatcher;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/AnimalPanic.class */
public class AnimalPanic<E extends PathfinderMob> extends Behavior<E> {
    private static final int PANIC_MIN_DURATION = 100;
    private static final int PANIC_MAX_DURATION = 120;
    private static final int PANIC_DISTANCE_HORIZONTAL = 5;
    private static final int PANIC_DISTANCE_VERTICAL = 4;
    private final float speedMultiplier;
    private final Function<PathfinderMob, TagKey<DamageType>> panicCausingDamageTypes;
    private final Function<E, Vec3> positionGetter;

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    protected /* bridge */ /* synthetic */ boolean checkExtraStartConditions(final ServerLevel level, final LivingEntity body) {
        return checkExtraStartConditions(level, (ServerLevel) ((PathfinderMob) body));
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    protected /* bridge */ /* synthetic */ boolean canStillUse(final ServerLevel level, final LivingEntity body, final long timestamp) {
        return canStillUse(level, (ServerLevel) ((PathfinderMob) body), timestamp);
    }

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

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public /* bridge */ /* synthetic */ void start(final ServerLevel level, final LivingEntity body, final long timestamp) {
        start(level, (ServerLevel) ((PathfinderMob) body), timestamp);
    }

    public AnimalPanic(final float speedMultiplier) {
        this(speedMultiplier, pathfinderMob -> {
            return DamageTypeTags.PANIC_CAUSES;
        }, mob -> {
            return LandRandomPos.getPos(mob, 5, 4);
        });
    }

    public AnimalPanic(final float speedMultiplier, final int flyHeight) {
        this(speedMultiplier, pathfinderMob -> {
            return DamageTypeTags.PANIC_CAUSES;
        }, mob -> {
            return AirAndWaterRandomPos.getPos(mob, 5, 4, flyHeight, mob.getViewVector(0.0f).x, mob.getViewVector(0.0f).z, 1.5707963705062866d);
        });
    }

    public AnimalPanic(final float speedMultiplier, final Function<PathfinderMob, TagKey<DamageType>> panicCausingDamageTypes) {
        this(speedMultiplier, panicCausingDamageTypes, mob -> {
            return LandRandomPos.getPos(mob, 5, 4);
        });
    }

    public AnimalPanic(final float speedMultiplier, final Function<PathfinderMob, TagKey<DamageType>> panicCausingDamageTypes, final Function<E, Vec3> positionGetter) {
        super(Map.of(MemoryModuleType.IS_PANICKING, MemoryStatus.REGISTERED, MemoryModuleType.HURT_BY, MemoryStatus.REGISTERED), 100, 120);
        this.speedMultiplier = speedMultiplier;
        this.panicCausingDamageTypes = panicCausingDamageTypes;
        this.positionGetter = positionGetter;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean checkExtraStartConditions(final ServerLevel level, final E body) {
        return ((Boolean) body.getBrain().getMemory(MemoryModuleType.HURT_BY).map(d -> {
            return Boolean.valueOf(d.is(this.panicCausingDamageTypes.apply(body)));
        }).orElse(false)).booleanValue() || body.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING);
    }

    protected boolean canStillUse(final ServerLevel level, final E body, final long timestamp) {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void start(final ServerLevel level, final E body, final long timestamp) {
        body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.IS_PANICKING, (MemoryModuleType) true);
        body.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        body.getNavigation().stop();
    }

    protected void stop(final ServerLevel level, final E body, final long timestamp) {
        Brain<?> brain = body.getBrain();
        brain.eraseMemory(MemoryModuleType.IS_PANICKING);
    }

    protected void tick(final ServerLevel level, final E body, final long timestamp) {
        Vec3 panicToPos;
        if (body.getNavigation().isDone() && (panicToPos = getPanicPos(body, level)) != null) {
            body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.WALK_TARGET, (MemoryModuleType) new WalkTarget(panicToPos, this.speedMultiplier, 0));
        }
    }

    private Vec3 getPanicPos(final E body, final ServerLevel level) {
        if (body.isOnFire()) {
            Optional<U> map = lookForWater(level, body).map((v0) -> {
                return Vec3.atBottomCenterOf(v0);
            });
            if (map.isPresent()) {
                return (Vec3) map.get();
            }
        }
        return this.positionGetter.apply(body);
    }

    private Optional<BlockPos> lookForWater(final LevelReader level, final Entity mob) {
        BlockPos mobPosition = mob.blockPosition();
        if (!level.getBlockState(mobPosition).getCollisionShape(level, mobPosition).isEmpty()) {
            return Optional.empty();
        }
        OrderedBlockMatcher blockMatcher = level.findBlocksInBoxByManhattanDistance(mobPosition, 5, 1).filterState(AnimalPanic::isWater);
        if (Mth.ceil(mob.getBbWidth()) == 2) {
            return blockMatcher.findFirst(pos, blockState -> {
                return isWater(level.getBlockState(pos.south())) && isWater(level.getBlockState(pos.east())) && isWater(level.getBlockState(pos.south().east()));
            });
        }
        return blockMatcher.findFirst();
    }

    private static boolean isWater(final BlockState state) {
        return state.getFluidState().is((TagKey) FluidTags.WATER);
    }
}
