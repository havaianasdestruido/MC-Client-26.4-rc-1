package net.minecraft.world.entity.animal.sniffer;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.ActivityData;
import net.minecraft.world.entity.ai.behavior.AnimalMakeLove;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.CountDownCooldownTicks;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.FollowTemptation;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTarget;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.Swim;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.schedule.Activity;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/sniffer/SnifferAi.class */
public class SnifferAi {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAX_LOOK_DISTANCE = 6;
    private static final int SNIFFING_COOLDOWN_TICKS = 9600;
    private static final float SPEED_MULTIPLIER_WHEN_IDLING = 1.0f;
    private static final float SPEED_MULTIPLIER_WHEN_PANICKING = 2.0f;
    private static final float SPEED_MULTIPLIER_WHEN_SNIFFING = 1.25f;
    private static final float SPEED_MULTIPLIER_WHEN_TEMPTED = 1.25f;

    public static List<ActivityData<Sniffer>> getActivities() {
        return List.of(initCoreActivity(), initIdleActivity(), initSniffingActivity(), initDigActivity());
    }

    private static Sniffer resetSniffing(final Sniffer body) {
        body.getBrain().eraseMemory(MemoryModuleType.SNIFFER_DIGGING);
        body.getBrain().eraseMemory(MemoryModuleType.SNIFFER_SNIFFING_TARGET);
        return body.transitionTo(Sniffer.State.IDLING);
    }

