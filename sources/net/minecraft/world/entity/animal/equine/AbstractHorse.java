package net.minecraft.world.entity.animal.equine;

import com.google.common.collect.UnmodifiableIterator;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Objects;
import java.util.Optional;
import java.util.function.DoubleSupplier;
import java.util.function.IntUnaryOperator;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockSoundSetTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.OfferFlowerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStandGoal;
import net.minecraft.world.entity.ai.goal.RunAroundLikeCrazyGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.inventory.AbstractMountInventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/equine/AbstractHorse.class */
public abstract class AbstractHorse extends Animal implements PlayerRideableJumping, HasCustomInventoryScreen, OwnableEntity, Saddleable {
    public static final int CHEST_SLOT_OFFSET = 499;
    public static final int INVENTORY_SLOT_OFFSET = 500;
    public static final double BREEDING_CROSS_FACTOR = 0.15d;
    private static final float BACKWARDS_MOVE_SPEED_FACTOR = 0.25f;
    private static final float SIDEWAYS_MOVE_SPEED_FACTOR = 0.5f;
    private static final int FLAG_TAME = 2;
    private static final int FLAG_BRED = 8;
    private static final int FLAG_EATING = 16;
    private static final int FLAG_STANDING = 32;
    private static final int FLAG_OPEN_MOUTH = 64;
    protected static final float BABY_SCALE = 0.7f;
    public static final int INVENTORY_ROWS = 3;
    private static final int DEFAULT_TEMPER = 0;
    private static final boolean DEFAULT_EATING_HAYSTACK = false;
    private static final boolean DEFAULT_BRED = false;
    private static final boolean DEFAULT_TAME = false;
    private int eatingCounter;
    private int mouthCounter;
    private int standCounter;
    public int tailCounter;
    protected SimpleContainer inventory;
    protected int temper;
    protected float playerJumpPendingScale;
    protected boolean allowStandSliding;
    private float eatAnim;
    private float eatAnimO;
    private float standAnim;
    private float standAnimO;
    private float mouthAnim;
    private float mouthAnimO;
    protected boolean canGallop;
    protected int gallopSoundCounter;
    private EntityReference<LivingEntity> owner;
    private static final float MIN_MOVEMENT_SPEED = (float) generateSpeed(() -> {
        return RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
    });
    private static final float MAX_MOVEMENT_SPEED = (float) generateSpeed(() -> {
        return 1.0d;
    });
    private static final float MIN_JUMP_STRENGTH = (float) generateJumpStrength(() -> {
        return RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
    });
    private static final float MAX_JUMP_STRENGTH = (float) generateJumpStrength(() -> {
        return 1.0d;
    });
    private static final float MIN_HEALTH = generateMaxHealth(i -> {
        return 0;
    });
    private static final float MAX_HEALTH = generateMaxHealth(i -> {
        return i - 1;
    });
    private static final TargetingConditions.Selector PARENT_HORSE_SELECTOR = target, level -> {
        if (target instanceof AbstractHorse) {
            AbstractHorse horse = (AbstractHorse) target;
            if (horse.isBred()) {
                return true;
            }
        }
        return false;
    };
    private static final TargetingConditions MOMMY_TARGETING = TargetingConditions.forNonCombat().range(16.0d).ignoreLineOfSight().selector(PARENT_HORSE_SELECTOR);
    private static final EntityDataAccessor<Byte> DATA_ID_FLAGS = SynchedEntityData.defineId(AbstractHorse.class, EntityDataSerializers.BYTE);

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractHorse(final EntityType<? extends AbstractHorse> type, final Level level) {
        super(type, level);
        this.temper = 0;
        this.canGallop = true;
        createInventory();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.goalSelector.addGoal(1, new RunAroundLikeCrazyGoal(this, 1.2d));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0d, AbstractHorse.class));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.0d));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7d));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        if (canPerformRearing()) {
            this.goalSelector.addGoal(9, new RandomStandGoal(this));
        }
        addBehaviourGoals();
    }

    protected void addBehaviourGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MountPanicGoal(this, 1.2d));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.25d, i -> {
            return i.is((TagKey) ItemTags.HORSE_TEMPT_ITEMS);
        }, false));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_ID_FLAGS, (byte) 0);
    }

    protected boolean getFlag(final int flag) {
        return (((Byte) this.entityData.get(DATA_ID_FLAGS)).byteValue() & flag) != 0;
    }

    protected void setFlag(final int flag, final boolean value) {
        byte current = ((Byte) this.entityData.get(DATA_ID_FLAGS)).byteValue();
        if (value) {
            this.entityData.set(DATA_ID_FLAGS, Byte.valueOf((byte) (current | flag)));
        } else {
            this.entityData.set(DATA_ID_FLAGS, Byte.valueOf((byte) (current & (flag ^ (-1)))));
        }
    }

    public boolean isTamed() {
        return getFlag(2);
    }

    @Override // net.minecraft.world.entity.OwnableEntity
    public EntityReference<LivingEntity> getOwnerReference() {
        return this.owner;
    }

    public void setOwner(final LivingEntity owner) {
        this.owner = EntityReference.of(owner);
    }

    public void setTamed(final boolean flag) {
        setFlag(2, flag);
    }

    public void onElasticLeashPull() {
        super.onElasticLeashPull();
        if (isEating()) {
            setEating(false);
        }
    }

    @Override // net.minecraft.world.entity.Leashable
    public boolean supportQuadLeash() {
        return true;
    }

    public Vec3[] getQuadLeashOffsets() {
        return Leashable.createQuadLeashOffsets(this, 0.04d, 0.52d, 0.23d, 0.87d);
    }

    public boolean isEating() {
        return getFlag(16);
    }

    public boolean isStanding() {
        return getFlag(32);
    }

    public boolean isBred() {
        return getFlag(8);
    }

    public void setBred(final boolean flag) {
        setFlag(8, flag);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean canUseSlot(final EquipmentSlot slot) {
        if (slot == EquipmentSlot.SADDLE) {
            return isAlive() && !isBaby() && isTamed();
        }
        return super.canUseSlot(slot);
    }

    public void equipBodyArmor(final Player player, final ItemStack itemStack) {
        if (isEquippableInSlot(itemStack, EquipmentSlot.BODY)) {
            setItemSlotAndDropWhenKilled(EquipmentSlot.BODY, itemStack.consumeAndReturn(1, player));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean canDispenserEquipIntoSlot(final EquipmentSlot slot) {
        return ((slot == EquipmentSlot.BODY || slot == EquipmentSlot.SADDLE) && isTamed()) || super.canDispenserEquipIntoSlot(slot);
    }

    public int getTemper() {
        return this.temper;
    }

    public void setTemper(final int temper) {
        this.temper = temper;
    }

    public int modifyTemper(final int amount) {
        int temper = Math.clamp(getTemper() + amount, 0, getMaxTemper());
        setTemper(temper);
        return temper;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean isPushable() {
        return !isVehicle();
    }

    private void eating() {
        SoundEvent eatingSound;
        openMouth();
        if (!isSilent() && (eatingSound = getEatingSound()) != null) {
            level().playSound((Entity) null, getX(), getY(), getZ(), eatingSound, getSoundSource(), 1.0f, 1.0f + ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f));
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean causeFallDamage(final double fallDistance, final float damageModifier, final DamageSource damageSource) {
        if (fallDistance > 1.0d) {
            playSound(isBaby() ? SoundEvents.HORSE_LAND_BABY : SoundEvents.HORSE_LAND, 0.4f, 1.0f);
        }
        int dmg = calculateFallDamage(fallDistance, damageModifier);
        if (dmg <= 0) {
            return false;
        }
        hurt(damageSource, dmg);
        propagateFallToPassengers(fallDistance, damageModifier, damageSource);
        playBlockFallSound();
        return true;
    }

    public final int getInventorySize() {
        return AbstractMountInventoryMenu.getInventorySize(getInventoryColumns());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void createInventory() {
        SimpleContainer old = this.inventory;
        this.inventory = new SimpleContainer(getInventorySize());
        if (old != null) {
            int max = Math.min(old.getContainerSize(), this.inventory.getContainerSize());
            for (int slot = 0; slot < max; slot++) {
                ItemStack itemStack = old.getItem(slot);
                if (!itemStack.isEmpty()) {
                    this.inventory.setItem(slot, itemStack.copy());
                }
            }
        }
    }

    public Holder<SoundEvent> getSaddleEquipSound() {
        return SoundEvents.HORSE_SADDLE;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        boolean wasHurt = super.hurtServer(level, source, damage);
        if (wasHurt && this.random.nextInt(3) == 0) {
            standIfPossible();
        }
        return wasHurt;
    }

    protected boolean canPerformRearing() {
        return true;
    }

    protected SoundEvent getEatingSound() {
        return null;
    }

    protected SoundEvent getAngrySound() {
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
        if (blockState.liquid()) {
            return;
        }
        BlockState aboveState = level().getBlockState(pos.above());
        BlockState stepSoundBlockState = aboveState.is((BlockState) Blocks.SNOW) ? aboveState : blockState;
        Optional<Holder<BlockSoundSet>> blockSoundSetHolder = stepSoundBlockState.getSoundsAsHolder(level());
        BlockSoundSet blockSoundSet = (BlockSoundSet) blockSoundSetHolder.map((v0) -> {
            return v0.value();
        }).orElse(BlockSoundSet.EMPTY);
        if (isVehicle() && this.canGallop) {
            this.gallopSoundCounter++;
            if (this.gallopSoundCounter > 5 && this.gallopSoundCounter % 3 == 0) {
                playGallopSound(blockSoundSet);
            } else if (this.gallopSoundCounter <= 5) {
                playSound(SoundEvents.HORSE_STEP_WOOD, blockSoundSet.volume() * 0.15f, blockSoundSet.pitch());
            }
        } else if (blockSoundSetHolder.isPresent() && blockSoundSetHolder.get().is(BlockSoundSetTags.SOUNDS_WOODEN)) {
            playSound(SoundEvents.HORSE_STEP_WOOD, blockSoundSet.volume() * 0.15f, blockSoundSet.pitch());
        } else {
            playSound(isBaby() ? SoundEvents.HORSE_STEP_BABY : SoundEvents.HORSE_STEP, blockSoundSet.volume() * 0.15f, blockSoundSet.pitch());
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void playGallopSound(final BlockSoundSet blockSoundSet) {
        playSound(SoundEvents.HORSE_GALLOP, blockSoundSet.volume() * 0.15f, blockSoundSet.pitch());
    }

    public static AttributeSupplier.Builder createBaseHorseAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.JUMP_STRENGTH, 0.7d).add(Attributes.MAX_HEALTH, 53.0d).add(Attributes.MOVEMENT_SPEED, 0.22499999403953552d).add(Attributes.STEP_HEIGHT, 1.0d).add(Attributes.SAFE_FALL_DISTANCE, 6.0d).add(Attributes.FALL_DAMAGE_MULTIPLIER, 0.5d);
    }

    @Override // net.minecraft.world.entity.Mob
    public int getMaxSpawnClusterSize() {
        return 6;
    }

    public int getMaxTemper() {
        return 100;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public float getSoundVolume() {
        return 0.8f;
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob
    public int getAmbientSoundInterval() {
        return OfferFlowerGoal.OFFER_TICKS;
    }

    public void openCustomInventoryScreen(final Player player) {
        if (level().isClientSide()) {
            return;
        }
        if ((!isVehicle() || hasPassenger(player)) && isTamed()) {
            player.openHorseInventory(this, this.inventory);
        }
    }

    public InteractionResult fedFood(final Player player, final ItemStack itemStack) {
        boolean ateFood = handleEating(player, itemStack);
        if (ateFood) {
            itemStack.consume(1, player);
        }
        return (ateFood || level().isClientSide()) ? InteractionResult.SUCCESS_SERVER : InteractionResult.PASS;
    }

    protected boolean handleEating(final Player player, final ItemStack itemStack) {
        boolean itemUsed = false;
        float heal = 0.0f;
        int ageUp = 0;
        int temper = 0;
        if (itemStack.is((ItemStack) Items.WHEAT)) {
            heal = 2.0f;
            ageUp = 20;
            temper = 3;
        } else if (itemStack.is((ItemStack) Items.SUGAR)) {
            heal = 1.0f;
            ageUp = 30;
            temper = 3;
        } else if (itemStack.is((ItemStack) Items.HAY_BLOCK)) {
            heal = 20.0f;
            ageUp = 180;
        } else if (itemStack.is((ItemStack) Items.APPLE)) {
            heal = 3.0f;
            ageUp = 60;
            temper = 3;
        } else if (itemStack.is((ItemStack) Items.RED_MUSHROOM)) {
            heal = 3.0f;
            ageUp = 0;
            temper = 3;
        } else if (itemStack.is((ItemStack) Items.CARROT)) {
            heal = 3.0f;
            ageUp = 60;
            temper = 3;
        } else if (itemStack.is((ItemStack) Items.GOLDEN_CARROT)) {
            heal = 4.0f;
            ageUp = 60;
            temper = 5;
            if (!level().isClientSide() && isTamed() && getAge() == 0 && !isInLove()) {
                itemUsed = true;
                setInLove(player);
            }
        } else if (itemStack.is((ItemStack) Items.GOLDEN_APPLE) || itemStack.is((ItemStack) Items.ENCHANTED_GOLDEN_APPLE)) {
            heal = 10.0f;
            ageUp = 240;
            temper = 10;
            if (!level().isClientSide() && isTamed() && getAge() == 0 && !isInLove()) {
                itemUsed = true;
                setInLove(player);
            }
        }
        if (canHealNaturally() && heal > 0.0f) {
            healNaturally(heal);
            itemUsed = true;
        }
        if (isBaby() && ageUp > 0 && !isAgeLocked()) {
            level().addParticle(ParticleTypes.HAPPY_VILLAGER, getRandomX(1.0d), getRandomY() + 0.5d, getRandomZ(1.0d), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            if (!level().isClientSide()) {
                ageUp(ageUp);
                itemUsed = true;
            }
        }
        if (temper > 0 && ((itemUsed || !isTamed()) && getTemper() < getMaxTemper() && !level().isClientSide())) {
            modifyTemper(temper);
            itemUsed = true;
        }
        if (itemUsed) {
            eating();
            gameEvent(GameEvent.EAT);
        }
        return itemUsed;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void doPlayerRide(final Player player) {
        setEating(false);
        clearStanding();
        if (!level().isClientSide()) {
            player.setYRot(getYRot());
            player.setXRot(getXRot());
            player.startRiding(this);
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean isImmobile() {
        return (super.isImmobile() && isVehicle() && isSaddled()) || isEating() || isStanding();
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean isFood(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.HORSE_FOOD);
    }

    private void moveTail() {
        this.tailCounter = 1;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void dropEquipment(final ServerLevel level) {
        super.dropEquipment(level);
        if (this.inventory == null) {
            return;
        }
        for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            ItemStack itemStack = this.inventory.getItem(i);
            if (!itemStack.isEmpty() && !EnchantmentHelper.has(itemStack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
                spawnAtLocation(level, itemStack);
            }
        }
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        if (this.random.nextInt(200) == 0) {
            moveTail();
        }
        super.aiStep();
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            if (!isAlive()) {
                return;
            }
            if (this.random.nextInt(900) == 0 && this.deathTime == 0) {
                healNaturally(1.0f);
            }
            if (canEatGrass()) {
                if (!isEating() && !isVehicle() && this.random.nextInt(300) == 0 && level2.getBlockState(blockPosition().below()).is((BlockState) Blocks.GRASS_BLOCK)) {
                    setEating(true);
                }
                if (isEating()) {
                    int i = this.eatingCounter + 1;
                    this.eatingCounter = i;
                    if (i > 50) {
                        this.eatingCounter = 0;
                        setEating(false);
                    }
                }
            }
            followMommy(level2);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void followMommy(final ServerLevel level) {
        LivingEntity mommy;
        if (isBred() && isBaby() && !isEating() && (mommy = level.getNearestEntity(AbstractHorse.class, MOMMY_TARGETING, this, getX(), getY(), getZ(), getBoundingBox().inflate(16.0d))) != null && distanceToSqr(mommy) > 4.0d) {
            this.navigation.createPath(mommy, 0);
        }
    }

    public boolean canEatGrass() {
        return true;
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (this.mouthCounter > 0) {
            int i = this.mouthCounter + 1;
            this.mouthCounter = i;
            if (i > 30) {
                this.mouthCounter = 0;
                setFlag(64, false);
            }
        }
        if (this.standCounter > 0) {
            int i2 = this.standCounter - 1;
            this.standCounter = i2;
            if (i2 <= 0) {
                clearStanding();
            }
        }
        if (this.tailCounter > 0) {
            int i3 = this.tailCounter + 1;
            this.tailCounter = i3;
            if (i3 > 8) {
                this.tailCounter = 0;
            }
        }
        this.eatAnimO = this.eatAnim;
        if (isEating()) {
            this.eatAnim += ((1.0f - this.eatAnim) * 0.4f) + 0.05f;
            if (this.eatAnim > 1.0f) {
                this.eatAnim = 1.0f;
            }
        } else {
            this.eatAnim += ((0.0f - this.eatAnim) * 0.4f) - 0.05f;
            if (this.eatAnim < 0.0f) {
                this.eatAnim = 0.0f;
            }
        }
        this.standAnimO = this.standAnim;
        if (isStanding()) {
            this.eatAnim = 0.0f;
            this.eatAnimO = this.eatAnim;
            this.standAnim += ((1.0f - this.standAnim) * 0.4f) + 0.05f;
            if (this.standAnim > 1.0f) {
                this.standAnim = 1.0f;
            }
        } else {
            this.allowStandSliding = false;
            this.standAnim += (((((0.8f * this.standAnim) * this.standAnim) * this.standAnim) - this.standAnim) * 0.6f) - 0.05f;
            if (this.standAnim < 0.0f) {
                this.standAnim = 0.0f;
            }
        }
        this.mouthAnimO = this.mouthAnim;
        if (getFlag(64)) {
            this.mouthAnim += ((1.0f - this.mouthAnim) * 0.7f) + 0.05f;
            if (this.mouthAnim > 1.0f) {
                this.mouthAnim = 1.0f;
                return;
            }
            return;
        }
        this.mouthAnim += ((0.0f - this.mouthAnim) * 0.7f) - 0.05f;
        if (this.mouthAnim < 0.0f) {
            this.mouthAnim = 0.0f;
        }
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        if (isVehicle() || isBaby()) {
            return super.mobInteract(player, hand);
        }
        if (isTamed() && player.isSecondaryUseActive()) {
            openCustomInventoryScreen(player);
            return InteractionResult.SUCCESS;
        }
        ItemStack itemStack = player.getItemInHand(hand);
        if (!itemStack.isEmpty()) {
            InteractionResult interactionResult = itemStack.interactLivingEntity(player, this, hand);
            if (interactionResult.consumesAction()) {
                return interactionResult;
            }
            if (isEquippableInSlot(itemStack, EquipmentSlot.BODY) && !isWearingBodyArmor()) {
                equipBodyArmor(player, itemStack);
                return InteractionResult.SUCCESS;
            }
        }
        doPlayerRide(player);
        return InteractionResult.SUCCESS;
    }

    private void openMouth() {
        if (!level().isClientSide()) {
            this.mouthCounter = 1;
            setFlag(64, true);
        }
    }

    public void setEating(final boolean flag) {
        setFlag(16, flag);
    }

    public void setStanding(final int ticks) {
        setEating(false);
        setFlag(32, true);
        this.standCounter = ticks;
    }

    public void clearStanding() {
        setFlag(32, false);
        this.standCounter = 0;
    }

    public SoundEvent getAmbientStandSound() {
        return getAmbientSound();
    }

    public void standIfPossible() {
        if (canPerformRearing()) {
            if (isEffectiveAi() || !level().isClientSide()) {
                setStanding(20);
            }
        }
    }

    public void makeMad() {
        if (!isStanding() && !level().isClientSide()) {
            standIfPossible();
            makeSound(getAngrySound());
        }
    }

    public boolean tameWithName(final Player player) {
        setOwner(player);
        setTamed(true);
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer) player;
            CriteriaTriggers.TAME_ANIMAL.trigger(serverPlayer, this);
        }
        level().broadcastEntityEvent(this, (byte) 7);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void tickRidden(final Player controller, final Vec3 riddenInput) {
        super.tickRidden(controller, riddenInput);
        Vec2 rotation = getRiddenRotation(controller);
        setRot(rotation.y, rotation.x);
        float yRot = getYRot();
        this.yHeadRot = yRot;
        this.yBodyRot = yRot;
        this.yRotO = yRot;
        if (isLocalInstanceAuthoritative()) {
            if (riddenInput.z <= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                this.gallopSoundCounter = 0;
            }
            if (onGround()) {
                if (this.playerJumpPendingScale > 0.0f && !isJumping()) {
                    executeRidersJump(this.playerJumpPendingScale, riddenInput);
                }
                this.playerJumpPendingScale = 0.0f;
            }
        } else if (controller instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer) controller;
            Input input = serverPlayer.getLastClientInput();
            if (!input.forward() || input.backward()) {
                this.gallopSoundCounter = 0;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Vec2 getRiddenRotation(final LivingEntity controller) {
        return new Vec2(controller.getXRot() * 0.5f, controller.getYRot());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void addPassenger(final Entity passenger) {
        super.addPassenger(passenger);
        passenger.absSnapRotationTo(getViewYRot(0.0f), getViewXRot(0.0f));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public Vec3 getRiddenInput(final Player controller, final Vec3 selfInput) {
        if (onGround() && this.playerJumpPendingScale == 0.0f && isStanding() && !this.allowStandSliding) {
            return Vec3.ZERO;
        }
        float sideways = controller.xxa * 0.5f;
        float forward = controller.zza;
        if (forward <= 0.0f) {
            forward *= 0.25f;
        }
        return new Vec3(sideways, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, forward);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected float getRiddenSpeed(final Player controller) {
        return (float) getAttributeValue(Attributes.MOVEMENT_SPEED);
    }

    protected void executeRidersJump(final float amount, final Vec3 input) {
        double impulse = getJumpPower(amount);
        Vec3 movement = getDeltaMovement();
        setDeltaMovement(movement.x, impulse, movement.z);
        this.needsSync = true;
        if (input.z > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            float sin = Mth.sin(getYRot() * 0.017453292f);
            float cos = Mth.cos(getYRot() * 0.017453292f);
            addDeltaMovement((-0.4f) * sin * amount, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.4f * cos * amount);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void playJumpSound() {
        playSound(SoundEvents.HORSE_JUMP, 0.4f, 1.0f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("EatingHaystack", isEating());
        output.putBoolean("Bred", isBred());
        output.putInt("Temper", getTemper());
        output.putBoolean("Tame", isTamed());
        EntityReference.store(this.owner, output, "Owner");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setEating(input.getBooleanOr("EatingHaystack", false));
        setBred(input.getBooleanOr("Bred", false));
        setTemper(input.getIntOr("Temper", 0));
        setTamed(input.getBooleanOr("Tame", false));
        this.owner = EntityReference.readWithOldOwnerConversion(input, "Owner", level());
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean canMate(final Animal partner) {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean canParent() {
        return !isVehicle() && !isPassenger() && isTamed() && !isBaby() && getHealth() >= getMaxHealth() && isInLove();
    }

    public boolean isMobControlled() {
        return false;
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setOffspringAttributes(final AgeableMob partner, final AbstractHorse baby) {
        setOffspringAttribute(partner, baby, Attributes.MAX_HEALTH, MIN_HEALTH, MAX_HEALTH);
        setOffspringAttribute(partner, baby, Attributes.JUMP_STRENGTH, MIN_JUMP_STRENGTH, MAX_JUMP_STRENGTH);
        setOffspringAttribute(partner, baby, Attributes.MOVEMENT_SPEED, MIN_MOVEMENT_SPEED, MAX_MOVEMENT_SPEED);
    }

    private void setOffspringAttribute(final AgeableMob partner, final AbstractHorse baby, final Holder<Attribute> attribute, final double attributeRangeMin, final double attributeRangeMax) {
        double newValue = createOffspringAttribute(getAttributeBaseValue(attribute), partner.getAttributeBaseValue(attribute), attributeRangeMin, attributeRangeMax, this.random);
        baby.getAttribute(attribute).setBaseValue(newValue);
    }

    public static double createOffspringAttribute(double parentAValue, double parentBValue, final double attributeRangeMin, final double attributeRangeMax, final RandomSource random) {
        if (attributeRangeMax <= attributeRangeMin) {
            throw new IllegalArgumentException("Incorrect range for an attribute");
        }
        double parentAValue2 = Math.clamp(parentAValue, attributeRangeMin, attributeRangeMax);
        double parentBValue2 = Math.clamp(parentBValue, attributeRangeMin, attributeRangeMax);
        double margin = 0.15d * (attributeRangeMax - attributeRangeMin);
        double range = Math.abs(parentAValue2 - parentBValue2) + (margin * 2.0d);
        double average = (parentAValue2 + parentBValue2) / 2.0d;
        double babyQuality = (((random.nextDouble() + random.nextDouble()) + random.nextDouble()) / 3.0d) - 0.5d;
        double newValue = average + (range * babyQuality);
        if (newValue > attributeRangeMax) {
            double difference = newValue - attributeRangeMax;
            return attributeRangeMax - difference;
        } else if (newValue < attributeRangeMin) {
            double difference2 = attributeRangeMin - newValue;
            return attributeRangeMin + difference2;
        } else {
            return newValue;
        }
    }

    public float getEatAnim(final float a) {
        return Mth.lerp(a, this.eatAnimO, this.eatAnim);
    }

    public float getStandAnim(final float a) {
        return Mth.lerp(a, this.standAnimO, this.standAnim);
    }

    public float getMouthAnim(final float a) {
        return Mth.lerp(a, this.mouthAnimO, this.mouthAnim);
    }

    public void onPlayerJump(int jumpAmount) {
        if (!isSaddled()) {
            return;
        }
        if (jumpAmount < 0) {
            jumpAmount = 0;
        } else {
            this.allowStandSliding = true;
            standIfPossible();
        }
        this.playerJumpPendingScale = getPlayerJumpPendingScale(jumpAmount);
    }

    public boolean canJump() {
        return isSaddled();
    }

    public void handleStartJump(final int jumpScale) {
        this.allowStandSliding = true;
        standIfPossible();
        playJumpSound();
    }

    public void handleStopJump() {
    }

    protected void spawnTamingParticles(final boolean success) {
        ParticleOptions particle = success ? ParticleTypes.HEART : ParticleTypes.SMOKE;
        for (int i = 0; i < 7; i++) {
            double xa = this.random.nextGaussian() * 0.02d;
            double ya = this.random.nextGaussian() * 0.02d;
            double za = this.random.nextGaussian() * 0.02d;
            level().addParticle(particle, getRandomX(1.0d), getRandomY() + 0.5d, getRandomZ(1.0d), xa, ya, za);
        }
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 7) {
            spawnTamingParticles(true);
        } else if (id == 6) {
            spawnTamingParticles(false);
        } else {
            super.handleEntityEvent(id);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void positionRider(final Entity passenger, final Entity.MoveFunction moveFunction) {
        super.positionRider(passenger, moveFunction);
        if (passenger instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity) passenger;
            livingEntity.yBodyRot = this.yBodyRot;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static float generateMaxHealth(final IntUnaryOperator integerByBoundProvider) {
        return 15.0f + integerByBoundProvider.applyAsInt(8) + integerByBoundProvider.applyAsInt(9);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static double generateJumpStrength(final DoubleSupplier probabilityProvider) {
        return 0.4000000059604645d + (probabilityProvider.getAsDouble() * 0.2d) + (probabilityProvider.getAsDouble() * 0.2d) + (probabilityProvider.getAsDouble() * 0.2d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static double generateSpeed(final DoubleSupplier probabilityProvider) {
        return (0.44999998807907104d + (probabilityProvider.getAsDouble() * 0.3d) + (probabilityProvider.getAsDouble() * 0.3d) + (probabilityProvider.getAsDouble() * 0.3d)) * 0.25d;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean onClimbable() {
        return false;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.world.entity.SlotProvider
    public SlotAccess getSlot(final int slot) {
        int inventorySlot = slot - 500;
        if (inventorySlot >= 0 && inventorySlot < this.inventory.getContainerSize()) {
            return this.inventory.getSlot(inventorySlot);
        }
        return super.getSlot(slot);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Entity
    public LivingEntity getControllingPassenger() {
        if (isSaddled()) {
            Entity firstPassenger = getFirstPassenger();
            if (firstPassenger instanceof Player) {
                Player passenger = (Player) firstPassenger;
                return passenger;
            }
        }
        return super.getControllingPassenger();
    }

    private Vec3 getDismountLocationInDirection(final Vec3 direction, final LivingEntity passenger) {
        double targetX = getX() + direction.x;
        double targetY = getBoundingBox().minY;
        double targetZ = getZ() + direction.z;
        BlockPos.MutableBlockPos targetBlockPos = new BlockPos.MutableBlockPos();
        UnmodifiableIterator it = passenger.getDismountPoses().iterator();
        while (it.hasNext()) {
            Pose dismountPose = (Pose) it.next();
            targetBlockPos.set(targetX, targetY, targetZ);
            double dismountJumpLimit = getBoundingBox().maxY + 0.75d;
            do {
                double blockFloorHeight = level().getBlockFloorHeight(targetBlockPos);
                if (targetBlockPos.getY() + blockFloorHeight <= dismountJumpLimit) {
                    if (DismountHelper.isBlockFloorValid(blockFloorHeight)) {
                        AABB poseCollisionBox = passenger.getLocalBoundsForPose(dismountPose);
                        Vec3 location = new Vec3(targetX, targetBlockPos.getY() + blockFloorHeight, targetZ);
                        if (DismountHelper.canDismountTo(level(), passenger, poseCollisionBox.move(location))) {
                            passenger.setPose(dismountPose);
                            return location;
                        }
                    }
                    targetBlockPos.move(Direction.UP);
                }
            } while (targetBlockPos.getY() < dismountJumpLimit);
        }
        return null;
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Entity
    public Vec3 getDismountLocationForPassenger(final LivingEntity passenger) {
        Vec3 mainHandDirection = getCollisionHorizontalEscapeVector(getBbWidth(), passenger.getBbWidth(), getYRot() + (passenger.getMainArm() == HumanoidArm.RIGHT ? 90.0f : -90.0f));
        Vec3 mainHandLocation = getDismountLocationInDirection(mainHandDirection, passenger);
        if (mainHandLocation != null) {
            return mainHandLocation;
        }
        Vec3 offHandDirection = getCollisionHorizontalEscapeVector(getBbWidth(), passenger.getBbWidth(), getYRot() + (passenger.getMainArm() == HumanoidArm.LEFT ? 90.0f : -90.0f));
        Vec3 offHandLocation = getDismountLocationInDirection(offHandDirection, passenger);
        if (offHandLocation != null) {
            return offHandLocation;
        }
        return position();
    }

    protected void randomizeAttributes(final RandomSource random) {
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        if (groupData == null) {
            groupData = new AgeableMob.AgeableMobGroupData(0.2f);
        }
        randomizeAttributes(level.getRandom());
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    public boolean hasInventoryChanged(final Container oldInventory) {
        return this.inventory != oldInventory;
    }

    public int getAmbientStandInterval() {
        return getAmbientSoundInterval();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public Vec3 getPassengerAttachmentPoint(final Entity passenger, final EntityDimensions dimensions, final float scale) {
        return super.getPassengerAttachmentPoint(passenger, dimensions, scale).add(new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.15d * this.standAnimO * scale, (-0.7d) * this.standAnimO * scale).yRot((-getYRot()) * 0.017453292f));
    }

    public int getInventoryColumns() {
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/equine/AbstractHorse$MountPanicGoal.class */
    public class MountPanicGoal extends PanicGoal {
        final /* synthetic */ AbstractHorse this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public MountPanicGoal(final AbstractHorse this$0, final double speedModifier) {
            super(this$0, speedModifier);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.PanicGoal
        public boolean shouldPanic() {
            return !this.this$0.isMobControlled() && super.shouldPanic();
        }
    }
}
