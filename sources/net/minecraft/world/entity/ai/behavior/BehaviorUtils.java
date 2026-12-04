package net.minecraft.world.entity.ai.behavior;

import java.util.Comparator;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/BehaviorUtils.class */
public class BehaviorUtils {
    private BehaviorUtils() {
    }

    public static void lockGazeAndWalkToEachOther(final LivingEntity entity1, final LivingEntity entity2, final float speedModifier, final int closeEnoughDistance) {
        lookAtEachOther(entity1, entity2);
        setWalkAndLookTargetMemoriesToEachOther(entity1, entity2, speedModifier, closeEnoughDistance);
    }

    public static boolean entityIsVisible(final Brain<?> brain, final LivingEntity targetEntity) {
        Optional<U> memory = brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
        return memory.isPresent() && ((NearestVisibleLivingEntities) memory.get()).contains(targetEntity);
    }

    public static boolean targetIsValid(final Brain<?> brain, final MemoryModuleType<? extends LivingEntity> memory, final EntityType<?> targetType) {
        return targetIsValid(brain, memory, entity -> {
            return entity.is((LivingEntity) targetType);
        });
    }

    /* JADX WARN: Multi-variable type inference failed */
    private static boolean targetIsValid(final Brain<?> brain, final MemoryModuleType<? extends LivingEntity> memory, final Predicate<LivingEntity> targetPredicate) {
        return brain.getMemory(memory).filter(targetPredicate).filter((v0) -> {
            return v0.isAlive();
        }).filter(entity -> {
            return entityIsVisible(brain, entity);
        }).isPresent();
    }

    private static void lookAtEachOther(final LivingEntity entity1, final LivingEntity entity2) {
        lookAtEntity(entity1, entity2);
        lookAtEntity(entity2, entity1);
    }

