package net.minecraft.world.entity.monster.piglin;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.ActivityData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.BackUpIfTooClose;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.behavior.CopyMemoryWithExpiry;
import net.minecraft.world.entity.ai.behavior.CrossbowAttack;
import net.minecraft.world.entity.ai.behavior.DismountOrSkipMounting;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.EraseMemoryIf;
import net.minecraft.world.entity.ai.behavior.GoToTargetLocation;
import net.minecraft.world.entity.ai.behavior.GoToWantedItem;
import net.minecraft.world.entity.ai.behavior.InteractWith;
import net.minecraft.world.entity.ai.behavior.InteractWithDoor;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MeleeAttack;
import net.minecraft.world.entity.ai.behavior.Mount;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTarget;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTargetSometimes;
import net.minecraft.world.entity.ai.behavior.SetLookAndInteract;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetAwayFrom;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromAttackTargetIfTargetOutOfReach;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.SpearApproach;
import net.minecraft.world.entity.ai.behavior.SpearAttack;
import net.minecraft.world.entity.ai.behavior.SpearRetreat;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.behavior.StartCelebratingIfTargetDead;
import net.minecraft.world.entity.ai.behavior.StopAttackingIfTargetInvalid;
import net.minecraft.world.entity.ai.behavior.StopBeingAngryIfTargetDead;
import net.minecraft.world.entity.ai.behavior.TriggerGate;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/piglin/PiglinAi.class */
public class PiglinAi {
    public static final int REPELLENT_DETECTION_RANGE_HORIZONTAL = 8;
    public static final int REPELLENT_DETECTION_RANGE_VERTICAL = 4;
    private static final int PLAYER_ANGER_RANGE = 16;
    private static final int ANGER_DURATION = 600;
    private static final int ADMIRE_DURATION = 119;
    private static final int MAX_DISTANCE_TO_WALK_TO_ITEM = 9;
    private static final int MAX_TIME_TO_WALK_TO_ITEM = 200;
    private static final int HOW_LONG_TIME_TO_DISABLE_ADMIRE_WALKING_IF_CANT_REACH_ITEM = 200;
    private static final int CELEBRATION_TIME = 300;
    public static final int MAX_TIME_BETWEEN_HUNTS = 120;
    private static final int BABY_FLEE_DURATION_AFTER_GETTING_HIT = 100;
    private static final int HIT_BY_PLAYER_MEMORY_TIMEOUT = 400;
    private static final int MAX_WALK_DISTANCE_TO_START_RIDING = 8;
    private static final int MELEE_ATTACK_COOLDOWN = 20;
    private static final int EAT_COOLDOWN = 200;
    private static final int DESIRED_DISTANCE_FROM_ENTITY_WHEN_AVOIDING = 12;
    private static final int MAX_LOOK_DIST = 8;
    private static final int MAX_LOOK_DIST_FOR_PLAYER_HOLDING_LOVED_ITEM = 14;
    private static final int INTERACTION_RANGE = 8;
    private static final int MIN_DESIRED_DIST_FROM_TARGET_WHEN_HOLDING_CROSSBOW = 5;
    private static final float SPEED_WHEN_STRAFING_BACK_FROM_TARGET = 0.75f;
    private static final int DESIRED_DISTANCE_FROM_ZOMBIFIED = 6;
    private static final float PROBABILITY_OF_CELEBRATION_DANCE = 0.1f;
    private static final float SPEED_MULTIPLIER_WHEN_AVOIDING = 1.0f;
    private static final float SPEED_MULTIPLIER_WHEN_RETREATING = 1.0f;
    private static final float SPEED_MULTIPLIER_WHEN_MOUNTING = 0.8f;
    private static final float SPEED_MULTIPLIER_WHEN_GOING_TO_WANTED_ITEM = 1.0f;
    private static final float SPEED_MULTIPLIER_WHEN_GOING_TO_CELEBRATE_LOCATION = 1.0f;
    private static final float SPEED_MULTIPLIER_WHEN_DANCING = 0.6f;
    private static final float SPEED_MULTIPLIER_WHEN_IDLING = 0.6f;
    public static final Item BARTERING_ITEM = Items.GOLD_INGOT;
    protected static final UniformInt TIME_BETWEEN_HUNTS = TimeUtil.rangeOfSeconds(30, 120);
    private static final UniformInt RIDE_START_INTERVAL = TimeUtil.rangeOfSeconds(10, 40);
    private static final UniformInt RIDE_DURATION = TimeUtil.rangeOfSeconds(10, 30);
    private static final UniformInt RETREAT_DURATION = TimeUtil.rangeOfSeconds(5, 20);
    private static final UniformInt AVOID_ZOMBIFIED_DURATION = TimeUtil.rangeOfSeconds(5, 7);
    private static final UniformInt BABY_AVOID_NEMESIS_DURATION = TimeUtil.rangeOfSeconds(5, 7);

