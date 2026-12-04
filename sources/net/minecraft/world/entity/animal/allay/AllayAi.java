package net.minecraft.world.entity.animal.allay;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Util;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.ActivityData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.behavior.CountDownCooldownTicks;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.ai.behavior.GoAndGiveItemsToTarget;
import net.minecraft.world.entity.ai.behavior.GoToWantedItem;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.PositionTracker;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTargetSometimes;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.StayCloseToTarget;
import net.minecraft.world.entity.ai.behavior.Swim;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/allay/AllayAi.class */
public class AllayAi {
    private static final float SPEED_MULTIPLIER_WHEN_IDLING = 1.0f;
    private static final float SPEED_MULTIPLIER_WHEN_FOLLOWING_DEPOSIT_TARGET = 2.25f;
    private static final float SPEED_MULTIPLIER_WHEN_RETRIEVING_ITEM = 1.75f;
    private static final float SPEED_MULTIPLIER_WHEN_PANICKING = 2.5f;
    private static final int CLOSE_ENOUGH_TO_TARGET = 4;
    private static final int TOO_FAR_FROM_TARGET = 16;
    private static final int MAX_LOOK_DISTANCE = 6;
    private static final int MIN_WAIT_DURATION = 30;
    private static final int MAX_WAIT_DURATION = 60;
    private static final int TIME_TO_FORGET_NOTEBLOCK = 600;
    private static final int DISTANCE_TO_WANTED_ITEM = 32;
    private static final int GIVE_ITEM_TIMEOUT_DURATION = 20;
    private static final Vec3 THROW_VELOCITY = new Vec3(0.20000000298023224d, 0.30000001192092896d, 0.20000000298023224d);
    private static final int ITEM_PICKUP_COOLDOWN_DURATION = 60;

    /* JADX INFO: Access modifiers changed from: protected */
    public static List<ActivityData<Allay>> getActivities() {
        return List.of(initCoreActivity(), initIdleActivity());
    }

    private static ActivityData<Allay> initCoreActivity() {
        return ActivityData.create(Activity.CORE, 0, ImmutableList.of(new Swim(0.8f), new AnimalPanic(2.5f), new LookAtTargetSink(45, 90), new MoveToTargetSink(), new CountDownCooldownTicks(MemoryModuleType.LIKED_NOTEBLOCK_COOLDOWN_TICKS), new CountDownCooldownTicks(MemoryModuleType.ITEM_PICKUP_COOLDOWN_TICKS)));
    }

    private static ActivityData<Allay> initIdleActivity() {
        return ActivityData.create(Activity.IDLE, 0, ImmutableList.of(GoToWantedItem.create(mob -> {
            return true;
        }, SPEED_MULTIPLIER_WHEN_RETRIEVING_ITEM, true, 32), new GoAndGiveItemsToTarget(AllayAi::getItemDepositPosition, SPEED_MULTIPLIER_WHEN_FOLLOWING_DEPOSIT_TARGET, 20, AllayAi::throwItem, MemoryModuleType.ITEM_PICKUP_COOLDOWN_TICKS, 60, AllayAi::hasItemToThrow), StayCloseToTarget.create(AllayAi::getItemDepositPosition, Predicate.not(AllayAi::hasWantedItem), 4, 16, SPEED_MULTIPLIER_WHEN_FOLLOWING_DEPOSIT_TARGET), SetEntityLookTargetSometimes.create(6.0f, UniformInt.of(30, 60)), new RunOne(ImmutableList.of(Pair.of(RandomStroll.fly(1.0f), 2), Pair.of(SetWalkTargetFromLookTarget.create(1.0f, 3), 2), Pair.of(new DoNothing(30, 60), 1)))));
    }

    private static boolean hasItemToThrow(final Allay allay) {
        return !allay.getInventory().isEmpty();
    }

