package net.minecraft.world.entity.monster.zombie;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.SpecialDates;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.ConversionTracker;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreakDoorGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveThroughVillageGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RemoveBlockGoal;
import net.minecraft.world.entity.ai.goal.SpearUseGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/zombie/Zombie.class */
public class Zombie extends Monster {
    public static final int DROWNING_AFFLICTION_TICKS = 600;
    public static final int DROWNING_CONVERSION_TICKS = 300;
    public static final int FREEZING_CONVERSION_TICKS = 300;
    public static final float ZOMBIE_LEADER_CHANCE = 0.05f;
    public static final int REINFORCEMENT_ATTEMPTS = 50;
    public static final int REINFORCEMENT_RANGE_MAX = 40;
    public static final int REINFORCEMENT_RANGE_MIN = 7;
    private static final float BREAK_DOOR_CHANCE = 0.1f;
    private static final boolean DEFAULT_BABY = false;
    private static final boolean DEFAULT_CAN_BREAK_DOORS = false;
    private final BreakDoorGoal breakDoorGoal;
    private boolean canBreakDoors;
    private final ConversionTracker<Zombie> drowningTracker;
    private final ConversionTracker<Zombie> freezingTracker;
    private static final Identifier SPEED_MODIFIER_BABY_ID = Identifier.withDefaultNamespace("baby");
    private static final AttributeModifier SPEED_MODIFIER_BABY = new AttributeModifier(SPEED_MODIFIER_BABY_ID, 0.5d, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    private static final Identifier REINFORCEMENT_CALLER_CHARGE_ID = Identifier.withDefaultNamespace("reinforcement_caller_charge");
    private static final AttributeModifier ZOMBIE_REINFORCEMENT_CALLEE_CHARGE = new AttributeModifier(Identifier.withDefaultNamespace("reinforcement_callee_charge"), -0.05000000074505806d, AttributeModifier.Operation.ADD_VALUE);
    private static final Identifier LEADER_ZOMBIE_BONUS_ID = Identifier.withDefaultNamespace("leader_zombie_bonus");
    private static final Identifier ZOMBIE_RANDOM_SPAWN_BONUS_ID = Identifier.withDefaultNamespace("zombie_random_spawn_bonus");
    private static final EntityDataAccessor<Boolean> DATA_BABY_ID = SynchedEntityData.defineId(Zombie.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_SPECIAL_TYPE_ID = SynchedEntityData.defineId(Zombie.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_DROWNED_CONVERSION_ID = SynchedEntityData.defineId(Zombie.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_FROSTBITE_CONVERSION_ID = SynchedEntityData.defineId(Zombie.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDimensions BABY_DIMENSIONS = EntityDimensions.scalable(0.49f, 0.98f).withEyeHeight(0.775f).withAttachments(EntityAttachments.builder().attach(EntityAttachment.VEHICLE, 0.0f, 0.1875f, 0.0f));
    private static final Predicate<Difficulty> DOOR_BREAKING_PREDICATE = d -> {
        return d == Difficulty.HARD;
    };

    public Zombie(final EntityType<? extends Zombie> type, final Level level) {
        super(type, level);
        this.breakDoorGoal = new BreakDoorGoal(this, DOOR_BREAKING_PREDICATE);
        this.canBreakDoors = false;
        this.drowningTracker = new ConversionTracker<>(this, DATA_DROWNED_CONVERSION_ID, this::convertsToWhenDrowning, this::getConversionSound, () -> {
            return isEyeInFluid(FluidTags.WATER);
        }, "InWaterTime", 600, "DrownedConversionTime", 300, converted, serverLevel -> {
            converted.handleAttributes(serverLevel.getCurrentDifficultyAt(converted.blockPosition()).getSpecialMultiplier(), EntitySpawnReason.CONVERSION);
        });
        this.freezingTracker = new ConversionTracker<>(this, DATA_FROSTBITE_CONVERSION_ID, this::convertsToWhenFreezing, this::getFreezingConversionSound, () -> {
            return this.isInPowderSnow && !isWearingFreezeImmuneWearables();
        }, "FreezingTime", 140, "FrostbiteConversionTime", 300, converted2, serverLevel2 -> {
            converted2.handleAttributes(serverLevel2.getCurrentDifficultyAt(converted2.blockPosition()).getSpecialMultiplier(), EntitySpawnReason.CONVERSION);
        });
    }

    public Zombie(final Level level) {
        this(EntityTypes.ZOMBIE, level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.goalSelector.addGoal(4, new ZombieAttackTurtleEggGoal(this, this, 1.0d, 3));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        addBehaviourGoals();
    }

    protected void addBehaviourGoals() {
        this.goalSelector.addGoal(2, new SpearUseGoal(this, 1.0d, 1.0d, 10.0f, 2.0f));
        this.goalSelector.addGoal(3, new ZombieAttackGoal(this, 1.0d, false));
        this.goalSelector.addGoal(6, new MoveThroughVillageGoal(this, 1.0d, true, 4, this::canBreakDoors));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0d));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]).setAlertOthers(ZombifiedPiglin.class));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, AbstractVillager.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, true));
        this.targetSelector.addGoal(5, new NearestAttackableTargetGoal(this, Turtle.class, 10, true, false, Turtle.BABY_ON_LAND_SELECTOR));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.FOLLOW_RANGE, 35.0d).add(Attributes.MOVEMENT_SPEED, 0.23000000417232513d).add(Attributes.ATTACK_DAMAGE, 3.0d).add(Attributes.ARMOR, 2.0d).add(Attributes.SPAWN_REINFORCEMENTS_CHANCE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_BABY_ID, false);
        entityData.define(DATA_SPECIAL_TYPE_ID, 0);
        entityData.define(DATA_DROWNED_CONVERSION_ID, false);
        entityData.define(DATA_FROSTBITE_CONVERSION_ID, false);
    }

    public boolean isUnderWaterConverting() {
        return this.drowningTracker.isConverting();
    }

    public boolean isFreezingConverting() {
        return this.freezingTracker.isConverting();
    }

    public boolean canBreakDoors() {
        return this.canBreakDoors;
    }

    public void setCanBreakDoors(final boolean canBreakDoors) {
        if (this.navigation.canNavigateGround()) {
            if (this.canBreakDoors != canBreakDoors) {
                this.canBreakDoors = canBreakDoors;
                this.navigation.setCanOpenDoors(canBreakDoors);
                if (canBreakDoors) {
                    this.goalSelector.addGoal(1, this.breakDoorGoal);
                } else {
                    this.goalSelector.removeGoal(this.breakDoorGoal);
                }
            }
        } else if (this.canBreakDoors) {
            this.goalSelector.removeGoal(this.breakDoorGoal);
            this.canBreakDoors = false;
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean isBaby() {
        return ((Boolean) getEntityData().get(DATA_BABY_ID)).booleanValue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public int getBaseExperienceReward(final ServerLevel level) {
        if (isBaby()) {
            this.xpReward = (int) (this.xpReward * 2.5d);
        }
        return super.getBaseExperienceReward(level);
    }

    @Override // net.minecraft.world.entity.Mob
    public void setBaby(final boolean baby) {
        getEntityData().set(DATA_BABY_ID, Boolean.valueOf(baby));
        if (level() != null && !level().isClientSide()) {
            AttributeInstance speed = getAttribute(Attributes.MOVEMENT_SPEED);
            speed.removeModifier(SPEED_MODIFIER_BABY_ID);
            if (baby) {
                speed.addTransientModifier(SPEED_MODIFIER_BABY);
            }
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        if (DATA_BABY_ID.equals(accessor)) {
            refreshDimensions();
        }
        super.onSyncedDataUpdated(accessor);
    }

    protected boolean convertsInWater() {
        return true;
    }

    protected boolean convertsWhenFreezing() {
        return true;
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (convertsInWater()) {
            this.drowningTracker.tick();
        }
        if (convertsWhenFreezing()) {
            this.freezingTracker.tick();
        }
    }

    @VisibleForTesting
    public boolean convertVillagerToZombieVillager(final ServerLevel level, final Villager villager) {
        ZombieVillager zombieVillager = (ZombieVillager) villager.convertTo(EntityTypes.ZOMBIE_VILLAGER, ConversionParams.single(villager, true, true), zombie -> {
            zombie.setVillagerDataFinalized(villager.getVillagerDataFinalized());
            zombie.finalizeSpawn(level, level.getCurrentDifficultyAt(zombie.blockPosition()), EntitySpawnReason.CONVERSION, new ZombieGroupData(false, true));
            zombie.setVillagerData(villager.getVillagerData());
            zombie.setGossips(villager.getGossips().copy());
            zombie.setTradeOffers(villager.getOffers().copy());
            zombie.setVillagerXp(villager.getVillagerXp());
            if (!isSilent()) {
                level.levelEvent(null, LevelEvent.SOUND_ZOMBIE_INFECTED, blockPosition(), 0);
            }
        });
        return zombieVillager != null;
    }

    protected boolean isSunSensitive() {
        return true;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        if (!super.hurtServer(level, source, damage)) {
            return false;
        }
        LivingEntity target = getTarget();
        if (target == null && (source.getEntity() instanceof LivingEntity)) {
            target = (LivingEntity) source.getEntity();
        }
        if (target != null && level.getDifficulty() == Difficulty.HARD && this.random.nextFloat() < getAttributeValue(Attributes.SPAWN_REINFORCEMENTS_CHANCE) && level.isSpawningMonsters()) {
            int x = Mth.floor(getX());
            int y = Mth.floor(getY());
            int z = Mth.floor(getZ());
            EntityType<? extends Zombie> type = getType();
            Zombie reinforcement = type.create(level, EntitySpawnReason.REINFORCEMENT);
            if (reinforcement == null) {
                return true;
            }
            for (int i = 0; i < 50; i++) {
                int xt = x + (Mth.nextInt(this.random, 7, 40) * Mth.nextInt(this.random, -1, 1));
                int yt = y + (Mth.nextInt(this.random, 7, 40) * Mth.nextInt(this.random, -1, 1));
                int zt = z + (Mth.nextInt(this.random, 7, 40) * Mth.nextInt(this.random, -1, 1));
                BlockPos spawnPos = new BlockPos(xt, yt, zt);
                if (SpawnPlacements.isSpawnPositionOk(type, level, spawnPos) && SpawnPlacements.checkSpawnRules(type, level, EntitySpawnReason.REINFORCEMENT, spawnPos, level.getRandom())) {
                    reinforcement.setPos(xt, yt, zt);
                    if (!level.hasNearbyAlivePlayer(xt, yt, zt, 7.0d) && level.isUnobstructed(reinforcement) && level.noCollision(reinforcement) && (reinforcement.canSpawnInLiquids() || !level.containsAnyLiquid(reinforcement.getBoundingBox()))) {
                        reinforcement.setTarget(target);
                        reinforcement.finalizeSpawn(level, level.getCurrentDifficultyAt(reinforcement.blockPosition()), EntitySpawnReason.REINFORCEMENT, null);
                        level.addFreshEntityWithPassengers(reinforcement);
                        AttributeInstance attribute = getAttribute(Attributes.SPAWN_REINFORCEMENTS_CHANCE);
                        AttributeModifier modifier = attribute.getModifier(REINFORCEMENT_CALLER_CHARGE_ID);
                        double existingAmount = modifier != null ? modifier.amount() : RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
                        attribute.removeModifier(REINFORCEMENT_CALLER_CHARGE_ID);
                        attribute.addPermanentModifier(new AttributeModifier(REINFORCEMENT_CALLER_CHARGE_ID, existingAmount - 0.05d, AttributeModifier.Operation.ADD_VALUE));
                        reinforcement.getAttribute(Attributes.SPAWN_REINFORCEMENTS_CHANCE).addPermanentModifier(ZOMBIE_REINFORCEMENT_CALLEE_CHARGE);
                        return true;
                    }
                }
            }
            return true;
        }
        return true;
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean doHurtTarget(final ServerLevel level, final Entity target) {
        boolean result = super.doHurtTarget(level, target);
        if (result) {
            float difficulty = level.getCurrentDifficultyAt(blockPosition()).getEffectiveDifficulty();
            if (getMainHandItem().isEmpty() && isOnFire() && this.random.nextFloat() < difficulty * 0.3f) {
                target.igniteForSeconds(2 * ((int) difficulty));
            }
        }
        return result;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return SoundEvents.ZOMBIE_AMBIENT;
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.ZOMBIE_HURT;
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_DEATH;
    }

    protected SoundEvent getStepSound() {
        return SoundEvents.ZOMBIE_STEP;
    }

    protected int getConversionSound() {
        return LevelEvent.SOUND_ZOMBIE_TO_DROWNED;
    }

    protected EntityType<? extends Zombie> convertsToWhenDrowning() {
        return EntityTypes.DROWNED;
    }

    protected EntityType<? extends Zombie> convertsToWhenFreezing() {
        return EntityTypes.FROSTBITE;
    }

    protected int getFreezingConversionSound() {
        return LevelEvent.SOUND_ZOMBIE_TO_FROSTBITE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
        playSound(getStepSound(), 0.15f, 1.0f);
    }

    @Override // net.minecraft.world.entity.Entity
    public EntityType<? extends Zombie> getType() {
        return super.getType();
    }

    protected boolean canSpawnInLiquids() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void populateDefaultEquipmentSlots(final RandomSource random, final DifficultyInstance difficulty) {
        super.populateDefaultEquipmentSlots(random, difficulty);
        if (random.nextFloat() < (level().getDifficulty() == Difficulty.HARD ? 0.05f : 0.01f)) {
            int rand = random.nextInt(6);
            if (rand == 0) {
                setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
            } else if (rand == 1) {
                setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SPEAR));
            } else {
                setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SHOVEL));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("IsBaby", isBaby());
        output.putBoolean("CanBreakDoors", canBreakDoors());
        if (convertsInWater()) {
            this.drowningTracker.addAdditionalSaveData(output);
        }
        if (convertsWhenFreezing()) {
            this.freezingTracker.addAdditionalSaveData(output);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setBaby(input.getBooleanOr("IsBaby", false));
        setCanBreakDoors(input.getBooleanOr("CanBreakDoors", false));
        if (convertsInWater()) {
            this.drowningTracker.readAdditionalSaveData(input);
        }
        if (convertsWhenFreezing()) {
            this.freezingTracker.readAdditionalSaveData(input);
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean killedEntity(final ServerLevel level, final LivingEntity entity, final DamageSource source) {
        boolean perished = super.killedEntity(level, entity, source);
        if ((level.getDifficulty() == Difficulty.NORMAL || level.getDifficulty() == Difficulty.HARD) && (entity instanceof Villager)) {
            Villager villager = (Villager) entity;
            if (level.getDifficulty() != Difficulty.HARD && this.random.nextBoolean()) {
                return perished;
            }
            if (convertVillagerToZombieVillager(level, villager)) {
                perished = false;
            }
        }
        return perished;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean canHoldItem(final ItemStack itemStack) {
        if (itemStack.is((TagKey) ItemTags.EGGS) && isBaby() && isPassenger()) {
            return false;
        }
        return super.canHoldItem(itemStack);
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean wantsToPickUp(final ServerLevel level, final ItemStack itemStack) {
        if (itemStack.is((ItemStack) Items.GLOW_INK_SAC)) {
            return false;
        }
        return super.wantsToPickUp(level, itemStack);
    }

    @Override // net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        Chicken chicken;
        RandomSource random = level.getRandom();
        SpawnGroupData groupData2 = super.finalizeSpawn(level, difficulty, spawnReason, groupData);
        float difficultyModifier = difficulty.getSpecialMultiplier();
        if (spawnReason != EntitySpawnReason.CONVERSION) {
            setCanPickUpLoot(random.nextFloat() < 0.55f * difficultyModifier);
        }
        SpawnGroupData groupData3 = groupData2;
        if (groupData2 == null) {
            groupData3 = new ZombieGroupData(getSpawnAsBabyOdds(random), true);
        }
        if (groupData3 instanceof ZombieGroupData) {
            ZombieGroupData zombieData = (ZombieGroupData) groupData3;
            if (zombieData.isBaby) {
                setBaby(true);
                if (zombieData.canSpawnJockey) {
                    if (random.nextFloat() < 0.05d) {
                        List<Chicken> chickens = level.getEntitiesOfClass(Chicken.class, getBoundingBox().inflate(5.0d, 3.0d, 5.0d), EntitySelector.ENTITY_NOT_BEING_RIDDEN);
                        if (!chickens.isEmpty()) {
                            Chicken chicken2 = chickens.get(0);
                            chicken2.setChickenJockey(true);
                            startRiding(chicken2, false, false);
                        }
                    } else if (random.nextFloat() < 0.05d && (chicken = EntityTypes.CHICKEN.create(level(), EntitySpawnReason.JOCKEY)) != null) {
                        chicken.snapTo(getX(), getY(), getZ(), getYRot(), 0.0f);
                        chicken.finalizeSpawn(level, difficulty, EntitySpawnReason.JOCKEY, null);
                        chicken.setChickenJockey(true);
                        startRiding(chicken, false, false);
                        level.addFreshEntity(chicken);
                    }
                }
            }
            setCanBreakDoors(random.nextFloat() < difficultyModifier * 0.1f);
            if (spawnReason != EntitySpawnReason.CONVERSION) {
                populateDefaultEquipmentSlots(random, difficulty);
                populateDefaultEquipmentEnchantments(level, random, difficulty);
            }
        }
        if (getItemBySlot(EquipmentSlot.HEAD).isEmpty() && SpecialDates.isHalloween() && random.nextFloat() < 0.25f) {
            setItemSlot(EquipmentSlot.HEAD, new ItemStack(random.nextFloat() < 0.1f ? Blocks.JACK_O_LANTERN : Blocks.CARVED_PUMPKIN));
            setDropChance(EquipmentSlot.HEAD, 0.0f);
        }
        handleAttributes(difficultyModifier, spawnReason);
        return groupData3;
    }

    @Override // net.minecraft.world.entity.Mob
    protected void onOffspringSpawnedFromEgg(final Player spawner, final Mob offspring) {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            float difficultyModifier = serverLevel.getCurrentDifficultyAt(offspring.blockPosition()).getSpecialMultiplier();
            offspring.setCanPickUpLoot(this.random.nextFloat() < 0.55f * difficultyModifier);
        }
    }

    @VisibleForTesting
    public void setInWaterTime(final int inWaterTime) {
        this.drowningTracker.setAfflictionTime(inWaterTime);
    }

    @VisibleForTesting
    public void setConversionTime(final int conversionTime) {
        this.drowningTracker.setConversionTime(conversionTime);
    }

    public static boolean getSpawnAsBabyOdds(final RandomSource random) {
        return random.nextFloat() < 0.05f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void handleAttributes(final float difficultyModifier, final EntitySpawnReason spawnReason) {
        randomizeReinforcementsChance();
        getAttribute(Attributes.KNOCKBACK_RESISTANCE).addOrReplacePermanentModifier(new AttributeModifier(RANDOM_SPAWN_BONUS_ID, this.random.nextDouble() * 0.05000000074505806d, AttributeModifier.Operation.ADD_VALUE));
        double followRangeModifier = this.random.nextDouble() * 1.5d * difficultyModifier;
        if (followRangeModifier > 1.0d) {
            getAttribute(Attributes.FOLLOW_RANGE).addOrReplacePermanentModifier(new AttributeModifier(ZOMBIE_RANDOM_SPAWN_BONUS_ID, followRangeModifier, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
        if (this.random.nextFloat() < difficultyModifier * 0.05f) {
            getAttribute(Attributes.SPAWN_REINFORCEMENTS_CHANCE).addOrReplacePermanentModifier(new AttributeModifier(LEADER_ZOMBIE_BONUS_ID, (this.random.nextDouble() * 0.25d) + 0.5d, AttributeModifier.Operation.ADD_VALUE));
            getAttribute(Attributes.MAX_HEALTH).addOrReplacePermanentModifier(new AttributeModifier(LEADER_ZOMBIE_BONUS_ID, (this.random.nextDouble() * 3.0d) + 1.0d, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            if (spawnReason != EntitySpawnReason.CONVERSION && spawnReason != EntitySpawnReason.LOAD && spawnReason != EntitySpawnReason.DIMENSION_TRAVEL) {
                setHealth(getMaxHealth());
            }
            setCanBreakDoors(true);
        }
    }

    protected void randomizeReinforcementsChance() {
        getAttribute(Attributes.SPAWN_REINFORCEMENTS_CHANCE).setBaseValue(this.random.nextDouble() * 0.10000000149011612d);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/zombie/Zombie$ZombieGroupData.class */
    public static class ZombieGroupData implements SpawnGroupData {
        public final boolean isBaby;
        public final boolean canSpawnJockey;

        public ZombieGroupData(final boolean baby, final boolean canSpawnJockey) {
            this.isBaby = baby;
            this.canSpawnJockey = canSpawnJockey;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/zombie/Zombie$ZombieAttackTurtleEggGoal.class */
    private class ZombieAttackTurtleEggGoal extends RemoveBlockGoal {
        final /* synthetic */ Zombie this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ZombieAttackTurtleEggGoal(final Zombie this$0, final PathfinderMob mob, final double speedModifier, final int verticalSearchRange) {
            super(Blocks.TURTLE_EGG, mob, speedModifier, verticalSearchRange);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.RemoveBlockGoal
        public void playDestroyProgressSound(final LevelAccessor level, final BlockPos pos) {
            if (!this.this$0.isSilent()) {
                level.playSound((Entity) null, pos, SoundEvents.ZOMBIE_DESTROY_EGG, SoundSource.HOSTILE, 0.5f, 0.9f + (this.this$0.random.nextFloat() * 0.2f));
            }
        }

        @Override // net.minecraft.world.entity.ai.goal.RemoveBlockGoal
        public void playBreakSound(final Level level, final BlockPos pos) {
            if (!this.this$0.isSilent()) {
                level.playSound((Entity) null, pos, SoundEvents.TURTLE_EGG_BREAK, SoundSource.BLOCKS, 0.7f, 0.9f + (level.getRandom().nextFloat() * 0.2f));
            }
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal
        public double acceptedDistance() {
            return 1.14d;
        }
    }
}
