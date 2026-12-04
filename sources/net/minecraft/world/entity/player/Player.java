package net.minecraft.world.entity.player;

import com.google.common.base.MoreObjects;
import com.google.common.collect.ImmutableList;
import com.google.common.math.IntMath;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Either;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.server.players.NameAndId;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.util.Util;
import net.minecraft.world.Container;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoveSimulationType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.SteppedInterpolationHandler;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.vehicle.minecart.MinecartCommandBlock;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.entity.TestBlockEntity;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;

/* loaded from: client (1).jar:net/minecraft/world/entity/player/Player.class */
public abstract class Player extends Avatar implements ContainerUser {
    public static final int MAX_HEALTH = 20;
    public static final int SLEEP_DURATION = 100;
    public static final int WAKE_UP_DURATION = 10;
    public static final int INTERPOLATION_TICKS = 3;
    public static final int ENDER_SLOT_OFFSET = 200;
    public static final int HELD_ITEM_SLOT = 499;
    public static final int CRAFTING_SLOT_OFFSET = 500;
    public static final float DEFAULT_BLOCK_INTERACTION_RANGE = 4.5f;
    public static final float DEFAULT_ENTITY_INTERACTION_RANGE = 3.0f;
    private static final EntityDataAccessor<Float> DATA_PLAYER_ABSORPTION_ID = SynchedEntityData.defineId(Player.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_SCORE_ID = SynchedEntityData.defineId(Player.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<OptionalInt> DATA_SHOULDER_PARROT_LEFT = SynchedEntityData.defineId(Player.class, EntityDataSerializers.OPTIONAL_UNSIGNED_INT);
    private static final EntityDataAccessor<OptionalInt> DATA_SHOULDER_PARROT_RIGHT = SynchedEntityData.defineId(Player.class, EntityDataSerializers.OPTIONAL_UNSIGNED_INT);
    private static final short DEFAULT_SLEEP_TIMER = 0;
    private static final float DEFAULT_EXPERIENCE_PROGRESS = 0.0f;
    private static final int DEFAULT_EXPERIENCE_LEVEL = 0;
    private static final int DEFAULT_TOTAL_EXPERIENCE = 0;
    private static final int NO_ENCHANTMENT_SEED = 0;
    private static final int DEFAULT_SELECTED_SLOT = 0;
    private static final int DEFAULT_SCORE = 0;
    public static final float CREATIVE_ENTITY_INTERACTION_RANGE_MODIFIER_VALUE = 2.0f;
    private final Inventory inventory;
    protected PlayerEnderChestContainer enderChestInventory;
    public final InventoryMenu inventoryMenu;
    public AbstractContainerMenu containerMenu;
    protected FoodData foodData;
    protected int jumpTriggerTime;
    public int takeXpDelay;
    private int sleepCounter;
    protected boolean wasUnderwater;
    private final Abilities abilities;
    public int experienceLevel;
    public int totalExperience;
    public float experienceProgress;
    protected int enchantmentSeed;
    protected final float defaultFlySpeed = 0.02f;
    private int lastLevelUpTime;
    private final GameProfile gameProfile;
    private boolean reducedDebugInfo;
    private ItemStack lastItemInMainHand;
    private final ItemCooldowns cooldowns;
    private Optional<GlobalPos> lastDeathLocation;
    protected final List<Identifier> postEffects;
    public FishingHook fishing;
    protected float hurtDir;

    public abstract GameType gameMode();

    public Player(final Level level, final GameProfile gameProfile) {
        super(EntityTypes.PLAYER, level);
        this.enderChestInventory = new PlayerEnderChestContainer();
        this.foodData = new FoodData();
        this.sleepCounter = 0;
        this.abilities = new Abilities();
        this.experienceLevel = 0;
        this.totalExperience = 0;
        this.experienceProgress = 0.0f;
        this.enchantmentSeed = 0;
        this.defaultFlySpeed = 0.02f;
        this.lastItemInMainHand = ItemStack.EMPTY;
        this.cooldowns = createItemCooldowns();
        this.lastDeathLocation = Optional.empty();
        this.postEffects = new ArrayList();
        setUUID(gameProfile.id());
        this.gameProfile = gameProfile;
        this.inventory = new Inventory(this, this.equipment);
        this.inventoryMenu = new InventoryMenu(this.inventory, !level.isClientSide(), this);
        this.containerMenu = this.inventoryMenu;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected EntityEquipment createEquipment() {
        return new PlayerEquipment(this);
    }

    public boolean blockActionRestricted(final Level level, final BlockPos pos, final GameType gameType) {
        if (!gameType.isBlockPlacingRestricted()) {
            return false;
        }
        if (gameType == GameType.SPECTATOR) {
            return true;
        }
        if (mayBuild()) {
            return false;
        }
        ItemStack itemStack = getMainHandItem();
        return itemStack.isEmpty() || !itemStack.canBreakBlockInAdventureMode(new BlockInWorld(level, pos, false));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return LivingEntity.createLivingAttributes().add(Attributes.ATTACK_DAMAGE, 1.0d).add(Attributes.MOVEMENT_SPEED, 0.10000000149011612d).add(Attributes.ATTACK_SPEED).add(Attributes.LUCK).add(Attributes.BLOCK_INTERACTION_RANGE).add(Attributes.BLOCK_BREAK_SPEED).add(Attributes.SUBMERGED_MINING_SPEED).add(Attributes.SNEAKING_SPEED).add(Attributes.MINING_EFFICIENCY).add(Attributes.SWEEPING_DAMAGE_RATIO).add(Attributes.WAYPOINT_TRANSMIT_RANGE, 6.0E7d).add(Attributes.WAYPOINT_RECEIVE_RANGE, 6.0E7d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Avatar, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_PLAYER_ABSORPTION_ID, Float.valueOf(0.0f));
        entityData.define(DATA_SCORE_ID, 0);
        entityData.define(DATA_SHOULDER_PARROT_LEFT, OptionalInt.empty());
        entityData.define(DATA_SHOULDER_PARROT_RIGHT, OptionalInt.empty());
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    protected InterpolationHandler createInterpolationHandler() {
        return SteppedInterpolationHandler.create(this, 3);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        this.noPhysics = isSpectator();
        if (isSpectator() || isPassenger()) {
            setOnGround(false);
        }
        if (this.takeXpDelay > 0) {
            this.takeXpDelay--;
        }
        if (isSleeping()) {
            this.sleepCounter++;
            if (this.sleepCounter > 100) {
                this.sleepCounter = 100;
            }
            if (!level().isClientSide()) {
                Block block = getInBlockState().getBlock();
                if (block instanceof AbstractBedBlock) {
                    AbstractBedBlock abstractBedBlock = (AbstractBedBlock) block;
                    if (!abstractBedBlock.getBedRule(level(), blockPosition()).canSleep(level())) {
                        stopSleepInBed(false, true);
                    }
                }
            }
        } else if (this.sleepCounter > 0) {
            this.sleepCounter++;
            if (this.sleepCounter >= 110) {
                this.sleepCounter = 0;
            }
        }
        updateIsUnderwater();
        super.tick();
        double nx = Math.clamp(getX(), -2.9999999E7d, 2.9999999E7d);
        double nz = Math.clamp(getZ(), -2.9999999E7d, 2.9999999E7d);
        if (nx != getX() || nz != getZ()) {
            setPos(nx, getY(), nz);
        }
        this.attackStrengthTicker++;
        this.itemSwapTicker++;
        ItemStack mainHandItemStack = getMainHandItem();
        if (!ItemStack.matches(this.lastItemInMainHand, mainHandItemStack)) {
            if (!ItemStack.isSameItem(this.lastItemInMainHand, mainHandItemStack)) {
                resetAttackStrengthTicker();
            }
            this.lastItemInMainHand = mainHandItemStack.copy();
        }
        if (!isEyeInFluid(FluidTags.WATER) && isEquipped(Items.TURTLE_HELMET)) {
            turtleHelmetTick();
        }
        this.cooldowns.tick();
        updatePlayerPose();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public float getMaxHeadRotationRelativeToBody() {
        if (isBlocking()) {
            return 15.0f;
        }
        return super.getMaxHeadRotationRelativeToBody();
    }

    public boolean isSecondaryUseActive() {
        return isShiftKeyDown();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean wantsToStopRiding() {
        return isShiftKeyDown();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isStayingOnGroundSurface() {
        return isShiftKeyDown();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean updateIsUnderwater() {
        this.wasUnderwater = isEyeInFluid(FluidTags.WATER);
        return this.wasUnderwater;
    }

    @Override // net.minecraft.world.entity.Entity
    public void onAboveBubbleColumn(final boolean dragDown, final BlockPos pos) {
        if (!getAbilities().flying) {
            super.onAboveBubbleColumn(dragDown, pos);
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public void onInsideBubbleColumn(final boolean dragDown) {
        if (!getAbilities().flying) {
            super.onInsideBubbleColumn(dragDown);
        }
    }

    private void turtleHelmetTick() {
        addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 200, 0, false, false, true));
    }

    private boolean isEquipped(final Item item) {
        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            ItemStack itemStack = getItemBySlot(slot);
            Equippable equippable = (Equippable) itemStack.get(DataComponents.EQUIPPABLE);
            if (itemStack.is((ItemStack) item) && equippable != null && equippable.slot() == slot) {
                return true;
            }
        }
        return false;
    }

    protected ItemCooldowns createItemCooldowns() {
        return new ItemCooldowns();
    }

    protected void updatePlayerPose() {
        Pose actualPose;
        if (!canPlayerFitWithinBlocksAndEntitiesWhen(Pose.SWIMMING)) {
            return;
        }
        Pose desiredPose = getDesiredPose();
        if (isSpectator() || isPassenger() || canPlayerFitWithinBlocksAndEntitiesWhen(desiredPose)) {
            actualPose = desiredPose;
        } else if (canPlayerFitWithinBlocksAndEntitiesWhen(Pose.CROUCHING)) {
            actualPose = Pose.CROUCHING;
        } else {
            actualPose = Pose.SWIMMING;
        }
        setPose(actualPose);
    }

    private Pose getDesiredPose() {
        if (isSleeping()) {
            return Pose.SLEEPING;
        }
        if (isSwimming()) {
            return Pose.SWIMMING;
        }
        if (isFallFlying()) {
            return Pose.FALL_FLYING;
        }
        if (isAutoSpinAttack()) {
            return Pose.SPIN_ATTACK;
        }
        if (isShiftKeyDown() && !this.abilities.flying) {
            return Pose.CROUCHING;
        }
        return Pose.STANDING;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean canPlayerFitWithinBlocksAndEntitiesWhen(final Pose newPose) {
        return level().noCollision(this, getDimensions(newPose).makeBoundingBox(position()).deflate(1.0E-7d));
    }

    @Override // net.minecraft.world.entity.Entity
    protected SoundEvent getSwimSound() {
        return SoundEvents.PLAYER_SWIM;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public SoundEvent getSwimSplashSound() {
        return SoundEvents.PLAYER_SPLASH;
    }

    @Override // net.minecraft.world.entity.Entity
    protected SoundEvent getSwimHighSpeedSplashSound() {
        return SoundEvents.PLAYER_SPLASH_HIGH_SPEED;
    }

    @Override // net.minecraft.world.entity.Entity
    public int getDimensionChangingDelay() {
        return 10;
    }

    @Override // net.minecraft.world.entity.Entity
    public void playSound(final SoundEvent sound, final float volume, final float pitch) {
        level().playSound(this, getX(), getY(), getZ(), sound, getSoundSource(), volume, pitch);
    }

    @Override // net.minecraft.world.entity.Entity
    public SoundSource getSoundSource() {
        return SoundSource.PLAYERS;
    }

    @Override // net.minecraft.world.entity.Entity
    protected int getFireImmuneTicks() {
        return 20;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 9) {
            completeUsingItem();
        } else if (id == 23) {
            setReducedDebugInfo(false);
        } else if (id == 22) {
            setReducedDebugInfo(true);
        } else {
            super.handleEntityEvent(id);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void closeContainer() {
        this.containerMenu = this.inventoryMenu;
    }

    protected void doCloseContainer() {
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void rideTick() {
        if (!level().isClientSide() && wantsToStopRiding() && isPassenger()) {
            stopRiding();
        } else {
            super.rideTick();
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        AABB pickupArea;
        if (this.jumpTriggerTime > 0) {
            this.jumpTriggerTime--;
        }
        tickRegeneration();
        this.inventory.tick();
        if (this.abilities.flying && !isPassenger()) {
            resetFallDistance();
        }
        super.aiStep();
        this.yHeadRot = getYRot();
        setSpeed((float) getAttributeValue(Attributes.MOVEMENT_SPEED));
        if (getHealth() > 0.0f && !isSpectator()) {
            if (isPassenger() && !getVehicle().isRemoved()) {
                pickupArea = getBoundingBox().minmax(getVehicle().getBoundingBox()).inflate(1.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d);
            } else {
                pickupArea = getBoundingBox().inflate(1.0d, 0.5d, 1.0d);
            }
            List<Entity> entities = level().getEntities(this, pickupArea);
            List<Entity> orbs = new ArrayList<>();
            for (Entity entity : entities) {
                if (entity.is((Entity) EntityTypes.EXPERIENCE_ORB)) {
                    orbs.add(entity);
                } else if (!entity.isRemoved()) {
                    touch(entity);
                }
            }
            if (!orbs.isEmpty()) {
                touch((Entity) Util.getRandom(orbs, this.random));
            }
        }
        handleShoulderEntities();
    }

    protected void tickRegeneration() {
    }

    public void handleShoulderEntities() {
    }

    protected void removeEntitiesOnShoulder() {
    }

    private void touch(final Entity entity) {
        entity.playerTouch(this);
    }

    public int getScore() {
        return ((Integer) this.entityData.get(DATA_SCORE_ID)).intValue();
    }

    public void setScore(final int value) {
        this.entityData.set(DATA_SCORE_ID, Integer.valueOf(value));
    }

    public void increaseScore(final int amount) {
        int score = getScore();
        this.entityData.set(DATA_SCORE_ID, Integer.valueOf(score + amount));
    }

    public void startAutoSpinAttack(final int activationTicks, final float dmg, final ItemStack itemStackUsed) {
        this.autoSpinAttackTicks = activationTicks;
        this.autoSpinAttackDmg = dmg;
        this.autoSpinAttackItemStack = itemStackUsed;
        if (!level().isClientSide()) {
            removeEntitiesOnShoulder();
            setLivingEntityFlag(4, true);
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public ItemStack getWeaponItem() {
        if (isAutoSpinAttack() && this.autoSpinAttackItemStack != null) {
            return this.autoSpinAttackItemStack;
        }
        return super.getWeaponItem();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void die(final DamageSource source) {
        super.die(source);
        reapplyPosition();
        if (!isSpectator()) {
            Level level = level();
            if (level instanceof ServerLevel) {
                ServerLevel level2 = (ServerLevel) level;
                dropAllDeathLoot(level2, source);
            }
        }
        if (source != null) {
            setDeltaMovement((-Mth.cos((getHurtDir() + getYRot()) * 0.017453292f)) * 0.1f, 0.10000000149011612d, (-Mth.sin((getHurtDir() + getYRot()) * 0.017453292f)) * 0.1f);
        } else {
            setDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.1d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
        awardStat(Stats.DEATHS);
        resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_DEATH));
        resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
        clearFire();
        setSharedFlagOnFire(false);
        setLastDeathLocation(Optional.of(GlobalPos.of(level().dimension(), blockPosition())));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void dropEquipment(final ServerLevel level) {
        super.dropEquipment(level);
        if (!((Boolean) level.getGameRules().get(GameRules.KEEP_INVENTORY)).booleanValue()) {
            destroyVanishingCursedItems();
            this.inventory.dropAll();
        }
    }

    protected void destroyVanishingCursedItems() {
        for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            ItemStack itemStack = this.inventory.getItem(i);
            if (!itemStack.isEmpty() && EnchantmentHelper.has(itemStack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
                this.inventory.removeItemNoUpdate(i);
            }
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return source.type().effects().sound();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.PLAYER_DEATH;
    }

    public void handleCreativeModeItemDrop(final ItemStack stack) {
    }

    public float getDestroySpeed(final BlockState state) {
        float speed = this.inventory.getSelectedItem().getDestroySpeed(state);
        if (speed > 1.0f) {
            speed += (float) getAttributeValue(Attributes.MINING_EFFICIENCY);
        }
        if (MobEffectUtil.hasDigSpeed(this)) {
            speed *= 1.0f + ((MobEffectUtil.getDigSpeedAmplification(this) + 1) * 0.2f);
        }
        if (hasEffect(MobEffects.MINING_FATIGUE)) {
            int amplifier = getEffect(MobEffects.MINING_FATIGUE).getAmplifier();
            float scale = (float) Math.pow(0.3d, amplifier + 1);
            speed *= scale;
        }
        float speed2 = speed * ((float) getAttributeValue(Attributes.BLOCK_BREAK_SPEED));
        if (isEyeInFluid(FluidTags.WATER)) {
            speed2 *= (float) getAttribute(Attributes.SUBMERGED_MINING_SPEED).getValue();
        }
        if (!onGround()) {
            speed2 /= 5.0f;
        }
        return speed2;
    }

    public boolean hasCorrectToolForDrops(final BlockState state) {
        return !state.requiresCorrectToolForDrops() || this.inventory.getSelectedItem().isCorrectToolForDrops(state);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setUUID(this.gameProfile.id());
        this.inventory.load(input.listOrEmpty(InventoryCarrier.TAG_INVENTORY, ItemStackWithSlot.CODEC));
        this.inventory.setSelectedSlot(input.getIntOr("SelectedItemSlot", 0));
        this.sleepCounter = input.getShortOr("SleepTimer", (short) 0);
        this.experienceProgress = input.getFloatOr("XpP", 0.0f);
        this.experienceLevel = input.getIntOr("XpLevel", 0);
        this.totalExperience = input.getIntOr("XpTotal", 0);
        this.enchantmentSeed = input.getIntOr("XpSeed", 0);
        if (this.enchantmentSeed == 0) {
            this.enchantmentSeed = this.random.nextInt();
        }
        setScore(input.getIntOr("Score", 0));
        this.foodData.readAdditionalSaveData(input);
        Optional read = input.read("abilities", Abilities.Packed.CODEC);
        Abilities abilities = this.abilities;
        Objects.requireNonNull(abilities);
        read.ifPresent(this::apply);
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(this.abilities.getWalkingSpeed());
        this.enderChestInventory.fromSlots(input.listOrEmpty("EnderItems", ItemStackWithSlot.CODEC));
        setLastDeathLocation(input.read("LastDeathLocation", GlobalPos.CODEC));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        NbtUtils.addCurrentDataVersion(output);
        this.inventory.save(output.list(InventoryCarrier.TAG_INVENTORY, ItemStackWithSlot.CODEC));
        output.putInt("SelectedItemSlot", this.inventory.getSelectedSlot());
        output.putShort("SleepTimer", (short) this.sleepCounter);
        output.putFloat("XpP", this.experienceProgress);
        output.putInt("XpLevel", this.experienceLevel);
        output.putInt("XpTotal", this.totalExperience);
        output.putInt("XpSeed", this.enchantmentSeed);
        output.putInt("Score", getScore());
        this.foodData.addAdditionalSaveData(output);
        output.store("abilities", Abilities.Packed.CODEC, this.abilities.pack());
        this.enderChestInventory.storeAsSlots(output.list("EnderItems", ItemStackWithSlot.CODEC));
        this.lastDeathLocation.ifPresent(pos -> {
            output.store("LastDeathLocation", GlobalPos.CODEC, pos);
        });
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean isInvulnerableTo(final ServerLevel level, final DamageSource source) {
        if (super.isInvulnerableTo(level, source)) {
            return true;
        }
        return source.is(DamageTypeTags.IS_DROWNING) ? !((Boolean) level.getGameRules().get(GameRules.DROWNING_DAMAGE)).booleanValue() : source.is(DamageTypeTags.IS_FALL) ? !((Boolean) level.getGameRules().get(GameRules.FALL_DAMAGE)).booleanValue() : source.is(DamageTypeTags.IS_FIRE) ? !((Boolean) level.getGameRules().get(GameRules.FIRE_DAMAGE)).booleanValue() : source.is(DamageTypeTags.IS_FREEZING) && !((Boolean) level.getGameRules().get(GameRules.FREEZE_DAMAGE)).booleanValue();
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, float damage) {
        ItemStack item;
        if (isInvulnerableTo(level, source)) {
            return false;
        }
        if (this.abilities.invulnerable && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        this.noActionTime = 0;
        if (isDeadOrDying()) {
            return false;
        }
        removeEntitiesOnShoulder();
        if (source.scalesWithDifficulty()) {
            if (level.getDifficulty() == Difficulty.PEACEFUL) {
                damage = 0.0f;
            }
            if (level.getDifficulty() == Difficulty.EASY) {
                damage = Math.min((damage / 2.0f) + 1.0f, damage);
            }
            if (level.getDifficulty() == Difficulty.HARD) {
                damage = (damage * 3.0f) / 2.0f;
            }
        }
        if (damage == 0.0f && ((item = source.getWeaponItem()) == null || !item.is((TagKey) ItemTags.KNOCKS_BACK_PLAYERS_EVEN_WITH_ZERO_DAMAGE))) {
            return false;
        }
        return super.hurtServer(level, source, damage);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void blockUsingItem(final ServerLevel level, final LivingEntity attacker, final DamageSource source, final float damage, final boolean fullyBlocked) {
        super.blockUsingItem(level, attacker, source, damage, fullyBlocked);
        ItemStack itemBlockingWith = getItemBlockingWith();
        BlocksAttacks blocksAttacks = itemBlockingWith != null ? (BlocksAttacks) itemBlockingWith.get(DataComponents.BLOCKS_ATTACKS) : null;
        float secondsToDisableBlocking = attacker.getSecondsToDisableBlocking();
        if (secondsToDisableBlocking > 0.0f && blocksAttacks != null) {
            blocksAttacks.disable(level, this, secondsToDisableBlocking, itemBlockingWith);
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean canBeSeenAsEnemy() {
        return !getAbilities().invulnerable && super.canBeSeenAsEnemy();
    }

    public boolean canHarmPlayer(final Player target) {
        return doTeamsAllowDamage(target);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected void hurtArmor(final DamageSource damageSource, final float damage) {
        doHurtEquipment(damageSource, damage, EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected void hurtHelmet(final DamageSource damageSource, final float damage) {
        doHurtEquipment(damageSource, damage, EquipmentSlot.HEAD);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void actuallyHurt(final ServerLevel level, final DamageSource source, float dmg) {
        if (isInvulnerableTo(level, source)) {
            return;
        }
        float dmg2 = getDamageAfterMagicAbsorb(source, getDamageAfterArmorAbsorb(source, dmg));
        float dmg3 = Math.max(dmg2 - getAbsorptionAmount(), 0.0f);
        setAbsorptionAmount(getAbsorptionAmount() - (dmg2 - dmg3));
        float absorbedDamage = dmg2 - dmg3;
        if (absorbedDamage > 0.0f && absorbedDamage < 3.4028235E37f) {
            awardStat(Stats.DAMAGE_ABSORBED, Math.round(absorbedDamage * 10.0f));
        }
        if (dmg3 == 0.0f) {
            return;
        }
        causeFoodExhaustion(source.getFoodExhaustion());
        getCombatTracker().recordDamage(source, dmg3);
        setHealth(getHealth() - dmg3);
        if (dmg3 < 3.4028235E37f) {
            awardStat(Stats.DAMAGE_TAKEN, Math.round(dmg3 * 10.0f));
        }
        gameEvent(GameEvent.ENTITY_DAMAGE);
    }

    public boolean isTextFilteringEnabled() {
        return false;
    }

    public void openTextEdit(final SignBlockEntity sign, final SignTextSlot slot) {
    }

    public void openMinecartCommandBlock(final MinecartCommandBlock commandBlock) {
    }

    public void openCommandBlock(final CommandBlockEntity commandBlock) {
    }

    public void openStructureBlock(final StructureBlockEntity structureBlock) {
    }

    public void openTestBlock(final TestBlockEntity testBlock) {
    }

    public void openTestInstanceBlock(final TestInstanceBlockEntity testInstanceBlock) {
    }

    public void openJigsawBlock(final JigsawBlockEntity jigsawBlock) {
    }

    public void openHorseInventory(final AbstractHorse horse, final Container container) {
    }

    public void openNautilusInventory(final AbstractNautilus nautilus, final Container container) {
    }

    public OptionalInt openMenu(final MenuProvider provider) {
        return OptionalInt.empty();
    }

    public void openDialog(final Holder<Dialog> dialog) {
    }

    public void sendMerchantOffers(final int containerId, final MerchantOffers offers, final int merchantLevel, final int merchantXp, final boolean showProgressBar, final boolean canRestock) {
    }

    public void openItemGui(final ItemStack itemStack, final InteractionHand hand) {
    }

    public InteractionResult interactOn(final Entity entity, final InteractionHand hand, final Vec3 location) {
        if (isSpectator()) {
            if (entity instanceof MenuProvider) {
                MenuProvider menuProvider = (MenuProvider) entity;
                openMenu(menuProvider);
            }
            return InteractionResult.PASS;
        }
        ItemStack itemStack = getItemInHand(hand);
        if (getCooldowns().isOnCooldown(itemStack)) {
            return InteractionResult.PASS;
        }
        ItemStack itemStackClone = itemStack.copy();
        InteractionResult interact = entity.interact(this, hand, location);
        if (interact.consumesAction()) {
            if (hasInfiniteMaterials() && itemStack == getItemInHand(hand) && itemStack.getCount() < itemStackClone.getCount()) {
                itemStack.setCount(itemStackClone.getCount());
            }
            return interact;
        }
        if (!itemStack.isEmpty() && (entity instanceof LivingEntity)) {
            LivingEntity livingEntity = (LivingEntity) entity;
            if (hasInfiniteMaterials()) {
                itemStack = itemStackClone;
            }
            InteractionResult interactionResult = itemStack.interactLivingEntity(this, livingEntity, hand);
            if (interactionResult.consumesAction()) {
                level().gameEvent(GameEvent.ENTITY_INTERACT, entity.position(), GameEvent.Context.of(this));
                if (itemStack.isEmpty() && !hasInfiniteMaterials()) {
                    setItemInHand(hand, ItemStack.EMPTY);
                }
                return interactionResult;
            }
        }
        return InteractionResult.PASS;
    }

    @Override // net.minecraft.world.entity.Entity
    public void removeVehicle() {
        super.removeVehicle();
        this.boardingCooldown = 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public boolean isImmobile() {
        return super.isImmobile() || isSleeping();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean isAffectedByFluids() {
        return !this.abilities.flying;
    }

    @Override // net.minecraft.world.entity.Entity
    protected Vec3 maybeBackOffFromEdge(final Vec3 delta, final MoverType moverType) {
        float maxDownStep = maxUpStep();
        if (this.abilities.flying || delta.y > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE || ((moverType != MoverType.SELF && moverType != MoverType.PLAYER) || !isStayingOnGroundSurface() || !isAboveGround(maxDownStep))) {
            return delta;
        }
        double deltaX = delta.x;
        double deltaZ = delta.z;
        double stepX = Math.signum(deltaX) * 0.05d;
        double stepZ = Math.signum(deltaZ) * 0.05d;
        while (true) {
            if (deltaX == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE || !canFallAtLeast(deltaX, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, maxDownStep)) {
                break;
            } else if (Math.abs(deltaX) <= 0.05d) {
                deltaX = 0.0d;
                break;
            } else {
                deltaX -= stepX;
            }
        }
        while (true) {
            if (deltaZ == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE || !canFallAtLeast(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, deltaZ, maxDownStep)) {
                break;
            } else if (Math.abs(deltaZ) <= 0.05d) {
                deltaZ = 0.0d;
                break;
            } else {
                deltaZ -= stepZ;
            }
        }
        while (deltaX != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && deltaZ != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && canFallAtLeast(deltaX, deltaZ, maxDownStep)) {
            if (Math.abs(deltaX) <= 0.05d) {
                deltaX = 0.0d;
            } else {
                deltaX -= stepX;
            }
            if (Math.abs(deltaZ) <= 0.05d) {
                deltaZ = 0.0d;
            } else {
                deltaZ -= stepZ;
            }
        }
        return new Vec3(deltaX, delta.y, deltaZ);
    }

    private boolean isAboveGround(final float maxDownStep) {
        return onGround() || (this.fallDistance < ((double) maxDownStep) && !canFallAtLeast(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, ((double) maxDownStep) - this.fallDistance));
    }

    private boolean canFallAtLeast(final double deltaX, final double deltaZ, final double minHeight) {
        AABB boundingBox = getBoundingBox();
        return level().noCollision(this, new AABB(boundingBox.minX + 1.0E-7d + deltaX, (boundingBox.minY - minHeight) - 1.0E-7d, boundingBox.minZ + 1.0E-7d + deltaZ, (boundingBox.maxX - 1.0E-7d) + deltaX, boundingBox.minY, (boundingBox.maxZ - 1.0E-7d) + deltaZ));
    }

    public void attack(final Entity entity) {
        boolean knockbackAttack;
        if (cannotAttack(entity)) {
            return;
        }
        float baseDamage = isAutoSpinAttack() ? this.autoSpinAttackDmg : (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
        ItemStack attackingItemStack = getWeaponItem();
        DamageSource damageSource = createAttackSource(attackingItemStack);
        float attackStrengthScale = getAttackStrengthScale(0.5f);
        float magicBoost = attackStrengthScale * (getEnchantedDamage(entity, baseDamage, damageSource) - baseDamage);
        float baseDamage2 = baseDamage * baseDamageScaleFactor();
        onAttack();
        if (deflectProjectile(entity)) {
            return;
        }
        if (baseDamage2 > 0.0f || magicBoost > 0.0f) {
            boolean fullStrengthAttack = attackStrengthScale > 0.9f;
            if (isSprinting() && fullStrengthAttack) {
                playServerSideSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK);
                knockbackAttack = true;
            } else {
                knockbackAttack = false;
            }
            float baseDamage3 = baseDamage2 + attackingItemStack.getItem().getAttackDamageBonus(entity, baseDamage2, damageSource);
            boolean criticalAttack = fullStrengthAttack && canCriticalAttack(entity);
            if (criticalAttack) {
                baseDamage3 *= 1.5f;
            }
            float totalDamage = baseDamage3 + magicBoost;
            boolean sweepAttack = isSweepAttack(fullStrengthAttack, criticalAttack, knockbackAttack);
            float oldLivingEntityHealth = 0.0f;
            if (entity instanceof LivingEntity) {
                LivingEntity livingTarget = (LivingEntity) entity;
                oldLivingEntityHealth = livingTarget.getHealth();
            }
            Vec3 oldMovement = entity.getDeltaMovement();
            boolean wasHurt = entity.hurtOrSimulate(damageSource, totalDamage);
            if (wasHurt) {
                causeExtraKnockback(entity, getKnockback(entity, damageSource) + (knockbackAttack ? 0.5f : 0.0f), oldMovement, damageSource, totalDamage, true);
                if (sweepAttack) {
                    doSweepAttack(entity, baseDamage3, damageSource, attackStrengthScale);
                }
                attackVisualEffects(entity, criticalAttack, sweepAttack, fullStrengthAttack, false, magicBoost);
                setLastHurtMob(entity);
                itemAttackInteraction(entity, attackingItemStack, damageSource, true);
                damageStatsAndHearts(entity, oldLivingEntityHealth);
                causeFoodExhaustion(0.1f);
            } else {
                playServerSideSound(SoundEvents.PLAYER_ATTACK_NODAMAGE);
            }
        }
        postPiercingAttack();
    }

    private void playServerSideSound(final SoundEvent sound) {
        level().playSound((Entity) null, getX(), getY(), getZ(), sound, getSoundSource());
    }

    private DamageSource createAttackSource(final ItemStack attackingItemStack) {
        return attackingItemStack.getDamageSource(this);
    }

    private boolean cannotAttack(final Entity entity) {
        if (!entity.isAttackable()) {
            return true;
        }
        return entity.skipAttackInteraction(this);
    }

    private boolean deflectProjectile(final Entity entity) {
        if (entity.is((TagKey) EntityTypeTags.REDIRECTABLE_PROJECTILE) && (entity instanceof Projectile)) {
            Projectile projectile = (Projectile) entity;
            if (projectile.deflect(ProjectileDeflection.AIM_DEFLECT, (Entity) this, EntityReference.of(this), true, 1.0d)) {
                level().playSound((Entity) null, getX(), getY(), getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, getSoundSource());
                return true;
            }
            return false;
        }
        return false;
    }

    private boolean canCriticalAttack(final Entity entity) {
        return (this.fallDistance <= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE || onGround() || onClimbable() || isInWater() || isMobilityRestricted() || isPassenger() || !(entity instanceof LivingEntity) || isSprinting()) ? false : true;
    }

    private boolean isSweepAttack(final boolean fullStrengthAttack, final boolean criticalAttack, final boolean knockbackAttack) {
        if (fullStrengthAttack && !criticalAttack && !knockbackAttack && onGround()) {
            double approximateSpeedSq = getKnownMovement().horizontalDistanceSqr();
            double maxSpeedForSweepAttack = getSpeed() * 2.5d;
            if (approximateSpeedSq < Mth.square(maxSpeedForSweepAttack)) {
                return getItemInHand(InteractionHand.MAIN_HAND).is((TagKey) ItemTags.SWORDS);
            }
            return false;
        }
        return false;
    }

    private void attackVisualEffects(final Entity entity, final boolean criticalAttack, final boolean sweepAttack, final boolean fullStrengthAttack, final boolean stabAttack, final float magicBoost) {
        if (criticalAttack) {
            playServerSideSound(SoundEvents.PLAYER_ATTACK_CRIT);
            crit(entity);
        }
        if (!criticalAttack && !sweepAttack && !stabAttack) {
            playServerSideSound(fullStrengthAttack ? SoundEvents.PLAYER_ATTACK_STRONG : SoundEvents.PLAYER_ATTACK_WEAK);
        }
        if (magicBoost > 0.0f) {
            magicCrit(entity);
        }
    }

    private void damageStatsAndHearts(final Entity entity, final float oldLivingEntityHealth) {
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity) entity;
            float actualDamage = oldLivingEntityHealth - livingEntity.getHealth();
            awardStat(Stats.DAMAGE_DEALT, Math.round(actualDamage * 10.0f));
            if ((level() instanceof ServerLevel) && actualDamage > 2.0f) {
                int count = (int) (actualDamage * 0.5d);
                ((ServerLevel) level()).sendParticles(ParticleTypes.DAMAGE_INDICATOR, entity.getX(), entity.getY(0.5d), entity.getZ(), count, 0.1d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.1d, 0.2d);
            }
        }
    }

    private void itemAttackInteraction(final Entity entity, final ItemStack attackingItemStack, final DamageSource damageSource, final boolean applyToTarget) {
        Entity hurtTarget = entity;
        if (entity instanceof EnderDragonPart) {
            EnderDragonPart enderDragonPart = (EnderDragonPart) entity;
            hurtTarget = enderDragonPart.parentMob;
        }
        boolean itemHurtEnemy = false;
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (hurtTarget instanceof LivingEntity) {
                LivingEntity livingTarget = (LivingEntity) hurtTarget;
                itemHurtEnemy = attackingItemStack.hurtEnemy(livingTarget, this);
            }
            if (applyToTarget) {
                EnchantmentHelper.doPostAttackEffectsWithItemSource(serverLevel, entity, damageSource, attackingItemStack);
            }
        }
        if (!level().isClientSide() && !attackingItemStack.isEmpty() && (hurtTarget instanceof LivingEntity)) {
            if (itemHurtEnemy) {
                attackingItemStack.postHurtEnemy((LivingEntity) hurtTarget, this);
            }
            if (attackingItemStack.isEmpty()) {
                if (attackingItemStack == getMainHandItem()) {
                    setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                } else {
                    setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                }
            }
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void causeExtraKnockback(final Entity entity, final float knockbackAmount, final Vec3 oldMovement, final DamageSource damageSource, final float damage, final boolean comesFromEffect) {
        if (knockbackAmount > 0.0f) {
            if (entity instanceof LivingEntity) {
                LivingEntity livingTarget = (LivingEntity) entity;
                livingTarget.knockback(knockbackAmount, Mth.sin(getYRot() * 0.017453292f), -Mth.cos(getYRot() * 0.017453292f), damageSource, damage, comesFromEffect);
            } else {
                entity.push((-Mth.sin(getYRot() * 0.017453292f)) * knockbackAmount, 0.1d, Mth.cos(getYRot() * 0.017453292f) * knockbackAmount);
            }
            setDeltaMovement(getDeltaMovement().multiply(0.6d, 1.0d, 0.6d));
            setSprinting(false);
        }
        Entity controllingPassengerOrSelf = entity.getControllingPassengerOrSelf();
        if (controllingPassengerOrSelf instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer) controllingPassengerOrSelf;
            if (entity.syncVelocity) {
                serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(entity));
                entity.syncVelocity = false;
                entity.setDeltaMovement(oldMovement);
            }
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public float getVoicePitch() {
        return 1.0f;
    }

    private void doSweepAttack(final Entity entity, final float baseDamage, final DamageSource damageSource, final float attackStrengthScale) {
        playServerSideSound(SoundEvents.PLAYER_ATTACK_SWEEP);
        Level level = level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        float sweepDamage = 1.0f + (((float) getAttributeValue(Attributes.SWEEPING_DAMAGE_RATIO)) * baseDamage);
        List<LivingEntity> nearbyEntities = level().getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(1.0d, 0.25d, 1.0d));
        for (LivingEntity nearby : nearbyEntities) {
            if (nearby != this && nearby != entity && !isAlliedTo(nearby)) {
                if (nearby instanceof ArmorStand) {
                    ArmorStand armorStand = (ArmorStand) nearby;
                    if (armorStand.isMarker()) {
                    }
                }
                if (distanceToSqr(nearby) < 9.0d) {
                    float enchantedDamage = getEnchantedDamage(nearby, sweepDamage, damageSource) * attackStrengthScale;
                    if (nearby.hurtServer(serverLevel, damageSource, enchantedDamage)) {
                        nearby.knockback(0.4000000059604645d, Mth.sin(getYRot() * 0.017453292f), -Mth.cos(getYRot() * 0.017453292f), damageSource, enchantedDamage);
                        EnchantmentHelper.doPostAttackEffects(serverLevel, nearby, damageSource);
                    }
                }
            }
        }
        double dx = -Mth.sin(getYRot() * 0.017453292f);
        double dz = Mth.cos(getYRot() * 0.017453292f);
        serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, getX() + dx, getY(0.5d), getZ() + dz, 0, dx, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, dz, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    protected float getEnchantedDamage(final Entity entity, final float dmg, final DamageSource damageSource) {
        return dmg;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected void doAutoAttackOnTouch(final LivingEntity entity) {
        attack(entity);
    }

    public void crit(final Entity entity) {
    }

    private float baseDamageScaleFactor() {
        float attackStrengthScale = getAttackStrengthScale(0.5f);
        return 0.2f + (attackStrengthScale * attackStrengthScale * 0.8f);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean stabAttack(final EquipmentSlot slot, final Entity target, float baseDamage, final boolean dealsDamage, final boolean dealsKnockback, final boolean dismounts) {
        if (cannotAttack(target)) {
            return false;
        }
        ItemStack weaponItem = getItemBySlot(slot);
        DamageSource damageSource = createAttackSource(weaponItem);
        float magicBoost = getEnchantedDamage(target, baseDamage, damageSource) - baseDamage;
        if (!isUsingItem() || getUsedItemHand().asEquipmentSlot() != slot) {
            magicBoost *= getAttackStrengthScale(0.5f);
            baseDamage *= baseDamageScaleFactor();
        }
        if (dealsKnockback && deflectProjectile(target)) {
            return true;
        }
        float totalDamage = dealsDamage ? baseDamage + magicBoost : 0.0f;
        float oldLivingEntityHealth = 0.0f;
        if (target instanceof LivingEntity) {
            LivingEntity livingTarget = (LivingEntity) target;
            oldLivingEntityHealth = livingTarget.getHealth();
        }
        Vec3 oldMovement = target.getDeltaMovement();
        boolean wasHurt = dealsDamage && target.hurtOrSimulate(damageSource, totalDamage);
        if (dealsKnockback) {
            causeExtraKnockback(target, 0.4f, oldMovement, damageSource, totalDamage, false);
            causeExtraKnockback(target, getKnockback(target, damageSource), oldMovement, damageSource, totalDamage, true);
        }
        boolean dismounted = false;
        if (dismounts && target.isPassenger() && !target.is((TagKey) EntityTypeTags.CANNOT_BE_DISMOUNTED_BY_ITEM_USAGE)) {
            dismounted = true;
            target.stopRiding();
        }
        if (!wasHurt && !dealsKnockback && !dismounted) {
            return false;
        }
        attackVisualEffects(target, false, false, dealsDamage, true, magicBoost);
        setLastHurtMob(target);
        itemAttackInteraction(target, weaponItem, damageSource, wasHurt);
        damageStatsAndHearts(target, oldLivingEntityHealth);
        causeFoodExhaustion(0.1f);
        return true;
    }

    public void magicCrit(final Entity entity) {
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void remove(final Entity.RemovalReason reason) {
        super.remove(reason);
        this.inventoryMenu.removed(this);
        if (hasContainerOpen()) {
            doCloseContainer();
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isClientAuthoritative() {
        return true;
    }

    @Override // net.minecraft.world.entity.Entity
    protected boolean isLocalClientAuthoritative() {
        return isLocalPlayer();
    }

    public boolean isLocalPlayer() {
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    public MoveSimulationType getMoveSimulationType() {
        return MoveSimulationType.AUTHORITATIVE_SIDE_AND_SERVER;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isEffectiveAi() {
        return !level().isClientSide() || isLocalPlayer();
    }

    public GameProfile getGameProfile() {
        return this.gameProfile;
    }

    public NameAndId nameAndId() {
        return new NameAndId(this.gameProfile);
    }

    public Inventory getInventory() {
        return this.inventory;
    }

    public Abilities getAbilities() {
        return this.abilities;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean hasInfiniteMaterials() {
        return this.abilities.instabuild;
    }

    public boolean preventsBlockDrops() {
        return this.abilities.instabuild;
    }

    public void updateTutorialInventoryAction(final ItemStack itemCarried, final ItemStack itemInSlot, final ClickAction clickAction) {
    }

    public boolean hasContainerOpen() {
        return this.containerMenu != this.inventoryMenu;
    }

    public boolean canDropItems() {
        return true;
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/player/Player$BedSleepingProblem.class */
    public static final class BedSleepingProblem extends Record {
        private final Component message;
        public static final BedSleepingProblem TOO_FAR_AWAY = new BedSleepingProblem(Component.translatable("block.minecraft.bed.too_far_away"));
        public static final BedSleepingProblem OBSTRUCTED = new BedSleepingProblem(Component.translatable("block.minecraft.bed.obstructed"));
        public static final BedSleepingProblem OTHER_PROBLEM = new BedSleepingProblem(null);
        public static final BedSleepingProblem NOT_SAFE = new BedSleepingProblem(Component.translatable("block.minecraft.bed.not_safe"));

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.entity.player.Player.BedSleepingProblem.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.player.Player.BedSleepingProblem.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.entity.player.Player.BedSleepingProblem.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.player.Player.BedSleepingProblem.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.entity.player.Player.BedSleepingProblem.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.player.Player.BedSleepingProblem.equals(java.lang.Object):boolean");
        }

        public BedSleepingProblem(Component message) {
            this.message = message;
        }

        public Component message() {
            return this.message;
        }
    }

    public Either<BedSleepingProblem, Unit> startSleepInBed(final AbstractBedBlock bedBlock, final BlockState bedBlockState, final BedRule rule, final BlockPos pos) {
        if (!startSleeping(pos)) {
            return Either.left(BedSleepingProblem.OTHER_PROBLEM);
        }
        this.sleepCounter = 0;
        return Either.right(Unit.INSTANCE);
    }

    public void stopSleepInBed(final boolean forcefulWakeUp, final boolean updateLevelList) {
        super.stopSleeping();
        if ((level() instanceof ServerLevel) && updateLevelList) {
            ((ServerLevel) level()).updateSleepingPlayerList();
        }
        this.sleepCounter = forcefulWakeUp ? 0 : 100;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void stopSleeping() {
        stopSleepInBed(true, true);
    }

    public boolean isSleepingLongEnough() {
        return isSleeping() && this.sleepCounter >= 100;
    }

    public int getSleepTimer() {
        return this.sleepCounter;
    }

    public void sendSystemMessage(final Component message) {
    }

    public void sendOverlayMessage(final Component message) {
    }

    public void awardStat(final Identifier location) {
        awardStat(Stats.CUSTOM.get(location));
    }

    public void awardStat(final Identifier location, final int count) {
        awardStat(Stats.CUSTOM.get(location), count);
    }

    public void awardStat(final Stat<?> stat) {
        awardStat(stat, 1);
    }

    public void awardStat(final Stat<?> stat, final int count) {
    }

    public void resetStat(final Stat<?> stat) {
    }

    public int awardRecipes(final Collection<RecipeHolder<?>> recipes) {
        return 0;
    }

    public void triggerRecipeCrafted(final RecipeHolder<?> recipe, final List<ItemStack> itemStacks) {
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void travel(final Vec3 input) {
        if (isPassenger()) {
            super.travel(input);
            return;
        }
        if (isSwimming()) {
            double lookAngleY = getLookAngle().y;
            double multiplier = lookAngleY < -0.2d ? 0.085d : 0.06d;
            if (lookAngleY <= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE || this.jumping || !level().getFluidState(BlockPos.containing(getX(), (getY() + 1.0d) - 0.1d, getZ())).isEmpty()) {
                Vec3 movement = getDeltaMovement();
                addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, (lookAngleY - movement.y) * multiplier, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
        }
        if (getAbilities().flying) {
            double originalMovementY = getDeltaMovement().y;
            super.travel(input);
            setDeltaMovement(getDeltaMovement().with(Direction.Axis.Y, originalMovementY * 0.6d));
            return;
        }
        super.travel(input);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public boolean canGlide() {
        return !this.abilities.flying && super.canGlide();
    }

    @Override // net.minecraft.world.entity.Entity
    public void updateSwimming() {
        if (this.abilities.flying) {
            setSwimming(false);
        } else {
            super.updateSwimming();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean freeAt(final BlockPos pos) {
        return !level().getBlockState(pos).isSuffocating(level(), pos);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public float getSpeed() {
        return (float) getAttributeValue(Attributes.MOVEMENT_SPEED);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean causeFallDamage(final double fallDistance, final float damageModifier, final DamageSource damageSource) {
        if (this.abilities.mayfly) {
            return false;
        }
        if (fallDistance >= 2.0d) {
            awardStat(Stats.FALL_ONE_CM, (int) Math.round(fallDistance * 100.0d));
        }
        return super.causeFallDamage(fallDistance, damageModifier, damageSource);
    }

    public boolean tryToStartFallFlying() {
        if (!isFallFlying() && canGlide() && !isInLiquid()) {
            startFallFlying();
            return true;
        }
        return false;
    }

    public void startFallFlying() {
        setSharedFlag(7, true);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void onEnterFluid(final Holder<Fluid> fluid) {
        if (!isSpectator()) {
            super.onEnterFluid(fluid);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos onPos, final BlockState onState) {
        if (isInSwimmableLiquid()) {
            waterSwimSound();
            playMuffledStepSound(onState);
            return;
        }
        BlockPos primaryStepSoundPos = getPrimaryStepSoundBlockPos(onPos);
        if (!onPos.equals(primaryStepSoundPos)) {
            BlockState primaryStepState = level().getBlockState(primaryStepSoundPos);
            if (primaryStepState.is((TagKey) BlockTags.COMBINATION_STEP_SOUND_BLOCKS)) {
                playCombinationStepSounds(primaryStepState, onState);
                return;
            } else {
                super.playStepSound(primaryStepSoundPos, primaryStepState);
                return;
            }
        }
        super.playStepSound(onPos, onState);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public LivingEntity.Fallsounds getFallSounds() {
        return new LivingEntity.Fallsounds(SoundEvents.PLAYER_SMALL_FALL, SoundEvents.PLAYER_BIG_FALL);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean killedEntity(final ServerLevel level, final LivingEntity entity, final DamageSource source) {
        awardStat(Stats.ENTITY_KILLED.get(entity.getType()));
        return true;
    }

    @Override // net.minecraft.world.entity.Entity
    public void makeStuckInBlock(final BlockState blockState, final Vec3 speedMultiplier) {
        if (!this.abilities.flying) {
            super.makeStuckInBlock(blockState, speedMultiplier);
        }
        tryResetCurrentImpulseContext();
    }

    public void giveExperiencePoints(final int i) {
        increaseScore(i);
        this.experienceProgress += i / getXpNeededForNextLevel();
        this.totalExperience = Math.clamp(this.totalExperience + i, 0, Integer.MAX_VALUE);
        while (this.experienceProgress < 0.0f) {
            float remaining = this.experienceProgress * getXpNeededForNextLevel();
            if (this.experienceLevel > 0) {
                giveExperienceLevels(-1);
                this.experienceProgress = 1.0f + (remaining / getXpNeededForNextLevel());
            } else {
                giveExperienceLevels(-1);
                this.experienceProgress = 0.0f;
            }
        }
        while (this.experienceProgress >= 1.0f) {
            this.experienceProgress = (this.experienceProgress - 1.0f) * getXpNeededForNextLevel();
            giveExperienceLevels(1);
            this.experienceProgress /= getXpNeededForNextLevel();
        }
    }

    public int getEnchantmentSeed() {
        return this.enchantmentSeed;
    }

    public void onEnchantmentPerformed(final ItemStack itemStack, final int enchantmentCost) {
        this.experienceLevel -= enchantmentCost;
        if (this.experienceLevel < 0) {
            this.experienceLevel = 0;
            this.experienceProgress = 0.0f;
            this.totalExperience = 0;
        }
        this.enchantmentSeed = this.random.nextInt();
    }

    public void giveExperienceLevels(final int amount) {
        this.experienceLevel = IntMath.saturatedAdd(this.experienceLevel, amount);
        if (this.experienceLevel < 0) {
            this.experienceLevel = 0;
            this.experienceProgress = 0.0f;
            this.totalExperience = 0;
        }
        if (amount > 0 && this.experienceLevel % 5 == 0 && this.lastLevelUpTime < this.tickCount - 100.0f) {
            float vol = this.experienceLevel > 30 ? 1.0f : this.experienceLevel / 30.0f;
            level().playSound((Entity) null, getX(), getY(), getZ(), SoundEvents.PLAYER_LEVELUP, getSoundSource(), vol * 0.75f, 1.0f);
            this.lastLevelUpTime = this.tickCount;
        }
    }

    public int getXpNeededForNextLevel() {
        if (this.experienceLevel >= 30) {
            return InputConstants.KEY_F21 + ((this.experienceLevel - 30) * 9);
        }
        if (this.experienceLevel >= 15) {
            return 37 + ((this.experienceLevel - 15) * 5);
        }
        return 7 + (this.experienceLevel * 2);
    }

    public void causeFoodExhaustion(final float amount) {
        if (!this.abilities.invulnerable && !level().isClientSide()) {
            this.foodData.addExhaustion(amount);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean hasEnoughFoodToDoExhaustiveManoeuvres() {
        return getFoodData().hasEnoughFood() || getAbilities().mayfly;
    }

    public FoodData getFoodData() {
        return this.foodData;
    }

    public boolean canEat(final boolean canAlwaysEat) {
        return this.abilities.invulnerable || canAlwaysEat || this.foodData.needsFood();
    }

    public boolean mayBuild() {
        return this.abilities.mayBuild;
    }

    public boolean mayUseItemAt(final BlockPos pos, final Direction direction, final ItemStack itemStack) {
        if (this.abilities.mayBuild) {
            return true;
        }
        BlockPos target = pos.relative(direction.getOpposite());
        BlockInWorld block = new BlockInWorld(level(), target, false);
        return itemStack.canPlaceOnBlockInAdventureMode(block);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected int getBaseExperienceReward(final ServerLevel level) {
        if (((Boolean) level.getGameRules().get(GameRules.KEEP_INVENTORY)).booleanValue() || isSpectator()) {
            return 0;
        }
        return Math.min(this.experienceLevel * 7, 100);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected boolean isAlwaysExperienceDropper() {
        return true;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean shouldShowName() {
        return true;
    }

    @Override // net.minecraft.world.entity.Entity
    protected Entity.MovementEmission getMovementEmission() {
        return (this.abilities.flying || (onGround() && isDiscrete())) ? Entity.MovementEmission.NONE : Entity.MovementEmission.ALL;
    }

    public void onUpdateAbilities() {
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.world.Nameable
    public Component getName() {
        return Component.literal(this.gameProfile.name());
    }

    @Override // net.minecraft.world.Nameable
    public String getPlainTextName() {
        return this.gameProfile.name();
    }

    public PlayerEnderChestContainer getEnderChestInventory() {
        return this.enderChestInventory;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected boolean doesEmitEquipEvent(final EquipmentSlot slot) {
        return slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR;
    }

    public boolean addItem(final ItemStack itemStack) {
        return this.inventory.add(itemStack);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isSpectator() {
        return gameMode() == GameType.SPECTATOR;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean isPickable() {
        return !isSpectator() && super.isPickable();
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isSwimming() {
        return (this.abilities.flying || isSpectator() || !super.isSwimming()) ? false : true;
    }

    public boolean isCreative() {
        return gameMode() == GameType.CREATIVE;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isPushedByFluid() {
        return !this.abilities.flying;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isPushedByExplosions() {
        return !isSpectator() && !(isCreative() && this.abilities.flying) && super.isPushedByExplosions();
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.world.Nameable, net.minecraft.world.scores.ScoreHolder
    public Component getDisplayName() {
        MutableComponent result = PlayerTeam.formatNameForTeam(getTeam(), getName());
        return decorateDisplayNameComponent(result);
    }

    private MutableComponent decorateDisplayNameComponent(final MutableComponent nameComponent) {
        String name = getGameProfile().name();
        return nameComponent.withStyle(s -> {
            return s.withClickEvent(new ClickEvent.SuggestCommand("/tell " + name + " ")).withHoverEvent(createHoverEvent()).withInsertion(name);
        });
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.world.scores.ScoreHolder
    public String getScoreboardName() {
        return getGameProfile().name();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected void internalSetAbsorptionAmount(final float absorptionAmount) {
        getEntityData().set(DATA_PLAYER_ABSORPTION_ID, Float.valueOf(absorptionAmount));
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public float getAbsorptionAmount() {
        return ((Float) getEntityData().get(DATA_PLAYER_ABSORPTION_ID)).floatValue();
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.world.entity.SlotProvider
    public SlotAccess getSlot(final int slot) {
        if (slot == 499) {
            return new SlotAccess(this) { // from class: net.minecraft.world.entity.player.Player.1
                final /* synthetic */ Player this$0;

                {
                    Objects.requireNonNull(this);
                    this.this$0 = this;
                }

                @Override // net.minecraft.world.entity.SlotAccess
                public ItemStack get() {
                    return this.this$0.containerMenu.getCarried();
                }

                @Override // net.minecraft.world.entity.SlotAccess
                public boolean set(final ItemStack itemStack) {
                    this.this$0.containerMenu.setCarried(itemStack);
                    return true;
                }
            };
        }
        final int craftSlot = slot - 500;
        if (craftSlot >= 0 && craftSlot < 4) {
            return new SlotAccess(this) { // from class: net.minecraft.world.entity.player.Player.2
                final /* synthetic */ Player this$0;

                {
                    Objects.requireNonNull(this);
                    this.this$0 = this;
                }

                @Override // net.minecraft.world.entity.SlotAccess
                public ItemStack get() {
                    return this.this$0.inventoryMenu.getCraftSlots().getItem(craftSlot);
                }

                @Override // net.minecraft.world.entity.SlotAccess
                public boolean set(final ItemStack itemStack) {
                    this.this$0.inventoryMenu.getCraftSlots().setItem(craftSlot, itemStack);
                    this.this$0.inventoryMenu.slotsChanged(this.this$0.inventory);
                    return true;
                }
            };
        }
        if (slot >= 0 && slot < this.inventory.getNonEquipmentItems().size()) {
            return this.inventory.getSlot(slot);
        }
        int enderSlot = slot - 200;
        if (enderSlot >= 0 && enderSlot < this.enderChestInventory.getContainerSize()) {
            return this.enderChestInventory.getSlot(enderSlot);
        }
        return super.getSlot(slot);
    }

    public boolean isReducedDebugInfo() {
        return this.reducedDebugInfo;
    }

    public void setReducedDebugInfo(final boolean reducedDebugInfo) {
        this.reducedDebugInfo = reducedDebugInfo;
    }

    @Override // net.minecraft.world.entity.Entity
    public void setRemainingFireTicks(final int remainingTicks) {
        super.setRemainingFireTicks(this.abilities.invulnerable ? Math.min(remainingTicks, 1) : remainingTicks);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static Optional<Parrot.Variant> extractParrotVariant(final CompoundTag tag) {
        if (!tag.isEmpty()) {
            EntityType<?> entityType = (EntityType) tag.read("id", EntityType.CODEC).orElse(null);
            if (entityType == EntityTypes.PARROT) {
                return tag.read(Axolotl.VARIANT_TAG, Parrot.Variant.LEGACY_CODEC);
            }
        }
        return Optional.empty();
    }

    protected static OptionalInt convertParrotVariant(final Optional<Parrot.Variant> variant) {
        return (OptionalInt) variant.map(v -> {
            return OptionalInt.of(v.getId());
        }).orElse(OptionalInt.empty());
    }

    private static Optional<Parrot.Variant> convertParrotVariant(final OptionalInt variant) {
        if (variant.isPresent()) {
            return Optional.of(Parrot.Variant.byId(variant.getAsInt()));
        }
        return Optional.empty();
    }

    public void setShoulderParrotLeft(final Optional<Parrot.Variant> variant) {
        this.entityData.set(DATA_SHOULDER_PARROT_LEFT, convertParrotVariant(variant));
    }

    public Optional<Parrot.Variant> getShoulderParrotLeft() {
        return convertParrotVariant((OptionalInt) this.entityData.get(DATA_SHOULDER_PARROT_LEFT));
    }

    public void setShoulderParrotRight(final Optional<Parrot.Variant> variant) {
        this.entityData.set(DATA_SHOULDER_PARROT_RIGHT, convertParrotVariant(variant));
    }

    public Optional<Parrot.Variant> getShoulderParrotRight() {
        return convertParrotVariant((OptionalInt) this.entityData.get(DATA_SHOULDER_PARROT_RIGHT));
    }

    public float getCurrentItemAttackStrengthDelay() {
        return (float) ((1.0d / getAttributeValue(Attributes.ATTACK_SPEED)) * 20.0d);
    }

    public boolean cannotAttackWithItem(final ItemStack itemStack, final int tolerance) {
        float requiredStrength = ((Float) itemStack.getOrDefault(DataComponents.MINIMUM_ATTACK_CHARGE, Float.valueOf(0.0f))).floatValue();
        float optimisticStrength = (this.attackStrengthTicker + tolerance) / getCurrentItemAttackStrengthDelay();
        return requiredStrength > 0.0f && optimisticStrength < requiredStrength;
    }

    public float getAttackStrengthScale(final float a) {
        return Math.clamp((this.attackStrengthTicker + a) / getCurrentItemAttackStrengthDelay(), 0.0f, 1.0f);
    }

    public float getItemSwapScale(final float a) {
        return Math.clamp((this.itemSwapTicker + a) / getCurrentItemAttackStrengthDelay(), 0.0f, 1.0f);
    }

    public void resetAttackStrengthTicker() {
        this.attackStrengthTicker = 0;
        this.itemSwapTicker = 0;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void onAttack() {
        resetOnlyAttackStrengthTicker();
        super.onAttack();
    }

    public void resetOnlyAttackStrengthTicker() {
        this.attackStrengthTicker = 0;
    }

    public void cancelUsingItem() {
        stopUsingItem();
    }

    public ItemCooldowns getCooldowns() {
        return this.cooldowns;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public float getBlockSpeedFactor() {
        if (this.abilities.flying || isFallFlying()) {
            return 1.0f;
        }
        return super.getBlockSpeedFactor();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public float getLuck() {
        return (float) getAttributeValue(Attributes.LUCK);
    }

    public boolean canUseGameMasterBlocks() {
        return this.abilities.instabuild && permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
    }

    public PermissionSet permissions() {
        return PermissionSet.NO_PERMISSIONS;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public ImmutableList<Pose> getDismountPoses() {
        return ImmutableList.of(Pose.STANDING, Pose.CROUCHING, Pose.SWIMMING);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public ItemStack getProjectile(final ItemStack heldWeapon) {
        if (!(heldWeapon.getItem() instanceof ProjectileWeaponItem)) {
            return ItemStack.EMPTY;
        }
        Predicate<ItemStack> supportedProjectiles = ((ProjectileWeaponItem) heldWeapon.getItem()).getSupportedHeldProjectiles();
        ItemStack heldProjectile = ProjectileWeaponItem.getHeldProjectile(this, supportedProjectiles);
        if (!heldProjectile.isEmpty()) {
            return heldProjectile;
        }
        Predicate<ItemStack> supportedProjectiles2 = ((ProjectileWeaponItem) heldWeapon.getItem()).getAllSupportedProjectiles();
        for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            ItemStack itemStack = this.inventory.getItem(i);
            if (supportedProjectiles2.test(itemStack)) {
                return itemStack;
            }
        }
        return hasInfiniteMaterials() ? new ItemStack(Items.ARROW) : ItemStack.EMPTY;
    }

    @Override // net.minecraft.world.entity.Entity
    public Vec3 getRopeHoldPosition(final float partialTickTime) {
        float zRot;
        double xOff = 0.22d * (getMainArm() == HumanoidArm.RIGHT ? -1.0d : 1.0d);
        float xRot = Mth.lerp(partialTickTime * 0.5f, getXRot(), this.xRotO) * 0.017453292f;
        float yRot = Mth.lerp(partialTickTime, this.yBodyRotO, this.yBodyRot) * 0.017453292f;
        if (isFallFlying() || isAutoSpinAttack()) {
            Vec3 lookAngle = getViewVector(partialTickTime);
            Vec3 movement = getDeltaMovement();
            double speedLen = movement.horizontalDistanceSqr();
            double lookLen = lookAngle.horizontalDistanceSqr();
            if (speedLen > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && lookLen > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                double dot = ((movement.x * lookAngle.x) + (movement.z * lookAngle.z)) / Math.sqrt(speedLen * lookLen);
                double sign = (movement.x * lookAngle.z) - (movement.z * lookAngle.x);
                zRot = (float) (Math.signum(sign) * Math.acos(dot));
            } else {
                zRot = 0.0f;
            }
            return getPosition(partialTickTime).add(new Vec3(xOff, -0.11d, 0.85d).zRot(-zRot).xRot(-xRot).yRot(-yRot));
        } else if (isVisuallySwimming()) {
            return getPosition(partialTickTime).add(new Vec3(xOff, 0.2d, -0.15d).xRot(-xRot).yRot(-yRot));
        } else {
            double yOff = getBoundingBox().getYsize() - 1.0d;
            double zOff = isCrouching() ? -0.2d : 0.07d;
            return getPosition(partialTickTime).add(new Vec3(xOff, yOff, zOff).yRot(-yRot));
        }
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.world.level.entity.EntityAccess
    public boolean isAlwaysTicking() {
        return true;
    }

    public boolean isScoping() {
        return isUsingItem() && getUseItem().is((ItemStack) Items.SPYGLASS);
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.world.level.entity.EntityAccess
    public boolean shouldBeSaved() {
        return false;
    }

    public Optional<GlobalPos> getLastDeathLocation() {
        return this.lastDeathLocation;
    }

    public void setLastDeathLocation(final Optional<GlobalPos> pos) {
        this.lastDeathLocation = pos;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public float getHurtDir() {
        return this.hurtDir;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void animateHurt(final float yaw) {
        super.animateHurt(yaw);
        this.hurtDir = yaw;
    }

    public boolean isMobilityRestricted() {
        return hasEffect(MobEffects.BLINDNESS);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean canSprint() {
        return true;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected float getFlyingSpeed() {
        return (!this.abilities.flying || isPassenger()) ? isSprinting() ? 0.025999999f : 0.02f : isSprinting() ? this.abilities.getFlyingSpeed() * 2.0f : this.abilities.getFlyingSpeed();
    }

    @Override // net.minecraft.world.entity.ContainerUser
    public boolean hasContainerOpen(final ContainerOpenersCounter container, final BlockPos blockPos) {
        return container.isOwnContainer(this);
    }

    @Override // net.minecraft.world.entity.ContainerUser
    public double getContainerInteractionRange() {
        return blockInteractionRange();
    }

    public double blockInteractionRange() {
        return getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE);
    }

    public double entityInteractionRange() {
        return getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE);
    }

    public boolean isWithinEntityInteractionRange(final Entity entity, final double buffer) {
        if (entity.isRemoved()) {
            return false;
        }
        return isWithinEntityInteractionRange(entity.getBoundingBox(), buffer);
    }

    public boolean isWithinEntityInteractionRange(final AABB aabb, final double buffer) {
        double maxRange = entityInteractionRange() + buffer;
        double distanceToSq = aabb.distanceToSqr(getEyePosition());
        return distanceToSq < maxRange * maxRange;
    }

    public boolean isWithinAttackRange(final ItemStack weaponItem, final AABB aabb, final double buffer) {
        return getAttackRangeWith(weaponItem).isInRange(this, aabb, buffer);
    }

    public boolean isWithinBlockInteractionRange(final BlockPos pos, final double buffer) {
        double maxRange = blockInteractionRange() + buffer;
        return new AABB(pos).distanceToSqr(getEyePosition()) < maxRange * maxRange;
    }

    public boolean shouldRotateWithMinecart() {
        return false;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean onClimbable() {
        if (this.abilities.flying) {
            return false;
        }
        return super.onClimbable();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public MoreObjects.ToStringHelper debugInfoBuilder(final boolean includeLevelName) {
        Vec3 position = position();
        MoreObjects.ToStringHelper result = MoreObjects.toStringHelper(this).add(JigsawBlockEntity.NAME, getPlainTextName()).add("id", getId()).add("pos", String.format(Locale.ROOT, "[%.2f,%.2f,%.2f]", Double.valueOf(position.x), Double.valueOf(position.y), Double.valueOf(position.z))).add("mode", gameMode()).add("permission", printPlayerPermissions(permissions()));
        if (includeLevelName) {
            result.add("level", level());
        }
        return result;
    }

    public String debugInfo(final boolean includeLevelName) {
        return debugInfoBuilder(includeLevelName).toString();
    }

    private static String printPlayerPermissions(final PermissionSet permissions) {
        if (permissions.hasPermission(Permissions.COMMANDS_OWNER)) {
            return "owner";
        }
        if (permissions.hasPermission(Permissions.COMMANDS_ADMIN)) {
            return "admin";
        }
        if (permissions.hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
            return "gamemaster";
        }
        if (permissions.hasPermission(Permissions.COMMANDS_MODERATOR)) {
            return "moderator";
        }
        return "none";
    }

    @Override // net.minecraft.world.entity.Avatar
    public ResolvableProfile getProfile() {
        return ResolvableProfile.createResolved(this.gameProfile);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public DamageSource createDamageSource() {
        return damageSources().playerAttack(this);
    }
}
