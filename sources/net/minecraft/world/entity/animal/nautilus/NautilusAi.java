package net.minecraft.world.entity.animal.nautilus;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.ActivityData;
import net.minecraft.world.entity.ai.behavior.AnimalMakeLove;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.behavior.ChargeAttack;
import net.minecraft.world.entity.ai.behavior.CountDownCooldownTicks;
import net.minecraft.world.entity.ai.behavior.FollowTemptation;
import net.minecraft.world.entity.ai.behavior.GateBehavior;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/nautilus/NautilusAi.class */
public class NautilusAi {
    private static final float SPEED_MULTIPLIER_WHEN_IDLING_IN_WATER = 1.0f;
    private static final float SPEED_MULTIPLIER_WHEN_TEMPTED = 1.3f;
    private static final float SPEED_MULTIPLIER_WHEN_MAKING_LOVE = 0.4f;
    private static final float SPEED_MULTIPLIER_WHEN_PANICKING = 1.6f;
    private static final float SPEED_WHEN_ATTACKING = 0.6f;
    private static final float ATTACK_KNOCKBACK_FORCE = 2.0f;
    private static final int ANGER_DURATION = 400;
    private static final int TIME_BETWEEN_ATTACKS = 80;
    private static final double MAX_CHARGE_DISTANCE = 12.0d;
    private static final double MAX_TARGET_DETECTION_DISTANCE = 11.0d;
    private static final UniformInt TIME_BETWEEN_NON_PLAYER_ATTACKS = UniformInt.of(2400, 3600);
    protected static final TargetingConditions ATTACK_TARGET_CONDITIONS = TargetingConditions.forCombat().selector(target, level -> {
        return (((Boolean) level.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue() || !target.is((LivingEntity) EntityTypes.ARMOR_STAND)) && level.getWorldBorder().isWithinBounds(target.getBoundingBox());
    });

    /* JADX INFO: Access modifiers changed from: protected */
    public static void initMemories(final AbstractNautilus body, final RandomSource random) {
        body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.ATTACK_TARGET_COOLDOWN, (MemoryModuleType) Integer.valueOf(TIME_BETWEEN_NON_PLAYER_ATTACKS.sample(random)));
    }

    public static List<ActivityData<Nautilus>> getActivities() {
        return List.of(initCoreActivity(), initIdleActivity(), initFightActivity());
    }

    private static ActivityData<Nautilus> initCoreActivity() {
        return ActivityData.create(Activity.CORE, 0, ImmutableList.of(new AnimalPanic(1.6f), new LookAtTargetSink(45, 90), new MoveToTargetSink(), new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS), new CountDownCooldownTicks(MemoryModuleType.CHARGE_COOLDOWN_TICKS), new CountDownCooldownTicks(MemoryModuleType.ATTACK_TARGET_COOLDOWN)));
    }

    private static ActivityData<Nautilus> initIdleActivity() {
        return ActivityData.create(Activity.IDLE, ImmutableList.of(Pair.of(1, new AnimalMakeLove(EntityTypes.NAUTILUS, 0.4f, 2)), Pair.of(2, new FollowTemptation(mob -> {
            return Float.valueOf((float) SPEED_MULTIPLIER_WHEN_TEMPTED);
        }, mob2 -> {
            return Double.valueOf(mob2.isBaby() ? 2.5d : 3.5d);
        })), Pair.of(3, StartAttacking.create((v0, v1) -> {
            return findNearestValidAttackTarget(v0, v1);
        })), Pair.of(4, new GateBehavior(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT), ImmutableSet.of(), GateBehavior.OrderPolicy.ORDERED, GateBehavior.RunningPolicy.TRY_ALL, ImmutableList.of(Pair.of(RandomStroll.swim(1.0f), 2), Pair.of(SetWalkTargetFromLookTarget.create(1.0f, 3), 3))))));
    }

    private static ActivityData<Nautilus> initFightActivity() {
        return ActivityData.create(Activity.FIGHT, ImmutableList.of(Pair.of(0, new ChargeAttack(80, ATTACK_TARGET_CONDITIONS, 0.6f, 2.0f, 12.0d, MAX_TARGET_DETECTION_DISTANCE, SoundEvents.NAUTILUS_DASH))), (Set<Pair<MemoryModuleType<?>, MemoryStatus>>) ImmutableSet.of(Pair.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT), Pair.of(MemoryModuleType.TEMPTING_PLAYER, MemoryStatus.VALUE_ABSENT), Pair.of(MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_ABSENT), Pair.of(MemoryModuleType.CHARGE_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static Optional<? extends LivingEntity> findNearestValidAttackTarget(final ServerLevel level, final AbstractNautilus body) {
        if (BehaviorUtils.isBreeding(body) || !body.isInWater() || body.isBaby() || body.isTame()) {
            return Optional.empty();
        }
        Optional<LivingEntity> angryAt = BehaviorUtils.getLivingEntityFromUUIDMemory(body, MemoryModuleType.ANGRY_AT).filter(entity -> {
            return entity.isInWater() && Sensor.isEntityAttackableIgnoringLineOfSight(level, body, entity);
        });
        if (angryAt.isPresent()) {
            return angryAt;
        }
        if (body.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET_COOLDOWN)) {
            return Optional.empty();
        }
        RandomSource random = level.getRandom();
        body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.ATTACK_TARGET_COOLDOWN, (MemoryModuleType) Integer.valueOf(TIME_BETWEEN_NON_PLAYER_ATTACKS.sample(random)));
        if (random.nextFloat() < 0.5f) {
            return Optional.empty();
        }
        Optional<LivingEntity> target = ((NearestVisibleLivingEntities) body.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).orElse(NearestVisibleLivingEntities.empty())).findClosest(NautilusAi::isHostileTarget);
        return target;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void setAngerTarget(final ServerLevel level, final AbstractNautilus body, final LivingEntity target) {
        if (Sensor.isEntityAttackableIgnoringLineOfSight(level, body, target)) {
            body.getBrain().eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
            body.getBrain().setMemoryWithExpiry(MemoryModuleType.ANGRY_AT, target.getUUID(), 400L);
        }
    }

    private static boolean isHostileTarget(final LivingEntity mob) {
        return mob.isInWater() && mob.is((TagKey) EntityTypeTags.NAUTILUS_HOSTILES);
    }

    public static void updateActivity(final Nautilus body) {
        body.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.FIGHT, Activity.IDLE));
    }

    public static Predicate<ItemStack> getTemptations() {
        return i -> {
            return i.is((TagKey) ItemTags.NAUTILUS_FOOD);
        };
    }
}