    public static List<ActivityData<Piglin>> getActivities(final Piglin piglin) {
        return List.of(initCoreActivity(), initIdleActivity(), initAdmireItemActivity(), initFightActivity(piglin), initCelebrateActivity(), initRetreatActivity(), initRideHoglinActivity());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void initMemories(final Piglin body, final RandomSource random) {
        int delayUntilFirstHunt = TIME_BETWEEN_HUNTS.sample(random);
        body.getBrain().setMemoryWithExpiry(MemoryModuleType.HUNTED_RECENTLY, true, delayUntilFirstHunt);
    }

    private static ActivityData<Piglin> initCoreActivity() {
        return ActivityData.create(Activity.CORE, 0, ImmutableList.of(new LookAtTargetSink(45, 90), new MoveToTargetSink(), InteractWithDoor.create(), babyAvoidNemesis(), avoidZombified(), StopHoldingItemIfNoLongerAdmiring.create(), StartAdmiringItemIfSeen.create(119), StartCelebratingIfTargetDead.create(300, PiglinAi::wantsToDance), StopBeingAngryIfTargetDead.create()));
    }

    private static ActivityData<Piglin> initIdleActivity() {
        return ActivityData.create(Activity.IDLE, 10, ImmutableList.of(SetEntityLookTarget.create(PiglinAi::isPlayerHoldingLovedItem, 14.0f), StartAttacking.create(level, piglin -> {
            return piglin.isAdult();
        }, PiglinAi::findNearestValidAttackTarget), BehaviorBuilder.triggerIf((v0) -> {
            return v0.canHunt();
        }, StartHuntingHoglin.create()), avoidRepellent(), babySometimesRideBabyHoglin(), createIdleLookBehaviors(), createIdleMovementBehaviors(), SetLookAndInteract.create(EntityTypes.PLAYER, 4)));
    }

    private static ActivityData<Piglin> initFightActivity(final Piglin body) {
        return ActivityData.create(Activity.FIGHT, 10, ImmutableList.of(StopAttackingIfTargetInvalid.create(level, target -> {
            return !isNearestValidAttackTarget(level, body, target);
        }), BehaviorBuilder.triggerIf((v0) -> {
            return hasCrossbow(v0);
        }, BackUpIfTooClose.create(5, SPEED_WHEN_STRAFING_BACK_FROM_TARGET)), SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(1.0f), new SpearApproach(1.0d, 10.0f), new SpearAttack(1.0d, 1.0d, 2.0f), new SpearRetreat(1.0d), MeleeAttack.create(20), new CrossbowAttack(), RememberIfHoglinWasKilled.create(), EraseMemoryIf.create(PiglinAi::isNearZombified, MemoryModuleType.ATTACK_TARGET)), MemoryModuleType.ATTACK_TARGET);
    }

    private static ActivityData<Piglin> initCelebrateActivity() {
        return ActivityData.create(Activity.CELEBRATE, 10, ImmutableList.of(avoidRepellent(), SetEntityLookTarget.create(PiglinAi::isPlayerHoldingLovedItem, 14.0f), StartAttacking.create(level, piglin -> {
            return piglin.isAdult();
        }, PiglinAi::findNearestValidAttackTarget), BehaviorBuilder.triggerIf(piglin2 -> {
            return !piglin2.isDancing();
        }, GoToTargetLocation.create(MemoryModuleType.CELEBRATE_LOCATION, 2, 1.0f)), BehaviorBuilder.triggerIf((v0) -> {
            return v0.isDancing();
        }, GoToTargetLocation.create(MemoryModuleType.CELEBRATE_LOCATION, 4, 0.6f)), new RunOne(ImmutableList.of(Pair.of(SetEntityLookTarget.create(EntityTypes.PIGLIN, 8.0f), 1), Pair.of(RandomStroll.stroll(0.6f, 2, 1), 1), Pair.of(new DoNothing(10, 20), 1)))), MemoryModuleType.CELEBRATE_LOCATION);
    }

    private static ActivityData<Piglin> initAdmireItemActivity() {
        return ActivityData.create(Activity.ADMIRE_ITEM, 10, ImmutableList.of(GoToWantedItem.create(PiglinAi::isNotHoldingLovedItemInOffHand, 1.0f, true, 9), StopAdmiringIfItemTooFarAway.create(9), StopAdmiringIfTiredOfTryingToReachItem.create(200, 200)), MemoryModuleType.ADMIRING_ITEM);
    }

    private static ActivityData<Piglin> initRetreatActivity() {
        return ActivityData.create(Activity.AVOID, 10, ImmutableList.of(SetWalkTargetAwayFrom.entity(MemoryModuleType.AVOID_TARGET, 1.0f, 12, true), createIdleLookBehaviors(), createIdleMovementBehaviors(), EraseMemoryIf.create(PiglinAi::wantsToStopFleeing, MemoryModuleType.AVOID_TARGET)), MemoryModuleType.AVOID_TARGET);
    }

    private static ActivityData<Piglin> initRideHoglinActivity() {
        return ActivityData.create(Activity.RIDE, 10, ImmutableList.of(Mount.create(0.8f), SetEntityLookTarget.create(PiglinAi::isPlayerHoldingLovedItem, 8.0f), BehaviorBuilder.sequence(BehaviorBuilder.triggerIf((v0) -> {
            return v0.isPassenger();
        }), TriggerGate.triggerOneShuffled(ImmutableList.builder().addAll(createLookBehaviors()).add(Pair.of(BehaviorBuilder.triggerIf(e -> {
            return true;
        }), 1)).build())), DismountOrSkipMounting.create(8, PiglinAi::wantsToStopRiding)), MemoryModuleType.RIDE_TARGET);
    }

    private static ImmutableList<Pair<OneShot<LivingEntity>, Integer>> createLookBehaviors() {
        return ImmutableList.of(Pair.of(SetEntityLookTarget.create(EntityTypes.PLAYER, 8.0f), 1), Pair.of(SetEntityLookTarget.create(EntityTypes.PIGLIN, 8.0f), 1), Pair.of(SetEntityLookTarget.create(8.0f), 1));
    }

    private static RunOne<LivingEntity> createIdleLookBehaviors() {
        return new RunOne<>(ImmutableList.builder().addAll(createLookBehaviors()).add(Pair.of(new DoNothing(30, 60), 1)).build());
    }

    private static RunOne<Piglin> createIdleMovementBehaviors() {
        return new RunOne<>(ImmutableList.of(Pair.of(RandomStroll.stroll(0.6f), 2), Pair.of(InteractWith.of(EntityTypes.PIGLIN, 8, MemoryModuleType.INTERACTION_TARGET, 0.6f, 2), 2), Pair.of(BehaviorBuilder.triggerIf((v0) -> {
            return doesntSeeAnyPlayerHoldingLovedItem(v0);
        }, SetWalkTargetFromLookTarget.create(0.6f, 3)), 2), Pair.of(new DoNothing(30, 60), 1)));
    }

    private static BehaviorControl<PathfinderMob> avoidRepellent() {
        return SetWalkTargetAwayFrom.pos(MemoryModuleType.NEAREST_REPELLENT, 1.0f, 8, false);
    }

    private static BehaviorControl<Piglin> babyAvoidNemesis() {
        return CopyMemoryWithExpiry.create((v0) -> {
            return v0.isBaby();
        }, MemoryModuleType.NEAREST_VISIBLE_NEMESIS, MemoryModuleType.AVOID_TARGET, BABY_AVOID_NEMESIS_DURATION);
    }

    private static BehaviorControl<Piglin> avoidZombified() {
        return CopyMemoryWithExpiry.create(PiglinAi::isNearZombified, MemoryModuleType.NEAREST_VISIBLE_ZOMBIFIED, MemoryModuleType.AVOID_TARGET, AVOID_ZOMBIFIED_DURATION);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void updateActivity(final Piglin body) {
        Brain<Piglin> brain = body.getBrain();
        Activity oldActivity = brain.getActiveNonCoreActivity().orElse(null);
        brain.setActiveActivityToFirstValid(ImmutableList.of(Activity.ADMIRE_ITEM, Activity.FIGHT, Activity.AVOID, Activity.CELEBRATE, Activity.RIDE, Activity.IDLE));
        Activity newActivity = brain.getActiveNonCoreActivity().orElse(null);
        if (oldActivity != newActivity) {
            Optional<SoundEvent> soundForCurrentActivity = getSoundForCurrentActivity(body);
            Objects.requireNonNull(body);
            soundForCurrentActivity.ifPresent(this::makeSound);
        }
        body.setAggressive(brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET));
        if (!brain.hasMemoryValue(MemoryModuleType.RIDE_TARGET) && isBabyRidingBaby(body)) {
            body.stopRiding();
        }
        if (!brain.hasMemoryValue(MemoryModuleType.CELEBRATE_LOCATION)) {
            brain.eraseMemory(MemoryModuleType.DANCING);
        }
        body.setDancing(brain.hasMemoryValue(MemoryModuleType.DANCING));
    }

    /* JADX WARN: Code restructure failed: missing block: B:9:0x001e, code lost:
        if (r0.isBaby() == false) goto L10;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private static boolean isBabyRidingBaby(final net.minecraft.world.entity.monster.piglin.Piglin r2) {
        /*
            r0 = r2
            boolean r0 = r0.isBaby()
            if (r0 != 0) goto L9
            r0 = 0
            return r0
        L9:
            r0 = r2
            net.minecraft.world.entity.Entity r0 = r0.getVehicle()
            r3 = r0
            r0 = r3
            boolean r0 = r0 instanceof net.minecraft.world.entity.monster.piglin.Piglin
            if (r0 == 0) goto L21
            r0 = r3
            net.minecraft.world.entity.monster.piglin.Piglin r0 = (net.minecraft.world.entity.monster.piglin.Piglin) r0
            r5 = r0
            r0 = r5
            boolean r0 = r0.isBaby()
            if (r0 != 0) goto L34
        L21:
            r0 = r3
            boolean r0 = r0 instanceof net.minecraft.world.entity.monster.hoglin.Hoglin
            if (r0 == 0) goto L38
            r0 = r3
            net.minecraft.world.entity.monster.hoglin.Hoglin r0 = (net.minecraft.world.entity.monster.hoglin.Hoglin) r0
            r4 = r0
            r0 = r4
            boolean r0 = r0.isBaby()
            if (r0 == 0) goto L38
        L34:
            r0 = 1
            goto L39
        L38:
            r0 = 0
        L39:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.monster.piglin.PiglinAi.isBabyRidingBaby(net.minecraft.world.entity.monster.piglin.Piglin):boolean");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void pickUpItem(final ServerLevel level, final Piglin body, final ItemEntity itemEntity) {
        ItemStack taken;
        stopWalking(body);
        if (itemEntity.getItem().is((ItemStack) Items.GOLD_NUGGET)) {
            body.take(itemEntity, itemEntity.getItem().getCount());
            taken = itemEntity.getItem();
            itemEntity.discard();
        } else {
            body.take(itemEntity, 1);
            taken = removeOneItemFromItemEntity(itemEntity);
        }
        if (isLovedItem(taken)) {
            body.getBrain().eraseMemory(MemoryModuleType.TIME_TRYING_TO_REACH_ADMIRE_ITEM);
            holdInOffhand(level, body, taken);
            admireGoldItem(body);
        } else if (isFood(taken) && !hasEatenRecently(body)) {
            eat(body);
        } else {
            boolean itemEquipped = !body.equipItemIfPossible(level, taken).equals(ItemStack.EMPTY);
            if (itemEquipped) {
                return;
            }
            putInInventory(body, taken);
        }
    }

    private static void holdInOffhand(final ServerLevel level, final Piglin body, final ItemStack itemStack) {
        if (isHoldingItemInOffHand(body)) {
            body.spawnAtLocation(level, body.getItemInHand(InteractionHand.OFF_HAND));
        }
        body.holdInOffHand(itemStack);
    }

    private static ItemStack removeOneItemFromItemEntity(final ItemEntity itemEntity) {
        ItemStack sourceStack = itemEntity.getItem();
        ItemStack removedStack = sourceStack.split(1);
        if (sourceStack.isEmpty()) {
            itemEntity.discard();
        } else {
            itemEntity.setItem(sourceStack);
        }
        return removedStack;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void stopHoldingOffHandItem(final ServerLevel level, final Piglin body, final boolean barteringEnabled) {
        ItemStack itemStack = body.getItemInHand(InteractionHand.OFF_HAND);
        body.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        if (body.isAdult()) {
            boolean barterCurrency = isBarterCurrency(itemStack);
            if (barteringEnabled && barterCurrency) {
                throwItems(body, getBarterResponseItems(body));
                return;
            } else if (!barterCurrency) {
                boolean equipped = !body.equipItemIfPossible(level, itemStack).isEmpty();
                if (!equipped) {
                    putInInventory(body, itemStack);
                    return;
                }
                return;
            } else {
                return;
            }
        }
        boolean equipped2 = !body.equipItemIfPossible(level, itemStack).isEmpty();
        if (!equipped2) {
            ItemStack mainHandItem = body.getMainHandItem();
            if (isLovedItem(mainHandItem)) {
                putInInventory(body, mainHandItem);
            } else {
                throwItems(body, Collections.singletonList(mainHandItem));
            }
            body.holdInMainHand(itemStack);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void cancelAdmiring(final ServerLevel level, final Piglin body) {
        if (isAdmiringItem(body) && !body.getOffhandItem().isEmpty()) {
            body.spawnAtLocation(level, body.getOffhandItem());
            body.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        }
    }

    private static void putInInventory(final Piglin body, final ItemStack itemStack) {
        ItemStack stuffThatCouldntFitInMyInventory = body.addToInventory(itemStack);
        throwItemsTowardRandomPos(body, Collections.singletonList(stuffThatCouldntFitInMyInventory));
    }

    private static void throwItems(final Piglin body, final List<ItemStack> itemStacks) {
        Optional<U> memory = body.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_PLAYER);
        if (memory.isPresent()) {
            throwItemsTowardPlayer(body, (Player) memory.get(), itemStacks);
        } else {
            throwItemsTowardRandomPos(body, itemStacks);
        }
    }

    private static void throwItemsTowardRandomPos(final Piglin body, final List<ItemStack> itemStacks) {
        throwItemsTowardPos(body, itemStacks, getRandomNearbyPos(body));
    }

    private static void throwItemsTowardPlayer(final Piglin body, final Player player, final List<ItemStack> itemStacks) {
        throwItemsTowardPos(body, itemStacks, player.position());
    }

    private static void throwItemsTowardPos(final Piglin body, final List<ItemStack> itemStacks, final Vec3 targetPos) {
        if (!itemStacks.isEmpty()) {
            body.swing(InteractionHand.OFF_HAND, SwingAnimation.DEFAULT);
            for (ItemStack itemStack : itemStacks) {
                BehaviorUtils.throwItem(body, itemStack, targetPos.add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
            }
        }
    }

    private static List<ItemStack> getBarterResponseItems(final Piglin body) {
        LootTable lootTable = body.level().getServer().reloadableRegistries().getLootTable(BuiltInLootTables.PIGLIN_BARTERING);
        return lootTable.getRandomItems(new LootParams.Builder((ServerLevel) body.level()).withParameter(LootContextParams.THIS_ENTITY, body).create(LootContextParamSets.PIGLIN_BARTER));
    }

    private static boolean wantsToDance(final LivingEntity body, final LivingEntity killedTarget) {
        return killedTarget.is((LivingEntity) EntityTypes.HOGLIN) && RandomSource.createThreadLocalInstance(body.level().getGameTime()).nextFloat() < 0.1f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean wantsToPickup(final Piglin body, final ItemStack itemStack) {
        if ((body.isBaby() && itemStack.is((TagKey) ItemTags.IGNORED_BY_PIGLIN_BABIES)) || itemStack.is((TagKey) ItemTags.PIGLIN_REPELLENTS)) {
            return false;
        }
        if (isAdmiringDisabled(body) && body.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)) {
            return false;
        }
        if (isBarterCurrency(itemStack)) {
            return isNotHoldingLovedItemInOffHand(body);
        }
        boolean hasSpace = body.canAddToInventory(itemStack);
        if (itemStack.is((ItemStack) Items.GOLD_NUGGET)) {
            return hasSpace;
        }
        if (isFood(itemStack)) {
            return !hasEatenRecently(body) && hasSpace;
        } else if (isLovedItem(itemStack)) {
            return isNotHoldingLovedItemInOffHand(body) && hasSpace;
        } else {
            return body.canReplaceCurrentItem(itemStack);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean isLovedItem(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.PIGLIN_LOVED);
    }

    private static boolean wantsToStopRiding(final Piglin body, final Entity entityBeingRidden) {
        if (entityBeingRidden instanceof Mob) {
            Mob mobBeingRidden = (Mob) entityBeingRidden;
            return !mobBeingRidden.isBaby() || !mobBeingRidden.isAlive() || wasHurtRecently(body) || wasHurtRecently(mobBeingRidden) || ((mobBeingRidden instanceof Piglin) && mobBeingRidden.getVehicle() == null);
        }
        return false;
    }

    private static boolean isNearestValidAttackTarget(final ServerLevel level, final Piglin body, final LivingEntity target) {
        return findNearestValidAttackTarget(level, body).filter(nearestValidTarget -> {
            return nearestValidTarget == target;
        }).isPresent();
    }

    private static boolean isNearZombified(final Piglin body) {
        Brain<Piglin> brain = body.getBrain();
        if (brain.hasMemoryValue(MemoryModuleType.NEAREST_VISIBLE_ZOMBIFIED)) {
            LivingEntity zombified = (LivingEntity) brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_ZOMBIFIED).get();
            return body.closerThan(zombified, 6.0d);
        }
        return false;
    }

    private static Optional<? extends LivingEntity> findNearestValidAttackTarget(final ServerLevel level, final Piglin body) {
        Brain<Piglin> brain = body.getBrain();
        if (isNearZombified(body)) {
            return Optional.empty();
        }
        Optional<LivingEntity> angryAt = BehaviorUtils.getLivingEntityFromUUIDMemory(body, MemoryModuleType.ANGRY_AT);
        if (angryAt.isPresent() && Sensor.isEntityAttackableIgnoringLineOfSight(level, body, angryAt.get())) {
            return angryAt;
        }
        if (brain.hasMemoryValue(MemoryModuleType.UNIVERSAL_ANGER)) {
            Optional memory = brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER);
            if (memory.isPresent()) {
                return memory;
            }
        }
        Optional memory2 = brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_NEMESIS);
        if (memory2.isPresent()) {
            return memory2;
        }
        Optional memory3 = brain.getMemory(MemoryModuleType.NEAREST_TARGETABLE_PLAYER_NOT_WEARING_GOLD);
        if (memory3.isPresent() && Sensor.isEntityAttackable(level, body, (LivingEntity) memory3.get())) {
            return memory3;
        }
        return Optional.empty();
    }

    public static void angerNearbyPiglins(final ServerLevel level, final Player player, final boolean onlyIfTheySeeThePlayer) {
        List<Piglin> nearbyPiglins = player.level().getEntitiesOfClass(Piglin.class, player.getBoundingBox().inflate(16.0d));
        nearbyPiglins.stream().filter((v0) -> {
            return isIdle(v0);
        }).filter(piglin -> {
            return !onlyIfTheySeeThePlayer || BehaviorUtils.canSee(piglin, player);
        }).forEach(piglin2 -> {
            if (((Boolean) level.getGameRules().get(GameRules.UNIVERSAL_ANGER)).booleanValue()) {
                setAngerTargetToNearestTargetablePlayerIfFound(level, piglin2, player);
            } else {
                setAngerTarget(level, piglin2, player);
            }
        });
    }

    public static InteractionResult mobInteract(final ServerLevel level, final Piglin body, final Player player, final InteractionHand hand) {
        ItemStack playerHeldItemStack = player.getItemInHand(hand);
        if (canAdmire(body, playerHeldItemStack)) {
            ItemStack taken = playerHeldItemStack.consumeAndReturn(1, player);
            holdInOffhand(level, body, taken);
            admireGoldItem(body);
            stopWalking(body);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean canAdmire(final Piglin body, final ItemStack playerHeldItemStack) {
        return !isAdmiringDisabled(body) && !isAdmiringItem(body) && body.isAdult() && isBarterCurrency(playerHeldItemStack);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void wasHurtBy(final ServerLevel level, final Piglin body, final LivingEntity attacker) {
        if (attacker instanceof Piglin) {
            return;
        }
        if (isHoldingItemInOffHand(body)) {
            stopHoldingOffHandItem(level, body, false);
        }
        Brain<Piglin> brain = body.getBrain();
        brain.eraseMemory(MemoryModuleType.CELEBRATE_LOCATION);
        brain.eraseMemory(MemoryModuleType.DANCING);
        brain.eraseMemory(MemoryModuleType.ADMIRING_ITEM);
        if (attacker instanceof Player) {
            brain.setMemoryWithExpiry(MemoryModuleType.ADMIRING_DISABLED, true, 400L);
        }
        getAvoidTarget(body).ifPresent(avoidTarget -> {
            if (avoidTarget.getType() != attacker.getType()) {
                brain.eraseMemory(MemoryModuleType.AVOID_TARGET);
            }
        });
        if (body.isBaby()) {
            brain.setMemoryWithExpiry(MemoryModuleType.AVOID_TARGET, attacker, 100L);
            if (Sensor.isEntityAttackableIgnoringLineOfSight(level, body, attacker)) {
                broadcastAngerTarget(level, body, attacker);
            }
        } else if (attacker.is((LivingEntity) EntityTypes.HOGLIN) && hoglinsOutnumberPiglins(body)) {
            setAvoidTargetAndDontHuntForAWhile(body, attacker);
            broadcastRetreat(body, attacker);
        } else {
            maybeRetaliate(level, body, attacker);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void maybeRetaliate(final ServerLevel level, final AbstractPiglin body, final LivingEntity attacker) {
        if (body.getBrain().isActive(Activity.AVOID) || !Sensor.isEntityAttackableIgnoringLineOfSight(level, body, attacker) || BehaviorUtils.isOtherTargetMuchFurtherAwayThanCurrentAttackTarget(body, attacker, 4.0d)) {
            return;
        }
        if (attacker.is((LivingEntity) EntityTypes.PLAYER) && ((Boolean) level.getGameRules().get(GameRules.UNIVERSAL_ANGER)).booleanValue()) {
            setAngerTargetToNearestTargetablePlayerIfFound(level, body, attacker);
            broadcastUniversalAnger(level, body);
            return;
        }
        setAngerTarget(level, body, attacker);
        broadcastAngerTarget(level, body, attacker);
    }

    public static Optional<SoundEvent> getSoundForCurrentActivity(final Piglin body) {
        return body.getBrain().getActiveNonCoreActivity().map(activity -> {
            return getSoundForActivity(body, activity);
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static SoundEvent getSoundForActivity(final Piglin body, final Activity activity) {
        if (activity == Activity.FIGHT) {
            return SoundEvents.PIGLIN_ANGRY;
        }
        if (body.isConverting()) {
            return SoundEvents.PIGLIN_RETREAT;
        }
        if (activity == Activity.AVOID && isNearAvoidTarget(body)) {
            return SoundEvents.PIGLIN_RETREAT;
        }
        if (activity == Activity.ADMIRE_ITEM) {
            return SoundEvents.PIGLIN_ADMIRING_ITEM;
        }
        if (activity == Activity.CELEBRATE) {
            return SoundEvents.PIGLIN_CELEBRATE;
        }
        if (seesPlayerHoldingLovedItem(body)) {
            return SoundEvents.PIGLIN_JEALOUS;
        }
        if (isNearRepellent(body)) {
            return SoundEvents.PIGLIN_RETREAT;
        }
        return SoundEvents.PIGLIN_AMBIENT;
    }

    private static boolean isNearAvoidTarget(final Piglin body) {
        Brain<Piglin> brain = body.getBrain();
        if (!brain.hasMemoryValue(MemoryModuleType.AVOID_TARGET)) {
            return false;
        }
        return ((LivingEntity) brain.getMemory(MemoryModuleType.AVOID_TARGET).get()).closerThan(body, 12.0d);
    }

    protected static List<AbstractPiglin> getVisibleAdultPiglins(final Piglin body) {
        return (List) body.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLINS).orElse(ImmutableList.of());
    }

    private static List<AbstractPiglin> getAdultPiglins(final AbstractPiglin body) {
        return (List) body.getBrain().getMemory(MemoryModuleType.NEARBY_ADULT_PIGLINS).orElse(ImmutableList.of());
    }

    public static boolean isWearingSafeArmor(final LivingEntity livingEntity) {
        Iterator<EquipmentSlot> it = EquipmentSlotGroup.ARMOR.iterator();
        while (it.hasNext()) {
            EquipmentSlot slot = it.next();
            if (livingEntity.getItemBySlot(slot).is((TagKey) ItemTags.PIGLIN_SAFE_ARMOR)) {
                return true;
            }
        }
        return false;
    }

    private static void stopWalking(final Piglin body) {
        body.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        body.getNavigation().stop();
    }

    private static BehaviorControl<LivingEntity> babySometimesRideBabyHoglin() {
        SetEntityLookTargetSometimes.Ticker ticker = new SetEntityLookTargetSometimes.Ticker(RIDE_START_INTERVAL);
        return CopyMemoryWithExpiry.create(e -> {
            return e.isBaby() && ticker.tickDownAndCheck(e.level().getRandom());
        }, MemoryModuleType.NEAREST_VISIBLE_BABY_HOGLIN, MemoryModuleType.RIDE_TARGET, RIDE_DURATION);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void broadcastAngerTarget(final ServerLevel level, final AbstractPiglin body, final LivingEntity target) {
        getAdultPiglins(body).forEach(piglin -> {
            if (target instanceof Hoglin) {
                Hoglin hoglin = (Hoglin) target;
                if (!piglin.canHunt() || !hoglin.canBeHunted()) {
                    return;
                }
            }
            setAngerTargetIfCloserThanCurrent(level, piglin, target);
        });
    }

    protected static void broadcastUniversalAnger(final ServerLevel level, final AbstractPiglin body) {
        getAdultPiglins(body).forEach(piglin -> {
            getNearestVisibleTargetablePlayer(piglin).ifPresent(player -> {
                setAngerTarget(level, piglin, player);
            });
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void setAngerTarget(final ServerLevel level, final AbstractPiglin body, final LivingEntity target) {
        if (!Sensor.isEntityAttackableIgnoringLineOfSight(level, body, target)) {
            return;
        }
        body.getBrain().eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
        body.getBrain().setMemoryWithExpiry(MemoryModuleType.ANGRY_AT, target.getUUID(), 600L);
        if (target.is((LivingEntity) EntityTypes.HOGLIN) && body.canHunt()) {
            dontKillAnyMoreHoglinsForAWhile(body);
        }
        if (target.is((LivingEntity) EntityTypes.PLAYER) && ((Boolean) level.getGameRules().get(GameRules.UNIVERSAL_ANGER)).booleanValue()) {
            body.getBrain().setMemoryWithExpiry(MemoryModuleType.UNIVERSAL_ANGER, true, 600L);
        }
    }

    private static void setAngerTargetToNearestTargetablePlayerIfFound(final ServerLevel level, final AbstractPiglin body, final LivingEntity targetIfNoPlayerFound) {
        Optional<Player> nearestPlayer = getNearestVisibleTargetablePlayer(body);
        if (nearestPlayer.isPresent()) {
            setAngerTarget(level, body, nearestPlayer.get());
        } else {
            setAngerTarget(level, body, targetIfNoPlayerFound);
        }
    }

    private static void setAngerTargetIfCloserThanCurrent(final ServerLevel level, final AbstractPiglin body, final LivingEntity newTarget) {
        Optional<LivingEntity> currentTarget = getAngerTarget(body);
        LivingEntity nearest = BehaviorUtils.getNearestTarget(body, currentTarget, newTarget);
        if (currentTarget.isPresent() && currentTarget.get() == nearest) {
            return;
        }
        setAngerTarget(level, body, nearest);
    }

    private static Optional<LivingEntity> getAngerTarget(final AbstractPiglin body) {
        return BehaviorUtils.getLivingEntityFromUUIDMemory(body, MemoryModuleType.ANGRY_AT);
    }

    public static Optional<LivingEntity> getAvoidTarget(final Piglin body) {
        if (body.getBrain().hasMemoryValue(MemoryModuleType.AVOID_TARGET)) {
            return body.getBrain().getMemory(MemoryModuleType.AVOID_TARGET);
        }
        return Optional.empty();
    }

    public static Optional<Player> getNearestVisibleTargetablePlayer(final AbstractPiglin body) {
        if (body.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER)) {
            return body.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER);
        }
        return Optional.empty();
    }

    private static void broadcastRetreat(final Piglin body, final LivingEntity target) {
        getVisibleAdultPiglins(body).forEach(abstractPiglin -> {
            if (abstractPiglin instanceof Piglin) {
                Piglin piglin = (Piglin) abstractPiglin;
                retreatFromNearestTarget(piglin, target);
            }
        });
    }

    private static void retreatFromNearestTarget(final Piglin body, final LivingEntity newAvoidTarget) {
        Brain<Piglin> brain = body.getBrain();
        LivingEntity nearest = BehaviorUtils.getNearestTarget(body, brain.getMemory(MemoryModuleType.AVOID_TARGET), newAvoidTarget);
        setAvoidTargetAndDontHuntForAWhile(body, BehaviorUtils.getNearestTarget(body, brain.getMemory(MemoryModuleType.ATTACK_TARGET), nearest));
    }

    private static boolean wantsToStopFleeing(final Piglin body) {
        Brain<Piglin> brain = body.getBrain();
        if (!brain.hasMemoryValue(MemoryModuleType.AVOID_TARGET)) {
            return true;
        }
        LivingEntity avoidedEntity = (LivingEntity) brain.getMemory(MemoryModuleType.AVOID_TARGET).get();
        if (avoidedEntity.is((LivingEntity) EntityTypes.HOGLIN)) {
            return piglinsEqualOrOutnumberHoglins(body);
        }
        return isZombified(avoidedEntity) && !brain.isMemoryValue(MemoryModuleType.NEAREST_VISIBLE_ZOMBIFIED, avoidedEntity);
    }

    private static boolean piglinsEqualOrOutnumberHoglins(final Piglin body) {
        return !hoglinsOutnumberPiglins(body);
    }

    private static boolean hoglinsOutnumberPiglins(final Piglin body) {
        int piglinCount = ((Integer) body.getBrain().getMemory(MemoryModuleType.VISIBLE_ADULT_PIGLIN_COUNT).orElse(0)).intValue() + 1;
        int hoglinCount = ((Integer) body.getBrain().getMemory(MemoryModuleType.VISIBLE_ADULT_HOGLIN_COUNT).orElse(0)).intValue();
        return hoglinCount > piglinCount;
    }

    private static void setAvoidTargetAndDontHuntForAWhile(final Piglin body, final LivingEntity target) {
        body.getBrain().eraseMemory(MemoryModuleType.ANGRY_AT);
        body.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
        body.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        body.getBrain().setMemoryWithExpiry(MemoryModuleType.AVOID_TARGET, target, RETREAT_DURATION.sample(body.level().getRandom()));
        dontKillAnyMoreHoglinsForAWhile(body);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void dontKillAnyMoreHoglinsForAWhile(final AbstractPiglin body) {
        body.getBrain().setMemoryWithExpiry(MemoryModuleType.HUNTED_RECENTLY, true, TIME_BETWEEN_HUNTS.sample(body.level().getRandom()));
    }

    private static void eat(final Piglin body) {
        body.getBrain().setMemoryWithExpiry(MemoryModuleType.ATE_RECENTLY, true, 200L);
    }

    private static Vec3 getRandomNearbyPos(final Piglin body) {
        Vec3 targetVec = LandRandomPos.getPos(body, 4, 2);
        return targetVec == null ? body.position() : targetVec;
    }

    private static boolean hasEatenRecently(final Piglin body) {
        return body.getBrain().hasMemoryValue(MemoryModuleType.ATE_RECENTLY);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean isIdle(final AbstractPiglin body) {
        return body.getBrain().isActive(Activity.IDLE);
    }

    private static boolean hasCrossbow(final LivingEntity body) {
        return body.isHolding(Items.CROSSBOW);
    }

    private static void admireGoldItem(final LivingEntity body) {
        body.getBrain().setMemoryWithExpiry(MemoryModuleType.ADMIRING_ITEM, true, 119L);
    }

    private static boolean isAdmiringItem(final Piglin body) {
        return body.getBrain().hasMemoryValue(MemoryModuleType.ADMIRING_ITEM);
    }

    private static boolean isBarterCurrency(final ItemStack itemStack) {
        return itemStack.is((ItemStack) BARTERING_ITEM);
    }

    private static boolean isFood(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.PIGLIN_FOOD);
    }

    private static boolean isNearRepellent(final Piglin body) {
        return body.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_REPELLENT);
    }

    private static boolean seesPlayerHoldingLovedItem(final LivingEntity body) {
        return body.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_PLAYER_HOLDING_WANTED_ITEM);
    }

    private static boolean doesntSeeAnyPlayerHoldingLovedItem(final LivingEntity body) {
        return !seesPlayerHoldingLovedItem(body);
    }

    public static boolean isPlayerHoldingLovedItem(final LivingEntity entity) {
        return entity.is((LivingEntity) EntityTypes.PLAYER) && entity.isHolding(PiglinAi::isLovedItem);
    }

    private static boolean isAdmiringDisabled(final Piglin body) {
        return body.getBrain().hasMemoryValue(MemoryModuleType.ADMIRING_DISABLED);
    }

    private static boolean wasHurtRecently(final LivingEntity body) {
        return body.getBrain().hasMemoryValue(MemoryModuleType.HURT_BY);
    }

    private static boolean isHoldingItemInOffHand(final Piglin body) {
        return !body.getOffhandItem().isEmpty();
    }

    private static boolean isNotHoldingLovedItemInOffHand(final Piglin body) {
        return body.getOffhandItem().isEmpty() || !isLovedItem(body.getOffhandItem());
    }

    public static boolean isZombified(final Entity entity) {
        return entity.is((Entity) EntityTypes.ZOMBIFIED_PIGLIN) || entity.is((Entity) EntityTypes.ZOGLIN);
    }

    public static List<AbstractPiglin> findNearbyAdultPiglins(final Brain<?> brain) {
        List<LivingEntity> livingEntities = (List) brain.getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES).orElse(List.of());
        List<AbstractPiglin> adultPiglins = new ArrayList<>();
        for (LivingEntity entity : livingEntities) {
            if (entity instanceof AbstractPiglin) {
                AbstractPiglin piglin = (AbstractPiglin) entity;
                if (piglin.isAdult()) {
                    adultPiglins.add(piglin);
                }
            }
        }
        return adultPiglins;
    }
}
