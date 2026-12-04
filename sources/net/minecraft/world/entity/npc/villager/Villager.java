package net.minecraft.world.entity.npc.villager;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiPredicate;
import net.minecraft.SharedConstants;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.SpawnUtil;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ReputationEventHandler;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.ActivityData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.VillagerGoalPackages;
import net.minecraft.world.entity.ai.gossip.GossipContainer;
import net.minecraft.world.entity.ai.gossip.GossipType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.sensing.GolemSensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.ai.village.ReputationEventType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypeIds;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.food.VillagerFood;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.timeline.Timeline;
import net.minecraft.world.timeline.Timelines;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/entity/npc/villager/Villager.class */
public class Villager extends AbstractVillager implements VillagerDataHolder, ReputationEventHandler {
    public static final int BREEDING_FOOD_THRESHOLD = 12;
    private static final int MAX_GOSSIP_TOPICS = 10;
    private static final int GOSSIP_COOLDOWN = 1200;
    private static final int GOSSIP_DECAY_INTERVAL = 24000;
    private static final int HOW_FAR_AWAY_TO_TALK_TO_OTHER_VILLAGERS_ABOUT_GOLEMS = 10;
    private static final int HOW_MANY_VILLAGERS_NEED_TO_AGREE_TO_SPAWN_A_GOLEM = 5;
    private static final long TIME_SINCE_SLEEPING_FOR_GOLEM_SPAWNING = 24000;
    @VisibleForTesting
    public static final float SPEED_MODIFIER = 0.5f;
    private static final int DEFAULT_XP = 0;
    private static final byte DEFAULT_FOOD_LEVEL = 0;
    private static final int DEFAULT_LAST_RESTOCK = 0;
    private static final int DEFAULT_LAST_GOSSIP_DECAY = 0;
    private static final int DEFAULT_RESTOCKS_TODAY = 0;
    private Player lastTradedPlayer;
    private int foodLevel;
    private final GossipContainer gossips;
    private long lastGossipTime;
    private long lastGossipDecayTime;
    private int villagerXp;
    private long lastRestockGameTime;
    private int numberOfRestocksToday;
    private long lastRestockCheckDay;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final EntityDataAccessor<VillagerData> DATA_VILLAGER_DATA = SynchedEntityData.defineId(Villager.class, EntityDataSerializers.VILLAGER_DATA);
    private static final EntityDataAccessor<Boolean> DATA_VILLAGER_DATA_FINALIZED = SynchedEntityData.defineId(Villager.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDimensions BABY_DIMENSIONS = EntityDimensions.scalable(0.49f, 0.98f).withEyeHeight(0.63f);
    private static final Brain.Provider<Villager> BRAIN_PROVIDER = Brain.provider(List.of(SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_PLAYERS, SensorType.NEAREST_ITEMS, SensorType.NEAREST_BED, SensorType.HURT_BY, SensorType.VILLAGER_HOSTILES, SensorType.VILLAGER_BABIES, SensorType.SECONDARY_POIS, SensorType.GOLEM_DETECTED), body -> {
        Holder<VillagerProfession> profession = body.getVillagerData().profession();
        List<ActivityData<Villager>> activities = new ArrayList<>();
        if (body.isBaby()) {
            activities.add(ActivityData.create(Activity.PLAY, VillagerGoalPackages.getPlayPackage(0.5f)));
        } else {
            activities.add(ActivityData.create(Activity.WORK, VillagerGoalPackages.getWorkPackage(profession, 0.5f), (Set<Pair<MemoryModuleType<?>, MemoryStatus>>) ImmutableSet.of(Pair.of(MemoryModuleType.JOB_SITE, MemoryStatus.VALUE_PRESENT))));
        }
        activities.add(ActivityData.create(Activity.CORE, VillagerGoalPackages.getCorePackage(profession, 0.5f)));
        activities.add(ActivityData.create(Activity.MEET, VillagerGoalPackages.getMeetPackage(0.5f), (Set<Pair<MemoryModuleType<?>, MemoryStatus>>) ImmutableSet.of(Pair.of(MemoryModuleType.MEETING_POINT, MemoryStatus.VALUE_PRESENT))));
        activities.add(ActivityData.create(Activity.REST, VillagerGoalPackages.getRestPackage(0.5f)));
        activities.add(ActivityData.create(Activity.IDLE, VillagerGoalPackages.getIdlePackage(0.5f)));
        activities.add(ActivityData.create(Activity.PANIC, VillagerGoalPackages.getPanicPackage(0.5f)));
        activities.add(ActivityData.create(Activity.PRE_RAID, VillagerGoalPackages.getPreRaidPackage(0.5f)));
        activities.add(ActivityData.create(Activity.RAID, VillagerGoalPackages.getRaidPackage(0.5f)));
        activities.add(ActivityData.create(Activity.HIDE, VillagerGoalPackages.getHidePackage(0.5f)));
        return activities;
    });
    public static final Map<MemoryModuleType<GlobalPos>, BiPredicate<Villager, Holder<PoiType>>> POI_MEMORIES = ImmutableMap.of(MemoryModuleType.HOME, villager, poiType -> {
        return poiType.is(PoiTypeIds.HOME);
    }, MemoryModuleType.JOB_SITE, villager2, poiType2 -> {
        return villager2.getVillagerData().profession().value().heldJobSite().test(poiType2);
    }, MemoryModuleType.POTENTIAL_JOB_SITE, villager3, poiType3 -> {
        return VillagerProfession.ALL_ACQUIRABLE_JOBS.test(poiType3);
    }, MemoryModuleType.MEETING_POINT, villager4, poiType4 -> {
        return poiType4.is(PoiTypeIds.MEETING);
    });

    public Villager(final EntityType<? extends Villager> entityType, final Level level) {
        super(entityType, level);
        this.foodLevel = 0;
        this.gossips = new GossipContainer();
        this.lastGossipDecayTime = 0L;
        this.villagerXp = 0;
        this.lastRestockGameTime = 0L;
        this.numberOfRestocksToday = 0;
        getNavigation().setCanOpenDoors(true);
        getNavigation().setCanFloat(true);
        getNavigation().setRequiredPathLength(48.0f);
        setCanPickUpLoot(true);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public Brain<Villager> getBrain() {
        return super.getBrain();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected Brain<Villager> makeBrain(final Brain.Packed packedBrain) {
        Brain<Villager> brain = BRAIN_PROVIDER.makeBrain(this, packedBrain);
        registerBrainGoals(brain);
        return brain;
    }

    public void refreshBrain(final ServerLevel level) {
        Brain<Villager> oldBrain = getBrain();
        oldBrain.stopAll(level, this);
        this.brain = BRAIN_PROVIDER.makeBrain(this, oldBrain.pack());
        registerBrainGoals(getBrain());
    }

    private void registerBrainGoals(final Brain<Villager> brain) {
        if (isBaby()) {
            brain.setSchedule(EnvironmentAttributes.BABY_VILLAGER_ACTIVITY);
        } else {
            brain.setSchedule(EnvironmentAttributes.VILLAGER_ACTIVITY);
        }
        brain.updateActivityFromSchedule(level().environmentAttributes(), level().getGameTime(), position());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob
    public void ageBoundaryReached() {
        super.ageBoundaryReached();
        if (level() instanceof ServerLevel) {
            refreshBrain((ServerLevel) level());
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.5d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        Raid raid;
        ProfilerFiller profiler = Profiler.get();
        profiler.push("villagerBrain");
        getBrain().tick(level, this);
        profiler.pop();
        if (this.lastTradedPlayer != null) {
            level.onReputationEvent(ReputationEventType.TRADE, this.lastTradedPlayer, this);
            level.broadcastEntityEvent(this, (byte) 14);
            this.lastTradedPlayer = null;
        }
        if (!isNoAi() && this.random.nextInt(100) == 0 && (raid = level.getRaidAt(blockPosition())) != null && raid.isActive() && !raid.isOver()) {
            level.broadcastEntityEvent(this, (byte) 42);
        }
        if ((this.offers == null || this.offers.isEmpty()) && isTrading()) {
            stopTrading();
        }
        super.customServerAiStep(level);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (getUnhappyCounter() > 0) {
            setUnhappyCounter(getUnhappyCounter() - 1);
        }
        maybeDecayGossip();
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        if (isAlive() && !isTrading() && !isSleeping()) {
            if (isBaby()) {
                setUnhappy();
                return InteractionResult.SUCCESS;
            }
            if (!level().isClientSide()) {
                boolean noOffers = getOffers().isEmpty();
                if (hand == InteractionHand.MAIN_HAND) {
                    if (noOffers) {
                        setUnhappy();
                    }
                    player.awardStat(Stats.TALKED_TO_VILLAGER);
                }
                if (noOffers) {
                    return InteractionResult.CONSUME;
                }
                startTrading(player);
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    private void setUnhappy() {
        setUnhappyCounter(40);
        if (!level().isClientSide()) {
            makeSound(SoundEvents.VILLAGER_NO);
        }
    }

    private void startTrading(final Player player) {
        updateSpecialPrices(player);
        setTradingPlayer(player);
        openTradingScreen(player, getDisplayName(), getVillagerData().level());
    }

    @Override // net.minecraft.world.entity.npc.villager.AbstractVillager, net.minecraft.world.item.trading.Merchant
    public void setTradingPlayer(final Player player) {
        boolean shouldStop = getTradingPlayer() != null && player == null;
        super.setTradingPlayer(player);
        if (shouldStop) {
            stopTrading();
        }
    }

    private void resetSpecialPrices() {
        if (level().isClientSide()) {
            return;
        }
        Iterator<MerchantOffer> it = getOffers().iterator();
        while (it.hasNext()) {
            MerchantOffer offer = it.next();
            offer.resetSpecialPriceDiff();
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public boolean canRestock() {
        return true;
    }

    public void restock() {
        updateDemand();
        Iterator<MerchantOffer> it = getOffers().iterator();
        while (it.hasNext()) {
            MerchantOffer offer = it.next();
            offer.resetUses();
        }
        Player tradingPlayer = getTradingPlayer();
        if (tradingPlayer != null) {
            updateSpecialPrices(tradingPlayer);
        }
        this.lastRestockGameTime = level().getGameTime();
        this.numberOfRestocksToday++;
    }

    private boolean needsToRestock() {
        Iterator<MerchantOffer> it = getOffers().iterator();
        while (it.hasNext()) {
            MerchantOffer offer = it.next();
            if (offer.needsRestock()) {
                return true;
            }
        }
        return false;
    }

    private boolean allowedToRestock() {
        return this.numberOfRestocksToday == 0 || (this.numberOfRestocksToday < 2 && level().getGameTime() > this.lastRestockGameTime + 2400);
    }

    public boolean shouldRestock(final ServerLevel level) {
        long halfDayPassedTime = this.lastRestockGameTime + 12000;
        long gameTime = level().getGameTime();
        boolean isNewDay = gameTime > halfDayPassedTime;
        long currentDay = ((Integer) level().registryAccess().get(Timelines.OVERWORLD_DAY).map(timeline -> {
            return Integer.valueOf(((Timeline) timeline.value()).getPeriodCount(level.clockManager()));
        }).orElse(0)).intValue();
        boolean isNewDay2 = isNewDay | (this.lastRestockCheckDay > 0 && currentDay > this.lastRestockCheckDay);
        this.lastRestockCheckDay = currentDay;
        if (isNewDay2) {
            this.lastRestockGameTime = gameTime;
            resetNumberOfRestocks();
        }
        return allowedToRestock() && needsToRestock();
    }

    private void catchUpDemand() {
        int missedUpdates = 2 - this.numberOfRestocksToday;
        if (missedUpdates > 0) {
            Iterator<MerchantOffer> it = getOffers().iterator();
            while (it.hasNext()) {
                MerchantOffer offer = it.next();
                offer.resetUses();
            }
        }
        for (int i = 0; i < missedUpdates; i++) {
            updateDemand();
        }
        Player tradingPlayer = getTradingPlayer();
        if (tradingPlayer != null) {
            updateSpecialPrices(tradingPlayer);
        }
    }

    private void updateDemand() {
        Iterator<MerchantOffer> it = getOffers().iterator();
        while (it.hasNext()) {
            MerchantOffer offer = it.next();
            offer.updateDemand();
        }
    }

    private void updateSpecialPrices(final Player player) {
        resetSpecialPrices();
        int reputation = getPlayerReputation(player);
        MobEffectInstance heroOfTheVillage = player.getEffect(MobEffects.HERO_OF_THE_VILLAGE);
        double heroModifier = heroOfTheVillage == null ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : 0.3f + (0.0625f * heroOfTheVillage.getAmplifier());
        MerchantOffers merchantOffers = getOffers();
        Iterator<MerchantOffer> it = merchantOffers.iterator();
        while (it.hasNext()) {
            MerchantOffer offer = it.next();
            if (reputation != 0) {
                offer.addToSpecialPriceDiff(-Mth.floor(reputation * offer.getPriceMultiplier()));
            }
            if (heroModifier > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                int costReduction = (int) Math.floor(heroModifier * offer.getBaseCostA().getCount());
                offer.addToSpecialPriceDiff(-Math.max(costReduction, 1));
            }
        }
        Player tradingPlayer = getTradingPlayer();
        if (tradingPlayer != null && !merchantOffers.isEmpty()) {
            AbstractContainerMenu abstractContainerMenu = tradingPlayer.containerMenu;
            if (abstractContainerMenu instanceof MerchantMenu) {
                MerchantMenu menu = (MerchantMenu) abstractContainerMenu;
                menu.updateSellItem();
            }
            tradingPlayer.sendMerchantOffers(tradingPlayer.containerMenu.containerId, merchantOffers, getVillagerData().level(), getVillagerXp(), showProgressBar(), canRestock());
        }
    }

    @Override // net.minecraft.world.entity.npc.villager.AbstractVillager, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_VILLAGER_DATA, createDefaultVillagerData());
        entityData.define(DATA_VILLAGER_DATA_FINALIZED, false);
    }

    public static VillagerData createDefaultVillagerData() {
        return new VillagerData(BuiltInRegistries.VILLAGER_TYPE.getOrThrow(VillagerData.DEFAULT_TYPE), BuiltInRegistries.VILLAGER_PROFESSION.getOrThrow(VillagerProfession.NONE), 1);
    }

    @Override // net.minecraft.world.entity.npc.villager.AbstractVillager, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("VillagerData", VillagerData.CODEC, getVillagerData());
        output.putBoolean("VillagerDataFinalized", getVillagerDataFinalized());
        output.putByte("FoodLevel", (byte) this.foodLevel);
        output.store("Gossips", GossipContainer.CODEC, this.gossips);
        output.putInt("Xp", this.villagerXp);
        output.putLong("LastRestock", this.lastRestockGameTime);
        output.putLong("LastGossipDecay", this.lastGossipDecayTime);
        output.putInt("RestocksToday", this.numberOfRestocksToday);
    }

    @Override // net.minecraft.world.entity.npc.villager.AbstractVillager, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        Optional<VillagerData> villagerDataOptional = input.read("VillagerData", VillagerData.CODEC);
        if (input.getBooleanOr("VillagerDataFinalized", false) || villagerDataOptional.isPresent()) {
            setVillagerDataFinalized(true);
            VillagerData villagerData = villagerDataOptional.orElseGet(Villager::createDefaultVillagerData);
            this.entityData.set(DATA_VILLAGER_DATA, villagerData);
        }
        this.foodLevel = input.getByteOr("FoodLevel", (byte) 0);
        this.gossips.clear();
        Optional read = input.read("Gossips", GossipContainer.CODEC);
        GossipContainer gossipContainer = this.gossips;
        Objects.requireNonNull(gossipContainer);
        read.ifPresent(this::putAll);
        this.villagerXp = input.getIntOr("Xp", 0);
        this.lastRestockGameTime = input.getLongOr("LastRestock", 0L);
        this.lastGossipDecayTime = input.getLongOr("LastGossipDecay", 0L);
        this.numberOfRestocksToday = input.getIntOr("RestocksToday", 0);
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            refreshBrain(serverLevel);
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public void postDataManipulated() {
        Player tradingPlayer = getTradingPlayer();
        if (tradingPlayer != null) {
            updateSpecialPrices(tradingPlayer);
        }
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean removeWhenFarAway(final double distSqr) {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        if (isSleeping()) {
            return null;
        }
        if (isTrading()) {
            return SoundEvents.VILLAGER_TRADE;
        }
        return SoundEvents.VILLAGER_AMBIENT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.VILLAGER_HURT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.VILLAGER_DEATH;
    }

    public void playWorkSound() {
        makeSound(getVillagerData().profession().value().workSound());
    }

    @Override // net.minecraft.world.entity.npc.villager.VillagerDataHolder
    public void setVillagerData(final VillagerData data) {
        VillagerData currentData = getVillagerData();
        if (!currentData.profession().equals(data.profession())) {
            this.offers = null;
        }
        this.entityData.set(DATA_VILLAGER_DATA, data);
    }

    @Override // net.minecraft.world.entity.npc.villager.VillagerDataHolder
    public boolean getVillagerDataFinalized() {
        return ((Boolean) this.entityData.get(DATA_VILLAGER_DATA_FINALIZED)).booleanValue();
    }

    @Override // net.minecraft.world.entity.npc.villager.VillagerDataHolder
    public void setVillagerDataFinalized(final boolean villagerDataFinalized) {
        this.entityData.set(DATA_VILLAGER_DATA_FINALIZED, Boolean.valueOf(villagerDataFinalized));
    }

    @Override // net.minecraft.world.entity.npc.villager.VillagerDataHolder
    public VillagerData getVillagerData() {
        return (VillagerData) this.entityData.get(DATA_VILLAGER_DATA);
    }

    @Override // net.minecraft.world.entity.npc.villager.AbstractVillager
    protected void rewardTradeXp(final MerchantOffer offer) {
        int popXp = 3 + this.random.nextInt(4);
        this.villagerXp += offer.getXp();
        this.lastTradedPlayer = getTradingPlayer();
        if (shouldIncreaseLevel()) {
            Level level = level();
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                increaseMerchantCareer(serverLevel);
                addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0));
            }
            popXp += 5;
        }
        if (offer.shouldRewardExp()) {
            level().addFreshEntity(new ExperienceOrb(level(), getX(), getY() + 0.5d, getZ(), popXp));
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void setLastHurtByMob(final LivingEntity hurtBy) {
        if (hurtBy != null) {
            Level level = level();
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                serverLevel.onReputationEvent(ReputationEventType.VILLAGER_HURT, hurtBy, this);
                if (isAlive() && (hurtBy instanceof Player)) {
                    level().broadcastEntityEvent(this, (byte) 13);
                }
            }
        }
        super.setLastHurtByMob(hurtBy);
    }

    @Override // net.minecraft.world.entity.npc.villager.AbstractVillager, net.minecraft.world.entity.LivingEntity
    public void die(final DamageSource source) {
        LOGGER.info("Villager {} died, message: '{}'", this, source.getLocalizedDeathMessage(this).getString());
        Entity murderer = source.getEntity();
        if (murderer != null) {
            tellWitnessesThatIWasMurdered(murderer);
        }
        releaseAllPois();
        super.die(source);
    }

    private void releaseAllPois() {
        releasePoi(MemoryModuleType.HOME);
        releasePoi(MemoryModuleType.JOB_SITE);
        releasePoi(MemoryModuleType.POTENTIAL_JOB_SITE);
        releasePoi(MemoryModuleType.MEETING_POINT);
    }

    private void tellWitnessesThatIWasMurdered(final Entity murderer) {
        Level level = level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        Optional<U> memory = this.brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
        if (memory.isEmpty()) {
            return;
        }
        Objects.requireNonNull(ReputationEventHandler.class);
        ((NearestVisibleLivingEntities) memory.get()).findAll((v1) -> {
            return r1.isInstance(v1);
        }).forEach(witness -> {
            serverLevel.onReputationEvent(ReputationEventType.VILLAGER_KILLED, murderer, (ReputationEventHandler) witness);
        });
    }

    public void releasePoi(final MemoryModuleType<GlobalPos> memoryType) {
        if (!(level() instanceof ServerLevel)) {
            return;
        }
        MinecraftServer server = ((ServerLevel) level()).getServer();
        this.brain.getMemory(memoryType).ifPresent(memory -> {
            ServerLevel poiLevel = server.getLevel(memory.dimension());
            if (poiLevel == null) {
                return;
            }
            PoiManager poiManager = poiLevel.getPoiManager();
            Optional<Holder<PoiType>> type = poiManager.getType(memory.pos());
            BiPredicate<Villager, Holder<PoiType>> poiTypePredicate = POI_MEMORIES.get(memoryType);
            if (type.isPresent() && poiTypePredicate.test(this, type.get())) {
                poiManager.release(memory.pos());
                poiLevel.debugSynchronizers().updatePoi(memory.pos());
            }
        });
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public boolean canBreed() {
        return this.foodLevel + countFoodPointsInInventory() >= 12 && !isSleeping() && getAge() == 0;
    }

    private boolean hungry() {
        return this.foodLevel < 12;
    }

    private void eatUntilFull() {
        if (!hungry()) {
            return;
        }
        for (int slot = 0; slot < getInventory().getContainerSize(); slot++) {
            ItemStack itemStack = getInventory().getItem(slot);
            VillagerFood villagerFood = (VillagerFood) itemStack.get(DataComponents.VILLAGER_FOOD);
            if (villagerFood != null) {
                int itemCount = itemStack.getCount();
                int toRemove = 0;
                for (int count = itemCount; count > 0; count--) {
                    this.foodLevel += villagerFood.nutrition();
                    toRemove++;
                    if (!hungry()) {
                        getInventory().removeItem(slot, toRemove);
                        return;
                    }
                }
                getInventory().removeItem(slot, toRemove);
            }
        }
    }

    public int getPlayerReputation(final Player player) {
        return this.gossips.getReputation(player.getUUID(), t -> {
            return true;
        });
    }

    private void digestFood(final int amount) {
        this.foodLevel -= amount;
    }

    public void eatAndDigestFood() {
        eatUntilFull();
        digestFood(12);
    }

    public void setOffers(final MerchantOffers offers) {
        this.offers = offers;
    }

    private boolean shouldIncreaseLevel() {
        int currentLevel = getVillagerData().level();
        return VillagerData.canLevelUp(currentLevel) && this.villagerXp >= VillagerData.getMaxXpPerLevel(currentLevel);
    }

    private void increaseMerchantCareer(final ServerLevel level) {
        setVillagerData(getVillagerData().withLevel(getVillagerData().level() + 1));
        updateTrades(level);
    }

    @Override // net.minecraft.world.entity.Entity
    protected Component getTypeName() {
        return getVillagerData().profession().value().name();
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 12) {
            addParticlesAroundSelf(ParticleTypes.HEART);
        } else if (id == 13) {
            addParticlesAroundSelf(ParticleTypes.ANGRY_VILLAGER);
        } else if (id == 14) {
            addParticlesAroundSelf(ParticleTypes.HAPPY_VILLAGER);
        } else if (id == 42) {
            addParticlesAroundSelf(ParticleTypes.SPLASH);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override // net.minecraft.world.entity.npc.villager.AbstractVillager, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        if (spawnReason == EntitySpawnReason.BREEDING) {
            setVillagerData(getVillagerData().withProfession(level.registryAccess(), VillagerProfession.NONE));
        }
        finalizeVillagerType(level, blockPosition());
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public Villager getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        Holder<VillagerType> type;
        double biomeRoll = this.random.nextDouble();
        if (biomeRoll < 0.5d) {
            type = level.registryAccess().getOrThrow(VillagerType.byBiome(level.getBiome(blockPosition())));
        } else if (biomeRoll < 0.75d) {
            type = getVillagerData().type();
        } else {
            type = ((Villager) partner).getVillagerData().type();
        }
        Villager baby = new Villager(EntityTypes.VILLAGER, level);
        baby.setVillagerData(baby.getVillagerData().withType(type).withProfession(level.registryAccess(), VillagerProfession.NONE));
        baby.setVillagerDataFinalized(true);
        return baby;
    }

    @Override // net.minecraft.world.entity.Entity
    public void thunderHit(final ServerLevel level, final LightningBolt lightningBolt) {
        if (level.getDifficulty() != Difficulty.PEACEFUL) {
            LOGGER.info("Villager {} was struck by lightning {}.", this, lightningBolt);
            Witch witch = (Witch) convertTo(EntityTypes.WITCH, ConversionParams.single(this, false, false), w -> {
                w.finalizeSpawn(level, level.getCurrentDifficultyAt(w.blockPosition()), EntitySpawnReason.CONVERSION, null);
                w.setPersistenceRequired();
                releaseAllPois();
            });
            if (witch == null) {
                super.thunderHit(level, lightningBolt);
                return;
            }
            return;
        }
        super.thunderHit(level, lightningBolt);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void pickUpItem(final ServerLevel level, final ItemEntity entity) {
        InventoryCarrier.pickUpItem(level, this, this, entity);
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean wantsToPickUp(final ServerLevel level, final ItemStack itemStack) {
        Item item = itemStack.getItem();
        return (itemStack.is((TagKey) ItemTags.VILLAGER_PICKS_UP) || itemStack.has(DataComponents.VILLAGER_FOOD) || getVillagerData().profession().value().requestedItems().contains(item)) && getInventory().canAddItem(itemStack);
    }

    public boolean hasExcessFood() {
        return countFoodPointsInInventory() >= 24;
    }

    public boolean wantsMoreFood() {
        return countFoodPointsInInventory() < 12;
    }

    private int countFoodPointsInInventory() {
        SimpleContainer inventory = getInventory();
        int points = 0;
        Iterator<ItemStack> it = inventory.getItems().iterator();
        while (it.hasNext()) {
            ItemStack item = it.next();
            VillagerFood villagerFood = (VillagerFood) item.get(DataComponents.VILLAGER_FOOD);
            if (villagerFood != null) {
                points += item.count() * villagerFood.nutrition();
            }
        }
        return points;
    }

    public boolean hasFarmSeeds() {
        return getInventory().hasAnyMatching(item -> {
            return item.is((TagKey) ItemTags.VILLAGER_PLANTABLE_SEEDS);
        });
    }

    @Override // net.minecraft.world.entity.npc.villager.AbstractVillager
    protected void updateTrades(final ServerLevel level) {
        VillagerData data = getVillagerData();
        VillagerProfession profession = data.profession().value();
        ResourceKey<TradeSet> trades = profession.getTrades(data.level());
        if (trades == null) {
            return;
        }
        addOffersFromTradeSet(level, getOffers(), trades);
        if (SharedConstants.DEBUG_UNLOCK_ALL_TRADES && data.level() < 5) {
            increaseMerchantCareer(level);
        }
        Player tradingPlayer = getTradingPlayer();
        if (tradingPlayer != null) {
            updateSpecialPrices(tradingPlayer);
        }
    }

    public void gossip(final ServerLevel level, final Villager target, final long timestamp) {
        if (timestamp < this.lastGossipTime || timestamp >= this.lastGossipTime + 1200) {
            if (timestamp >= target.lastGossipTime && timestamp < target.lastGossipTime + 1200) {
                return;
            }
            int newGossip = this.gossips.transferFrom(target.gossips, this.random, 10);
            this.lastGossipTime = timestamp;
            target.lastGossipTime = timestamp;
            spawnGolemIfNeeded(level, timestamp, 5);
            Player tradingPlayer = getTradingPlayer();
            if (tradingPlayer != null && newGossip > 0) {
                updateSpecialPrices(tradingPlayer);
            }
        }
    }

    private void maybeDecayGossip() {
        long timestamp = level().getGameTime();
        if (this.lastGossipDecayTime == 0) {
            this.lastGossipDecayTime = timestamp;
        } else if (timestamp < this.lastGossipDecayTime + TIME_SINCE_SLEEPING_FOR_GOLEM_SPAWNING) {
        } else {
            this.gossips.decay();
            this.lastGossipDecayTime = timestamp;
        }
    }

    public void spawnGolemIfNeeded(final ServerLevel level, final long timestamp, final int villagersNeededToAgree) {
        if (!wantsToSpawnGolem(timestamp)) {
            return;
        }
        AABB villagerSearchBox = getBoundingBox().inflate(10.0d, 10.0d, 10.0d);
        List<Villager> nearbyVillagers = level.getEntitiesOfClass(Villager.class, villagerSearchBox);
        List<Villager> nearbyVillagersThatWantAGolem = nearbyVillagers.stream().filter(villager -> {
            return villager.wantsToSpawnGolem(timestamp);
        }).limit(5L).toList();
        if (nearbyVillagersThatWantAGolem.size() < villagersNeededToAgree || SpawnUtil.trySpawnMob(EntityTypes.IRON_GOLEM, EntitySpawnReason.MOB_SUMMONED, level, blockPosition(), 10, 8, 6, SpawnUtil.Strategy.LEGACY_IRON_GOLEM, false).isEmpty()) {
            return;
        }
        nearbyVillagers.forEach((v0) -> {
            GolemSensor.golemDetected(v0);
        });
    }

    public boolean wantsToSpawnGolem(final long timestamp) {
        return golemSpawnConditionsMet(level().getGameTime()) && !this.brain.hasMemoryValue(MemoryModuleType.GOLEM_DETECTED_RECENTLY);
    }

    @Override // net.minecraft.world.entity.ReputationEventHandler
    public void onReputationEventFrom(final ReputationEventType type, final Entity source) {
        if (type == ReputationEventType.ZOMBIE_VILLAGER_CURED) {
            this.gossips.add(source.getUUID(), GossipType.MAJOR_POSITIVE, 20);
            this.gossips.add(source.getUUID(), GossipType.MINOR_POSITIVE, 25);
        } else if (type == ReputationEventType.TRADE) {
            this.gossips.add(source.getUUID(), GossipType.TRADING, 2);
        } else if (type == ReputationEventType.VILLAGER_HURT) {
            this.gossips.add(source.getUUID(), GossipType.MINOR_NEGATIVE, 25);
        } else if (type == ReputationEventType.VILLAGER_KILLED) {
            this.gossips.add(source.getUUID(), GossipType.MAJOR_NEGATIVE, 25);
        }
        Player tradingPlayer = getTradingPlayer();
        if (tradingPlayer != null && tradingPlayer.getUUID().equals(source.getUUID())) {
            updateSpecialPrices(tradingPlayer);
        }
    }

    @Override // net.minecraft.world.entity.npc.villager.AbstractVillager, net.minecraft.world.item.trading.Merchant
    public int getVillagerXp() {
        return this.villagerXp;
    }

    public void setVillagerXp(final int value) {
        this.villagerXp = value;
    }

    private void resetNumberOfRestocks() {
        catchUpDemand();
        this.numberOfRestocksToday = 0;
    }

    public GossipContainer getGossips() {
        return this.gossips;
    }

    public void setGossips(final GossipContainer gossips) {
        this.gossips.putAll(gossips);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void stopSleeping() {
        super.stopSleeping();
        this.brain.setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.LAST_WOKEN, (MemoryModuleType) Long.valueOf(level().getGameTime()));
    }

    private boolean golemSpawnConditionsMet(final long gameTime) {
        return this.brain.getMemory(MemoryModuleType.LAST_SLEPT).filter(aLong -> {
            return gameTime - aLong.longValue() < TIME_SINCE_SLEEPING_FOR_GOLEM_SPAWNING;
        }).isPresent();
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.core.component.DataComponentGetter
    public <T> T get(final DataComponentType<? extends T> type) {
        if (type == DataComponents.VILLAGER_VARIANT) {
            return (T) castComponentValue(type, getVillagerData().type());
        }
        return (T) super.get(type);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void applyImplicitComponents(final DataComponentGetter components) {
        applyImplicitComponentIfPresent(components, DataComponents.VILLAGER_VARIANT);
        super.applyImplicitComponents(components);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public <T> boolean applyImplicitComponent(final DataComponentType<T> type, final T value) {
        if (type == DataComponents.VILLAGER_VARIANT) {
            Holder<VillagerType> variant = (Holder) castComponentValue(DataComponents.VILLAGER_VARIANT, value);
            setVillagerData(getVillagerData().withType(variant));
            setVillagerDataFinalized(true);
            return true;
        }
        return super.applyImplicitComponent(type, value);
    }
}
