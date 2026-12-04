package net.minecraft.world.entity.npc.villager;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.npc.Npc;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/entity/npc/villager/AbstractVillager.class */
public abstract class AbstractVillager extends AgeableMob implements Npc, Merchant, InventoryCarrier {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final EntityDataAccessor<Integer> DATA_UNHAPPY_COUNTER = SynchedEntityData.defineId(AbstractVillager.class, EntityDataSerializers.INT);
    private Player tradingPlayer;
    protected MerchantOffers offers;
    private final SimpleContainer inventory;

    protected abstract void rewardTradeXp(final MerchantOffer offer);

    protected abstract void updateTrades(ServerLevel level);

    public AbstractVillager(final EntityType<? extends AbstractVillager> type, final Level level) {
        super(type, level);
        this.inventory = new SimpleContainer(8);
        setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, 16.0f);
        setPathfindingMalus(PathType.FIRE, -1.0f);
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        if (groupData == null) {
            groupData = new AgeableMob.AgeableMobGroupData(false);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    public int getUnhappyCounter() {
        return ((Integer) this.entityData.get(DATA_UNHAPPY_COUNTER)).intValue();
    }

    public void setUnhappyCounter(final int value) {
        this.entityData.set(DATA_UNHAPPY_COUNTER, Integer.valueOf(value));
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public int getVillagerXp() {
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_UNHAPPY_COUNTER, 0);
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public void setTradingPlayer(final Player player) {
        this.tradingPlayer = player;
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public Player getTradingPlayer() {
        return this.tradingPlayer;
    }

    public boolean isTrading() {
        return this.tradingPlayer != null;
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public MerchantOffers getOffers() {
        Level level = level();
        if (!(level instanceof ServerLevel)) {
            throw new IllegalStateException("Cannot load Villager offers on the client");
        }
        ServerLevel serverLevel = (ServerLevel) level;
        if (this.offers == null) {
            this.offers = new MerchantOffers();
            updateTrades(serverLevel);
        }
        return this.offers;
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public void overrideOffers(final MerchantOffers offers) {
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public void overrideXp(final int xp) {
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public void notifyTrade(final MerchantOffer offer) {
        offer.increaseUses();
        this.ambientSoundTime = -getAmbientSoundInterval();
        rewardTradeXp(offer);
        if (this.tradingPlayer instanceof ServerPlayer) {
            CriteriaTriggers.TRADE.trigger((ServerPlayer) this.tradingPlayer, this, offer.getResult());
        }
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public boolean showProgressBar() {
        return true;
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public void notifyTradeUpdated(final ItemStack itemStack) {
        if (!level().isClientSide() && this.ambientSoundTime > (-getAmbientSoundInterval()) + 20) {
            this.ambientSoundTime = -getAmbientSoundInterval();
            makeSound(getTradeUpdatedSound(!itemStack.isEmpty()));
        }
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.VILLAGER_YES;
    }

    protected SoundEvent getTradeUpdatedSound(final boolean validTrade) {
        return validTrade ? SoundEvents.VILLAGER_YES : SoundEvents.VILLAGER_NO;
    }

    public void playCelebrateSound() {
        makeSound(SoundEvents.VILLAGER_CELEBRATE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (!level().isClientSide() && this.offers != null) {
            output.store("Offers", MerchantOffers.CODEC, this.offers);
        }
        writeInventoryToTag(output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.offers = (MerchantOffers) input.read("Offers", MerchantOffers.CODEC).orElse(null);
        readInventoryFromTag(input);
    }

    @Override // net.minecraft.world.entity.Entity
    public Entity teleport(final TeleportTransition transition) {
        stopTrading();
        return super.teleport(transition);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void stopTrading() {
        setTradingPlayer(null);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void die(final DamageSource source) {
        super.die(source);
        stopTrading();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void addParticlesAroundSelf(final ParticleOptions particle) {
        for (int i = 0; i < 5; i++) {
            double xa = this.random.nextGaussian() * 0.02d;
            double ya = this.random.nextGaussian() * 0.02d;
            double za = this.random.nextGaussian() * 0.02d;
            level().addParticle(particle, getRandomX(1.0d), getRandomY() + 1.0d, getRandomZ(1.0d), xa, ya, za);
        }
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Leashable
    public boolean canBeLeashed() {
        return false;
    }

    @Override // net.minecraft.world.entity.npc.InventoryCarrier
    public SimpleContainer getInventory() {
        return this.inventory;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.world.entity.SlotProvider
    public SlotAccess getSlot(final int slot) {
        int inventorySlot = slot - 300;
        if (inventorySlot >= 0 && inventorySlot < this.inventory.getContainerSize()) {
            return this.inventory.getSlot(inventorySlot);
        }
        return super.getSlot(slot);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void addOffersFromTradeSet(final ServerLevel level, final MerchantOffers offers, final ResourceKey<TradeSet> resourceKey) {
        Optional<TradeSet> tradeSetOpt = registryAccess().lookupOrThrow((ResourceKey) Registries.TRADE_SET).getOptional(resourceKey);
        if (tradeSetOpt.isEmpty()) {
            LOGGER.debug("Missing expected trade set {}", resourceKey);
            return;
        }
        TradeSet tradeSet = tradeSetOpt.get();
        LootContext lootContext = new LootContext.Builder(new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, position()).withParameter(LootContextParams.THIS_ENTITY, this).withParameter(LootContextParams.ADDITIONAL_COST_COMPONENT_ALLOWED, Unit.INSTANCE).create(LootContextParamSets.VILLAGER_TRADE)).create(tradeSet.randomSequence());
        int numberOfOffers = tradeSet.calculateNumberOfTrades(lootContext);
        if (tradeSet.allowDuplicates()) {
            addOffersFromItemListings(lootContext, offers, tradeSet.trades(), numberOfOffers);
        } else {
            addOffersFromItemListingsWithoutDuplicates(lootContext, offers, tradeSet.trades(), numberOfOffers);
        }
    }

    @VisibleForTesting
    static void addOffersFromItemListings(final LootContext lootContext, final MerchantOffers merchantOffers, final HolderSet<VillagerTrade> potentialOffers, final int numberOfOffers) {
        List<Holder<VillagerTrade>> potentialOffersList = new ArrayList<>(potentialOffers.size());
        Objects.requireNonNull(potentialOffersList);
        potentialOffers.forEach((v1) -> {
            r1.add(v1);
        });
        int offersFound = 0;
        while (offersFound < numberOfOffers && !potentialOffersList.isEmpty()) {
            int roll = lootContext.getRandom().nextInt(potentialOffersList.size());
            Holder<VillagerTrade> villagerTrade = potentialOffersList.get(roll);
            MerchantOffer offer = villagerTrade.value().getOffer(lootContext);
            if (offer == null) {
                potentialOffersList.remove(roll);
            } else {
                merchantOffers.add(offer);
                offersFound++;
            }
        }
    }

    private static void addOffersFromItemListingsWithoutDuplicates(final LootContext lootContext, final MerchantOffers merchantOffers, final HolderSet<VillagerTrade> potentialOffers, final int numberOfOffers) {
        List<Holder<VillagerTrade>> leftoverOffers = new ArrayList<>(potentialOffers.size());
        Objects.requireNonNull(leftoverOffers);
        potentialOffers.forEach((v1) -> {
            r1.add(v1);
        });
        int offersFound = 0;
        while (offersFound < numberOfOffers && !leftoverOffers.isEmpty()) {
            Holder<VillagerTrade> villagerTrade = leftoverOffers.remove(lootContext.getRandom().nextInt(leftoverOffers.size()));
            MerchantOffer offer = villagerTrade.value().getOffer(lootContext);
            if (offer != null) {
                merchantOffers.add(offer);
                offersFound++;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public boolean canShearEquipment(final Player player) {
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    public Vec3 getRopeHoldPosition(final float partialTickTime) {
        float yRot = Mth.lerp(partialTickTime, this.yBodyRotO, this.yBodyRot) * 0.017453292f;
        Vec3 offset = new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, getBoundingBox().getYsize() - 1.0d, 0.2d);
        return getPosition(partialTickTime).add(offset.yRot(-yRot));
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public boolean isClientSide() {
        return level().isClientSide();
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public boolean stillValid(final Player player) {
        return getTradingPlayer() == player && isAlive() && player.isWithinEntityInteractionRange(this, 4.0d);
    }
}
