package net.minecraft.world.entity.monster.zombie;

import com.google.common.annotations.VisibleForTesting;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.gossip.GossipContainer;
import net.minecraft.world.entity.ai.village.ReputationEventType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerDataHolder;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/zombie/ZombieVillager.class */
public class ZombieVillager extends Zombie implements VillagerDataHolder {
    private static final int VILLAGER_CONVERSION_WAIT_MIN = 3600;
    private static final int VILLAGER_CONVERSION_WAIT_MAX = 6000;
    private static final int MAX_SPECIAL_BLOCKS_COUNT = 14;
    private static final int SPECIAL_BLOCK_RADIUS = 4;
    private static final int NOT_CONVERTING = -1;
    private static final int DEFAULT_XP = 0;
    private int villagerConversionTime;
    private UUID conversionStarter;
    private GossipContainer gossips;
    private MerchantOffers tradeOffers;
    private int villagerXp;
    private static final EntityDataAccessor<Boolean> DATA_CONVERTING_ID = SynchedEntityData.defineId(ZombieVillager.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<VillagerData> DATA_VILLAGER_DATA = SynchedEntityData.defineId(ZombieVillager.class, EntityDataSerializers.VILLAGER_DATA);
    private static final EntityDataAccessor<Boolean> DATA_VILLAGER_DATA_FINALIZED = SynchedEntityData.defineId(ZombieVillager.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDimensions BABY_DIMENSIONS = EntityDimensions.scalable(0.49f, 0.98f).withEyeHeight(0.67f).withAttachments(EntityAttachments.builder().attach(EntityAttachment.VEHICLE, 0.0f, 0.125f, 0.0f));

    public ZombieVillager(final EntityType<? extends ZombieVillager> type, final Level level) {
        super(type, level);
        this.villagerXp = 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_CONVERTING_ID, false);
        entityData.define(DATA_VILLAGER_DATA, initializeZombieVillagerData(this.random));
        entityData.define(DATA_VILLAGER_DATA_FINALIZED, false);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("VillagerData", VillagerData.CODEC, getVillagerData());
        output.putBoolean("VillagerDataFinalized", getVillagerDataFinalized());
        output.storeNullable("Offers", MerchantOffers.CODEC, this.tradeOffers);
        output.storeNullable("Gossips", GossipContainer.CODEC, this.gossips);
        output.putInt("ConversionTime", isConverting() ? this.villagerConversionTime : -1);
        output.storeNullable("ConversionPlayer", UUIDUtil.CODEC, this.conversionStarter);
        output.putInt("Xp", this.villagerXp);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        Optional<VillagerData> villagerDataOptional = input.read("VillagerData", VillagerData.CODEC);
        if (input.getBooleanOr("VillagerDataFinalized", false) || villagerDataOptional.isPresent()) {
            setVillagerDataFinalized(true);
            VillagerData villagerData = villagerDataOptional.orElseGet(() -> {
                return initializeZombieVillagerData(this.random);
            });
            this.entityData.set(DATA_VILLAGER_DATA, villagerData);
        }
        this.tradeOffers = (MerchantOffers) input.read("Offers", MerchantOffers.CODEC).orElse(null);
        this.gossips = (GossipContainer) input.read("Gossips", GossipContainer.CODEC).orElse(null);
        int conversionTime = input.getIntOr("ConversionTime", -1);
        if (conversionTime != -1) {
            UUID conversionStarter = (UUID) input.read("ConversionPlayer", UUIDUtil.CODEC).orElse(null);
            startConverting(conversionStarter, conversionTime);
        } else {
            getEntityData().set(DATA_CONVERTING_ID, false);
            this.villagerConversionTime = -1;
        }
        this.villagerXp = input.getIntOr("Xp", 0);
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        finalizeVillagerType(level, blockPosition());
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    private static VillagerData initializeZombieVillagerData(final RandomSource random) {
        VillagerData villagerData = Villager.createDefaultVillagerData();
        Optional<Holder.Reference<VillagerProfession>> profession = BuiltInRegistries.VILLAGER_PROFESSION.getRandom(random);
        if (profession.isPresent()) {
            villagerData = villagerData.withProfession(profession.get());
        }
        return villagerData;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        if (!level().isClientSide() && isAlive() && isConverting()) {
            int amount = getConversionProgress();
            this.villagerConversionTime -= amount;
            if (this.villagerConversionTime <= 0) {
                finishConversion((ServerLevel) level());
            }
        }
        super.tick();
    }

    @Override // net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (itemStack.is((ItemStack) Items.GOLDEN_APPLE)) {
            if (hasEffect(MobEffects.WEAKNESS)) {
                itemStack.consume(1, player);
                if (!level().isClientSide()) {
                    startConverting(player.getUUID(), this.random.nextInt(2401) + VILLAGER_CONVERSION_WAIT_MIN);
                }
                return InteractionResult.SUCCESS_SERVER;
            }
            return InteractionResult.CONSUME;
        }
        return super.mobInteract(player, hand);
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected boolean convertsInWater() {
        return false;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected boolean convertsWhenFreezing() {
        return false;
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean removeWhenFarAway(final double distSqr) {
        return !isConverting() && this.villagerXp == 0;
    }

    public boolean isConverting() {
        return ((Boolean) getEntityData().get(DATA_CONVERTING_ID)).booleanValue();
    }

    private void startConverting(final UUID player, final int time) {
        this.conversionStarter = player;
        this.villagerConversionTime = time;
        getEntityData().set(DATA_CONVERTING_ID, true);
        removeEffect(MobEffects.WEAKNESS);
        addEffect(new MobEffectInstance(MobEffects.STRENGTH, time, Math.min(level().getDifficulty().getId() - 1, 0)));
        level().broadcastEntityEvent(this, (byte) 16);
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 16) {
            if (!isSilent()) {
                level().playLocalSound(getX(), getEyeY(), getZ(), SoundEvents.ZOMBIE_VILLAGER_CURE, getSoundSource(), 1.0f + this.random.nextFloat(), (this.random.nextFloat() * 0.7f) + 0.3f, false);
                return;
            }
            return;
        }
        super.handleEntityEvent(id);
    }

    private void finishConversion(final ServerLevel level) {
        convertTo(EntityTypes.VILLAGER, ConversionParams.single(this, false, false), villager -> {
            for (EquipmentSlot undroppedSlot : dropPreservedEquipment(level, stack -> {
                return !EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE);
            })) {
                SlotAccess offsetSlot = villager.getSlot(undroppedSlot.getIndex() + 300);
                if (offsetSlot != null) {
                    offsetSlot.set(getItemBySlot(undroppedSlot));
                }
            }
            villager.setVillagerDataFinalized(getVillagerDataFinalized());
            villager.setVillagerData(getVillagerData());
            if (this.gossips != null) {
                villager.setGossips(this.gossips);
            }
            if (this.tradeOffers != null) {
                villager.setOffers(this.tradeOffers.copy());
            }
            villager.setVillagerXp(this.villagerXp);
            villager.finalizeSpawn(level, level.getCurrentDifficultyAt(villager.blockPosition()), EntitySpawnReason.CONVERSION, null);
            villager.refreshBrain(level);
            if (this.conversionStarter != null) {
                Player player = level.getPlayerByUUID(this.conversionStarter);
                if (player instanceof ServerPlayer) {
                    ServerPlayer serverPlayer = (ServerPlayer) player;
                    CriteriaTriggers.CURED_ZOMBIE_VILLAGER.trigger(serverPlayer, this, villager);
                    level.onReputationEvent(ReputationEventType.ZOMBIE_VILLAGER_CURED, player, villager);
                }
            }
            villager.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 200, 0));
            if (!isSilent()) {
                level.levelEvent(null, LevelEvent.SOUND_ZOMBIE_CONVERTED, blockPosition(), 0);
            }
        });
    }

    @VisibleForTesting
    public void setVillagerConversionTime(final int conversionTime) {
        this.villagerConversionTime = conversionTime;
    }

    private int getConversionProgress() {
        int amount = 1;
        if (this.random.nextFloat() < 0.01f) {
            int specialBlocksCount = 0;
            BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
            for (int xx = ((int) getX()) - 4; xx < ((int) getX()) + 4 && specialBlocksCount < 14; xx++) {
                for (int yy = ((int) getY()) - 4; yy < ((int) getY()) + 4 && specialBlocksCount < 14; yy++) {
                    for (int zz = ((int) getZ()) - 4; zz < ((int) getZ()) + 4 && specialBlocksCount < 14; zz++) {
                        BlockState state = level().getBlockState(blockPos.set(xx, yy, zz));
                        if (state.is((TagKey) BlockTags.SPEEDS_UP_ZOMBIE_VILLAGER_CURING)) {
                            if (this.random.nextFloat() < 0.3f) {
                                amount++;
                            }
                            specialBlocksCount++;
                        }
                    }
                }
            }
        }
        return amount;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public float getVoicePitch() {
        if (isBaby()) {
            return ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f) + 2.0f;
        }
        return ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f) + 1.0f;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return SoundEvents.ZOMBIE_VILLAGER_AMBIENT;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    public SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.ZOMBIE_VILLAGER_HURT;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    public SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_VILLAGER_DEATH;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    public SoundEvent getStepSound() {
        return SoundEvents.ZOMBIE_VILLAGER_STEP;
    }

    public void setTradeOffers(final MerchantOffers tradeOffers) {
        this.tradeOffers = tradeOffers;
    }

    public void setGossips(final GossipContainer gossips) {
        this.gossips = gossips;
    }

    @Override // net.minecraft.world.entity.npc.villager.VillagerDataHolder
    public void setVillagerData(final VillagerData villagerData) {
        VillagerData currentData = getVillagerData();
        if (!currentData.profession().equals(villagerData.profession())) {
            this.tradeOffers = null;
        }
        this.entityData.set(DATA_VILLAGER_DATA, villagerData);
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

    public int getVillagerXp() {
        return this.villagerXp;
    }

    public void setVillagerXp(final int villagerXp) {
        this.villagerXp = villagerXp;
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
