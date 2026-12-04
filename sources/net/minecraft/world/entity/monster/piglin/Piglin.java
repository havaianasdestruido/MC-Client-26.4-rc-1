package net.minecraft.world.entity.monster.piglin;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/piglin/Piglin.class */
public class Piglin extends AbstractPiglin implements CrossbowAttackMob, InventoryCarrier {
    private static final int MAX_HEALTH = 16;
    private static final float MOVEMENT_SPEED_WHEN_FIGHTING = 0.35f;
    private static final int ATTACK_DAMAGE = 5;
    private static final float CHANCE_OF_WEARING_EACH_ARMOUR_ITEM = 0.1f;
    private static final int MAX_PASSENGERS_ON_ONE_HOGLIN = 3;
    private static final float PROBABILITY_OF_SPAWNING_AS_BABY = 0.2f;
    private static final double PROBABILITY_OF_SPAWNING_WITH_CROSSBOW_INSTEAD_OF_SWORD = 0.5d;
    private static final boolean DEFAULT_IS_BABY = false;
    private static final boolean DEFAULT_CANNOT_HUNT = false;
    private static final int INVENTORY_SLOT_OFFSET = 300;
    private static final int INVENTORY_SIZE = 8;
    private final SimpleContainer inventory;
    private boolean cannotHunt;
    private static final EntityDataAccessor<Boolean> DATA_BABY_ID = SynchedEntityData.defineId(Piglin.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_IS_CHARGING_CROSSBOW = SynchedEntityData.defineId(Piglin.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_IS_DANCING = SynchedEntityData.defineId(Piglin.class, EntityDataSerializers.BOOLEAN);
    private static final Identifier SPEED_MODIFIER_BABY_ID = Identifier.withDefaultNamespace("baby");
    private static final AttributeModifier SPEED_MODIFIER_BABY = new AttributeModifier(SPEED_MODIFIER_BABY_ID, 0.20000000298023224d, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    private static final EntityDimensions BABY_DIMENSIONS = EntityDimensions.scalable(0.49f, 0.98f).withEyeHeight(0.78f).withAttachments(EntityAttachments.builder().attach(EntityAttachment.VEHICLE, 0.0f, 0.1875f, 0.0f));
    private static final Brain.Provider<Piglin> BRAIN_PROVIDER = Brain.provider(List.of(MemoryModuleType.UNIVERSAL_ANGER, MemoryModuleType.ATE_RECENTLY, MemoryModuleType.SPEAR_FLEEING_TIME, MemoryModuleType.SPEAR_FLEEING_POSITION, MemoryModuleType.SPEAR_CHARGE_POSITION, MemoryModuleType.SPEAR_ENGAGE_TIME), List.of(SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_PLAYERS, SensorType.NEAREST_ITEMS, SensorType.HURT_BY, SensorType.PIGLIN_SPECIFIC_SENSOR), PiglinAi::getActivities);

    public Piglin(final EntityType<? extends AbstractPiglin> type, final Level level) {
        super(type, level);
        this.inventory = new SimpleContainer(8);
        this.cannotHunt = false;
        this.xpReward = 5;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.piglin.AbstractPiglin, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("IsBaby", isBaby());
        output.putBoolean("CannotHunt", this.cannotHunt);
        writeInventoryToTag(output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.piglin.AbstractPiglin, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setBaby(input.getBooleanOr("IsBaby", false));
        setCannotHunt(input.getBooleanOr("CannotHunt", false));
        readInventoryFromTag(input);
    }

    @Override // net.minecraft.world.entity.npc.InventoryCarrier
    @VisibleForDebug
    public SimpleContainer getInventory() {
        return this.inventory;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void dropCustomDeathLoot(final ServerLevel level, final DamageSource source, final boolean killedByPlayer) {
        super.dropCustomDeathLoot(level, source, killedByPlayer);
        this.inventory.removeAllItems().forEach(itemStack -> {
            spawnAtLocation(level, itemStack);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ItemStack addToInventory(final ItemStack itemStack) {
        return this.inventory.addItem(itemStack);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean canAddToInventory(final ItemStack itemStack) {
        return this.inventory.canAddItem(itemStack);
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
    @Override // net.minecraft.world.entity.monster.piglin.AbstractPiglin, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_BABY_ID, false);
        entityData.define(DATA_IS_CHARGING_CROSSBOW, false);
        entityData.define(DATA_IS_DANCING, false);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (DATA_BABY_ID.equals(accessor)) {
            refreshDimensions();
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 16.0d).add(Attributes.MOVEMENT_SPEED, 0.3499999940395355d).add(Attributes.ATTACK_DAMAGE, 5.0d);
    }

    public static boolean checkPiglinSpawnRules(final EntityType<Piglin> type, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return !level.getBlockState(pos.below()).is((BlockState) Blocks.NETHER_WART_BLOCK);
    }

    @Override // net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        RandomSource random = level.getRandom();
        if (spawnReason != EntitySpawnReason.STRUCTURE) {
            if (random.nextFloat() < 0.2f) {
                setBaby(true);
            } else if (isAdult()) {
                setItemSlot(EquipmentSlot.MAINHAND, createSpawnWeapon());
            }
        }
        PiglinAi.initMemories(this, level.getRandom());
        populateDefaultEquipmentSlots(random, difficulty);
        populateDefaultEquipmentEnchantments(level, random, difficulty);
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void populateDefaultEquipmentSlots(final RandomSource random, final DifficultyInstance difficulty) {
        if (isAdult()) {
            maybeWearArmor(EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET), random);
            maybeWearArmor(EquipmentSlot.CHEST, new ItemStack(Items.GOLDEN_CHESTPLATE), random);
            maybeWearArmor(EquipmentSlot.LEGS, new ItemStack(Items.GOLDEN_LEGGINGS), random);
            maybeWearArmor(EquipmentSlot.FEET, new ItemStack(Items.GOLDEN_BOOTS), random);
        }
    }

    private void maybeWearArmor(final EquipmentSlot slot, final ItemStack itemStack, final RandomSource random) {
        if (random.nextFloat() < 0.1f) {
            setItemSlot(slot, itemStack);
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected Brain<Piglin> makeBrain(final Brain.Packed packedBrain) {
        return BRAIN_PROVIDER.makeBrain(this, packedBrain);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public Brain<Piglin> getBrain() {
        return super.getBrain();
    }

    @Override // net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        InteractionResult interactionResult = super.mobInteract(player, hand);
        if (interactionResult.consumesAction()) {
            return interactionResult;
        }
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            return PiglinAi.mobInteract(level2, this, player, hand);
        }
        boolean canAdmire = PiglinAi.canAdmire(this, player.getItemInHand(hand)) && getArmPose() != PiglinArmPose.ADMIRING_ITEM;
        return canAdmire ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    @Override // net.minecraft.world.entity.Mob
    public void setBaby(final boolean baby) {
        getEntityData().set(DATA_BABY_ID, Boolean.valueOf(baby));
        if (!level().isClientSide()) {
            AttributeInstance speed = getAttribute(Attributes.MOVEMENT_SPEED);
            speed.removeModifier(SPEED_MODIFIER_BABY.id());
            if (baby) {
                speed.addTransientModifier(SPEED_MODIFIER_BABY);
            }
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean isBaby() {
        return ((Boolean) getEntityData().get(DATA_BABY_ID)).booleanValue();
    }

    private void setCannotHunt(final boolean cannotHunt) {
        this.cannotHunt = cannotHunt;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.piglin.AbstractPiglin
    public boolean canHunt() {
        return !this.cannotHunt;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.piglin.AbstractPiglin, net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("piglinBrain");
        getBrain().tick(level, this);
        profiler.pop();
        PiglinAi.updateActivity(this);
        super.customServerAiStep(level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public int getBaseExperienceReward(final ServerLevel level) {
        return this.xpReward;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.piglin.AbstractPiglin
    public void finishConversion(final ServerLevel level) {
        PiglinAi.cancelAdmiring(level, this);
        this.inventory.removeAllItems().forEach(itemStack -> {
            spawnAtLocation(level, itemStack);
        });
        super.finishConversion(level);
    }

    private ItemStack createSpawnWeapon() {
        if (this.random.nextFloat() < 0.5d) {
            return new ItemStack(Items.CROSSBOW);
        }
        return new ItemStack(this.random.nextInt(10) == 0 ? Items.GOLDEN_SPEAR : Items.GOLDEN_SWORD);
    }

    @Override // net.minecraft.world.entity.Mob
    public TagKey<Item> getPreferredWeaponType() {
        if (isBaby()) {
            return null;
        }
        return ItemTags.PIGLIN_PREFERRED_WEAPONS;
    }

    private boolean isChargingCrossbow() {
        return ((Boolean) this.entityData.get(DATA_IS_CHARGING_CROSSBOW)).booleanValue();
    }

    @Override // net.minecraft.world.entity.monster.CrossbowAttackMob
    public void setChargingCrossbow(final boolean isCharging) {
        this.entityData.set(DATA_IS_CHARGING_CROSSBOW, Boolean.valueOf(isCharging));
    }

    @Override // net.minecraft.world.entity.monster.CrossbowAttackMob
    public void onCrossbowAttackPerformed() {
        this.noActionTime = 0;
    }

    @Override // net.minecraft.world.entity.monster.piglin.AbstractPiglin
    public PiglinArmPose getArmPose() {
        if (isDancing()) {
            return PiglinArmPose.DANCING;
        }
        if (PiglinAi.isLovedItem(getOffhandItem())) {
            return PiglinArmPose.ADMIRING_ITEM;
        }
        if (isAggressive() && isHoldingMeleeWeapon()) {
            return PiglinArmPose.ATTACKING_WITH_MELEE_WEAPON;
        }
        if (isChargingCrossbow()) {
            return PiglinArmPose.CROSSBOW_CHARGE;
        }
        if (isHolding(Items.CROSSBOW) && CrossbowItem.isCharged(getWeaponItem())) {
            return PiglinArmPose.CROSSBOW_HOLD;
        }
        return PiglinArmPose.DEFAULT;
    }

    public boolean isDancing() {
        return ((Boolean) this.entityData.get(DATA_IS_DANCING)).booleanValue();
    }

    public void setDancing(final boolean dancing) {
        this.entityData.set(DATA_IS_DANCING, Boolean.valueOf(dancing));
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        boolean wasHurt = super.hurtServer(level, source, damage);
        if (wasHurt) {
            Entity entity = source.getEntity();
            if (entity instanceof LivingEntity) {
                LivingEntity sourceEntity = (LivingEntity) entity;
                PiglinAi.wasHurtBy(level, this, sourceEntity);
            }
        }
        return wasHurt;
    }

    @Override // net.minecraft.world.entity.monster.RangedAttackMob
    public void performRangedAttack(final LivingEntity target, final float power) {
        performCrossbowAttack(this, 1.6f);
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean canUseNonMeleeWeapon(final ItemStack item) {
        return item.getItem() == Items.CROSSBOW || item.has(DataComponents.KINETIC_WEAPON);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void holdInMainHand(final ItemStack itemStack) {
        setItemSlotAndDropWhenKilled(EquipmentSlot.MAINHAND, itemStack);
        setPersistenceRequired();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void holdInOffHand(final ItemStack itemStack) {
        setItemSlotAndDropWhenKilled(EquipmentSlot.OFFHAND, itemStack);
        if (!itemStack.is((ItemStack) PiglinAi.BARTERING_ITEM)) {
            setPersistenceRequired();
        }
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean wantsToPickUp(final ServerLevel level, final ItemStack itemStack) {
        return ((Boolean) level.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue() && canPickUpLoot() && PiglinAi.wantsToPickup(this, itemStack);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean canReplaceCurrentItem(final ItemStack newItemStack) {
        EquipmentSlot slot = getEquipmentSlotForItem(newItemStack);
        ItemStack currentItemStackInCorrespondingSlot = getItemBySlot(slot);
        return canReplaceCurrentItem(newItemStack, currentItemStackInCorrespondingSlot, slot);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public boolean canReplaceCurrentItem(final ItemStack newItemStack, final ItemStack currentItemStack, final EquipmentSlot slot) {
        if (EnchantmentHelper.has(currentItemStack, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) {
            return false;
        }
        TagKey<Item> preferredWeaponType = getPreferredWeaponType();
        boolean newItemWanted = PiglinAi.isLovedItem(newItemStack) || (preferredWeaponType != null && newItemStack.is((TagKey) preferredWeaponType));
        boolean currentItemWanted = PiglinAi.isLovedItem(currentItemStack) || (preferredWeaponType != null && currentItemStack.is((TagKey) preferredWeaponType));
        if (newItemWanted && !currentItemWanted) {
            return true;
        }
        if (!newItemWanted && currentItemWanted) {
            return false;
        }
        return super.canReplaceCurrentItem(newItemStack, currentItemStack, slot);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void pickUpItem(final ServerLevel level, final ItemEntity entity) {
        onItemPickup(entity);
        PiglinAi.pickUpItem(level, this, entity);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Entity
    public boolean startRiding(Entity entityToRide, final boolean force, final boolean sendEventAndTriggers) {
        if (isBaby() && entityToRide.is((Entity) EntityTypes.HOGLIN)) {
            entityToRide = getTopPassenger(entityToRide, 3);
        }
        return super.startRiding(entityToRide, force, sendEventAndTriggers);
    }

    private Entity getTopPassenger(final Entity vehicle, final int counter) {
        List<Entity> passengers = vehicle.getPassengers();
        if (counter == 1 || passengers.isEmpty()) {
            return vehicle;
        }
        return getTopPassenger((Entity) passengers.getFirst(), counter - 1);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        if (level().isClientSide()) {
            return null;
        }
        return PiglinAi.getSoundForCurrentActivity(this).orElse(null);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    public SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.PIGLIN_HURT;
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.PIGLIN_DEATH;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
        playSound(SoundEvents.PIGLIN_STEP, 0.15f, 1.0f);
    }

    @Override // net.minecraft.world.entity.monster.piglin.AbstractPiglin
    protected void playConvertedSound() {
        makeSound(SoundEvents.PIGLIN_CONVERTED_TO_ZOMBIFIED);
    }
}
