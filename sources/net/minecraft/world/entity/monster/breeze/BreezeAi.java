package net.minecraft.world.entity.monster.breeze;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiPredicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.ActivityData;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.behavior.StopAttackingIfTargetInvalid;
import net.minecraft.world.entity.ai.behavior.Swim;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.schedule.Activity;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/breeze/BreezeAi.class */
public class BreezeAi {
    public static final float SPEED_MULTIPLIER_WHEN_SLIDING = 0.6f;
    public static final float JUMP_CIRCLE_INNER_RADIUS = 4.0f;
    public static final float JUMP_CIRCLE_MIDDLE_RADIUS = 8.0f;
    public static final float JUMP_CIRCLE_OUTER_RADIUS = 24.0f;
    private static final int TICKS_TO_REMEMBER_SEEN_TARGET = 100;

    /* JADX INFO: Access modifiers changed from: protected */
    public static List<ActivityData<Breeze>> getActivities(final Breeze breeze) {
        return List.of(initCoreActivity(), initIdleActivity(), initFightActivity(breeze));
    }

    private static ActivityData<Breeze> initCoreActivity() {
        return ActivityData.create(Activity.CORE, 0, ImmutableList.of(new Swim(0.8f), new LookAtTargetSink(45, 90)));
    }

    private static ActivityData<Breeze> initIdleActivity() {
        return ActivityData.create(Activity.IDLE, ImmutableList.of(Pair.of(0, StartAttacking.create(serverLevel, breeze -> {
            return breeze.getBrain().getMemory(MemoryModuleType.NEAREST_ATTACKABLE);
        })), Pair.of(1, StartAttacking.create(serverLevel2, breeze2 -> {
            return breeze2.getBrain().getMemory(MemoryModuleType.HURT_BY).map((v0) -> {
                return v0.getEntity();
            }).filter(entity -> {
                return entity instanceof LivingEntity;
            }).map(entity2 -> {
                return (LivingEntity) entity2;
            });
        })), Pair.of(2, new SlideToTargetSink(20, 40)), Pair.of(3, new RunOne(ImmutableList.of(Pair.of(new DoNothing(20, 100), 1), Pair.of(RandomStroll.stroll(0.6f), 2))))));
    }

    private static ActivityData<Breeze> initFightActivity(final Breeze body) {
        Activity activity = Activity.FIGHT;
        BiPredicate<ServerLevel, LivingEntity> negate = Sensor.wasEntityAttackableLastNTicks(body, 100).negate();
        Objects.requireNonNull(negate);
        return ActivityData.create(activity, ImmutableList.of(Pair.of(0, StopAttackingIfTargetInvalid.create((v1, v2) -> {
            return r2.test(v1, v2);
        })), Pair.of(1, new Shoot()), Pair.of(2, new LongJump()), Pair.of(3, new ShootWhenStuck()), Pair.of(4, new Slide())), (Set<Pair<MemoryModuleType<?>, MemoryStatus>>) ImmutableSet.of(Pair.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT), Pair.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT)));
    }

    public static void updateActivity(final Breeze body) {
        body.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.FIGHT, Activity.IDLE));
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/breeze/BreezeAi$SlideToTargetSink.class */
    public static class SlideToTargetSink extends MoveToTargetSink {
        @VisibleForTesting
        public SlideToTargetSink(final int minTimeout, final int maxTimeout) {
            super(minTimeout, maxTimeout);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // net.minecraft.world.entity.ai.behavior.MoveToTargetSink, net.minecraft.world.entity.ai.behavior.Behavior
        public void start(final ServerLevel level, final Mob body, final long timestamp) {
            super.start(level, body, timestamp);
            body.playSound(SoundEvents.BREEZE_SLIDE);
            body.setPose(Pose.SLIDING);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // net.minecraft.world.entity.ai.behavior.MoveToTargetSink, net.minecraft.world.entity.ai.behavior.Behavior
        public void stop(final ServerLevel level, final Mob body, final long timestamp) {
            super.stop(level, body, timestamp);
            body.setPose(Pose.STANDING);
            if (body.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)) {
                body.getBrain().setMemoryWithExpiry(MemoryModuleType.BREEZE_SHOOT, Unit.INSTANCE, 60L);
            }
        }
    }
}