    public static void lookAtEntity(final LivingEntity looker, final LivingEntity targetEntity) {
        looker.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.LOOK_TARGET, (MemoryModuleType) new EntityTracker(targetEntity, true));
    }

    private static void setWalkAndLookTargetMemoriesToEachOther(final LivingEntity entity1, final LivingEntity entity2, final float speedModifier, final int closeEnoughDistance) {
        setWalkAndLookTargetMemories(entity1, entity2, speedModifier, closeEnoughDistance);
        setWalkAndLookTargetMemories(entity2, entity1, speedModifier, closeEnoughDistance);
    }

    public static void setWalkAndLookTargetMemories(final LivingEntity walker, final Entity targetEntity, final float speedModifier, final int closeEnoughDistance) {
        setWalkAndLookTargetMemories(walker, new EntityTracker(targetEntity, true), speedModifier, closeEnoughDistance);
    }

    public static void setWalkAndLookTargetMemories(final LivingEntity walker, final BlockPos targetPos, final float speedModifier, final int closeEnoughDistance) {
        setWalkAndLookTargetMemories(walker, new BlockPosTracker(targetPos), speedModifier, closeEnoughDistance);
    }

    public static void setWalkAndLookTargetMemories(final LivingEntity walker, final PositionTracker target, final float speedModifier, final int closeEnoughDistance) {
        WalkTarget walkTarget = new WalkTarget(target, speedModifier, closeEnoughDistance);
        walker.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.LOOK_TARGET, (MemoryModuleType) target);
        walker.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.WALK_TARGET, (MemoryModuleType) walkTarget);
    }

    public static void throwItem(final LivingEntity thrower, final ItemStack item, final Vec3 targetPos) {
        Vec3 throwVelocity = new Vec3(0.30000001192092896d, 0.30000001192092896d, 0.30000001192092896d);
        throwItem(thrower, item, targetPos, throwVelocity, 0.3f);
    }

    public static void throwItem(final LivingEntity thrower, final ItemStack item, final Vec3 targetPos, final Vec3 throwVelocity, final float handYDistanceFromEye) {
        double yHandPos = thrower.getEyeY() - handYDistanceFromEye;
        ItemEntity itemEntity = new ItemEntity(thrower.level(), thrower.getX(), yHandPos, thrower.getZ(), item);
        itemEntity.setThrower(thrower);
        Vec3 throwVector = targetPos.subtract(thrower.position());
        itemEntity.setDeltaMovement(throwVector.normalize().multiply(throwVelocity.x, throwVelocity.y, throwVelocity.z));
        itemEntity.setDefaultPickUpDelay();
        thrower.level().addFreshEntity(itemEntity);
    }

    public static SectionPos findSectionClosestToVillage(final ServerLevel level, final SectionPos center, final int radius) {
        int distToVillage = level.sectionsToVillage(center);
        Stream<SectionPos> filter = SectionPos.cube(center, radius).filter(s -> {
            return level.sectionsToVillage(s) < distToVillage;
        });
        Objects.requireNonNull(level);
        return filter.min(Comparator.comparingInt(this::sectionsToVillage)).orElse(center);
    }

    public static boolean isWithinAttackRange(final Mob body, final LivingEntity target, final int projectileAttackRangeMargin) {
        Item item = body.getMainHandItem().getItem();
        if (item instanceof ProjectileWeaponItem) {
            ProjectileWeaponItem weapon = (ProjectileWeaponItem) item;
            if (body.canUseNonMeleeWeapon(body.getMainHandItem())) {
                int maxAllowedDistance = weapon.getDefaultProjectileRange() - projectileAttackRangeMargin;
                return body.closerThan(target, maxAllowedDistance);
            }
        }
        return body.isWithinMeleeAttackRange(target);
    }

    public static boolean isOtherTargetMuchFurtherAwayThanCurrentAttackTarget(final LivingEntity body, final LivingEntity otherTarget, final double howMuchFurtherAway) {
        Optional<U> memory = body.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET);
        if (memory.isEmpty()) {
            return false;
        }
        double distSqrToCurrentTarget = body.distanceToSqr(((LivingEntity) memory.get()).position());
        double distSqrToOtherTarget = body.distanceToSqr(otherTarget.position());
        return distSqrToOtherTarget > distSqrToCurrentTarget + (howMuchFurtherAway * howMuchFurtherAway);
    }

    public static boolean canSee(final LivingEntity body, final LivingEntity target) {
        Brain<?> brain = body.getBrain();
        if (!brain.hasMemoryValue(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)) {
            return false;
        }
        return ((NearestVisibleLivingEntities) brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).get()).contains(target);
    }

    public static LivingEntity getNearestTarget(final LivingEntity body, final Optional<LivingEntity> target1, final LivingEntity target2) {
        if (target1.isEmpty()) {
            return target2;
        }
        return getTargetNearestMe(body, target1.get(), target2);
    }

    public static LivingEntity getTargetNearestMe(final LivingEntity body, final LivingEntity target1, final LivingEntity target2) {
        Vec3 pos1 = target1.position();
        Vec3 pos2 = target2.position();
        return body.distanceToSqr(pos1) < body.distanceToSqr(pos2) ? target1 : target2;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static Optional<LivingEntity> getLivingEntityFromUUIDMemory(final LivingEntity body, final MemoryModuleType<UUID> memoryType) {
        return body.getBrain().getMemory(memoryType).map(uuid -> {
            return body.level().getEntity(uuid);
        }).map(entity -> {
            if (entity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) entity;
                return livingEntity;
            }
            return null;
        });
    }

    public static Vec3 getRandomSwimmablePos(final PathfinderMob body, final int maxHorizontalDistance, final int maxVerticalDistance) {
        Vec3 targetPos = DefaultRandomPos.getPos(body, maxHorizontalDistance, maxVerticalDistance);
        int count = 0;
        while (targetPos != null && !body.level().getBlockState(BlockPos.containing(targetPos)).isPathfindable(PathComputationType.WATER)) {
            int i = count;
            count++;
            if (i >= 10) {
                break;
            }
            targetPos = DefaultRandomPos.getPos(body, maxHorizontalDistance, maxVerticalDistance);
        }
        return targetPos;
    }

    public static boolean isBreeding(final LivingEntity body) {
        return body.getBrain().hasMemoryValue(MemoryModuleType.BREED_TARGET);
    }
}
