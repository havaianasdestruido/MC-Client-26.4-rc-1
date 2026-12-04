package net.minecraft.world.entity;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Objects;
import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.doubles.DoubleDoubleImmutablePair;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.network.protocol.game.ClientboundSwingAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.waypoints.ServerWaypointManager;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.BlockUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.Prediction;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.CombatTracker;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.DeathProtection;
import net.minecraft.world.item.component.KineticWeapon;
import net.minecraft.world.item.component.MobVisibility;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.effects.EnchantmentLocationBasedEffect;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HoneyBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.waypoints.Waypoint;
import net.minecraft.world.waypoints.WaypointTransmitter;
import org.jetbrains.annotations.Contract;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/entity/LivingEntity.class */
public abstract class LivingEntity extends Entity implements Attackable, WaypointTransmitter {
    private static final String TAG_ACTIVE_EFFECTS = "active_effects";
    public static final String TAG_ATTRIBUTES = "attributes";
    public static final String TAG_SLEEPING_POS = "sleeping_pos";
    public static final String TAG_EQUIPMENT = "equipment";
    public static final String TAG_BRAIN = "Brain";
    public static final String TAG_FALL_FLYING = "FallFlying";
    public static final String TAG_HURT_TIME = "HurtTime";
    public static final String TAG_DEATH_TIME = "DeathTime";
    public static final String TAG_HEALTH = "Health";
    public static final int EQUIPMENT_SLOT_OFFSET = 98;
    public static final int ARMOR_SLOT_OFFSET = 100;
    public static final int BODY_ARMOR_OFFSET = 105;
    public static final int SADDLE_OFFSET = 106;
    public static final int PLAYER_HURT_EXPERIENCE_TIME = 100;
    private static final int DAMAGE_SOURCE_TIMEOUT = 40;
    public static final double MIN_MOVEMENT_DISTANCE = 0.003d;
    public static final double DEFAULT_BASE_GRAVITY = 0.08d;
    public static final int DEATH_DURATION = 20;
    protected static final float INPUT_FRICTION = 0.98f;
    private static final int TICKS_PER_ELYTRA_FREE_FALL_EVENT = 10;
    private static final int FREE_FALL_EVENTS_PER_ELYTRA_BREAK = 2;
    public static final float BASE_JUMP_POWER = 0.42f;
    protected static final float DEFAULT_KNOCKBACK = 0.4f;
    protected static final int DAMAGE_COOLDOWN_DURATION = 20;
    protected static final int HURT_DURATION_TICKS = 10;
    private static final double CLIMBING_VERTICAL_SPEED = 0.2d;
    private static final float SWIM_AMOUNT_PER_TICK = 0.09f;
    private static final double MAX_LINE_OF_SIGHT_TEST_RANGE = 128.0d;
    protected static final int LIVING_ENTITY_FLAG_IS_USING = 1;
    protected static final int LIVING_ENTITY_FLAG_OFF_HAND = 2;
    protected static final int LIVING_ENTITY_FLAG_SPIN_ATTACK = 4;
    private static final int PARTICLE_FREQUENCY_WHEN_INVISIBLE = 15;
    public static final float EXTRA_RENDER_CULLING_SIZE_WITH_BIG_HAT = 0.5f;
    public static final float DEFAULT_BABY_SCALE = 0.5f;
    protected static final float SWIMMING_VERTICAL_SPEED = 0.04f;
    private static final int HEAD_LERP_STEPS = 3;
    private static final int CURRENT_IMPULSE_CONTEXT_RESET_GRACE_TIME_TICKS = 40;
    private static final int DEFAULT_CURRENT_IMPULSE_CONTEXT_RESET_GRACE_TIME = 0;
    public static final float BASE_HORIZONTAL_AIR_DRAG = 0.91f;
    public static final float BASE_VERTICAL_AIR_DRAG = 0.98f;
    public static final float SPRINTING_WATER_DRAG = 0.9f;
    public static final float LAVA_SHALLOW_VERTICAL_DRAG = 0.8f;
    public static final float DOLPHINS_GRACE_WATER_DRAG = 0.96f;
    public static final float FLYING_AIR_DRAG = 0.91f;
    public static final float FLYING_VERTICAL_AIR_DRAG = 0.91f;
    public static final float ELYTRA_HORIZONTAL_AIR_DRAG = 0.99f;
    public static final float ELYTRA_VERTICAL_AIR_DRAG = 0.98f;
    public static final float BASE_SWIM_SPEED = 0.02f;
    private int currentImpulseContextResetGraceTime;
    private final AttributeMap attributes;
    private final CombatTracker combatTracker;
    private final Map<Holder<MobEffect>, MobEffectInstance> activeEffects;
    private final Map<EquipmentSlot, ItemStack> lastEquipmentItems;
    private final SwingState swingState;
    private boolean discardFriction;
    public int removeArrowTime;
    public int removeStingerTime;
    public int hurtTime;
    public int hurtDuration;
    public int deathTime;
    public int damageCooldownTime;
    protected int attackStrengthTicker;
    protected int itemSwapTicker;
    public final WalkAnimationState walkAnimation;
    public float yBodyRot;
    public float yBodyRotO;
    public float yHeadRot;
    public float yHeadRotO;
    public final ElytraAnimationState elytraAnimationState;
    protected EntityReference<Player> lastHurtByPlayer;
    protected int lastHurtByPlayerMemoryTime;
    protected boolean dead;
    protected int noActionTime;
    protected float lastHurt;
    protected boolean jumping;
    public float xxa;
    public float yya;
    public float zza;
    protected double lerpYHeadRot;
    protected int lerpHeadSteps;
    private boolean effectsDirty;
    private EntityReference<LivingEntity> lastHurtByMob;
    private int lastHurtByMobTimestamp;
    private LivingEntity lastHurtMob;
    private int lastHurtMobTimestamp;
    private float speed;
    private int noJumpDelay;
    private float absorptionAmount;
    protected ItemStack useItem;
    protected int useItemRemaining;
    protected int fallFlyTicks;
    private long lastKineticHitFeedbackTime;
    private BlockPos lastPos;
    private Optional<BlockPos> lastClimbablePos;
    private DamageSource lastDamageSource;
    private long lastDamageStamp;
    protected int autoSpinAttackTicks;
    protected float autoSpinAttackDmg;
    protected ItemStack autoSpinAttackItemStack;
    protected Object2LongMap<Entity> recentKineticEnemies;
    private float swimAmount;
    private float swimAmountO;
    protected Brain<?> brain;
    private boolean skipDropExperience;
    private final EnumMap<EquipmentSlot, Reference2ObjectMap<Enchantment, Set<EnchantmentLocationBasedEffect>>> activeLocationDependentEnchantments;
    protected final EntityEquipment equipment;
    private Waypoint.Icon locatorBarIcon;
    public Vec3 currentImpulseImpactPos;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Identifier SPEED_MODIFIER_POWDER_SNOW_ID = Identifier.withDefaultNamespace("powder_snow");
    private static final Identifier SPRINTING_MODIFIER_ID = Identifier.withDefaultNamespace("sprinting");
    private static final AttributeModifier SPEED_MODIFIER_SPRINTING = new AttributeModifier(SPRINTING_MODIFIER_ID, 0.30000001192092896d, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    protected static final EntityDataAccessor<Byte> DATA_LIVING_ENTITY_FLAGS = SynchedEntityData.defineId(LivingEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Float> DATA_HEALTH_ID = SynchedEntityData.defineId(LivingEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<List<ParticleOptions>> DATA_EFFECT_PARTICLES = SynchedEntityData.defineId(LivingEntity.class, EntityDataSerializers.PARTICLES);
    private static final EntityDataAccessor<Boolean> DATA_EFFECT_AMBIENCE_ID = SynchedEntityData.defineId(LivingEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_ARROW_COUNT_ID = SynchedEntityData.defineId(LivingEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_STINGER_COUNT_ID = SynchedEntityData.defineId(LivingEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Optional<BlockPos>> SLEEPING_POS_ID = SynchedEntityData.defineId(LivingEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    protected static final EntityDimensions SLEEPING_DIMENSIONS = EntityDimensions.fixed(0.2f, 0.2f).withEyeHeight(0.2f);
    public static final Predicate<LivingEntity> PLAYER_NOT_WEARING_DISGUISE_ITEM = livingEntity -> {
        if (!(livingEntity instanceof Player)) {
            return true;
        }
        Player player = (Player) livingEntity;
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        return !helmet.is((TagKey) ItemTags.GAZE_DISGUISE_EQUIPMENT);
    };

    public abstract HumanoidArm getMainArm();

    /* JADX INFO: Access modifiers changed from: protected */
    public LivingEntity(final EntityType<? extends LivingEntity> type, final Level level) {
        super(type, level);
        this.currentImpulseContextResetGraceTime = 0;
        this.combatTracker = new CombatTracker(this);
        this.activeEffects = new HashMap();
        this.lastEquipmentItems = Util.makeEnumMap(EquipmentSlot.class, slot -> {
            return ItemStack.EMPTY;
        });
        this.swingState = new SwingState();
        this.discardFriction = false;
        this.walkAnimation = new WalkAnimationState();
        this.elytraAnimationState = new ElytraAnimationState(this);
        this.effectsDirty = true;
        this.useItem = ItemStack.EMPTY;
        this.lastKineticHitFeedbackTime = -2147483648L;
        this.lastClimbablePos = Optional.empty();
        this.activeLocationDependentEnchantments = new EnumMap<>(EquipmentSlot.class);
        this.locatorBarIcon = new Waypoint.Icon();
        this.attributes = new AttributeMap(DefaultAttributes.getSupplier(type));
        setHealth(getMaxHealth());
        this.equipment = createEquipment();
        this.blocksBuilding = true;
        reapplyPosition();
        setYRot(this.random.nextFloat() * 360.0f);
        this.yHeadRot = getYRot();
        this.brain = makeBrain(Brain.Packed.EMPTY);
    }

    @Override // net.minecraft.world.entity.ItemOwner
    public LivingEntity asLivingEntity() {
        return this;
    }

    @Contract(pure = true)
    protected EntityEquipment createEquipment() {
        return new EntityEquipment();
    }

    public Brain<? extends LivingEntity> getBrain() {
        return this.brain;
    }

    protected Brain<? extends LivingEntity> makeBrain(final Brain.Packed packedBrain) {
        return new Brain<>();
    }

    @Override // net.minecraft.world.entity.Entity
    public void kill(final ServerLevel level) {
        hurtServer(level, damageSources().genericKill(), Float.MAX_VALUE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        entityData.define(DATA_LIVING_ENTITY_FLAGS, (byte) 0);
        entityData.define(DATA_EFFECT_PARTICLES, List.of());
        entityData.define(DATA_EFFECT_AMBIENCE_ID, false);
        entityData.define(DATA_ARROW_COUNT_ID, 0);
        entityData.define(DATA_STINGER_COUNT_ID, 0);
        entityData.define(DATA_HEALTH_ID, Float.valueOf(1.0f));
        entityData.define(SLEEPING_POS_ID, Optional.empty());
    }

    public static AttributeSupplier.Builder createLivingAttributes() {
        return AttributeSupplier.builder().add(Attributes.MAX_HEALTH).add(Attributes.KNOCKBACK_RESISTANCE).add(Attributes.MOVEMENT_SPEED).add(Attributes.ARMOR).add(Attributes.ARMOR_TOUGHNESS).add(Attributes.MAX_ABSORPTION).add(Attributes.STEP_HEIGHT).add(Attributes.SCALE).add(Attributes.GRAVITY).add(Attributes.SAFE_FALL_DISTANCE).add(Attributes.FALL_DAMAGE_MULTIPLIER).add(Attributes.JUMP_STRENGTH).add(Attributes.ENTITY_INTERACTION_RANGE).add(Attributes.OXYGEN_BONUS).add(Attributes.BURNING_TIME).add(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE).add(Attributes.WATER_MOVEMENT_EFFICIENCY).add(Attributes.MOVEMENT_EFFICIENCY).add(Attributes.ATTACK_KNOCKBACK).add(Attributes.CAMERA_DISTANCE).add(Attributes.WAYPOINT_TRANSMIT_RANGE).add(Attributes.BOUNCINESS).add(Attributes.AIR_DRAG_MODIFIER).add(Attributes.FRICTION_MODIFIER).add(Attributes.NAME_TAG_DISTANCE).add(Attributes.BELOW_NAME_DISTANCE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void checkFallDamage(final boolean onGround, final BlockState onState, final BlockPos pos) {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            if (onGround && this.fallDistance > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                onChangedBlock(level2, pos);
                double power = Math.max(0, Mth.floor(calculateFallPower(this.fallDistance)));
                if (power > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && !onState.isAir()) {
                    double x = getX();
                    double y = getY();
                    double z = getZ();
                    BlockPos entityPos = blockPosition();
                    if (pos.getX() != entityPos.getX() || pos.getZ() != entityPos.getZ()) {
                        double xDiff = (x - pos.getX()) - 0.5d;
                        double zDiff = (z - pos.getZ()) - 0.5d;
                        double maxDiff = Math.max(Math.abs(xDiff), Math.abs(zDiff));
                        x = pos.getX() + 0.5d + ((xDiff / maxDiff) * 0.5d);
                        z = pos.getZ() + 0.5d + ((zDiff / maxDiff) * 0.5d);
                    }
                    double scale = Math.min(0.20000000298023224d + (power / 15.0d), 2.5d);
                    int particles = (int) (150.0d * scale);
                    level2.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, onState), x, y, z, particles, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.15000000596046448d);
                }
            }
        }
        super.checkFallDamage(onGround, onState, pos);
        if (onGround) {
            this.lastClimbablePos = Optional.empty();
        }
    }

    public boolean canBreatheUnderwater() {
        return is((TagKey) EntityTypeTags.CAN_BREATHE_UNDER_WATER);
    }

    public float getSwimAmount(final float a) {
        return Mth.lerp(a, this.swimAmountO, this.swimAmount);
    }

    public boolean hasLandedInLiquid() {
        return getDeltaMovement().y() < 9.999999747378752E-6d && isInLiquid();
    }

    @Override // net.minecraft.world.entity.Entity
    public void baseTick() {
        this.swingState.tick();
        if (this.firstTick) {
            getSleepingPos().ifPresent(bedPosition -> {
                if (!setPosToBed(bedPosition)) {
                    stopSleeping();
                }
            });
        }
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            EnchantmentHelper.tickEffects(serverLevel, this);
        }
        super.baseTick();
        ProfilerFiller profiler = Profiler.get();
        profiler.push("livingEntityBaseTick");
        if (isAlive()) {
            Level level2 = level();
            if (level2 instanceof ServerLevel) {
                ServerLevel level3 = (ServerLevel) level2;
                boolean isPlayer = this instanceof Player;
                if (isInWall()) {
                    hurtServer(level3, damageSources().inWall(), 1.0f);
                } else if (isPlayer && !level3.getWorldBorder().isWithinBounds(getBoundingBox())) {
                    double dist = level3.getWorldBorder().getDistanceToBorder(this) + level3.getWorldBorder().getSafeZone();
                    if (dist < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                        double damagePerBlock = level3.getWorldBorder().getDamagePerBlock();
                        if (damagePerBlock > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                            hurtServer(level3, damageSources().outOfBorder(), Math.max(1, Mth.floor((-dist) * damagePerBlock)));
                        }
                    }
                }
                if (isEyeInFluid(FluidTags.WATER) && !level3.getBlockState(BlockPos.containing(getX(), getEyeY(), getZ())).is((BlockState) Blocks.BUBBLE_COLUMN)) {
                    boolean canDrownInWater = (canBreatheUnderwater() || MobEffectUtil.hasWaterBreathing(this) || (isPlayer && ((Player) this).getAbilities().invulnerable)) ? false : true;
                    if (canDrownInWater) {
                        setAirSupply(decreaseAirSupply(getAirSupply()));
                        if (shouldTakeDrowningDamage()) {
                            setAirSupply(0);
                            level3.broadcastEntityEvent(this, (byte) 67);
                            hurtServer(level3, damageSources().drown(), 2.0f);
                        }
                    } else if (getAirSupply() < getMaxAirSupply() && MobEffectUtil.shouldEffectsRefillAirsupply(this)) {
                        setAirSupply(increaseAirSupply(getAirSupply()));
                    }
                    if (isPassenger() && getVehicle() != null && getVehicle().dismountsUnderwater()) {
                        stopRiding();
                    }
                } else if (getAirSupply() < getMaxAirSupply()) {
                    setAirSupply(increaseAirSupply(getAirSupply()));
                }
                BlockPos pos = blockPosition();
                if (!Objects.equal(this.lastPos, pos)) {
                    this.lastPos = pos;
                    onChangedBlock(level3, pos);
                }
            }
        }
        if (this.hurtTime > 0) {
            this.hurtTime--;
        }
        if (this.damageCooldownTime > 0 && !(this instanceof ServerPlayer)) {
            this.damageCooldownTime--;
        }
        if (isDeadOrDying() && level().shouldTickDeath(this)) {
            tickDeath();
        }
        if (this.lastHurtByPlayerMemoryTime > 0) {
            this.lastHurtByPlayerMemoryTime--;
        } else {
            this.lastHurtByPlayer = null;
        }
        if (this.lastHurtMob != null && !this.lastHurtMob.isAlive()) {
            this.lastHurtMob = null;
        }
        LivingEntity hurtByMob = getLastHurtByMob();
        if (hurtByMob != null) {
            if (!hurtByMob.isAlive()) {
                setLastHurtByMob(null);
            } else if (this.tickCount - this.lastHurtByMobTimestamp > 100) {
                setLastHurtByMob(null);
            }
        }
        tickEffects();
        this.yHeadRotO = this.yHeadRot;
        this.yBodyRotO = this.yBodyRot;
        profiler.pop();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean shouldTakeDrowningDamage() {
        return getAirSupply() <= -20;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public float getBlockSpeedFactor() {
        return Mth.lerp((float) getAttributeValue(Attributes.MOVEMENT_EFFICIENCY), super.getBlockSpeedFactor(), 1.0f);
    }

    private static float computeModifiedFriction(final float friction, final float modifier) {
        return Math.clamp(1.0f - ((1.0f - friction) * modifier), 0.0f, 1.0f);
    }

    public float getLuck() {
        return 0.0f;
    }

    private void updateFrozenEffectMovementSpeedPenalty() {
        AttributeInstance speed = getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        if (getTicksFrozen() > 0) {
            float slowAmount = (-0.05f) * getPercentFrozen();
            speed.addOrUpdateTransientModifier(new AttributeModifier(SPEED_MODIFIER_POWDER_SNOW_ID, slowAmount, AttributeModifier.Operation.ADD_VALUE));
            return;
        }
        speed.removeModifier(SPEED_MODIFIER_POWDER_SNOW_ID);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onChangedBlock(final ServerLevel level, final BlockPos pos) {
        EnchantmentHelper.runLocationChangedEffects(level, this);
    }

    public boolean isBaby() {
        return false;
    }

    public float getAgeScale() {
        return isBaby() ? 0.5f : 1.0f;
    }

    public final float getScale() {
        AttributeMap attributes = getAttributes();
        if (attributes == null) {
            return 1.0f;
        }
        return sanitizeScale((float) attributes.getValue(Attributes.SCALE));
    }

    protected float sanitizeScale(final float scale) {
        return scale;
    }

    public boolean isAffectedByFluids() {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void tickDeath() {
        this.deathTime++;
        if (this.deathTime >= 20 && !level().isClientSide() && !isRemoved()) {
            level().broadcastEntityEvent(this, (byte) 60);
            remove(Entity.RemovalReason.KILLED);
        }
    }

    public boolean shouldDropExperience() {
        return !isBaby();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean shouldDropLoot(final ServerLevel level) {
        return !isBaby() && ((Boolean) level.getGameRules().get(GameRules.MOB_DROPS)).booleanValue();
    }

    protected int decreaseAirSupply(final int currentSupply) {
        double oxygenBonus;
        AttributeInstance respiration = getAttribute(Attributes.OXYGEN_BONUS);
        if (respiration != null) {
            oxygenBonus = respiration.getValue();
        } else {
            oxygenBonus = 0.0d;
        }
        if (oxygenBonus > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && this.random.nextDouble() >= 1.0d / (oxygenBonus + 1.0d)) {
            return currentSupply;
        }
        return currentSupply - 1;
    }

    protected int increaseAirSupply(final int currentSupply) {
        return Math.min(currentSupply + 4, getMaxAirSupply());
    }

    public final int getExperienceReward(final ServerLevel level, final Entity killer) {
        return EnchantmentHelper.processMobExperience(level, killer, this, getBaseExperienceReward(level));
    }

    protected int getBaseExperienceReward(final ServerLevel level) {
        return 0;
    }

    protected boolean isAlwaysExperienceDropper() {
        return false;
    }

    public LivingEntity getLastHurtByMob() {
        return EntityReference.getLivingEntity(this.lastHurtByMob, level());
    }

    public Player getLastHurtByPlayer() {
        return EntityReference.getPlayer(this.lastHurtByPlayer, level());
    }

    @Override // net.minecraft.world.entity.Attackable
    public LivingEntity getLastAttacker() {
        return getLastHurtByMob();
    }

    public int getLastHurtByMobTimestamp() {
        return this.lastHurtByMobTimestamp;
    }

    public void setLastHurtByPlayer(final Player player, final int timeToRemember) {
        setLastHurtByPlayer(EntityReference.of(player), timeToRemember);
    }

    public void setLastHurtByPlayer(final UUID player, final int timeToRemember) {
        setLastHurtByPlayer(EntityReference.of(player), timeToRemember);
    }

    private void setLastHurtByPlayer(final EntityReference<Player> player, final int timeToRemember) {
        this.lastHurtByPlayer = player;
        this.lastHurtByPlayerMemoryTime = timeToRemember;
    }

    public void setLastHurtByMob(final LivingEntity hurtBy) {
        this.lastHurtByMob = EntityReference.of(hurtBy);
        this.lastHurtByMobTimestamp = this.tickCount;
    }

    public LivingEntity getLastHurtMob() {
        return this.lastHurtMob;
    }

    public int getLastHurtMobTimestamp() {
        return this.lastHurtMobTimestamp;
    }

    public void setLastHurtMob(final Entity target) {
        if (target instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity) target;
            this.lastHurtMob = livingEntity;
        } else {
            this.lastHurtMob = null;
        }
        this.lastHurtMobTimestamp = this.tickCount;
    }

    public int getNoActionTime() {
        return this.noActionTime;
    }

    public void setNoActionTime(final int noActionTime) {
        this.noActionTime = noActionTime;
    }

    public boolean shouldDiscardFriction() {
        return this.discardFriction;
    }

    public void setDiscardFriction(final boolean discardFriction) {
        this.discardFriction = discardFriction;
    }

    protected boolean doesEmitEquipEvent(final EquipmentSlot slot) {
        return true;
    }

    public void onEquipItem(final EquipmentSlot slot, final ItemStack oldStack, final ItemStack stack) {
        if (level().isClientSide() || isSpectator() || ItemStack.isSameItemSameComponents(oldStack, stack) || this.firstTick) {
            return;
        }
        Equippable equippable = (Equippable) stack.get(DataComponents.EQUIPPABLE);
        if (!isSilent() && equippable != null && slot == equippable.slot()) {
            getEquipSound(slot, equippable).ifPresent(equipSound -> {
                level().playSeededSound((Entity) null, getX(), getY(), getZ(), equipSound, getSoundSource(), 1.0f, 1.0f, this.random.nextLong());
            });
        }
        if (doesEmitEquipEvent(slot)) {
            gameEvent(equippable != null ? GameEvent.EQUIP : GameEvent.UNEQUIP);
        }
    }

    protected final Optional<Holder<SoundEvent>> getEquipSound(final EquipmentSlot slot, final Equippable equippable) {
        Optional<Holder<SoundEvent>> equipSound = equippable.equipSound();
        if (equipSound.isPresent() && slot == EquipmentSlot.SADDLE && (this instanceof Saddleable)) {
            Saddleable saddleable = (Saddleable) this;
            if (equipSound.get().is(Saddleable.DEFAULT_EQUIP_SOUND)) {
                return Optional.of(saddleable.getSaddleEquipSound());
            }
        }
        return equipSound;
    }

    @Override // net.minecraft.world.entity.Entity
    public void remove(final Entity.RemovalReason reason) {
        if (reason == Entity.RemovalReason.KILLED || reason == Entity.RemovalReason.DISCARDED) {
            Level level = level();
            if (level instanceof ServerLevel) {
                ServerLevel level2 = (ServerLevel) level;
                triggerOnDeathMobEffects(level2, reason);
            }
        }
        super.remove(reason);
        this.brain.clearMemories();
        getCombatTracker().recheckStatus();
    }

    @Override // net.minecraft.world.entity.Entity
    public void onRemoval(final Entity.RemovalReason reason) {
        super.onRemoval(reason);
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            serverLevel.getWaypointManager().untrackWaypoint((WaypointTransmitter) this);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void triggerOnDeathMobEffects(final ServerLevel level, final Entity.RemovalReason reason) {
        for (MobEffectInstance effect : getActiveEffects()) {
            effect.onMobRemoved(level, this, reason);
        }
        this.activeEffects.clear();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        output.putFloat(TAG_HEALTH, getHealth());
        output.putShort(TAG_HURT_TIME, (short) this.hurtTime);
        output.putShort(TAG_DEATH_TIME, (short) this.deathTime);
        output.putFloat("AbsorptionAmount", getAbsorptionAmount());
        output.putInt("current_impulse_context_reset_grace_time", this.currentImpulseContextResetGraceTime);
        output.storeNullable("current_explosion_impact_pos", Vec3.CODEC, this.currentImpulseImpactPos);
        output.store(TAG_ATTRIBUTES, AttributeInstance.Packed.LIST_CODEC, getAttributes().pack());
        if (!this.activeEffects.isEmpty()) {
            output.store(TAG_ACTIVE_EFFECTS, MobEffectInstance.CODEC.listOf(), List.copyOf(this.activeEffects.values()));
        }
        output.putBoolean(TAG_FALL_FLYING, isFallFlying());
        getSleepingPos().ifPresent(sleepingPos -> {
            output.store(TAG_SLEEPING_POS, BlockPos.CODEC, sleepingPos);
        });
        output.store(TAG_BRAIN, Brain.Packed.CODEC, this.brain.pack());
        if (this.lastHurtByPlayer != null) {
            this.lastHurtByPlayer.store(output, "last_hurt_by_player");
            output.putInt("last_hurt_by_player_memory_time", this.lastHurtByPlayerMemoryTime);
        }
        if (this.lastHurtByMob != null) {
            this.lastHurtByMob.store(output, "last_hurt_by_mob");
            output.putInt("ticks_since_last_hurt_by_mob", this.tickCount - this.lastHurtByMobTimestamp);
        }
        if (!this.equipment.isEmpty()) {
            output.store(TAG_EQUIPMENT, EntityEquipment.CODEC, this.equipment);
        }
        if (this.locatorBarIcon.hasData()) {
            output.store("locator_bar_icon", Waypoint.Icon.CODEC, this.locatorBarIcon);
        }
    }

    public ItemEntity drop(final ItemStack itemStack, final boolean thrownFromHand, final Prediction prediction) {
        if (itemStack.isEmpty()) {
            return null;
        }
        swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, prediction != Prediction.PREDICTED);
        if (level().isClientSide()) {
            return null;
        }
        ItemEntity entity = createItemStackToDrop(itemStack, false, thrownFromHand);
        if (entity != null) {
            level().addFreshEntity(entity);
        }
        return entity;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        internalSetAbsorptionAmount(input.getFloatOr("AbsorptionAmount", 0.0f));
        if (level() != null && !level().isClientSide()) {
            Optional read = input.read(TAG_ATTRIBUTES, AttributeInstance.Packed.LIST_CODEC);
            AttributeMap attributes = getAttributes();
            java.util.Objects.requireNonNull(attributes);
            read.ifPresent(this::apply);
        }
        List<MobEffectInstance> effects = (List) input.read(TAG_ACTIVE_EFFECTS, MobEffectInstance.CODEC.listOf()).orElse(List.of());
        this.activeEffects.clear();
        for (MobEffectInstance effect : effects) {
            this.activeEffects.put(effect.getEffect(), effect);
            this.effectsDirty = true;
        }
        setHealth(input.getFloatOr(TAG_HEALTH, getMaxHealth()));
        this.hurtTime = input.getShortOr(TAG_HURT_TIME, (short) 0);
        this.deathTime = input.getShortOr(TAG_DEATH_TIME, (short) 0);
        setSharedFlag(7, input.getBooleanOr(TAG_FALL_FLYING, false));
        input.read(TAG_SLEEPING_POS, BlockPos.CODEC).ifPresentOrElse(sleepingPos -> {
            setSleepingPos(sleepingPos);
            this.entityData.set(DATA_POSE, Pose.SLEEPING);
            if (!this.firstTick && !setPosToBed(sleepingPos)) {
                stopSleeping();
            }
        }, this::clearSleepingPos);
        input.read(TAG_BRAIN, Brain.Packed.CODEC).ifPresent(packedBrain -> {
            this.brain = makeBrain(packedBrain);
        });
        this.lastHurtByPlayer = EntityReference.read(input, "last_hurt_by_player");
        this.lastHurtByPlayerMemoryTime = input.getIntOr("last_hurt_by_player_memory_time", 0);
        this.lastHurtByMob = EntityReference.read(input, "last_hurt_by_mob");
        this.lastHurtByMobTimestamp = this.tickCount - input.getIntOr("ticks_since_last_hurt_by_mob", 0);
        this.equipment.setAll((EntityEquipment) input.read(TAG_EQUIPMENT, EntityEquipment.CODEC).orElseGet(EntityEquipment::new));
        this.locatorBarIcon = (Waypoint.Icon) input.read("locator_bar_icon", Waypoint.Icon.CODEC).orElseGet(Waypoint.Icon::new);
        this.currentImpulseContextResetGraceTime = input.getIntOr("current_impulse_context_reset_grace_time", 0);
        this.currentImpulseImpactPos = (Vec3) input.read("current_explosion_impact_pos", Vec3.CODEC).orElse(null);
    }

    @Override // net.minecraft.world.entity.Entity
    public void updateDataBeforeSync() {
        super.updateDataBeforeSync();
        updateDirtyEffects();
    }

    protected void tickEffects() {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            Iterator<Holder<MobEffect>> iterator = this.activeEffects.keySet().iterator();
            while (iterator.hasNext()) {
                try {
                    Holder<MobEffect> mobEffect = iterator.next();
                    MobEffectInstance effect = this.activeEffects.get(mobEffect);
                    if (!effect.tickServer(serverLevel, this, () -> {
                        onEffectUpdated(effect, true, null);
                    })) {
                        iterator.remove();
                        onEffectsRemoved(List.of(effect));
                    } else if (effect.getDuration() % 600 == 0) {
                        onEffectUpdated(effect, false, null);
                    }
                } catch (ConcurrentModificationException e) {
                    return;
                }
            }
            return;
        }
        for (MobEffectInstance effect2 : this.activeEffects.values()) {
            effect2.tickClient();
        }
        List<ParticleOptions> particles = (List) this.entityData.get(DATA_EFFECT_PARTICLES);
        if (!particles.isEmpty()) {
            boolean isAmbient = ((Boolean) this.entityData.get(DATA_EFFECT_AMBIENCE_ID)).booleanValue();
            int bound = isInvisible() ? 15 : 4;
            int ambientFactor = isAmbient ? 5 : 1;
            if (this.random.nextInt(bound * ambientFactor) == 0) {
                level().addParticle((ParticleOptions) Util.getRandom(particles, this.random), getRandomX(0.5d), getRandomY(), getRandomZ(0.5d), 1.0d, 1.0d, 1.0d);
            }
        }
    }

    private void updateDirtyEffects() {
        if (this.effectsDirty) {
            updateInvisibilityStatus();
            updateGlowingStatus();
            this.effectsDirty = false;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void updateInvisibilityStatus() {
        if (this.activeEffects.isEmpty()) {
            removeEffectParticles();
            setInvisible(false);
            return;
        }
        setInvisible(hasEffect(MobEffects.INVISIBILITY));
        updateSynchronizedMobEffectParticles();
    }

    private void updateSynchronizedMobEffectParticles() {
        List<ParticleOptions> visibleEffectParticles = this.activeEffects.values().stream().filter((v0) -> {
            return v0.isVisible();
        }).map((v0) -> {
            return v0.getParticleOptions();
        }).toList();
        this.entityData.set(DATA_EFFECT_PARTICLES, visibleEffectParticles);
        this.entityData.set(DATA_EFFECT_AMBIENCE_ID, Boolean.valueOf(areAllEffectsAmbient(this.activeEffects.values())));
    }

    private void updateGlowingStatus() {
        boolean glowingState = isCurrentlyGlowing();
        if (getSharedFlag(6) != glowingState) {
            setSharedFlag(6, glowingState);
        }
    }

    public double getVisibilityPercent(final ServerLevel serverLevel, final Entity targetingEntity) {
        Equippable equippable;
        double visibilityPercent = 1.0d;
        if (isDiscrete()) {
            visibilityPercent = 1.0d * 0.8d;
        }
        if (isInvisible()) {
            float coverPercentage = getArmorCoverPercentage();
            if (coverPercentage < 0.1f) {
                coverPercentage = 0.1f;
            }
            visibilityPercent *= 0.7d * coverPercentage;
        }
        if (targetingEntity != null) {
            for (EquipmentSlot slot : EquipmentSlot.VALUES) {
                ItemStack item = getItemBySlot(slot);
                MobVisibility mobVisibility = (MobVisibility) item.get(DataComponents.MOB_VISIBILITY);
                if (mobVisibility != null && (equippable = (Equippable) item.get(DataComponents.EQUIPPABLE)) != null && slot == equippable.slot() && mobVisibility.targetingEntityTypes().contains(targetingEntity.typeHolder())) {
                    visibilityPercent *= mobVisibility.visibility();
                }
            }
        }
        return Math.clamp(visibilityPercent, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 10.0d);
    }

    public boolean canAttack(final LivingEntity target) {
        if ((target instanceof Player) && level().getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        return target.canBeSeenAsEnemy();
    }

    public boolean canBeSeenAsEnemy() {
        return !isInvulnerable() && canBeSeenByAnyone();
    }

    public boolean canBeSeenByAnyone() {
        return !isSpectator() && isAlive();
    }

    public static boolean areAllEffectsAmbient(final Collection<MobEffectInstance> effects) {
        for (MobEffectInstance effect : effects) {
            if (effect.isVisible() && !effect.isAmbient()) {
                return false;
            }
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void removeEffectParticles() {
        this.entityData.set(DATA_EFFECT_PARTICLES, List.of());
    }

    public boolean removeAllEffects() {
        if (level().isClientSide() || this.activeEffects.isEmpty()) {
            return false;
        }
        Map<Holder<MobEffect>, MobEffectInstance> copy = new HashMap<>(this.activeEffects);
        this.activeEffects.clear();
        onEffectsRemoved(copy.values());
        return true;
    }

    public Collection<MobEffectInstance> getActiveEffects() {
        return this.activeEffects.values();
    }

    public Map<Holder<MobEffect>, MobEffectInstance> getActiveEffectsMap() {
        return this.activeEffects;
    }

    public boolean hasEffect(final Holder<MobEffect> effect) {
        return this.activeEffects.containsKey(effect);
    }

    public MobEffectInstance getEffect(final Holder<MobEffect> effect) {
        return this.activeEffects.get(effect);
    }

    public float getEffectBlendFactor(final Holder<MobEffect> effect, final float partialTicks) {
        MobEffectInstance instance = getEffect(effect);
        if (instance != null) {
            return instance.getBlendFactor(this, partialTicks);
        }
        return 0.0f;
    }

    public final boolean addEffect(final MobEffectInstance newEffect) {
        return addEffect(newEffect, null);
    }

    public boolean addEffect(final MobEffectInstance newEffect, final Entity source) {
        if (!canBeAffected(newEffect)) {
            return false;
        }
        MobEffectInstance effect = this.activeEffects.get(newEffect.getEffect());
        boolean changed = false;
        if (effect == null) {
            this.activeEffects.put(newEffect.getEffect(), newEffect);
            onEffectAdded(newEffect, source);
            changed = true;
            newEffect.onEffectAdded(this);
        } else if (effect.update(newEffect)) {
            onEffectUpdated(effect, true, source);
            changed = true;
        }
        newEffect.onEffectStarted(this);
        return changed;
    }

    public final boolean canBeAffected(final MobEffectInstance newEffect) {
        if (newEffect.is(MobEffects.INFESTED) && is((TagKey) EntityTypeTags.IMMUNE_TO_INFESTED)) {
            return false;
        }
        if (newEffect.is(MobEffects.FREEZING) && is((TagKey) EntityTypeTags.IMMUNE_TO_FREEZING)) {
            return false;
        }
        if (newEffect.is(MobEffects.OOZING) && is((TagKey) EntityTypeTags.IMMUNE_TO_OOZING)) {
            return false;
        }
        if (newEffect.is(MobEffects.REGENERATION) && is((TagKey) EntityTypeTags.IMMUNE_TO_REGENERATION)) {
            return false;
        }
        if (newEffect.is(MobEffects.POISON) && is((TagKey) EntityTypeTags.IMMUNE_TO_POISON)) {
            return false;
        }
        if (newEffect.is(MobEffects.WITHER) && is((TagKey) EntityTypeTags.IMMUNE_TO_WITHER)) {
            return false;
        }
        if (newEffect.is(MobEffects.WEAKNESS) && is((TagKey) EntityTypeTags.IMMUNE_TO_WEAKNESS)) {
            return false;
        }
        return true;
    }

    public void forceAddEffect(final MobEffectInstance newEffect, final Entity source) {
        if (!canBeAffected(newEffect)) {
            return;
        }
        MobEffectInstance previousEffect = this.activeEffects.put(newEffect.getEffect(), newEffect);
        if (previousEffect == null) {
            onEffectAdded(newEffect, source);
            return;
        }
        newEffect.copyBlendState(previousEffect);
        onEffectUpdated(newEffect, true, source);
    }

    public boolean isInvertedHealAndHarm() {
        return is((TagKey) EntityTypeTags.INVERTED_HEALING_AND_HARM);
    }

    public final MobEffectInstance removeEffectNoUpdate(final Holder<MobEffect> effect) {
        return this.activeEffects.remove(effect);
    }

    public boolean removeEffect(final Holder<MobEffect> effect) {
        MobEffectInstance effectInstance = removeEffectNoUpdate(effect);
        if (effectInstance != null) {
            onEffectsRemoved(List.of(effectInstance));
            return true;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onEffectAdded(final MobEffectInstance effect, final Entity source) {
        if (!level().isClientSide()) {
            this.effectsDirty = true;
            effect.getEffect().value().addAttributeModifiers(getAttributes(), effect.getAmplifier());
            sendEffectToPassengers(effect);
        }
    }

    public void sendEffectToPassengers(final MobEffectInstance effect) {
        for (Entity passenger : getPassengers()) {
            if (passenger instanceof ServerPlayer) {
                ServerPlayer serverPlayer = (ServerPlayer) passenger;
                serverPlayer.connection.send(new ClientboundUpdateMobEffectPacket(getId(), effect, false));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onEffectUpdated(final MobEffectInstance effect, final boolean doRefreshAttributes, final Entity source) {
        if (level().isClientSide()) {
            return;
        }
        this.effectsDirty = true;
        if (doRefreshAttributes) {
            MobEffect mobEffect = effect.getEffect().value();
            mobEffect.removeAttributeModifiers(getAttributes());
            mobEffect.addAttributeModifiers(getAttributes(), effect.getAmplifier());
            refreshDirtyAttributes();
        }
        sendEffectToPassengers(effect);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onEffectsRemoved(final Collection<MobEffectInstance> effects) {
        if (level().isClientSide()) {
            return;
        }
        this.effectsDirty = true;
        for (MobEffectInstance effect : effects) {
            effect.getEffect().value().removeAttributeModifiers(getAttributes());
            for (Entity passenger : getPassengers()) {
                if (passenger instanceof ServerPlayer) {
                    ServerPlayer serverPlayer = (ServerPlayer) passenger;
                    serverPlayer.connection.send(new ClientboundRemoveMobEffectPacket(getId(), effect.getEffect()));
                }
            }
        }
        refreshDirtyAttributes();
    }

    private void refreshDirtyAttributes() {
        Set<AttributeInstance> attributesToUpdate = getAttributes().getAttributesToUpdate();
        for (AttributeInstance changedAttributeInstance : attributesToUpdate) {
            onAttributeUpdated(changedAttributeInstance.getAttribute());
        }
        attributesToUpdate.clear();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onAttributeUpdated(final Holder<Attribute> attribute) {
        if (attribute.is(Attributes.MAX_HEALTH)) {
            float currentMaxHealth = getMaxHealth();
            if (getHealth() > currentMaxHealth) {
                setHealth(currentMaxHealth);
            }
        } else if (attribute.is(Attributes.MAX_ABSORPTION)) {
            float currentMaxAbsorption = getMaxAbsorption();
            if (getAbsorptionAmount() > currentMaxAbsorption) {
                setAbsorptionAmount(currentMaxAbsorption);
            }
        } else if (attribute.is(Attributes.SCALE)) {
            refreshDimensions();
        } else if (attribute.is(Attributes.WAYPOINT_TRANSMIT_RANGE)) {
            Level level = level();
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                ServerWaypointManager waypointManager = serverLevel.getWaypointManager();
                if (this.attributes.getValue(attribute) > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                    waypointManager.trackWaypoint((WaypointTransmitter) this);
                } else {
                    waypointManager.untrackWaypoint((WaypointTransmitter) this);
                }
            }
        }
    }

    public void heal(final float heal) {
        float health = getHealth();
        if (health > 0.0f) {
            setHealth(health + heal);
        }
    }

    public void healNaturally(final float heal) {
        if (heal > 0.0f && canHealNaturally()) {
            setHealth(Math.min(getHealth() + heal, getMaxHealth()));
        }
    }

    public boolean canHealNaturally() {
        return getHealth() > 0.0f && getHealth() < getMaxHealth();
    }

    public float getHealth() {
        return ((Float) this.entityData.get(DATA_HEALTH_ID)).floatValue();
    }

    public void setHealth(final float health) {
        this.entityData.set(DATA_HEALTH_ID, Float.valueOf(Math.clamp(health, 0.0f, getMaxHealth())));
    }

    public boolean isDeadOrDying() {
        return getHealth() <= 0.0f || this.dead;
    }

    public boolean wasHurtRecently() {
        return this.hurtTime > 0;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, float damage) {
        if (isInvulnerableTo(level, source) || isDeadOrDying()) {
            return false;
        }
        if (source.is(DamageTypeTags.IS_FIRE) && hasEffect(MobEffects.FIRE_RESISTANCE)) {
            return false;
        }
        if (isSleeping()) {
            stopSleeping();
        }
        this.noActionTime = 0;
        if (damage < 0.0f) {
            damage = 0.0f;
        }
        float originalDamage = damage;
        ItemStack itemInUse = getUseItem();
        Optional<Float> damageBlocked = applyItemBlocking(level, source, damage);
        boolean blocked = damageBlocked.isPresent();
        if (blocked) {
            damage -= damageBlocked.get().floatValue();
        }
        if (source.is(DamageTypeTags.IS_FREEZING) && is((TagKey) EntityTypeTags.FREEZE_HURTS_EXTRA_TYPES)) {
            damage *= 5.0f;
        }
        if (source.is(DamageTypeTags.DAMAGES_HELMET) && !getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            hurtHelmet(source, damage);
            damage *= 0.75f;
        }
        damage = (Float.isNaN(damage) || Float.isInfinite(damage)) ? Float.MAX_VALUE : Float.MAX_VALUE;
        boolean tookFullDamage = true;
        if (this.damageCooldownTime > 10.0f && !source.is(DamageTypeTags.BYPASSES_COOLDOWN)) {
            if (damage <= this.lastHurt) {
                return false;
            }
            actuallyHurt(level, source, damage - this.lastHurt);
            this.lastHurt = damage;
            tookFullDamage = false;
        } else {
            this.lastHurt = damage;
            this.damageCooldownTime = 20;
            actuallyHurt(level, source, damage);
            this.hurtDuration = 10;
            this.hurtTime = this.hurtDuration;
        }
        resolveMobResponsibleForDamage(source);
        resolvePlayerResponsibleForDamage(source);
        if (tookFullDamage) {
            BlocksAttacks blocksAttacks = (BlocksAttacks) itemInUse.get(DataComponents.BLOCKS_ATTACKS);
            if (blocked && blocksAttacks != null) {
                blocksAttacks.onBlocked(level, this);
            } else {
                level.broadcastDamageEvent(this, source);
            }
            if (!source.is(DamageTypeTags.NO_IMPACT) && (!blocked || damage > 0.0f)) {
                markHurt();
            }
            boolean fullyBlocked = blocked && damage <= 0.0f;
            if (!source.is(DamageTypeTags.NO_KNOCKBACK) && !fullyBlocked) {
                dealDefaultKnockback(source, damage, blocked);
            }
        }
        if (isDeadOrDying()) {
            if (!checkTotemDeathProtection(source)) {
                if (tookFullDamage) {
                    makeSound(getDeathSound());
                    playSecondaryHurtSound(source);
                }
                die(source);
            }
        } else if (tookFullDamage) {
            playHurtSound(source);
            playSecondaryHurtSound(source);
        }
        boolean success = !blocked || damage > 0.0f;
        if (success) {
            setLastDamageSource(source);
            for (MobEffectInstance effect : getActiveEffects()) {
                effect.onMobHurt(level, this, source, damage);
            }
        }
        if (this instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer) this;
            CriteriaTriggers.ENTITY_HURT_PLAYER.trigger(serverPlayer, source, originalDamage, damage, blocked);
            if (damageBlocked.isPresent() && damageBlocked.get().floatValue() < 3.4028235E37f) {
                serverPlayer.awardStat(Stats.DAMAGE_BLOCKED_BY_SHIELD, Math.round(damageBlocked.get().floatValue() * 10.0f));
            }
        }
        Entity entity = source.getEntity();
        if (entity instanceof ServerPlayer) {
            ServerPlayer sourcePlayer = (ServerPlayer) entity;
            CriteriaTriggers.PLAYER_HURT_ENTITY.trigger(sourcePlayer, this, source, originalDamage, damage, blocked);
        }
        return success;
    }

    public void dealDefaultKnockback(final DamageSource source, final float damage, final boolean blocked) {
        double xd = 0.0d;
        double zd = 0.0d;
        Entity directEntity = source.getDirectEntity();
        if (directEntity instanceof Projectile) {
            Projectile projectile = (Projectile) directEntity;
            DoubleDoubleImmutablePair knockbackDirection = projectile.calculateHorizontalHurtKnockbackDirection(this, source);
            xd = -knockbackDirection.leftDouble();
            zd = -knockbackDirection.rightDouble();
        } else if (source.getSourcePosition() != null) {
            xd = source.getSourcePosition().x() - getX();
            zd = source.getSourcePosition().z() - getZ();
        }
        knockback(0.4000000059604645d, xd, zd, source, damage);
        if (!blocked) {
            indicateDamage(xd, zd);
        }
    }

    public Optional<Float> applyItemBlocking(final ServerLevel level, final DamageSource source, final float damage) {
        double angle;
        ItemStack blockingWith = getItemBlockingWith();
        if (blockingWith == null) {
            return Optional.empty();
        }
        BlocksAttacks blocksAttacks = (BlocksAttacks) blockingWith.get(DataComponents.BLOCKS_ATTACKS);
        if (blocksAttacks == null || ((Boolean) blocksAttacks.bypassedBy().map(t -> {
            return Boolean.valueOf(t.contains(source.typeHolder()));
        }).orElse(false)).booleanValue()) {
            return Optional.empty();
        }
        Entity directEntity = source.getDirectEntity();
        if (directEntity instanceof AbstractArrow) {
            AbstractArrow abstractArrow = (AbstractArrow) directEntity;
            if (abstractArrow.getPierceLevel() > 0) {
                return Optional.empty();
            }
        }
        Vec3 sourcePosition = source.getSourcePosition();
        if (sourcePosition != null) {
            Vec3 viewVector = calculateViewVector(0.0f, getYHeadRot());
            Vec3 vectorTo = sourcePosition.subtract(position());
            angle = Math.acos(new Vec3(vectorTo.x, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, vectorTo.z).normalize().dot(viewVector));
        } else {
            angle = 3.1415927410125732d;
        }
        if (damage <= 0.0f) {
            ItemStack weapon = source.getWeaponItem();
            if (weapon != null && weapon.is((TagKey) ItemTags.KNOCKS_BACK_PLAYERS_EVEN_WITH_ZERO_DAMAGE)) {
                return blocksAttacks.resolveBlockedDamage(source, 1.0f, angle).map(f -> {
                    return Float.valueOf(0.0f);
                });
            }
            return Optional.empty();
        }
        Optional<Float> damageBlocked = blocksAttacks.resolveBlockedDamage(source, damage, angle);
        blocksAttacks.hurtBlockingItem(level(), blockingWith, this, getUsedItemHand(), damageBlocked.orElse(Float.valueOf(0.0f)).floatValue());
        if (damageBlocked.isPresent() && !source.is(DamageTypeTags.IS_PROJECTILE)) {
            Entity directEntity2 = source.getDirectEntity();
            if (directEntity2 instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) directEntity2;
                blockUsingItem(level, livingEntity, source, damage, damageBlocked.get().floatValue() >= damage);
            }
        }
        return damageBlocked;
    }

    private void playSecondaryHurtSound(final DamageSource source) {
        if (!isSilent() && source.is(DamageTypes.THORNS)) {
            SoundSource soundSource = this instanceof Player ? SoundSource.PLAYERS : SoundSource.HOSTILE;
            level().playSound((Entity) null, position().x, position().y, position().z, SoundEvents.THORNS_HIT, soundSource);
        }
    }

    public Optional<Holder<SoundEvent>> getConsumeSoundOverride(final ItemStack itemStack) {
        return Optional.empty();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void resolveMobResponsibleForDamage(final DamageSource source) {
        Entity entity = source.getEntity();
        if (entity instanceof LivingEntity) {
            LivingEntity livingSource = (LivingEntity) entity;
            if (!source.is(DamageTypeTags.NO_ANGER)) {
                if (!source.is(DamageTypes.WIND_CHARGE) || !is((TagKey) EntityTypeTags.NO_ANGER_FROM_WIND_CHARGE)) {
                    setLastHurtByMob(livingSource);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Player resolvePlayerResponsibleForDamage(final DamageSource source) {
        Entity sourceEntity = source.getEntity();
        if (sourceEntity instanceof Player) {
            Player playerSource = (Player) sourceEntity;
            setLastHurtByPlayer(playerSource, 100);
        } else if (sourceEntity instanceof Wolf) {
            Wolf wolf = (Wolf) sourceEntity;
            if (wolf.isTame()) {
                if (wolf.getOwnerReference() != null) {
                    setLastHurtByPlayer(wolf.getOwnerReference().getUUID(), 100);
                } else {
                    this.lastHurtByPlayer = null;
                    this.lastHurtByPlayerMemoryTime = 0;
                }
            }
        }
        return EntityReference.getPlayer(this.lastHurtByPlayer, level());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void blockUsingItem(final ServerLevel level, final LivingEntity attacker, final DamageSource source, final float damage, final boolean fullyBlocked) {
        attacker.blockedByItem(this, source, damage, fullyBlocked);
    }

    protected void blockedByItem(final LivingEntity defender, final DamageSource source, final float damage, final boolean fullyBlocked) {
        if (!fullyBlocked) {
            defender.knockback(0.5d, defender.getX() - getX(), defender.getZ() - getZ(), source, damage);
        }
    }

    private boolean checkTotemDeathProtection(final DamageSource killingDamage) {
        if (killingDamage.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        ItemStack protectionItem = null;
        DeathProtection protection = null;
        InteractionHand[] values = InteractionHand.values();
        int length = values.length;
        int i = 0;
        while (true) {
            if (i >= length) {
                break;
            }
            InteractionHand hand = values[i];
            ItemStack itemStack = getItemInHand(hand);
            protection = (DeathProtection) itemStack.get(DataComponents.DEATH_PROTECTION);
            if (protection == null) {
                i++;
            } else {
                protectionItem = itemStack.copy();
                itemStack.shrink(1);
                break;
            }
        }
        if (protectionItem != null) {
            if (this instanceof ServerPlayer) {
                ServerPlayer player = (ServerPlayer) this;
                player.awardStat(Stats.ITEM_USED.get(protectionItem.getItem()));
                CriteriaTriggers.USED_TOTEM.trigger(player, protectionItem);
                protectionItem.causeUseVibration(this, GameEvent.ITEM_INTERACT_FINISH);
            }
            setHealth(1.0f);
            protection.applyEffects(protectionItem, this);
            level().broadcastEntityEvent(this, (byte) 35);
        }
        return protection != null;
    }

    public final void setLastDamageSource(final DamageSource source) {
        this.lastDamageSource = source;
        this.lastDamageStamp = level().getGameTime();
    }

    public DamageSource getLastDamageSource() {
        return getLastDamageSource(40);
    }

    public DamageSource getLastDamageSource(final int damageSourceTimeout) {
        if (level().getGameTime() - this.lastDamageStamp > damageSourceTimeout) {
            return null;
        }
        return this.lastDamageSource;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void playHurtSound(final DamageSource source) {
        makeSound(getHurtSoundForDamage(source));
    }

    private SoundEvent getHurtSoundForDamage(final DamageSource source) {
        if (source.is(DamageTypeTags.NO_HURT_SOUND)) {
            return null;
        }
        return getHurtSound(source);
    }

    public void makeSound(final SoundEvent sound) {
        if (sound != null) {
            playSound(sound, getSoundVolume(), getVoicePitch());
        }
    }

    public void makeSound(final Holder<SoundEvent> sound) {
        if (sound != null) {
            playSound(sound, getSoundVolume(), getVoicePitch());
        }
    }

    private void breakItem(final ItemStack itemStack) {
        if (!itemStack.isEmpty()) {
            Holder<SoundEvent> breakSound = (Holder) itemStack.get(DataComponents.BREAK_SOUND);
            if (breakSound != null && !isSilent()) {
                level().playLocalSound(getX(), getY(), getZ(), breakSound.value(), getSoundSource(), 0.8f, 0.8f + (this.random.nextFloat() * 0.4f), false);
            }
            spawnItemParticles(itemStack, 5);
        }
    }

    public void die(final DamageSource source) {
        if (isRemoved() || this.dead) {
            return;
        }
        Entity sourceEntity = source.getEntity();
        LivingEntity killer = getKillCredit();
        if (killer != null) {
            killer.awardKillScore(this, source);
        }
        if (isSleeping()) {
            stopSleeping();
        }
        stopUsingItem();
        if (!level().isClientSide() && hasCustomName()) {
            LOGGER.info("Named entity {} died: {}", this, getCombatTracker().getDeathMessage().getString());
        }
        handleKillingBlow();
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (sourceEntity == null || sourceEntity.killedEntity(serverLevel, this, source)) {
                gameEvent(GameEvent.ENTITY_DIE);
                dropAllDeathLoot(serverLevel, source);
                createWitherRose(killer);
            }
            level().broadcastEntityEvent(this, (byte) 3);
        }
        setPose(Pose.DYING);
    }

    protected void handleKillingBlow() {
        this.dead = true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void createWitherRose(final LivingEntity killer) {
        Level level = level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        boolean plantedWitherRose = false;
        if (killer instanceof WitherBoss) {
            if (((Boolean) serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue()) {
                BlockPos pos = blockPosition();
                BlockState state = Blocks.WITHER_ROSE.defaultBlockState();
                if (level().getBlockState(pos).isAir() && state.canSurvive(level(), pos)) {
                    level().setBlockAndUpdate(pos, state);
                    plantedWitherRose = true;
                }
            }
            if (!plantedWitherRose) {
                ItemEntity itemEntity = new ItemEntity(level(), getX(), getY(), getZ(), new ItemStack(Items.WITHER_ROSE));
                level().addFreshEntity(itemEntity);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void dropAllDeathLoot(final ServerLevel level, final DamageSource source) {
        boolean playerKilled = this.lastHurtByPlayerMemoryTime > 0;
        if (shouldDropLoot(level)) {
            dropFromLootTable(level, source, playerKilled);
            dropCustomDeathLoot(level, source, playerKilled);
        }
        dropEquipment(level);
        dropExperience(level, source.getEntity());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void dropEquipment(final ServerLevel level) {
    }

    protected void dropExperience(final ServerLevel level, final Entity killer) {
        if (wasExperienceConsumed()) {
            return;
        }
        if (isAlwaysExperienceDropper() || (this.lastHurtByPlayerMemoryTime > 0 && shouldDropExperience() && ((Boolean) level.getGameRules().get(GameRules.MOB_DROPS)).booleanValue())) {
            ExperienceOrb.award(level, position(), getExperienceReward(level, killer));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void dropCustomDeathLoot(final ServerLevel level, final DamageSource source, final boolean killedByPlayer) {
    }

    public long getLootTableSeed() {
        return 0L;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public float getKnockback(final Entity target, final DamageSource damageSource) {
        float knockback = (float) getAttributeValue(Attributes.ATTACK_KNOCKBACK);
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            return EnchantmentHelper.modifyKnockback(level2, getWeaponItem(), target, damageSource, knockback) / 2.0f;
        }
        return knockback / 2.0f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void dropFromLootTable(final ServerLevel level, final DamageSource source, final boolean playerKilled) {
        Optional<ResourceKey<LootTable>> lootTable = getLootTable();
        if (lootTable.isEmpty()) {
            return;
        }
        dropFromLootTable(level, source, playerKilled, lootTable.get());
    }

    public void dropFromLootTable(final ServerLevel level, final DamageSource source, final boolean playerKilled, final ResourceKey<LootTable> lootTable) {
        dropFromLootTable(level, source, playerKilled, lootTable, itemStack -> {
            spawnAtLocation(level, itemStack);
        });
    }

    public void dropFromLootTable(final ServerLevel level, final DamageSource source, final boolean playerKilled, final ResourceKey<LootTable> lootTable, final Consumer<ItemStack> itemStackConsumer) {
        LootTable table = level.getServer().reloadableRegistries().getLootTable(lootTable);
        LootParams.Builder builder = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, this).withParameter(LootContextParams.ORIGIN, position()).withParameter(LootContextParams.DAMAGE_SOURCE, source).withOptionalParameter(LootContextParams.ATTACKING_ENTITY, source.getEntity()).withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, source.getDirectEntity());
        Player killerPlayer = getLastHurtByPlayer();
        if (playerKilled && killerPlayer != null) {
            builder = builder.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, killerPlayer).withLuck(killerPlayer.getLuck());
        }
        LootParams params = builder.create(LootContextParamSets.ENTITY);
        table.getRandomItems(params, getLootTableSeed(), itemStackConsumer);
    }

    public boolean dropFromEntityInteractLootTable(final ServerLevel level, final ResourceKey<LootTable> key, final Entity interactingEntity, final ItemInstance tool, final BiConsumer<ServerLevel, ItemStack> consumer) {
        return dropFromLootTable(level, key, params -> {
            return params.withParameter(LootContextParams.TARGET_ENTITY, this).withOptionalParameter(LootContextParams.INTERACTING_ENTITY, interactingEntity).withParameter(LootContextParams.TOOL, tool).create(LootContextParamSets.ENTITY_INTERACT);
        }, consumer);
    }

    public boolean dropFromGiftLootTable(final ServerLevel level, final ResourceKey<LootTable> key, final BiConsumer<ServerLevel, ItemStack> consumer) {
        return dropFromLootTable(level, key, params -> {
            return params.withParameter(LootContextParams.ORIGIN, position()).withParameter(LootContextParams.THIS_ENTITY, this).create(LootContextParamSets.GIFT);
        }, consumer);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void dropFromShearingLootTable(final ServerLevel level, final ResourceKey<LootTable> key, final ItemInstance tool, final BiConsumer<ServerLevel, ItemStack> consumer) {
        dropFromLootTable(level, key, params -> {
            return params.withParameter(LootContextParams.ORIGIN, position()).withParameter(LootContextParams.THIS_ENTITY, this).withParameter(LootContextParams.TOOL, tool).create(LootContextParamSets.SHEARING);
        }, consumer);
    }

    protected boolean dropFromLootTable(final ServerLevel level, final ResourceKey<LootTable> key, final Function<LootParams.Builder, LootParams> paramsBuilder, final BiConsumer<ServerLevel, ItemStack> consumer) {
        LootTable lootTable = level.getServer().reloadableRegistries().getLootTable(key);
        LootParams params = paramsBuilder.apply(new LootParams.Builder(level));
        ObjectArrayList<ItemStack> randomItems = lootTable.getRandomItems(params);
        if (!randomItems.isEmpty()) {
            randomItems.forEach(stack -> {
                consumer.accept(level, stack);
            });
            return true;
        }
        return false;
    }

    public void knockback(double power, double xd, double zd, final DamageSource source, final float damage, final boolean comesFromEffect) {
        double power2 = power * (1.0d - getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        if (power2 <= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            return;
        }
        this.needsSync = true;
        Vec3 deltaMovement = getDeltaMovement();
        while ((xd * xd) + (zd * zd) < 9.999999747378752E-6d) {
            xd = (this.random.nextDouble() - this.random.nextDouble()) * 0.01d;
            zd = (this.random.nextDouble() - this.random.nextDouble()) * 0.01d;
        }
        Vec3 deltaVector = new Vec3(xd, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, zd).normalize().scale(power2);
        setDeltaMovement((deltaMovement.x / 2.0d) - deltaVector.x, onGround() ? Math.min(0.4d, (deltaMovement.y / 2.0d) + power2) : deltaMovement.y, (deltaMovement.z / 2.0d) - deltaVector.z);
    }

    public void knockback(final double power, final double xd, final double zd, final DamageSource source, final float damage) {
        knockback(power, xd, zd, source, damage, false);
    }

    public void indicateDamage(final double xd, final double zd) {
    }

    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.GENERIC_HURT;
    }

    protected SoundEvent getDeathSound() {
        return SoundEvents.GENERIC_DEATH;
    }

    private SoundEvent getFallDamageSound(final int dmg) {
        return dmg > 4 ? getFallSounds().big() : getFallSounds().small();
    }

    public void skipDropExperience() {
        this.skipDropExperience = true;
    }

    public boolean wasExperienceConsumed() {
        return this.skipDropExperience;
    }

    public float getHurtDir() {
        return 0.0f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public AABB getHitbox() {
        AABB aabb = getBoundingBox();
        Entity vehicle = getVehicle();
        if (vehicle != null) {
            Vec3 pos = vehicle.getPassengerRidingPosition(this);
            return aabb.setMinY(Math.max(pos.y, aabb.minY));
        }
        return aabb;
    }

    public Map<Enchantment, Set<EnchantmentLocationBasedEffect>> activeLocationDependentEnchantments(final EquipmentSlot slot) {
        return (Map) this.activeLocationDependentEnchantments.computeIfAbsent(slot, s -> {
            return new Reference2ObjectArrayMap();
        });
    }

    public void postPiercingAttack() {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            EnchantmentHelper.doPostPiercingAttackEffects(serverLevel, this);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/LivingEntity$Fallsounds.class */
    public static final class Fallsounds extends Record {
        private final SoundEvent small;
        private final SoundEvent big;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.entity.LivingEntity.Fallsounds.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.LivingEntity.Fallsounds.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.entity.LivingEntity.Fallsounds.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.LivingEntity.Fallsounds.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.entity.LivingEntity.Fallsounds.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.LivingEntity.Fallsounds.equals(java.lang.Object):boolean");
        }

        public Fallsounds(SoundEvent small, SoundEvent big) {
            this.small = small;
            this.big = big;
        }

        public SoundEvent small() {
            return this.small;
        }

        public SoundEvent big() {
            return this.big;
        }
    }

    public Fallsounds getFallSounds() {
        return new Fallsounds(SoundEvents.GENERIC_SMALL_FALL, SoundEvents.GENERIC_BIG_FALL);
    }

    public Optional<BlockPos> getLastClimbablePos() {
        return this.lastClimbablePos;
    }

    public boolean onClimbable() {
        if (isSpectator()) {
            return false;
        }
        BlockPos ladderCheckPos = blockPosition();
        BlockState state = getInBlockState();
        if (isFallFlying() && state.is((TagKey) BlockTags.CAN_GLIDE_THROUGH)) {
            return false;
        }
        if (state.is((TagKey) BlockTags.CLIMBABLE)) {
            this.lastClimbablePos = Optional.of(ladderCheckPos);
            return true;
        } else if ((state.getBlock() instanceof TrapDoorBlock) && trapdoorUsableAsLadder(ladderCheckPos, state)) {
            this.lastClimbablePos = Optional.of(ladderCheckPos);
            return true;
        } else {
            return false;
        }
    }

    private boolean trapdoorUsableAsLadder(final BlockPos pos, final BlockState state) {
        if (((Boolean) state.getValue(TrapDoorBlock.OPEN)).booleanValue()) {
            BlockState belowState = level().getBlockState(pos.below());
            return belowState.is((BlockState) Blocks.LADDER) && belowState.getValue(LadderBlock.FACING) == state.getValue(TrapDoorBlock.FACING);
        }
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isAlive() {
        return !isRemoved() && getHealth() > 0.0f;
    }

    public boolean isLookingAtMe(final LivingEntity target, final double coneSize, final boolean adjustForDistance, final boolean seeThroughTransparentBlocks, final double... gazeHeights) {
        Vec3 look = target.getViewVector(1.0f).normalize();
        for (double gazeHeight : gazeHeights) {
            Vec3 dir = new Vec3(getX() - target.getX(), gazeHeight - target.getEyeY(), getZ() - target.getZ());
            double dist = dir.length();
            double dot = look.dot(dir.normalize());
            if (dot > 1.0d - (coneSize / (adjustForDistance ? dist : 1.0d))) {
                if (target.hasLineOfSight(this, seeThroughTransparentBlocks ? ClipContext.Block.VISUAL : ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, gazeHeight)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    public int getMaxFallDistance() {
        return getComfortableFallDistance(0.0f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final int getComfortableFallDistance(final float allowedDamage) {
        return Mth.floor(allowedDamage + 3.0f);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean causeFallDamage(final double fallDistance, final float damageModifier, final DamageSource damageSource) {
        double effectiveFallDistance;
        if (isIgnoringFallDamageFromCurrentImpulse()) {
            effectiveFallDistance = Math.min(fallDistance, this.currentImpulseImpactPos.y - getY());
            boolean hasLandedAboveCurrentImpulseImpactPosY = effectiveFallDistance <= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            if (hasLandedAboveCurrentImpulseImpactPosY) {
                resetCurrentImpulseContext();
            } else {
                tryResetCurrentImpulseContext();
            }
        } else {
            effectiveFallDistance = fallDistance;
        }
        boolean damaged = super.causeFallDamage(effectiveFallDistance, damageModifier, damageSource);
        int dmg = calculateFallDamage(effectiveFallDistance, damageModifier);
        if (dmg > 0) {
            resetCurrentImpulseContext();
            playSound(getFallDamageSound(dmg));
            playBlockFallSound();
            hurt(damageSource, dmg);
            return true;
        }
        return damaged;
    }

    public void setIgnoreFallDamageFromCurrentImpulse(final boolean ignoreFallDamage, final Vec3 newImpulseImpactPos) {
        if (ignoreFallDamage) {
            applyPostImpulseGraceTime(40);
            this.currentImpulseImpactPos = newImpulseImpactPos;
            return;
        }
        this.currentImpulseContextResetGraceTime = 0;
    }

    public void applyPostImpulseGraceTime(final int ticks) {
        this.currentImpulseContextResetGraceTime = Math.max(this.currentImpulseContextResetGraceTime, ticks);
    }

    public boolean isIgnoringFallDamageFromCurrentImpulse() {
        return this.currentImpulseImpactPos != null;
    }

    public void tryResetCurrentImpulseContext() {
        if (this.currentImpulseContextResetGraceTime == 0) {
            resetCurrentImpulseContext();
        }
    }

    public boolean isInPostImpulseGraceTime() {
        return this.currentImpulseContextResetGraceTime > 0;
    }

    public void resetCurrentImpulseContext() {
        this.currentImpulseContextResetGraceTime = 0;
        this.currentImpulseImpactPos = null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int calculateFallDamage(final double fallDistance, final float damageModifier) {
        if (is((TagKey) EntityTypeTags.FALL_DAMAGE_IMMUNE)) {
            return 0;
        }
        double baseDamage = calculateFallPower(fallDistance);
        return Mth.floor(baseDamage * damageModifier * getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER));
    }

    private double calculateFallPower(final double fallDistance) {
        return (fallDistance + 1.0E-6d) - getAttributeValue(Attributes.SAFE_FALL_DISTANCE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void playBlockFallSound() {
        if (isSilent()) {
            return;
        }
        int xx = Mth.floor(getX());
        int yy = Mth.floor(getY() - 0.20000000298023224d);
        int zz = Mth.floor(getZ());
        BlockState state = level().getBlockState(new BlockPos(xx, yy, zz));
        if (!state.isAir()) {
            BlockSoundSet blockSoundSet = state.getSounds(level());
            blockSoundSet.fallSound().ifPresent(fallSound -> {
                playSound(fallSound, blockSoundSet.volume() * 0.5f, blockSoundSet.pitch() * 0.75f);
            });
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public void animateHurt(final float yaw) {
        this.hurtDuration = 10;
        this.hurtTime = this.hurtDuration;
    }

    public int getArmorValue() {
        return Mth.floor(getAttributeValue(Attributes.ARMOR));
    }

    protected void hurtArmor(final DamageSource damageSource, final float damage) {
    }

    protected void hurtHelmet(final DamageSource damageSource, final float damage) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void doHurtEquipment(final DamageSource damageSource, final float damage, final EquipmentSlot... slots) {
        if (damage <= 0.0f) {
            return;
        }
        int durabilityDamage = (int) Math.max(1.0f, damage / 4.0f);
        for (EquipmentSlot slot : slots) {
            ItemStack itemStack = getItemBySlot(slot);
            Equippable equippable = (Equippable) itemStack.get(DataComponents.EQUIPPABLE);
            if (equippable != null && equippable.damageOnHurt() && itemStack.isDamageableItem() && itemStack.canBeHurtBy(damageSource)) {
                itemStack.hurtAndBreak(durabilityDamage, this, slot);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public float getDamageAfterArmorAbsorb(final DamageSource damageSource, float damage) {
        if (!damageSource.is(DamageTypeTags.BYPASSES_ARMOR)) {
            hurtArmor(damageSource, damage);
            damage = CombatRules.getDamageAfterAbsorb(this, damage, damageSource, getArmorValue(), (float) getAttributeValue(Attributes.ARMOR_TOUGHNESS));
        }
        return damage;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public float getDamageAfterMagicAbsorb(final DamageSource damageSource, float damage) {
        float enchantmentArmor;
        if (damageSource.is(DamageTypeTags.BYPASSES_EFFECTS)) {
            return damage;
        }
        if (hasEffect(MobEffects.RESISTANCE) && !damageSource.is(DamageTypeTags.BYPASSES_RESISTANCE)) {
            int absorbValue = (getEffect(MobEffects.RESISTANCE).getAmplifier() + 1) * 5;
            int absorb = 25 - absorbValue;
            float v = damage * absorb;
            damage = Math.max(v / 25.0f, 0.0f);
            float damageResisted = damage - damage;
            if (damageResisted > 0.0f && damageResisted < 3.4028235E37f) {
                if (this instanceof ServerPlayer) {
                    ServerPlayer serverPlayer = (ServerPlayer) this;
                    serverPlayer.awardStat(Stats.DAMAGE_RESISTED, Math.round(damageResisted * 10.0f));
                } else if (damageSource.getEntity() instanceof ServerPlayer) {
                    ((ServerPlayer) damageSource.getEntity()).awardStat(Stats.DAMAGE_DEALT_RESISTED, Math.round(damageResisted * 10.0f));
                }
            }
        }
        if (damage <= 0.0f) {
            return 0.0f;
        }
        if (damageSource.is(DamageTypeTags.BYPASSES_ENCHANTMENTS)) {
            return damage;
        }
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            enchantmentArmor = EnchantmentHelper.getDamageProtection(serverLevel, this, damageSource);
        } else {
            enchantmentArmor = 0.0f;
        }
        if (enchantmentArmor > 0.0f) {
            damage = CombatRules.getDamageAfterMagicAbsorb(damage, enchantmentArmor);
        }
        return damage;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void actuallyHurt(final ServerLevel level, final DamageSource source, float dmg) {
        if (isInvulnerableTo(level, source)) {
            return;
        }
        float dmg2 = getDamageAfterMagicAbsorb(source, getDamageAfterArmorAbsorb(source, dmg));
        float dmg3 = Math.max(dmg2 - getAbsorptionAmount(), 0.0f);
        setAbsorptionAmount(getAbsorptionAmount() - (dmg2 - dmg3));
        float absorbedDamage = dmg2 - dmg3;
        if (absorbedDamage > 0.0f && absorbedDamage < 3.4028235E37f) {
            Entity entity = source.getEntity();
            if (entity instanceof ServerPlayer) {
                ServerPlayer serverPlayer = (ServerPlayer) entity;
                serverPlayer.awardStat(Stats.DAMAGE_DEALT_ABSORBED, Math.round(absorbedDamage * 10.0f));
            }
        }
        if (dmg3 == 0.0f) {
            return;
        }
        getCombatTracker().recordDamage(source, dmg3);
        setHealth(getHealth() - dmg3);
        setAbsorptionAmount(getAbsorptionAmount() - dmg3);
        gameEvent(GameEvent.ENTITY_DAMAGE);
    }

    public CombatTracker getCombatTracker() {
        return this.combatTracker;
    }

    public LivingEntity getKillCredit() {
        if (this.lastHurtByPlayer != null) {
            return this.lastHurtByPlayer.getEntity(level(), Player.class);
        }
        if (this.lastHurtByMob != null) {
            return this.lastHurtByMob.getEntity(level(), LivingEntity.class);
        }
        return null;
    }

    public final float getMaxHealth() {
        return (float) getAttributeValue(Attributes.MAX_HEALTH);
    }

    public final float getMaxAbsorption() {
        return (float) getAttributeValue(Attributes.MAX_ABSORPTION);
    }

    public final int getArrowCount() {
        return ((Integer) this.entityData.get(DATA_ARROW_COUNT_ID)).intValue();
    }

    public final void setArrowCount(final int count) {
        this.entityData.set(DATA_ARROW_COUNT_ID, Integer.valueOf(count));
    }

    public final int getStingerCount() {
        return ((Integer) this.entityData.get(DATA_STINGER_COUNT_ID)).intValue();
    }

    public final void setStingerCount(final int count) {
        this.entityData.set(DATA_STINGER_COUNT_ID, Integer.valueOf(count));
    }

    private int getModifiedSwingDuration(final SwingAnimation animation) {
        int swingDuration = animation.duration();
        if (MobEffectUtil.hasDigSpeed(this)) {
            return swingDuration - (1 + MobEffectUtil.getDigSpeedAmplification(this));
        }
        if (hasEffect(MobEffects.MINING_FATIGUE)) {
            return swingDuration + ((1 + getEffect(MobEffects.MINING_FATIGUE).getAmplifier()) * 2);
        }
        return swingDuration;
    }

    @Deprecated
    public void swingAndResetAttackStrength(final InteractionHand hand, final SwingAnimation animation, final boolean sendToSwingingEntity) {
        swing(hand, animation, sendToSwingingEntity);
    }

    public boolean swing(final InteractionHand hand, final SwingAnimation animation, final boolean sendToSwingingEntity) {
        if (this.swingState.startIfAble(hand, animation, getModifiedSwingDuration(animation))) {
            Level level = level();
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                ClientboundSwingAnimationPacket packet = new ClientboundSwingAnimationPacket(this, hand, animation);
                ServerChunkCache chunkSource = serverLevel.getChunkSource();
                if (sendToSwingingEntity) {
                    chunkSource.sendToTrackingPlayersAndSelf(this, packet);
                    return true;
                }
                chunkSource.sendToTrackingPlayers(this, packet);
                return true;
            }
            return true;
        }
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    public void handleDamageEvent(final DamageSource source) {
        this.walkAnimation.setSpeed(1.5f);
        this.damageCooldownTime = 20;
        this.hurtDuration = 10;
        this.hurtTime = this.hurtDuration;
        SoundEvent hurtSound = getHurtSoundForDamage(source);
        if (hurtSound != null) {
            playSound(hurtSound, getSoundVolume(), ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f) + 1.0f);
        }
        setLastDamageSource(source);
    }

    @Override // net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        switch (id) {
            case 2:
                onKineticHit();
                return;
            case 3:
                SoundEvent deathSound = getDeathSound();
                if (deathSound != null) {
                    playSound(deathSound, getSoundVolume(), ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f) + 1.0f);
                }
                if (!(this instanceof Player)) {
                    setHealth(0.0f);
                    die(damageSources().generic());
                    return;
                }
                return;
            case 46:
                for (int i = 0; i < 128; i++) {
                    double d = i / 127.0d;
                    float xa = (this.random.nextFloat() - 0.5f) * 0.2f;
                    float ya = (this.random.nextFloat() - 0.5f) * 0.2f;
                    float za = (this.random.nextFloat() - 0.5f) * 0.2f;
                    double x = Mth.lerp(d, this.xo, getX()) + ((this.random.nextDouble() - 0.5d) * getBbWidth() * 2.0d);
                    double y = Mth.lerp(d, this.yo, getY()) + (this.random.nextDouble() * getBbHeight());
                    double z = Mth.lerp(d, this.zo, getZ()) + ((this.random.nextDouble() - 0.5d) * getBbWidth() * 2.0d);
                    level().addParticle(ParticleTypes.PORTAL, x, y, z, xa, ya, za);
                }
                return;
            case 47:
                breakItem(getItemBySlot(EquipmentSlot.MAINHAND));
                return;
            case 48:
                breakItem(getItemBySlot(EquipmentSlot.OFFHAND));
                return;
            case 49:
                breakItem(getItemBySlot(EquipmentSlot.HEAD));
                return;
            case 50:
                breakItem(getItemBySlot(EquipmentSlot.CHEST));
                return;
            case 51:
                breakItem(getItemBySlot(EquipmentSlot.LEGS));
                return;
            case 52:
                breakItem(getItemBySlot(EquipmentSlot.FEET));
                return;
            case 54:
                HoneyBlock.showJumpParticles(this);
                return;
            case 55:
                swapHandItems();
                return;
            case 60:
                makePoofParticles();
                return;
            case 65:
                breakItem(getItemBySlot(EquipmentSlot.BODY));
                return;
            case 67:
                makeDrownParticles();
                return;
            case 68:
                breakItem(getItemBySlot(EquipmentSlot.SADDLE));
                return;
            default:
                super.handleEntityEvent(id);
                return;
        }
    }

    public float getTicksSinceLastKineticHitFeedback(final float partial) {
        if (this.lastKineticHitFeedbackTime < 0) {
            return 0.0f;
        }
        return ((float) (level().getGameTime() - this.lastKineticHitFeedbackTime)) + partial;
    }

    public void makePoofParticles() {
        for (int i = 0; i < 20; i++) {
            double xa = this.random.nextGaussian() * 0.02d;
            double ya = this.random.nextGaussian() * 0.02d;
            double za = this.random.nextGaussian() * 0.02d;
            level().addParticle(ParticleTypes.POOF, getRandomX(1.0d) - (xa * 10.0d), getRandomY() - (ya * 10.0d), getRandomZ(1.0d) - (za * 10.0d), xa, ya, za);
        }
    }

    private void makeDrownParticles() {
        Vec3 movement = getDeltaMovement();
        double baseY = getY() + getEyeHeight();
        for (int i = 0; i < 8; i++) {
            double offsetX = this.random.triangle(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d);
            double offsetY = this.random.triangle(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d);
            double offsetZ = this.random.triangle(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d);
            level().addParticle(ParticleTypes.BUBBLE, getX() + offsetX, baseY + offsetY, getZ() + offsetZ, movement.x, movement.y, movement.z);
        }
    }

    private void onKineticHit() {
        if (level().getGameTime() - this.lastKineticHitFeedbackTime <= 10) {
            return;
        }
        this.lastKineticHitFeedbackTime = level().getGameTime();
        KineticWeapon kineticWeapon = (KineticWeapon) this.useItem.get(DataComponents.KINETIC_WEAPON);
        if (kineticWeapon == null) {
            return;
        }
        kineticWeapon.makeLocalHitSound(this);
    }

    private void swapHandItems() {
        ItemStack tmp = getItemBySlot(EquipmentSlot.OFFHAND);
        setItemSlot(EquipmentSlot.OFFHAND, getItemBySlot(EquipmentSlot.MAINHAND));
        setItemSlot(EquipmentSlot.MAINHAND, tmp);
    }

    @Override // net.minecraft.world.entity.Entity
    protected void onBelowWorld() {
        hurt(damageSources().fellOutOfWorld(), 4.0f);
    }

    @Override // net.minecraft.world.entity.Entity
    protected double getEntityBounciness() {
        return getAttributeValue(Attributes.BOUNCINESS);
    }

    public AttributeInstance getAttribute(final Holder<Attribute> attribute) {
        return getAttributes().getInstance(attribute);
    }

    public double getAttributeValue(final Holder<Attribute> attribute) {
        return getAttributes().getValue(attribute);
    }

    public double getAttributeBaseValue(final Holder<Attribute> attribute) {
        return getAttributes().getBaseValue(attribute);
    }

    public AttributeMap getAttributes() {
        return this.attributes;
    }

    public ItemStack getMainHandItem() {
        return getItemBySlot(EquipmentSlot.MAINHAND);
    }

    public ItemStack getOffhandItem() {
        return getItemBySlot(EquipmentSlot.OFFHAND);
    }

    public ItemStack getItemHeldByArm(final HumanoidArm arm) {
        return getMainArm() == arm ? getMainHandItem() : getOffhandItem();
    }

    @Override // net.minecraft.world.entity.Entity
    public ItemStack getWeaponItem() {
        return getMainHandItem();
    }

    public AttackRange getAttackRangeWith(final ItemStack weaponItem) {
        AttackRange attackRange = (AttackRange) weaponItem.get(DataComponents.ATTACK_RANGE);
        return attackRange != null ? attackRange : AttackRange.defaultFor(this);
    }

    public ItemStack getActiveItem() {
        if (isSpectator()) {
            return ItemStack.EMPTY;
        }
        if (isUsingItem()) {
            return getUseItem();
        }
        return getMainHandItem();
    }

    public boolean isHolding(final Item item) {
        return isHolding(heldItem -> {
            return heldItem.is((ItemStack) item);
        });
    }

    public boolean isHolding(final Predicate<ItemStack> itemPredicate) {
        return itemPredicate.test(getMainHandItem()) || itemPredicate.test(getOffhandItem());
    }

    public ItemStack getItemInHand(final InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND) {
            return getItemBySlot(EquipmentSlot.MAINHAND);
        }
        if (hand == InteractionHand.OFF_HAND) {
            return getItemBySlot(EquipmentSlot.OFFHAND);
        }
        throw new IllegalArgumentException("Invalid hand " + String.valueOf(hand));
    }

    public void setItemInHand(final InteractionHand hand, final ItemStack itemStack) {
        if (hand == InteractionHand.MAIN_HAND) {
            setItemSlot(EquipmentSlot.MAINHAND, itemStack);
        } else if (hand == InteractionHand.OFF_HAND) {
            setItemSlot(EquipmentSlot.OFFHAND, itemStack);
        } else {
            throw new IllegalArgumentException("Invalid hand " + String.valueOf(hand));
        }
    }

    public boolean hasItemInSlot(final EquipmentSlot slot) {
        return !getItemBySlot(slot).isEmpty();
    }

    public boolean canUseSlot(final EquipmentSlot slot) {
        return true;
    }

    public ItemStack getItemBySlot(final EquipmentSlot slot) {
        return this.equipment.get(slot);
    }

    public void setItemSlot(final EquipmentSlot slot, final ItemStack itemStack) {
        onEquipItem(slot, this.equipment.set(slot, itemStack), itemStack);
    }

    public float getArmorCoverPercentage() {
        int total = 0;
        int count = 0;
        Iterator<EquipmentSlot> it = EquipmentSlotGroup.ARMOR.iterator();
        while (it.hasNext()) {
            EquipmentSlot slot = it.next();
            if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                ItemStack itemStack = getItemBySlot(slot);
                if (!itemStack.isEmpty()) {
                    count++;
                }
                total++;
            }
        }
        if (total > 0) {
            return count / total;
        }
        return 0.0f;
    }

    @Override // net.minecraft.world.entity.Entity
    public void setSprinting(final boolean isSprinting) {
        super.setSprinting(isSprinting);
        AttributeInstance speed = getAttribute(Attributes.MOVEMENT_SPEED);
        speed.removeModifier(SPEED_MODIFIER_SPRINTING.id());
        if (isSprinting) {
            speed.addTransientModifier(SPEED_MODIFIER_SPRINTING);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public float getSoundVolume() {
        return 1.0f;
    }

    public float getVoicePitch() {
        if (isBaby()) {
            return ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f) + 1.5f;
        }
        return ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f) + 1.0f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isImmobile() {
        return isDeadOrDying();
    }

    @Override // net.minecraft.world.entity.Entity
    public void push(final Entity entity) {
        if (!isSleeping()) {
            super.push(entity);
        }
    }

    private void dismountVehicle(final Entity vehicle) {
        Vec3 teleportTarget;
        if (isRemoved()) {
            teleportTarget = position();
        } else if (vehicle.isRemoved() || level().getBlockState(vehicle.blockPosition()).is((TagKey) BlockTags.PORTALS)) {
            double maxY = Math.max(getY(), vehicle.getY());
            teleportTarget = new Vec3(getX(), maxY, getZ());
            boolean isSmall = getBbWidth() <= 4.0f && getBbHeight() <= 4.0f;
            if (isSmall) {
                double halfHeight = getBbHeight() / 2.0d;
                Vec3 center = teleportTarget.add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, halfHeight, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                VoxelShape allowedCenters = Shapes.create(AABB.ofSize(center, getBbWidth(), getBbHeight(), getBbWidth()));
                teleportTarget = (Vec3) level().findFreePosition(this, allowedCenters, center, getBbWidth(), getBbHeight(), getBbWidth()).map(pos -> {
                    return pos.add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -halfHeight, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                }).orElse(teleportTarget);
            }
        } else {
            teleportTarget = vehicle.getDismountLocationForPassenger(this);
        }
        dismountTo(teleportTarget.x, teleportTarget.y, teleportTarget.z);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean shouldShowName() {
        return isCustomNameVisible();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public float getJumpPower() {
        return getJumpPower(1.0f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public float getJumpPower(final float multiplier) {
        return (((float) getAttributeValue(Attributes.JUMP_STRENGTH)) * multiplier * getBlockJumpFactor()) + getJumpBoostPower();
    }

    public float getJumpBoostPower() {
        if (hasEffect(MobEffects.JUMP_BOOST)) {
            return 0.1f * (getEffect(MobEffects.JUMP_BOOST).getAmplifier() + 1.0f);
        }
        return 0.0f;
    }

    @VisibleForTesting
    public void jumpFromGround() {
        float jumpPower = getJumpPower();
        if (jumpPower <= 1.0E-5f) {
            return;
        }
        Vec3 movement = getDeltaMovement();
        setDeltaMovement(movement.x, Math.max(jumpPower, movement.y), movement.z);
        if (isSprinting()) {
            float angle = getYRot() * 0.017453292f;
            addDeltaMovement(new Vec3((-Mth.sin(angle)) * CLIMBING_VERTICAL_SPEED, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, Mth.cos(angle) * CLIMBING_VERTICAL_SPEED));
        }
        this.needsSync = true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void goDownInWater() {
        addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -0.03999999910593033d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void jumpInLiquid(final List<Holder<Fluid>> fluidTypes) {
        addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.03999999910593033d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    protected float getWaterSlowDown() {
        return Fluids.WATER.getDrag();
    }

    public boolean canStandOnFluid(final FluidState fluid) {
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    protected double getDefaultGravity() {
        return getAttributeValue(Attributes.GRAVITY);
    }

    @Override // net.minecraft.world.entity.Entity
    protected double getEffectiveGravity() {
        boolean isFalling = getDeltaMovement().y <= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        if (isFalling && hasEffect(MobEffects.SLOW_FALLING)) {
            return Math.min(getGravity(), 0.01d);
        }
        return getGravity();
    }

    public void travel(final Vec3 input) {
        if (shouldTravelInFluid(level().getFluidState(blockPosition()))) {
            travelInFluid(input);
        } else if (isFallFlying()) {
            travelFallFlying(input);
        } else {
            travelInAir(input);
        }
    }

    public VoxelShape getLiquidCollisionShape() {
        return Shapes.empty();
    }

    protected boolean shouldTravelInFluid(final FluidState fluidState) {
        return isInLiquid() && isAffectedByFluids() && !canStandOnFluid(fluidState);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void travelFlying(final Vec3 input, final float speed) {
        travelFlying(input, 0.02f, speed);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void travelFlying(final Vec3 input, final float fluidSpeed, final float airSpeed) {
        OptionalDouble fluidDrag = this.fluidInteraction.getDrag();
        moveRelative(fluidDrag.isPresent() ? fluidSpeed : airSpeed, input);
        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(getDeltaMovement().scale(fluidDrag.orElse(0.9100000262260437d)));
    }

    private void travelInAir(final Vec3 input) {
        double movementY;
        BlockPos posBelow = getBlockPosBelowThatAffectsMyMovement();
        float blockFriction = onGround() ? computeModifiedFriction(level().getBlockState(posBelow).getBlock().getFriction(), (float) getAttributeValue(Attributes.FRICTION_MODIFIER)) : 1.0f;
        Vec3 movement = handleRelativeFrictionAndCalculateMovement(input, blockFriction);
        double movementY2 = movement.y;
        MobEffectInstance levitationEffect = getEffect(MobEffects.LEVITATION);
        if (levitationEffect != null) {
            movementY = movementY2 + (((0.05d * (levitationEffect.getAmplifier() + 1)) - movement.y) * CLIMBING_VERTICAL_SPEED);
        } else if (!level().isClientSide() || level().hasChunkAt(posBelow)) {
            movementY = movementY2 - getEffectiveGravity();
        } else if (getY() > level().getMinY()) {
            movementY = -0.1d;
        } else {
            movementY = 0.0d;
        }
        if (shouldDiscardFriction()) {
            setDeltaMovement(movement.x, movementY, movement.z);
            return;
        }
        float entityAirDragModifier = (float) getAttributeValue(Attributes.AIR_DRAG_MODIFIER);
        float airDrag = computeModifiedFriction(0.91f, entityAirDragModifier);
        float friction = blockFriction * airDrag;
        float verticalFriction = omnidirectionalAirMover() ? airDrag : computeModifiedFriction(0.98f, entityAirDragModifier);
        setDeltaMovement(movement.x * friction, movementY * verticalFriction, movement.z * friction);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public float getAirDrag() {
        return computeModifiedFriction(omnidirectionalAirMover() ? 0.91f : 0.98f, (float) getAttributeValue(Attributes.AIR_DRAG_MODIFIER));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void travelInFluid(final Vec3 input) {
        boolean isFalling = getDeltaMovement().y <= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        double oldY = getY();
        double baseGravity = getEffectiveGravity();
        if (isInWater()) {
            travelInWater(input, baseGravity, isFalling, oldY);
        } else {
            travelInLava(input, baseGravity, isFalling, oldY);
        }
        floatInLiquidWhileRidden();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void travelInWater(final Vec3 input, final double baseGravity, final boolean isFalling, final double oldY) {
        float slowDown = isSprinting() ? 0.9f : getWaterSlowDown();
        float speed = 0.02f;
        float waterWalker = (float) getAttributeValue(Attributes.WATER_MOVEMENT_EFFICIENCY);
        if (!onGround()) {
            waterWalker *= 0.5f;
        }
        if (waterWalker > 0.0f) {
            slowDown += (0.54600006f - slowDown) * waterWalker;
            speed = 0.02f + ((getSpeed() - 0.02f) * waterWalker);
        }
        if (hasEffect(MobEffects.DOLPHINS_GRACE)) {
            slowDown = 0.96f;
        }
        moveRelative(speed, input);
        move(MoverType.SELF, getDeltaMovement());
        Vec3 movement = getDeltaMovement();
        if (this.horizontalCollision && onClimbable()) {
            movement = new Vec3(movement.x, CLIMBING_VERTICAL_SPEED, movement.z);
        }
        setDeltaMovement(getFluidFallingAdjustedMovement(baseGravity, isFalling, movement.multiply(slowDown, Fluids.WATER.getDrag(), slowDown)));
        jumpOutOfFluid(oldY);
    }

    private void travelInLava(final Vec3 input, final double baseGravity, final boolean isFalling, final double oldY) {
        moveRelative(0.02f, input);
        move(MoverType.SELF, getDeltaMovement());
        if (isFluidDeepEnoughToSwim(FluidTags.LAVA)) {
            setDeltaMovement(getDeltaMovement().scale(Fluids.LAVA.getDrag()));
        } else {
            setDeltaMovement(getDeltaMovement().multiply(Fluids.LAVA.getDrag(), 0.800000011920929d, Fluids.LAVA.getDrag()));
            Vec3 movement = getFluidFallingAdjustedMovement(baseGravity, isFalling, getDeltaMovement());
            setDeltaMovement(movement);
        }
        if (baseGravity != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, (-baseGravity) / 4.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
        jumpOutOfFluid(oldY);
    }

    protected void jumpOutOfFluid(final double oldY) {
        if (isJumping() || isSwimming() || hasControllingPassenger()) {
            Vec3 movement = getDeltaMovement();
            if (this.horizontalCollision && isFree(movement.x, ((movement.y + 0.6000000238418579d) - getY()) + oldY, movement.z)) {
                setDeltaMovement(movement.x, 0.30000001192092896d, movement.z);
            }
        }
    }

    private void floatInLiquidWhileRidden() {
        if (isVehicle() && is((TagKey) EntityTypeTags.CAN_FLOAT_WHILE_RIDDEN) && isFluidDeepEnoughToSwim(FluidTags.ENTITY_FLOATABLE)) {
            addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.03999999910593033d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
    }

    public boolean isFluidDeepEnoughToSwim(final TagKey<Fluid> fluidTag) {
        return getFluidHeight(fluidTag) > getFluidJumpThreshold();
    }

    private void travelFallFlying(final Vec3 input) {
        if (onClimbable()) {
            travelInAir(input);
            stopFallFlying();
            return;
        }
        Vec3 lastMovement = getDeltaMovement();
        double lastSpeed = lastMovement.horizontalDistance();
        setDeltaMovement(updateFallFlyingMovement(lastMovement));
        move(MoverType.SELF, getDeltaMovement());
        if (!level().isClientSide()) {
            double newSpeed = getDeltaMovement().horizontalDistance();
            handleFallFlyingCollisions(lastSpeed, newSpeed);
        }
    }

    public void stopFallFlying() {
        setSharedFlag(7, true);
        setSharedFlag(7, false);
    }

    private Vec3 updateFallFlyingMovement(Vec3 movement) {
        Vec3 lookAngle = getLookAngle();
        float leanAngle = getXRot() * 0.017453292f;
        double lookHorLength = Math.sqrt((lookAngle.x * lookAngle.x) + (lookAngle.z * lookAngle.z));
        double moveHorLength = movement.horizontalDistance();
        double gravity = getEffectiveGravity();
        double liftForce = Mth.square(Math.cos(leanAngle));
        Vec3 movement2 = movement.add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, gravity * ((-1.0d) + (liftForce * 0.75d)), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        if (movement2.y < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && lookHorLength > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            double convert = movement2.y * (-0.1d) * liftForce;
            movement2 = movement2.add((lookAngle.x * convert) / lookHorLength, convert, (lookAngle.z * convert) / lookHorLength);
        }
        if (leanAngle < 0.0f && lookHorLength > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            double convert2 = moveHorLength * (-Mth.sin(leanAngle)) * 0.04d;
            movement2 = movement2.add(((-lookAngle.x) * convert2) / lookHorLength, convert2 * 3.2d, ((-lookAngle.z) * convert2) / lookHorLength);
        }
        if (lookHorLength > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            movement2 = movement2.add((((lookAngle.x / lookHorLength) * moveHorLength) - movement2.x) * 0.1d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, (((lookAngle.z / lookHorLength) * moveHorLength) - movement2.z) * 0.1d);
        }
        return movement2.multiply(0.9900000095367432d, 0.9800000190734863d, 0.9900000095367432d);
    }

    private void handleFallFlyingCollisions(final double moveHorLength, final double newMoveHorLength) {
        if (this.horizontalCollision) {
            double diff = moveHorLength - newMoveHorLength;
            float dmg = (float) ((diff * 10.0d) - 3.0d);
            if (dmg > 0.0f) {
                playSound(getFallDamageSound((int) dmg));
                hurt(damageSources().flyIntoWall(), dmg);
            }
        }
    }

    private void travelRidden(final Player controller, final Vec3 selfInput) {
        Vec3 riddenInput = getRiddenInput(controller, selfInput);
        tickRidden(controller, riddenInput);
        if (canSimulateMovement()) {
            setSpeed(getRiddenSpeed(controller));
            travel(riddenInput);
            return;
        }
        setDeltaMovement(Vec3.ZERO);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void tickRidden(final Player controller, final Vec3 riddenInput) {
    }

    protected Vec3 getRiddenInput(final Player controller, final Vec3 selfInput) {
        return selfInput;
    }

    protected float getRiddenSpeed(final Player controller) {
        return getSpeed();
    }

    public void calculateEntityAnimation(final boolean useY) {
        float distance = (float) Mth.length(getX() - this.xo, useY ? getY() - this.yo : RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, getZ() - this.zo);
        if (isPassenger() || !isAlive()) {
            this.walkAnimation.stop();
        } else {
            updateWalkAnimation(distance);
        }
    }

    protected void updateWalkAnimation(final float distance) {
        float targetSpeed = Math.min(distance * 4.0f, 1.0f);
        this.walkAnimation.update(targetSpeed, 0.4f, isBaby() ? 3.0f : 1.0f);
    }

    private Vec3 handleRelativeFrictionAndCalculateMovement(final Vec3 input, final float friction) {
        moveRelative(getFrictionInfluencedSpeed(friction), input);
        setDeltaMovement(handleOnClimbable(getDeltaMovement()));
        move(MoverType.SELF, getDeltaMovement());
        Vec3 movement = getDeltaMovement();
        if ((this.horizontalCollision || this.jumping) && (onClimbable() || (this.wasInPowderSnow && PowderSnowBlock.canEntityWalkOnPowderSnow(this)))) {
            movement = new Vec3(movement.x, CLIMBING_VERTICAL_SPEED, movement.z);
        }
        return movement;
    }

    public Vec3 getFluidFallingAdjustedMovement(final double baseGravity, final boolean isFalling, final Vec3 movement) {
        double yd;
        if (baseGravity != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && !isSprinting()) {
            if (isFalling && Math.abs(movement.y - 0.005d) >= 0.003d && Math.abs(movement.y - (baseGravity / 16.0d)) < 0.003d) {
                yd = -0.003d;
            } else {
                yd = movement.y - (baseGravity / 16.0d);
            }
            return new Vec3(movement.x, yd, movement.z);
        }
        return movement;
    }

    private Vec3 handleOnClimbable(Vec3 delta) {
        if (onClimbable()) {
            resetFallDistance();
            double xd = Math.clamp(delta.x, -0.15000000596046448d, 0.15000000596046448d);
            double zd = Math.clamp(delta.z, -0.15000000596046448d, 0.15000000596046448d);
            double yd = Math.max(delta.y, -0.15000000596046448d);
            if (yd < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && !getInBlockState().is((BlockState) Blocks.SCAFFOLDING) && isSuppressingSlidingDownLadder() && (this instanceof Player)) {
                yd = 0.0d;
            }
            delta = new Vec3(xd, yd, zd);
        }
        return delta;
    }

    private float getFrictionInfluencedSpeed(final float blockFriction) {
        if (onGround()) {
            if (blockFriction > 0.6d) {
                return getSpeed() * (0.21600002f / ((blockFriction * blockFriction) * blockFriction));
            }
            return getSpeed();
        }
        return getFlyingSpeed();
    }

    protected float getFlyingSpeed() {
        if (getControllingPassenger() instanceof Player) {
            return getSpeed() * 0.1f;
        }
        return 0.02f;
    }

    public float getSpeed() {
        return this.speed;
    }

    public void setSpeed(final float speed) {
        this.speed = speed;
    }

    public boolean doHurtTarget(final ServerLevel level, final Entity target) {
        setLastHurtMob(target);
        return false;
    }

    public void causeExtraKnockback(final Entity target, final float knockback, final Vec3 oldMovement, final DamageSource damageSource, final float damage, final boolean comesFromEffect) {
        if (knockback > 0.0f && (target instanceof LivingEntity)) {
            LivingEntity livingTarget = (LivingEntity) target;
            livingTarget.knockback(knockback, Mth.sin(getYRot() * 0.017453292f), -Mth.cos(getYRot() * 0.017453292f), damageSource, damage, comesFromEffect);
            setDeltaMovement(getDeltaMovement().multiply(0.6d, 1.0d, 0.6d));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void playAttackSound() {
    }

    @Override // net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        updatingUsingItem();
        updateSwimAmount();
        if (!level().isClientSide()) {
            int arrowCount = getArrowCount();
            if (arrowCount > 0) {
                if (this.removeArrowTime <= 0) {
                    this.removeArrowTime = 20 * (30 - arrowCount);
                }
                this.removeArrowTime--;
                if (this.removeArrowTime <= 0) {
                    setArrowCount(arrowCount - 1);
                }
            }
            int stingerCount = getStingerCount();
            if (stingerCount > 0) {
                if (this.removeStingerTime <= 0) {
                    this.removeStingerTime = 20 * (30 - stingerCount);
                }
                this.removeStingerTime--;
                if (this.removeStingerTime <= 0) {
                    setStingerCount(stingerCount - 1);
                }
            }
            detectEquipmentUpdates();
            if (this.tickCount % 20 == 0) {
                getCombatTracker().recheckStatus();
            }
            if (isSleeping() && (!canInteractWithLevel() || !checkBedExists())) {
                stopSleeping();
            }
        }
        if (!isRemoved()) {
            aiStep();
        }
        double xd = getX() - this.xo;
        double zd = getZ() - this.zo;
        float sideDist = (float) ((xd * xd) + (zd * zd));
        float yBodyRotT = this.yBodyRot;
        if (sideDist > 0.0025000002f) {
            float walkDirection = (((float) Mth.atan2(zd, xd)) * 57.295776f) - 90.0f;
            float diffBetweenDirectionAndFacing = Mth.abs(Mth.wrapDegrees(getYRot()) - walkDirection);
            if (95.0f < diffBetweenDirectionAndFacing && diffBetweenDirectionAndFacing < 265.0f) {
                yBodyRotT = walkDirection - 180.0f;
            } else {
                yBodyRotT = walkDirection;
            }
        }
        if (this.swingState.animation > 0.0f) {
            yBodyRotT = getYRot();
        }
        ProfilerFiller profiler = Profiler.get();
        profiler.push("headTurn");
        tickHeadTurn(yBodyRotT);
        profiler.pop();
        profiler.push("rangeChecks");
        while (getYRot() - this.yRotO < -180.0f) {
            this.yRotO -= 360.0f;
        }
        while (getYRot() - this.yRotO >= 180.0f) {
            this.yRotO += 360.0f;
        }
        while (this.yBodyRot - this.yBodyRotO < -180.0f) {
            this.yBodyRotO -= 360.0f;
        }
        while (this.yBodyRot - this.yBodyRotO >= 180.0f) {
            this.yBodyRotO += 360.0f;
        }
        while (getXRot() - this.xRotO < -180.0f) {
            this.xRotO -= 360.0f;
        }
        while (getXRot() - this.xRotO >= 180.0f) {
            this.xRotO += 360.0f;
        }
        while (this.yHeadRot - this.yHeadRotO < -180.0f) {
            this.yHeadRotO -= 360.0f;
        }
        while (this.yHeadRot - this.yHeadRotO >= 180.0f) {
            this.yHeadRotO += 360.0f;
        }
        profiler.pop();
        if (isFallFlying()) {
            this.fallFlyTicks++;
        } else {
            this.fallFlyTicks = 0;
        }
        if (isSleeping()) {
            setXRot(0.0f);
        }
        refreshDirtyAttributes();
        this.elytraAnimationState.tick();
        if (this.currentImpulseContextResetGraceTime > 0) {
            this.currentImpulseContextResetGraceTime--;
        }
    }

    public boolean wasRecentlyStabbed(final Entity target, final int allowedTime) {
        return this.recentKineticEnemies != null && this.recentKineticEnemies.containsKey(target) && level().getGameTime() - this.recentKineticEnemies.getLong(target) < ((long) allowedTime);
    }

    public void rememberStabbedEntity(final Entity target) {
        if (this.recentKineticEnemies != null) {
            this.recentKineticEnemies.put(target, level().getGameTime());
        }
    }

    public int stabbedEntities(final Predicate<Entity> filter) {
        if (this.recentKineticEnemies == null) {
            return 0;
        }
        return (int) this.recentKineticEnemies.keySet().stream().filter(filter).count();
    }

    public boolean stabAttack(final EquipmentSlot weaponSlot, final Entity target, final float baseDamage, final boolean dealsDamage, final boolean dealsKnockback, final boolean dismounts) {
        Level level = level();
        if (!(level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        ItemStack weaponItem = getItemBySlot(weaponSlot);
        DamageSource damageSource = weaponItem.getDamageSource(this);
        float postEnchantmentDamage = EnchantmentHelper.modifyDamage(serverLevel, weaponItem, target, damageSource, baseDamage);
        Vec3 oldMovement = target.getDeltaMovement();
        boolean dealtDamage = dealsDamage && target.hurtServer(serverLevel, damageSource, postEnchantmentDamage);
        boolean affected = dealsKnockback | dealtDamage;
        if (dealsKnockback) {
            causeExtraKnockback(target, 0.4f, oldMovement, damageSource, postEnchantmentDamage, false);
            causeExtraKnockback(target, getKnockback(target, damageSource), oldMovement, damageSource, postEnchantmentDamage, true);
        }
        if (dismounts && target.isPassenger() && !target.is((TagKey) EntityTypeTags.CANNOT_BE_DISMOUNTED_BY_ITEM_USAGE)) {
            affected = true;
            target.stopRiding();
        }
        if (target instanceof LivingEntity) {
            LivingEntity livingTarget = (LivingEntity) target;
            weaponItem.hurtEnemy(livingTarget, this);
        }
        if (dealtDamage) {
            EnchantmentHelper.doPostAttackEffects(serverLevel, target, damageSource);
        }
        if (!affected) {
            return false;
        }
        setLastHurtMob(target);
        playAttackSound();
        return true;
    }

    public void onAttack() {
    }

    private void detectEquipmentUpdates() {
        Map<EquipmentSlot, ItemStack> changedItems = collectEquipmentChanges(this.lastEquipmentItems);
        if (changedItems != null) {
            handleHandSwap(changedItems);
            if (!changedItems.isEmpty()) {
                handleEquipmentChanges(changedItems);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Map<EquipmentSlot, ItemStack> collectEquipmentChanges(final Map<EquipmentSlot, ItemStack> lastEquipmentItems) {
        Map<EquipmentSlot, ItemStack> changedItems = null;
        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            ItemStack previous = lastEquipmentItems.get(slot);
            ItemStack current = getItemBySlot(slot);
            if (equipmentHasChanged(previous, current)) {
                if (changedItems == null) {
                    changedItems = new EnumMap<>(EquipmentSlot.class);
                }
                changedItems.put(slot, current);
                AttributeMap attributes = getAttributes();
                if (!previous.isEmpty()) {
                    stopLocationBasedEffects(previous, slot, attributes);
                }
            }
        }
        if (changedItems != null) {
            for (Map.Entry<EquipmentSlot, ItemStack> entry : changedItems.entrySet()) {
                EquipmentSlot slot2 = entry.getKey();
                ItemStack current2 = entry.getValue();
                if (!current2.isEmpty() && !current2.isBroken()) {
                    current2.forEachModifier(slot2, attribute, modifier -> {
                        AttributeInstance instance = this.attributes.getInstance(attribute);
                        if (instance != null) {
                            instance.removeModifier(modifier.id());
                            instance.addTransientModifier(modifier);
                        }
                    });
                    Level level = level();
                    if (level instanceof ServerLevel) {
                        ServerLevel serverLevel = (ServerLevel) level;
                        EnchantmentHelper.runLocationChangedEffects(serverLevel, current2, this, slot2);
                    }
                }
            }
        }
        return changedItems;
    }

    public boolean equipmentHasChanged(final ItemStack previous, final ItemStack current) {
        return !ItemStack.matches(current, previous);
    }

    private void handleHandSwap(final Map<EquipmentSlot, ItemStack> changedItems) {
        ItemStack currentMainHand = changedItems.get(EquipmentSlot.MAINHAND);
        ItemStack currentOffHand = changedItems.get(EquipmentSlot.OFFHAND);
        if (currentMainHand != null && currentOffHand != null && ItemStack.matches(currentMainHand, this.lastEquipmentItems.get(EquipmentSlot.OFFHAND)) && ItemStack.matches(currentOffHand, this.lastEquipmentItems.get(EquipmentSlot.MAINHAND))) {
            ((ServerLevel) level()).getChunkSource().sendToTrackingPlayers(this, new ClientboundEntityEventPacket(this, (byte) 55));
            changedItems.remove(EquipmentSlot.MAINHAND);
            changedItems.remove(EquipmentSlot.OFFHAND);
            this.lastEquipmentItems.put(EquipmentSlot.MAINHAND, currentMainHand.copy());
            this.lastEquipmentItems.put(EquipmentSlot.OFFHAND, currentOffHand.copy());
        }
    }

    private void handleEquipmentChanges(final Map<EquipmentSlot, ItemStack> changedItems) {
        List<Pair<EquipmentSlot, ItemStack>> itemsToSend = new ArrayList<>(changedItems.size());
        changedItems.forEach(slot, newItem -> {
            ItemStack newItemToStore = newItem.copy();
            itemsToSend.add(Pair.of(slot, newItemToStore));
            this.lastEquipmentItems.put(slot, newItemToStore);
        });
        updatePlayersWithNewEquipment((ServerLevel) level(), itemsToSend);
    }

    private void updatePlayersWithNewEquipment(final ServerLevel level, final List<Pair<EquipmentSlot, ItemStack>> itemsToSend) {
        level.getChunkSource().sendToTrackingPlayers(this, new ClientboundSetEquipmentPacket(getId(), itemsToSend));
    }

    protected void tickHeadTurn(final float yBodyRotT) {
        float yBodyRotD = Mth.wrapDegrees(yBodyRotT - this.yBodyRot);
        this.yBodyRot += yBodyRotD * 0.3f;
        float headDiff = Mth.wrapDegrees(getYRot() - this.yBodyRot);
        float maxHeadRotation = getMaxHeadRotationRelativeToBody();
        if (Math.abs(headDiff) > maxHeadRotation) {
            this.yBodyRot += headDiff - (Mth.sign(headDiff) * maxHeadRotation);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public float getMaxHeadRotationRelativeToBody() {
        return 50.0f;
    }

    /* JADX WARN: Removed duplicated region for block: B:102:0x02d3  */
    /* JADX WARN: Removed duplicated region for block: B:105:0x0300  */
    /* JADX WARN: Removed duplicated region for block: B:111:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:78:0x0228  */
    /* JADX WARN: Removed duplicated region for block: B:81:0x0245  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void aiStep() {
        /*
            Method dump skipped, instructions count: 805
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.LivingEntity.aiStep():void");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void applyInput() {
        this.xxa *= 0.98f;
        this.zza *= 0.98f;
    }

    public boolean isSensitiveToWater() {
        return false;
    }

    public boolean isJumping() {
        return this.jumping;
    }

    protected void updateFallFlying() {
        checkFallDistanceAccumulation();
        if (!level().isClientSide()) {
            if (!canGlide()) {
                setSharedFlag(7, false);
                return;
            }
            int checkFallFlyTicks = this.fallFlyTicks + 1;
            if (checkFallFlyTicks % 10 == 0) {
                int freeFallInterval = checkFallFlyTicks / 10;
                if (freeFallInterval % 2 == 0) {
                    List<EquipmentSlot> slotsWithGliders = EquipmentSlot.VALUES.stream().filter(slot -> {
                        return canGlideUsing(getItemBySlot(slot), slot);
                    }).toList();
                    EquipmentSlot slotToDamage = (EquipmentSlot) Util.getRandom(slotsWithGliders, this.random);
                    getItemBySlot(slotToDamage).hurtAndBreak(1, this, slotToDamage);
                }
                gameEvent(GameEvent.ELYTRA_GLIDE);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean canGlide() {
        if (onGround() || isPassenger() || hasEffect(MobEffects.LEVITATION)) {
            return false;
        }
        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            if (canGlideUsing(getItemBySlot(slot), slot)) {
                return true;
            }
        }
        return false;
    }

    protected void serverAiStep() {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void pushEntities() {
        List<Entity> pushableEntities = level().getPushableEntities(this, getBoundingBox());
        if (pushableEntities.isEmpty()) {
            return;
        }
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            int maxCramming = ((Integer) serverLevel.getGameRules().get(GameRules.MAX_ENTITY_CRAMMING)).intValue();
            if (maxCramming > 0 && pushableEntities.size() > maxCramming - 1 && this.random.nextInt(4) == 0) {
                int count = 0;
                for (Entity entity : pushableEntities) {
                    if (!entity.isPassenger()) {
                        count++;
                    }
                }
                if (count > maxCramming - 1) {
                    hurtServer(serverLevel, damageSources().cramming(), 6.0f);
                }
            }
        }
        for (Entity entity2 : pushableEntities) {
            doPush(entity2);
        }
    }

    protected void checkAutoSpinAttack(final AABB old, final AABB current) {
        AABB minmax = old.minmax(current);
        List<Entity> entities = level().getEntities(this, minmax);
        if (!entities.isEmpty()) {
            Iterator<Entity> it = entities.iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                Entity entity = it.next();
                if (entity instanceof LivingEntity) {
                    LivingEntity livingEntity = (LivingEntity) entity;
                    doAutoAttackOnTouch(livingEntity);
                    this.autoSpinAttackTicks = 0;
                    setDeltaMovement(getDeltaMovement().scale(-0.2d));
                    break;
                }
            }
        } else if (this.horizontalCollision) {
            this.autoSpinAttackTicks = 0;
        }
        if (!level().isClientSide() && this.autoSpinAttackTicks <= 0) {
            setLivingEntityFlag(4, false);
            this.autoSpinAttackDmg = 0.0f;
            this.autoSpinAttackItemStack = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void doPush(final Entity entity) {
        entity.push(this);
    }

    protected void doAutoAttackOnTouch(final LivingEntity entity) {
    }

    public boolean isAutoSpinAttack() {
        return (((Byte) this.entityData.get(DATA_LIVING_ENTITY_FLAGS)).byteValue() & 4) != 0;
    }

    @Override // net.minecraft.world.entity.Entity
    public void stopRiding() {
        Entity oldVehicle = getVehicle();
        super.stopRiding();
        if (oldVehicle != null && oldVehicle != getVehicle() && !level().isClientSide()) {
            dismountVehicle(oldVehicle);
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public void rideTick() {
        super.rideTick();
        resetFallDistance();
    }

    @Override // net.minecraft.world.entity.Entity
    protected InterpolationHandler createInterpolationHandler() {
        return SteppedInterpolationHandler.create(this);
    }

    @Override // net.minecraft.world.entity.Entity
    public void lerpHeadTo(final float yRot) {
        this.lerpYHeadRot = yRot;
        this.lerpHeadSteps = 3;
    }

    public void setJumping(final boolean jump) {
        this.jumping = jump;
    }

    public void onItemPickup(final ItemEntity entity) {
        Entity thrower = entity.getOwner();
        if (thrower instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer) thrower;
            CriteriaTriggers.THROWN_ITEM_PICKED_UP_BY_ENTITY.trigger(serverPlayer, entity.getItem(), this);
        }
    }

    public void take(final Entity entity, final int orgCount) {
        if (!entity.isRemoved() && !level().isClientSide()) {
            if ((entity instanceof ItemEntity) || (entity instanceof AbstractArrow) || (entity instanceof ExperienceOrb)) {
                ((ServerLevel) level()).getChunkSource().sendToTrackingPlayers(entity, new ClientboundTakeItemEntityPacket(entity.getId(), getId(), orgCount));
            }
        }
    }

    public boolean hasLineOfSight(final Entity target) {
        return hasLineOfSight(target, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, target.getEyeY());
    }

    public boolean hasLineOfSight(final Entity target, final ClipContext.Block blockCollidingContext, final ClipContext.Fluid fluidCollidingContext, final double eyeHeight) {
        if (target.level() != level()) {
            return false;
        }
        Vec3 from = new Vec3(getX(), getEyeY(), getZ());
        Vec3 to = new Vec3(target.getX(), eyeHeight, target.getZ());
        return to.distanceTo(from) <= MAX_LINE_OF_SIGHT_TEST_RANGE && level().clip(new ClipContext(from, to, blockCollidingContext, fluidCollidingContext, this)).getType() == HitResult.Type.MISS;
    }

    @Override // net.minecraft.world.entity.Entity
    public float getViewYRot(final float a) {
        if (a == 1.0f) {
            return this.yHeadRot;
        }
        return Mth.rotLerp(a, this.yHeadRotO, this.yHeadRot);
    }

    public SwingDescription getCurrentSwing() {
        return this.swingState.currentSwing;
    }

    public float getSwingAnimation(final float partialTicks) {
        return this.swingState.getAnimation(partialTicks);
    }

    public boolean isSwinging() {
        return this.swingState.isSwinging();
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isPushable() {
        if (!isAlwaysTicking()) {
            Level level = level();
            if (level instanceof ServerLevel) {
                ServerLevel level2 = (ServerLevel) level;
                if (!level2.isPositionEntityTicking(blockPosition())) {
                    return false;
                }
            }
        }
        return (!isAlive() || isSpectator() || onClimbable()) ? false : true;
    }

    @Override // net.minecraft.world.entity.Entity
    public float getYHeadRot() {
        return this.yHeadRot;
    }

    @Override // net.minecraft.world.entity.Entity
    public void setYHeadRot(final float yHeadRot) {
        this.yHeadRot = yHeadRot;
    }

    @Override // net.minecraft.world.entity.Entity
    public void setYBodyRot(final float yBodyRot) {
        this.yBodyRot = yBodyRot;
    }

    @Override // net.minecraft.world.entity.Entity
    public Vec3 getRelativePortalPosition(final Direction.Axis axis, final BlockUtil.FoundRectangle portalArea) {
        return resetForwardDirectionOfRelativePortalPosition(super.getRelativePortalPosition(axis, portalArea));
    }

    public static Vec3 resetForwardDirectionOfRelativePortalPosition(final Vec3 offsets) {
        return new Vec3(offsets.x, offsets.y, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    public float getAbsorptionAmount() {
        return this.absorptionAmount;
    }

    public final void setAbsorptionAmount(final float absorptionAmount) {
        internalSetAbsorptionAmount(Math.clamp(absorptionAmount, 0.0f, getMaxAbsorption()));
    }

    protected void internalSetAbsorptionAmount(final float absorptionAmount) {
        this.absorptionAmount = absorptionAmount;
    }

    public void onEnterCombat() {
    }

    public void onLeaveCombat() {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void updateEffectVisibility() {
        this.effectsDirty = true;
    }

    public boolean isUsingItem() {
        return (((Byte) this.entityData.get(DATA_LIVING_ENTITY_FLAGS)).byteValue() & 1) > 0;
    }

    public InteractionHand getUsedItemHand() {
        return (((Byte) this.entityData.get(DATA_LIVING_ENTITY_FLAGS)).byteValue() & 2) > 0 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }

    private void updatingUsingItem() {
        if (isUsingItem()) {
            if (ItemStack.isSameItem(getItemInHand(getUsedItemHand()), this.useItem)) {
                this.useItem = getItemInHand(getUsedItemHand());
                updateUsingItem(this.useItem);
                return;
            }
            stopUsingItem();
        }
    }

    public ItemEntity createItemStackToDrop(final ItemStack itemStack, final boolean randomly, final boolean thrownFromHand) {
        if (itemStack.isEmpty()) {
            return null;
        }
        double yHandPos = getEyeY() - 0.30000001192092896d;
        ItemEntity entity = new ItemEntity(level(), getX(), yHandPos, getZ(), itemStack);
        entity.setPickUpDelay(40);
        if (thrownFromHand) {
            entity.setThrower(this);
        }
        if (randomly) {
            float pow = this.random.nextFloat() * 0.5f;
            float dir = this.random.nextFloat() * 6.2831855f;
            entity.setDeltaMovement((-Mth.sin(dir)) * pow, 0.20000000298023224d, Mth.cos(dir) * pow);
        } else {
            float sinX = Mth.sin(getXRot() * 0.017453292f);
            float cosX = Mth.cos(getXRot() * 0.017453292f);
            float sinY = Mth.sin(getYRot() * 0.017453292f);
            float cosY = Mth.cos(getYRot() * 0.017453292f);
            float dir2 = this.random.nextFloat() * 6.2831855f;
            float pow2 = 0.02f * this.random.nextFloat();
            entity.setDeltaMovement(((-sinY) * cosX * 0.3f) + (Math.cos(dir2) * pow2), ((-sinX) * 0.3f) + 0.1f + ((this.random.nextFloat() - this.random.nextFloat()) * 0.1f), (cosY * cosX * 0.3f) + (Math.sin(dir2) * pow2));
        }
        return entity;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void updateUsingItem(final ItemStack useItem) {
        useItem.onUseTick(level(), this, getUseItemRemainingTicks());
        int i = this.useItemRemaining - 1;
        this.useItemRemaining = i;
        if (i == 0 && !level().isClientSide() && !useItem.useOnRelease()) {
            completeUsingItem();
        }
    }

    private void updateSwimAmount() {
        this.swimAmountO = this.swimAmount;
        if (isVisuallySwimming()) {
            this.swimAmount = Math.min(1.0f, this.swimAmount + SWIM_AMOUNT_PER_TICK);
        } else {
            this.swimAmount = Math.max(0.0f, this.swimAmount - SWIM_AMOUNT_PER_TICK);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setLivingEntityFlag(final int flag, final boolean value) {
        int currentFlags;
        int currentFlags2 = ((Byte) this.entityData.get(DATA_LIVING_ENTITY_FLAGS)).byteValue();
        if (value) {
            currentFlags = currentFlags2 | flag;
        } else {
            currentFlags = currentFlags2 & (flag ^ (-1));
        }
        this.entityData.set(DATA_LIVING_ENTITY_FLAGS, Byte.valueOf((byte) currentFlags));
    }

    public void startUsingItem(final InteractionHand hand) {
        ItemStack itemStack = getItemInHand(hand);
        if (itemStack.isEmpty() || isUsingItem()) {
            return;
        }
        this.useItem = itemStack;
        this.useItemRemaining = itemStack.getUseDuration(this);
        if (!level().isClientSide()) {
            updatePlayersWithNewEquipment((ServerLevel) level(), List.of(Pair.of(hand.asEquipmentSlot(), this.useItem)));
            setLivingEntityFlag(1, true);
            setLivingEntityFlag(2, hand == InteractionHand.OFF_HAND);
            this.useItem.causeUseVibration(this, GameEvent.ITEM_INTERACT_START);
            if (this.useItem.has(DataComponents.KINETIC_WEAPON)) {
                this.recentKineticEnemies = new Object2LongOpenHashMap();
            }
        }
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (SLEEPING_POS_ID.equals(accessor)) {
            if (level().isClientSide()) {
                getSleepingPos().ifPresent(this::setPosToBed);
            }
        } else if (DATA_LIVING_ENTITY_FLAGS.equals(accessor) && level().isClientSide()) {
            if (isUsingItem() && this.useItem.isEmpty()) {
                this.useItem = getItemInHand(getUsedItemHand());
                if (!this.useItem.isEmpty()) {
                    this.useItemRemaining = this.useItem.getUseDuration(this);
                }
            } else if (!isUsingItem() && !this.useItem.isEmpty()) {
                this.useItem = ItemStack.EMPTY;
                this.useItemRemaining = 0;
            }
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public void lookAt(final EntityAnchorArgument.Anchor anchor, final Vec3 pos) {
        super.lookAt(anchor, pos);
        this.yHeadRotO = this.yHeadRot;
        this.yBodyRot = this.yHeadRot;
        this.yBodyRotO = this.yBodyRot;
    }

    @Override // net.minecraft.world.entity.Entity
    public float getPreciseBodyRotation(final float partial) {
        return Mth.lerp(partial, this.yBodyRotO, this.yBodyRot);
    }

    public void spawnItemParticles(final ItemStack itemStack, final int count) {
        if (itemStack.isEmpty()) {
            return;
        }
        ItemParticleOption breakParticle = new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(itemStack));
        for (int i = 0; i < count; i++) {
            Vec3 d = new Vec3((this.random.nextFloat() - 0.5d) * 0.1d, (this.random.nextFloat() * 0.1d) + 0.1d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE).xRot((-getXRot()) * 0.017453292f).yRot((-getYRot()) * 0.017453292f);
            double y1 = ((-this.random.nextFloat()) * 0.6d) - 0.3d;
            Vec3 p = new Vec3((this.random.nextFloat() - 0.5d) * 0.3d, y1, 0.6d).xRot((-getXRot()) * 0.017453292f).yRot((-getYRot()) * 0.017453292f).add(getX(), getEyeY(), getZ());
            level().addParticle(breakParticle, p.x, p.y, p.z, d.x, d.y + 0.05d, d.z);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void completeUsingItem() {
        if (level().isClientSide() && !isUsingItem()) {
            return;
        }
        InteractionHand hand = getUsedItemHand();
        if (!this.useItem.equals(getItemInHand(hand))) {
            releaseUsingItem();
        } else if (!this.useItem.isEmpty() && isUsingItem()) {
            ItemStack result = this.useItem.finishUsingItem(level(), this);
            if (result != this.useItem) {
                setItemInHand(hand, result);
            }
            stopUsingItem();
        }
    }

    public void handleExtraItemsCreatedOnUse(final ItemStack extraCreatedRemainder) {
    }

    public ItemStack getUseItem() {
        return this.useItem;
    }

    public int getUseItemRemainingTicks() {
        return this.useItemRemaining;
    }

    public int getTicksUsingItem() {
        if (isUsingItem()) {
            return this.useItem.getUseDuration(this) - getUseItemRemainingTicks();
        }
        return 0;
    }

    public float getTicksUsingItem(final float partialTicks) {
        if (!isUsingItem()) {
            return 0.0f;
        }
        return getTicksUsingItem() + partialTicks;
    }

    public void releaseUsingItem() {
        ItemStack itemInUsedHand = getItemInHand(getUsedItemHand());
        if (!this.useItem.isEmpty() && ItemStack.isSameItem(itemInUsedHand, this.useItem)) {
            this.useItem = itemInUsedHand;
            this.useItem.releaseUsing(level(), this, getUseItemRemainingTicks());
            if (this.useItem.useOnRelease()) {
                updatingUsingItem();
            }
        }
        stopUsingItem();
    }

    public void stopUsingItem() {
        if (!level().isClientSide()) {
            boolean wasUsingItem = isUsingItem();
            this.recentKineticEnemies = null;
            setLivingEntityFlag(1, false);
            if (wasUsingItem) {
                this.useItem.causeUseVibration(this, GameEvent.ITEM_INTERACT_FINISH);
            }
        }
        this.useItem = ItemStack.EMPTY;
        this.useItemRemaining = 0;
    }

    public boolean isBlocking() {
        return getItemBlockingWith() != null;
    }

    public ItemStack getItemBlockingWith() {
        BlocksAttacks blocksAttacks;
        if (isUsingItem() && (blocksAttacks = (BlocksAttacks) this.useItem.get(DataComponents.BLOCKS_ATTACKS)) != null) {
            int elapsedTicks = this.useItem.getItem().getUseDuration(this.useItem, this) - this.useItemRemaining;
            if (elapsedTicks >= blocksAttacks.blockDelayTicks()) {
                return this.useItem;
            }
            return null;
        }
        return null;
    }

    public boolean isSuppressingSlidingDownLadder() {
        return isShiftKeyDown();
    }

    public boolean isFallFlying() {
        return getSharedFlag(7);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isVisuallySwimming() {
        return super.isVisuallySwimming() || (!isFallFlying() && hasPose(Pose.FALL_FLYING));
    }

    public int getFallFlyingTicks() {
        return this.fallFlyTicks;
    }

    public boolean randomTeleport(final double xx, final double yy, final double zz, final boolean showParticles, final TagKey<Block> avoidanceTag) {
        return randomTeleport(xx, yy, zz, showParticles, state -> {
            return state.is(avoidanceTag);
        });
    }

    public boolean randomTeleport(final double xx, final double yy, final double zz, final boolean showParticles, final Predicate<BlockState> isInvalidPosition) {
        double y = yy;
        Level level = level();
        WorldBorder worldBorder = level.getWorldBorder();
        Vec3 clamped = worldBorder.clampVec3ToBound(xx, y, zz);
        BlockPos.MutableBlockPos pos = BlockPos.containing(clamped).mutable();
        if (level.hasChunkAt(pos)) {
            while (pos.getY() > level.getMinY()) {
                pos.move(Direction.DOWN);
                BlockState state = level.getBlockState(pos);
                if (state.is((TagKey) BlockTags.ENTITIES_CAN_TELEPORT_TO)) {
                    return checkPositionAndTeleport(clamped.x, y, clamped.z, showParticles, isInvalidPosition, state, level);
                }
                y -= 1.0d;
            }
            return false;
        }
        return false;
    }

    private boolean checkPositionAndTeleport(final double x, final double y, final double z, final boolean showParticles, final Predicate<BlockState> isInvalidPosition, final BlockState state, final Level level) {
        if (isInvalidPosition.test(state)) {
            return false;
        }
        AABB aabb = makeBoundingBox(new Vec3(x, y, z));
        if (!level.noCollision(x, z, aabb) || level.containsAnyLiquid(aabb)) {
            return false;
        }
        boolean hasInvalidPosition = level.findBlocksIn(aabb).filterState(isInvalidPosition).anyMatched();
        if (!hasInvalidPosition && canRandomlyTeleportTo(x, y, z)) {
            teleportTo(x, y, z);
            if (showParticles) {
                level.broadcastEntityEvent(this, (byte) 46);
            }
            if (this instanceof PathfinderMob) {
                PathfinderMob pathfinderMob = (PathfinderMob) this;
                pathfinderMob.getNavigation().stop();
                return true;
            }
            return true;
        }
        return false;
    }

    public boolean canRandomlyTeleportTo(final double x, final double y, final double z) {
        return true;
    }

    public boolean isAffectedByPotions() {
        return !isDeadOrDying();
    }

    public boolean attackable() {
        return true;
    }

    public void setRecordPlayingNearby(final BlockPos jukebox, final boolean isPlaying) {
    }

    public boolean canPickUpLoot() {
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    public final EntityDimensions getDimensions(final Pose pose) {
        return pose == Pose.SLEEPING ? SLEEPING_DIMENSIONS : getDefaultDimensions(pose).scale(getScale());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return getType().getDimensions().scale(getAgeScale());
    }

    public ImmutableList<Pose> getDismountPoses() {
        return ImmutableList.of(Pose.STANDING);
    }

    public AABB getLocalBoundsForPose(final Pose pose) {
        EntityDimensions dimensions = getDimensions(pose);
        return new AABB((-dimensions.width()) / 2.0f, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, (-dimensions.width()) / 2.0f, dimensions.width() / 2.0f, dimensions.height(), dimensions.width() / 2.0f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean wouldNotSuffocateAtTargetPose(final Pose pose) {
        AABB targetBB = getDimensions(pose).makeBoundingBox(position());
        return level().noBlockCollision(this, targetBB);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean canUsePortal(final boolean ignorePassenger) {
        return super.canUsePortal(ignorePassenger) && !isSleeping();
    }

    public Optional<BlockPos> getSleepingPos() {
        return (Optional) this.entityData.get(SLEEPING_POS_ID);
    }

    public void setSleepingPos(final BlockPos bedPosition) {
        this.entityData.set(SLEEPING_POS_ID, Optional.of(bedPosition));
    }

    public void clearSleepingPos() {
        this.entityData.set(SLEEPING_POS_ID, Optional.empty());
    }

    public boolean isSleeping() {
        return getSleepingPos().isPresent();
    }

    public boolean startSleeping(final BlockPos bedPosition) {
        BlockState blockState = level().getBlockState(bedPosition);
        Block block = blockState.getBlock();
        if (!(block instanceof AbstractBedBlock)) {
            return false;
        }
        AbstractBedBlock bedBlock = (AbstractBedBlock) block;
        OptionalDouble sleepHeight = bedBlock.getSleepHeight(blockState, level(), bedPosition);
        if (sleepHeight.isEmpty()) {
            return false;
        }
        if (isPassenger()) {
            stopRiding();
        }
        setPosToBed(sleepHeight.getAsDouble(), bedPosition);
        level().setBlockAndUpdate(bedPosition, blockState.setValue(BedBlock.OCCUPIED, true));
        setPose(Pose.SLEEPING);
        setSleepingPos(bedPosition);
        setDeltaMovement(Vec3.ZERO);
        this.needsSync = true;
        return true;
    }

    private boolean setPosToBed(final BlockPos bedPosition) {
        BlockState state = level().getBlockState(bedPosition);
        Block block = state.getBlock();
        if (!(block instanceof AbstractBedBlock)) {
            return false;
        }
        AbstractBedBlock bedBlock = (AbstractBedBlock) block;
        OptionalDouble sleepHeight = bedBlock.getSleepHeight(state, level(), bedPosition);
        if (sleepHeight.isEmpty()) {
            return false;
        }
        setPosToBed(sleepHeight.getAsDouble(), bedPosition);
        return true;
    }

    private void setPosToBed(final double sleepHeight, final BlockPos bedPosition) {
        setPos(bedPosition.getX() + 0.5d, bedPosition.getY() + sleepHeight + 0.125d, bedPosition.getZ() + 0.5d);
    }

    private boolean checkBedExists() {
        return ((Boolean) getSleepingPos().map(bedPosition -> {
            boolean z;
            BlockState state = level().getBlockState(bedPosition);
            Block patt0$temp = state.getBlock();
            if (patt0$temp instanceof AbstractBedBlock) {
                AbstractBedBlock bedBlock = (AbstractBedBlock) patt0$temp;
                if (bedBlock.getSleepHeight(state, level(), bedPosition).isPresent()) {
                    z = true;
                    return Boolean.valueOf(z);
                }
            }
            z = false;
            return Boolean.valueOf(z);
        }).orElse(false)).booleanValue();
    }

    public void stopSleeping() {
        Optional<BlockPos> sleepingPos = getSleepingPos();
        Level level = level();
        java.util.Objects.requireNonNull(level);
        sleepingPos.filter(this::hasChunkAt).ifPresent(bedPosition -> {
            BlockState state = level().getBlockState(bedPosition);
            Block patt0$temp = state.getBlock();
            if (patt0$temp instanceof AbstractBedBlock) {
                AbstractBedBlock bedBlock = (AbstractBedBlock) patt0$temp;
                Direction facing = (Direction) state.getValue(BedBlock.FACING);
                level().setBlockAndUpdate(bedPosition, state.setValue(BedBlock.OCCUPIED, false));
                bedBlock.onStopSleeping(level(), bedPosition);
                Vec3 standUp = AbstractBedBlock.findStandUpPosition(getType(), level(), bedPosition, facing, getYRot()).orElseGet(() -> {
                    BlockPos above = bedPosition.above();
                    return new Vec3(above.getX() + 0.5d, above.getY() + 0.1d, above.getZ() + 0.5d);
                });
                Vec3 lookDirection = Vec3.atBottomCenterOf(bedPosition).subtract(standUp).normalize();
                float yaw = (float) Mth.wrapDegrees((Mth.atan2(lookDirection.z, lookDirection.x) * 57.2957763671875d) - 90.0d);
                setPos(standUp.x, standUp.y, standUp.z);
                setYRot(yaw);
                setXRot(0.0f);
            }
        });
        Vec3 pos = position();
        setPose(Pose.STANDING);
        setPos(pos.x, pos.y, pos.z);
        clearSleepingPos();
    }

    public Direction getBedOrientation() {
        BlockPos bedPos = getSleepingPos().orElse(null);
        if (bedPos != null) {
            return BedBlock.getBedOrientation(level(), bedPos);
        }
        return null;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isInWall() {
        return !isSleeping() && super.isInWall();
    }

    public ItemStack getProjectile(final ItemStack heldWeapon) {
        return ItemStack.EMPTY;
    }

    private static byte entityEventForEquipmentBreak(final EquipmentSlot equipmentSlot) {
        switch (equipmentSlot) {
            case MAINHAND:
                return (byte) 47;
            case OFFHAND:
                return (byte) 48;
            case HEAD:
                return (byte) 49;
            case CHEST:
                return (byte) 50;
            case FEET:
                return (byte) 52;
            case LEGS:
                return (byte) 51;
            case BODY:
                return (byte) 65;
            case SADDLE:
                return (byte) 68;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public void onEquippedItemBroken(final ItemStack brokenItem, final EquipmentSlot inSlot) {
        level().broadcastEntityEvent(this, entityEventForEquipmentBreak(inSlot));
        stopLocationBasedEffects(brokenItem, inSlot, this.attributes);
    }

    private void stopLocationBasedEffects(final ItemStack previous, final EquipmentSlot inSlot, final AttributeMap attributes) {
        previous.forEachModifier(inSlot, attribute, modifier -> {
            AttributeInstance instance = attributes.getInstance(attribute);
            if (instance != null) {
                instance.removeModifier(modifier);
            }
        });
        EnchantmentHelper.stopLocationBasedEffects(previous, this, inSlot);
    }

    public final boolean canEquipWithDispenser(final ItemStack itemStack) {
        Equippable equippable;
        if (!isAlive() || isSpectator() || (equippable = (Equippable) itemStack.get(DataComponents.EQUIPPABLE)) == null || !equippable.dispensable()) {
            return false;
        }
        EquipmentSlot slot = equippable.slot();
        return canUseSlot(slot) && equippable.canBeEquippedBy(typeHolder()) && getItemBySlot(slot).isEmpty() && canDispenserEquipIntoSlot(slot);
    }

    protected boolean canDispenserEquipIntoSlot(final EquipmentSlot slot) {
        return true;
    }

    public EquipmentSlot getEquipmentSlotForItem(final ItemStack itemStack) {
        Equippable equippable = (Equippable) itemStack.get(DataComponents.EQUIPPABLE);
        if (equippable != null && canUseSlot(equippable.slot())) {
            return equippable.slot();
        }
        return EquipmentSlot.MAINHAND;
    }

    public boolean isEquippableInSlot(final ItemStack itemStack, final EquipmentSlot slot) {
        Equippable equippable = (Equippable) itemStack.get(DataComponents.EQUIPPABLE);
        return equippable == null ? slot == EquipmentSlot.MAINHAND && canUseSlot(EquipmentSlot.MAINHAND) : slot == equippable.slot() && canUseSlot(equippable.slot()) && equippable.canBeEquippedBy(typeHolder());
    }

    private static SlotAccess createEquipmentSlotAccess(final LivingEntity entity, final EquipmentSlot equipmentSlot) {
        if (equipmentSlot == EquipmentSlot.HEAD || equipmentSlot == EquipmentSlot.MAINHAND || equipmentSlot == EquipmentSlot.OFFHAND) {
            return SlotAccess.forEquipmentSlot(entity, equipmentSlot);
        }
        return SlotAccess.forEquipmentSlot(entity, equipmentSlot, stack -> {
            return stack.isEmpty() || entity.getEquipmentSlotForItem(stack) == equipmentSlot;
        });
    }

    private static EquipmentSlot getEquipmentSlot(final int slot) {
        if (slot == 100 + EquipmentSlot.HEAD.getIndex()) {
            return EquipmentSlot.HEAD;
        }
        if (slot == 100 + EquipmentSlot.CHEST.getIndex()) {
            return EquipmentSlot.CHEST;
        }
        if (slot == 100 + EquipmentSlot.LEGS.getIndex()) {
            return EquipmentSlot.LEGS;
        }
        if (slot == 100 + EquipmentSlot.FEET.getIndex()) {
            return EquipmentSlot.FEET;
        }
        if (slot == 98) {
            return EquipmentSlot.MAINHAND;
        }
        if (slot == 99) {
            return EquipmentSlot.OFFHAND;
        }
        if (slot == 105) {
            return EquipmentSlot.BODY;
        }
        if (slot == 106) {
            return EquipmentSlot.SADDLE;
        }
        return null;
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.world.entity.SlotProvider
    public SlotAccess getSlot(final int slot) {
        EquipmentSlot equipmentSlot = getEquipmentSlot(slot);
        if (equipmentSlot != null) {
            return createEquipmentSlotAccess(this, equipmentSlot);
        }
        return super.getSlot(slot);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean canFreeze() {
        if (isSpectator() || isWearingFreezeImmuneWearables()) {
            return false;
        }
        return super.canFreeze();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isWearingFreezeImmuneWearables() {
        Iterator<EquipmentSlot> it = EquipmentSlotGroup.ARMOR.iterator();
        while (it.hasNext()) {
            EquipmentSlot slot = it.next();
            if (getItemBySlot(slot).is((TagKey) ItemTags.FREEZE_IMMUNE_WEARABLES)) {
                return true;
            }
        }
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isCurrentlyGlowing() {
        return (!level().isClientSide() && hasEffect(MobEffects.GLOWING)) || super.isCurrentlyGlowing();
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.world.entity.ItemOwner
    public float getVisualRotationYInDegrees() {
        return this.yBodyRot;
    }

    @Override // net.minecraft.world.entity.Entity
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        double x = packet.getX();
        double y = packet.getY();
        double z = packet.getZ();
        float yRot = packet.getYRot();
        float xRot = packet.getXRot();
        syncPacketPositionCodec(x, y, z);
        this.yBodyRot = packet.getYHeadRot();
        this.yHeadRot = packet.getYHeadRot();
        this.yBodyRotO = this.yBodyRot;
        this.yHeadRotO = this.yHeadRot;
        setId(packet.getId());
        setUUID(packet.getUUID());
        absSnapTo(x, y, z, yRot, xRot);
        setDeltaMovement(packet.getMovement());
    }

    public float getSecondsToDisableBlocking() {
        ItemStack weaponItem = getWeaponItem();
        Weapon weapon = (Weapon) weaponItem.get(DataComponents.WEAPON);
        if (weapon == null || weaponItem != getActiveItem()) {
            return 0.0f;
        }
        return weapon.disableBlockingForSeconds();
    }

    @Override // net.minecraft.world.entity.Entity
    public float maxUpStep() {
        float maxUpStep = (float) getAttributeValue(Attributes.STEP_HEIGHT);
        return getControllingPassenger() instanceof Player ? Math.max(maxUpStep, 1.0f) : maxUpStep;
    }

    @Override // net.minecraft.world.entity.Entity
    public Vec3 getPassengerRidingPosition(final Entity passenger) {
        return position().add(getPassengerAttachmentPoint(passenger, getDimensions(getPose()), getScale() * getAgeScale()));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void lerpHeadRotationStep(final int lerpHeadSteps, final double targetYHeadRot) {
        this.yHeadRot = (float) Mth.rotLerp(1.0d / lerpHeadSteps, this.yHeadRot, targetYHeadRot);
    }

    @Override // net.minecraft.world.entity.Entity
    public void igniteForTicks(final int numberOfTicks) {
        super.igniteForTicks(Mth.ceil(numberOfTicks * getAttributeValue(Attributes.BURNING_TIME)));
    }

    public boolean hasInfiniteMaterials() {
        return false;
    }

    public boolean isInvulnerableTo(final ServerLevel level, final DamageSource source) {
        return isInvulnerableToBase(source) || EnchantmentHelper.isImmuneToDamage(level, this, source);
    }

    public static boolean canGlideUsing(final ItemStack itemStack, final EquipmentSlot slot) {
        Equippable equippable;
        return itemStack.has(DataComponents.GLIDER) && (equippable = (Equippable) itemStack.get(DataComponents.EQUIPPABLE)) != null && slot == equippable.slot() && !itemStack.nextDamageWillBreak();
    }

    @VisibleForTesting
    public int getLastHurtByPlayerMemoryTime() {
        return this.lastHurtByPlayerMemoryTime;
    }

    @Override // net.minecraft.world.waypoints.WaypointTransmitter
    public boolean isTransmittingWaypoint() {
        return getAttributeValue(Attributes.WAYPOINT_TRANSMIT_RANGE) > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
    }

    @Override // net.minecraft.world.waypoints.WaypointTransmitter
    public Optional<WaypointTransmitter.Connection> makeWaypointConnectionWith(final ServerPlayer player) {
        if (this.firstTick || player == this) {
            return Optional.empty();
        }
        if (WaypointTransmitter.doesSourceIgnoreReceiver(this, player)) {
            return Optional.empty();
        }
        Waypoint.Icon icon = this.locatorBarIcon.cloneAndAssignStyle(this);
        if (WaypointTransmitter.isReallyFar(this, player)) {
            return Optional.of(new WaypointTransmitter.EntityAzimuthConnection(this, icon, player));
        }
        if (!WaypointTransmitter.isChunkVisible(chunkPosition(), player)) {
            return Optional.of(new WaypointTransmitter.EntityChunkConnection(this, icon, player));
        }
        return Optional.of(new WaypointTransmitter.EntityBlockConnection(this, icon, player));
    }

    @Override // net.minecraft.world.waypoints.WaypointTransmitter
    public Waypoint.Icon waypointIcon() {
        return this.locatorBarIcon;
    }

    public DamageSource createDamageSource() {
        return damageSources().mobAttack(this);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/LivingEntity$SwingState.class */
    public static class SwingState {
        private SwingDescription currentSwing;
        private int ticks;
        private float oldAnimation;
        private float animation;

        public boolean startIfAble(final InteractionHand hand, final SwingAnimation animation, final int durationTicks) {
            if (this.currentSwing == null || this.ticks > this.currentSwing.durationTicks / 2 || this.ticks <= 0) {
                start(hand, animation, durationTicks);
                return true;
            }
            return false;
        }

        private void start(final InteractionHand hand, final SwingAnimation animation, final int durationTicks) {
            SwingDescription oldSwing = this.currentSwing;
            this.currentSwing = new SwingDescription(hand, animation, durationTicks);
            if (!this.currentSwing.equals(oldSwing)) {
                this.oldAnimation = 0.0f;
                this.animation = 0.0f;
            }
            this.ticks = 0;
        }

        public void tick() {
            this.oldAnimation = this.animation;
            if (this.currentSwing != null) {
                if (this.currentSwing.durationTicks > 0) {
                    this.animation = Math.min(this.ticks / this.currentSwing.durationTicks, 1.0f);
                }
                int i = this.ticks;
                this.ticks = i + 1;
                if (i > this.currentSwing.durationTicks) {
                    this.currentSwing = null;
                    this.animation = 0.0f;
                    return;
                }
                return;
            }
            this.animation = 0.0f;
        }

        public float getAnimation(final float partialTicks) {
            if (this.animation >= this.oldAnimation) {
                return Mth.lerp(partialTicks, this.oldAnimation, this.animation);
            }
            return Mth.lerp(partialTicks, this.oldAnimation, this.animation + 1.0f);
        }

        public boolean isSwinging() {
            return this.currentSwing != null;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/LivingEntity$SwingDescription.class */
    public static final class SwingDescription extends Record {
        private final InteractionHand hand;
        private final SwingAnimation animation;
        private final int durationTicks;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.entity.LivingEntity.SwingDescription.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.LivingEntity.SwingDescription.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.entity.LivingEntity.SwingDescription.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.LivingEntity.SwingDescription.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.entity.LivingEntity.SwingDescription.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.LivingEntity.SwingDescription.equals(java.lang.Object):boolean");
        }

        public SwingDescription(InteractionHand hand, SwingAnimation animation, int durationTicks) {
            this.hand = hand;
            this.animation = animation;
            this.durationTicks = durationTicks;
        }

        public InteractionHand hand() {
            return this.hand;
        }

        public SwingAnimation animation() {
            return this.animation;
        }

        public int durationTicks() {
            return this.durationTicks;
        }
    }
}