    private static ActivityData<Sniffer> initCoreActivity() {
        return ActivityData.create(Activity.CORE, 0, ImmutableList.of(new Swim(0.8f), new AnimalPanic<Sniffer>(2.0f) { // from class: net.minecraft.world.entity.animal.sniffer.SnifferAi.1
            /* JADX INFO: Access modifiers changed from: protected */
            @Override // net.minecraft.world.entity.ai.behavior.AnimalPanic, net.minecraft.world.entity.ai.behavior.Behavior
            public void start(final ServerLevel level, final Sniffer body, final long timestamp) {
                SnifferAi.resetSniffing(body);
                super.start(level, (ServerLevel) body, timestamp);
            }
        }, new MoveToTargetSink(500, 700), new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS)));
    }

    private static ActivityData<Sniffer> initSniffingActivity() {
        return ActivityData.create(Activity.SNIFF, ImmutableList.of(Pair.of(0, new Searching())), Set.of(Pair.of(MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT), Pair.of(MemoryModuleType.SNIFFER_SNIFFING_TARGET, MemoryStatus.VALUE_PRESENT), Pair.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_PRESENT)));
    }

    private static ActivityData<Sniffer> initDigActivity() {
        return ActivityData.create(Activity.DIG, ImmutableList.of(Pair.of(0, new Digging(160, 180)), Pair.of(0, new FinishedDigging(40))), Set.of(Pair.of(MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT), Pair.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT), Pair.of(MemoryModuleType.SNIFFER_DIGGING, MemoryStatus.VALUE_PRESENT)));
    }

    private static ActivityData<Sniffer> initIdleActivity() {
        return ActivityData.create(Activity.IDLE, ImmutableList.of(Pair.of(0, new AnimalMakeLove(EntityTypes.SNIFFER) { // from class: net.minecraft.world.entity.animal.sniffer.SnifferAi.2
            /* JADX INFO: Access modifiers changed from: protected */
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // net.minecraft.world.entity.ai.behavior.AnimalMakeLove, net.minecraft.world.entity.ai.behavior.Behavior
            public void start(final ServerLevel level, final Animal body, final long timestamp) {
                SnifferAi.resetSniffing((Sniffer) body);
                super.start(level, body, timestamp);
            }
        }), Pair.of(1, new FollowTemptation(sniffer -> {
            return Float.valueOf(1.25f);
        }, sniffer2 -> {
            return Double.valueOf(sniffer2.isBaby() ? 2.5d : 3.5d);
        }) { // from class: net.minecraft.world.entity.animal.sniffer.SnifferAi.3
            /* JADX INFO: Access modifiers changed from: protected */
            @Override // net.minecraft.world.entity.ai.behavior.Behavior
            public void start(final ServerLevel level, final PathfinderMob body, final long timestamp) {
                SnifferAi.resetSniffing((Sniffer) body);
                super.start(level, (ServerLevel) body, timestamp);
            }
        }), Pair.of(2, new LookAtTargetSink(45, 90)), Pair.of(3, new FeelingHappy(40, 100)), Pair.of(4, new RunOne(ImmutableList.of(Pair.of(SetWalkTargetFromLookTarget.create(1.0f, 3), 2), Pair.of(new Scenting(40, 80), 1), Pair.of(new Sniffing(40, 80), 1), Pair.of(SetEntityLookTarget.create(EntityTypes.PLAYER, 6.0f), 1), Pair.of(RandomStroll.stroll(1.0f), 1), Pair.of(new DoNothing(5, 20), 2))))), Set.of(Pair.of(MemoryModuleType.SNIFFER_DIGGING, MemoryStatus.VALUE_ABSENT)));
    }

    public static void updateActivity(final Sniffer body) {
        body.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.DIG, Activity.SNIFF, Activity.IDLE));
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/sniffer/SnifferAi$Sniffing.class */
    public static class Sniffing extends Behavior<Sniffer> {
        private Sniffing(final int min, final int max) {
            super(Map.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.SNIFFER_SNIFFING_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.SNIFF_COOLDOWN, MemoryStatus.VALUE_ABSENT), min, max);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.behavior.Behavior
        public boolean checkExtraStartConditions(final ServerLevel level, final Sniffer body) {
            return !body.isBaby() && body.canSniff();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.behavior.Behavior
        public boolean canStillUse(final ServerLevel level, final Sniffer body, final long timestamp) {
            return body.canSniff();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.behavior.Behavior
        public void start(final ServerLevel level, final Sniffer sniffer, final long timestamp) {
            sniffer.transitionTo(Sniffer.State.SNIFFING);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.behavior.Behavior
        public void stop(final ServerLevel level, final Sniffer sniffer, final long timestamp) {
            boolean finished = timedOut(timestamp);
            sniffer.transitionTo(Sniffer.State.IDLING);
            if (finished) {
                sniffer.calculateDigPosition().ifPresent(position -> {
                    sniffer.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.SNIFFER_SNIFFING_TARGET, (MemoryModuleType) position);
                    sniffer.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.WALK_TARGET, (MemoryModuleType) new WalkTarget(position, 1.25f, 0));
                });
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/sniffer/SnifferAi$Searching.class */
    public static class Searching extends Behavior<Sniffer> {
        private Searching() {
            super(Map.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_PRESENT, MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT, MemoryModuleType.SNIFFER_SNIFFING_TARGET, MemoryStatus.VALUE_PRESENT), 600);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.behavior.Behavior
        public boolean checkExtraStartConditions(final ServerLevel level, final Sniffer sniffer) {
            return sniffer.canSniff();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.behavior.Behavior
        public boolean canStillUse(final ServerLevel level, final Sniffer sniffer, final long timestamp) {
            if (!sniffer.canSniff()) {
                sniffer.transitionTo(Sniffer.State.IDLING);
                return false;
            }
            Optional<BlockPos> walkTarget = sniffer.getBrain().getMemory(MemoryModuleType.WALK_TARGET).map((v0) -> {
                return v0.getTarget();
            }).map((v0) -> {
                return v0.currentBlockPosition();
            });
            Optional<U> memory = sniffer.getBrain().getMemory(MemoryModuleType.SNIFFER_SNIFFING_TARGET);
            if (walkTarget.isEmpty() || memory.isEmpty()) {
                return false;
            }
            return ((BlockPos) memory.get()).equals(walkTarget.get());
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.behavior.Behavior
        public void start(final ServerLevel level, final Sniffer sniffer, final long timestamp) {
            sniffer.transitionTo(Sniffer.State.SEARCHING);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.behavior.Behavior
        public void stop(final ServerLevel level, final Sniffer sniffer, final long timestamp) {
            if (sniffer.canDig() && sniffer.canSniff()) {
                sniffer.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.SNIFFER_DIGGING, (MemoryModuleType) true);
            }
            sniffer.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            sniffer.getBrain().eraseMemory(MemoryModuleType.SNIFFER_SNIFFING_TARGET);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/sniffer/SnifferAi$Digging.class */
    public static class Digging extends Behavior<Sniffer> {
        private Digging(final int min, final int max) {
            super(Map.of(MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT, MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.SNIFFER_DIGGING, MemoryStatus.VALUE_PRESENT, MemoryModuleType.SNIFF_COOLDOWN, MemoryStatus.VALUE_ABSENT), min, max);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.behavior.Behavior
        public boolean checkExtraStartConditions(final ServerLevel level, final Sniffer sniffer) {
            return sniffer.canSniff();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.behavior.Behavior
        public boolean canStillUse(final ServerLevel level, final Sniffer sniffer, final long timestamp) {
            return sniffer.getBrain().getMemory(MemoryModuleType.SNIFFER_DIGGING).isPresent() && sniffer.canDig() && !sniffer.isInLove();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.behavior.Behavior
        public void start(final ServerLevel level, final Sniffer sniffer, final long timestamp) {
            sniffer.transitionTo(Sniffer.State.DIGGING);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.behavior.Behavior
        public void stop(final ServerLevel level, final Sniffer sniffer, final long timestamp) {
            boolean finished = timedOut(timestamp);
            if (finished) {
                sniffer.getBrain().setMemoryWithExpiry(MemoryModuleType.SNIFF_COOLDOWN, Unit.INSTANCE, 9600L);
            } else {
                SnifferAi.resetSniffing(sniffer);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/sniffer/SnifferAi$FinishedDigging.class */
    public static class FinishedDigging extends Behavior<Sniffer> {
        private FinishedDigging(final int duration) {
            super(Map.of(MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT, MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.SNIFFER_DIGGING, MemoryStatus.VALUE_PRESENT, MemoryModuleType.SNIFF_COOLDOWN, MemoryStatus.VALUE_PRESENT), duration, duration);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.behavior.Behavior
        public boolean checkExtraStartConditions(final ServerLevel level, final Sniffer sniffer) {
            return true;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.behavior.Behavior
        public boolean canStillUse(final ServerLevel level, final Sniffer sniffer, final long timestamp) {
            return sniffer.getBrain().getMemory(MemoryModuleType.SNIFFER_DIGGING).isPresent();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.behavior.Behavior
        public void start(final ServerLevel level, final Sniffer sniffer, final long timestamp) {
            sniffer.transitionTo(Sniffer.State.RISING);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.behavior.Behavior
        public void stop(final ServerLevel level, final Sniffer sniffer, final long timestamp) {
            boolean finished = timedOut(timestamp);
            sniffer.transitionTo(Sniffer.State.IDLING).onDiggingComplete(finished);
            sniffer.getBrain().eraseMemory(MemoryModuleType.SNIFFER_DIGGING);
            sniffer.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.SNIFFER_HAPPY, (MemoryModuleType) true);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/sniffer/SnifferAi$FeelingHappy.class */
    public static class FeelingHappy extends Behavior<Sniffer> {
        private FeelingHappy(final int min, final int max) {
            super(Map.of(MemoryModuleType.SNIFFER_HAPPY, MemoryStatus.VALUE_PRESENT), min, max);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.behavior.Behavior
        public boolean canStillUse(final ServerLevel level, final Sniffer sniffer, final long timestamp) {
            return true;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.behavior.Behavior
        public void start(final ServerLevel level, final Sniffer sniffer, final long timestamp) {
            sniffer.transitionTo(Sniffer.State.FEELING_HAPPY);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.behavior.Behavior
        public void stop(final ServerLevel level, final Sniffer sniffer, final long timestamp) {
            sniffer.transitionTo(Sniffer.State.IDLING);
            sniffer.getBrain().eraseMemory(MemoryModuleType.SNIFFER_HAPPY);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/sniffer/SnifferAi$Scenting.class */
    public static class Scenting extends Behavior<Sniffer> {
        private Scenting(final int min, final int max) {
            super(Map.of(MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT, MemoryModuleType.SNIFFER_DIGGING, MemoryStatus.VALUE_ABSENT, MemoryModuleType.SNIFFER_SNIFFING_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.SNIFFER_HAPPY, MemoryStatus.VALUE_ABSENT, MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_ABSENT), min, max);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.behavior.Behavior
        public boolean checkExtraStartConditions(final ServerLevel level, final Sniffer sniffer) {
            return !sniffer.isTempted();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.behavior.Behavior
        public boolean canStillUse(final ServerLevel level, final Sniffer sniffer, final long timestamp) {
            return true;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.behavior.Behavior
        public void start(final ServerLevel level, final Sniffer sniffer, final long timestamp) {
            sniffer.transitionTo(Sniffer.State.SCENTING);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.behavior.Behavior
        public void stop(final ServerLevel level, final Sniffer sniffer, final long timestamp) {
            sniffer.transitionTo(Sniffer.State.IDLING);
        }
    }
}