    public static void updateActivity(final Allay body) {
        body.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.IDLE));
    }

    public static void hearNoteblock(final LivingEntity allay, final BlockPos pos) {
        Brain<?> brain = allay.getBrain();
        GlobalPos globalPos = GlobalPos.of(allay.level().dimension(), pos);
        Optional<U> memory = brain.getMemory(MemoryModuleType.LIKED_NOTEBLOCK_POSITION);
        if (memory.isEmpty()) {
            brain.setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.LIKED_NOTEBLOCK_POSITION, (MemoryModuleType) globalPos);
            brain.setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.LIKED_NOTEBLOCK_COOLDOWN_TICKS, (MemoryModuleType) 600);
        } else if (((GlobalPos) memory.get()).equals(globalPos)) {
            brain.setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.LIKED_NOTEBLOCK_COOLDOWN_TICKS, (MemoryModuleType) 600);
        }
    }

    private static Optional<PositionTracker> getItemDepositPosition(final LivingEntity allay) {
        Brain<?> brain = allay.getBrain();
        Optional<U> memory = brain.getMemory(MemoryModuleType.LIKED_NOTEBLOCK_POSITION);
        if (memory.isPresent()) {
            GlobalPos position = (GlobalPos) memory.get();
            if (shouldDepositItemsAtLikedNoteblock(allay, brain, position)) {
                return Optional.of(new BlockPosTracker(position.pos().above()));
            }
            brain.eraseMemory(MemoryModuleType.LIKED_NOTEBLOCK_POSITION);
        }
        return getLikedPlayerPositionTracker(allay);
    }

    private static boolean hasWantedItem(final LivingEntity allay) {
        Brain<?> brain = allay.getBrain();
        return brain.hasMemoryValue(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM);
    }

    private static boolean shouldDepositItemsAtLikedNoteblock(final LivingEntity allay, final Brain<?> brain, final GlobalPos likedNoteblockPos) {
        Optional<U> memory = brain.getMemory(MemoryModuleType.LIKED_NOTEBLOCK_COOLDOWN_TICKS);
        Level level = allay.level();
        return likedNoteblockPos.isCloseEnough(level.dimension(), allay.blockPosition(), 1024) && level.getBlockState(likedNoteblockPos.pos()).is((BlockState) Blocks.NOTE_BLOCK) && memory.isPresent();
    }

    private static Optional<PositionTracker> getLikedPlayerPositionTracker(final LivingEntity allay) {
        return getLikedPlayer(allay).map(serverPlayer -> {
            return new EntityTracker(serverPlayer, true);
        });
    }

    public static Optional<ServerPlayer> getLikedPlayer(final LivingEntity allay) {
        Level level = allay.level();
        if (!level.isClientSide() && (level instanceof ServerLevel)) {
            ServerLevel serverLevel = (ServerLevel) level;
            Optional<U> memory = allay.getBrain().getMemory(MemoryModuleType.LIKED_PLAYER);
            if (memory.isPresent()) {
                Entity entity = serverLevel.getEntity((UUID) memory.get());
                if (entity instanceof ServerPlayer) {
                    ServerPlayer serverPlayer = (ServerPlayer) entity;
                    if ((serverPlayer.gameMode.isSurvival() || serverPlayer.gameMode.isCreative()) && serverPlayer.closerThan(allay, 64.0d)) {
                        return Optional.of(serverPlayer);
                    }
                }
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    private static void throwItem(final ServerLevel level, final Allay thrower, final Vec3 targetPos) {
        ItemStack item = thrower.getInventory().removeItem(0, 1);
        if (!item.isEmpty()) {
            BehaviorUtils.throwItem(thrower, item, targetPos.add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE), THROW_VELOCITY, 0.2f);
            getLikedPlayer(thrower).ifPresent(player -> {
                CriteriaTriggers.ALLAY_DROP_ITEM_ON_BLOCK.trigger(player, BlockPos.containing(targetPos).below(), item);
            });
            if (level.getGameTime() % 7 == 0 && level.getRandom().nextDouble() < 0.9d) {
                float pitch = ((Float) Util.getRandom((List<Object>) Allay.THROW_SOUND_PITCHES, level.getRandom())).floatValue();
                level.playSound((Entity) null, thrower, SoundEvents.ALLAY_THROW, SoundSource.NEUTRAL, 1.0f, pitch);
            }
        }
    }
}
