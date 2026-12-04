package net.minecraft.world.entity.animal.bee;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.util.debug.DebugBeeInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.StandardLookControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.world.entity.ai.util.AirRandomPos;
import net.minecraft.world.entity.ai.util.HoverRandomPos;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/bee/Bee.class */
public class Bee extends Animal implements NeutralMob {
    public static final float FLAP_DEGREES_PER_TICK = 120.32113f;
    private static final int FLAG_ROLL = 2;
    private static final int FLAG_HAS_STUNG = 4;
    private static final int FLAG_HAS_NECTAR = 8;
    private static final int STING_DEATH_COUNTDOWN = 1200;
    private static final int TICKS_BEFORE_GOING_TO_KNOWN_FLOWER = 600;
    private static final int TICKS_WITHOUT_NECTAR_BEFORE_GOING_HOME = 3600;
    private static final int MIN_ATTACK_DIST = 4;
    private static final int MAX_CROPS_GROWABLE = 10;
    private static final int POISON_SECONDS_NORMAL = 10;
    private static final int POISON_SECONDS_HARD = 18;
    private static final int TOO_FAR_DISTANCE = 48;
    private static final int HIVE_CLOSE_ENOUGH_DISTANCE = 2;
    private static final int RESTRICTED_WANDER_DISTANCE_REDUCTION = 24;
    private static final int DEFAULT_WANDER_DISTANCE_REDUCTION = 16;
    private static final int PATHFIND_TO_HIVE_WHEN_CLOSER_THAN = 16;
    private static final int HIVE_SEARCH_DISTANCE = 20;
    public static final String TAG_CROPS_GROWN_SINCE_POLLINATION = "CropsGrownSincePollination";
    public static final String TAG_CANNOT_ENTER_HIVE_TICKS = "CannotEnterHiveTicks";
    public static final String TAG_TICKS_SINCE_POLLINATION = "TicksSincePollination";
    public static final String TAG_HAS_STUNG = "HasStung";
    public static final String TAG_HAS_NECTAR = "HasNectar";
    public static final String TAG_FLOWER_POS = "flower_pos";
    public static final String TAG_HIVE_POS = "hive_pos";
    public static final boolean DEFAULT_HAS_NECTAR = false;
    private static final boolean DEFAULT_HAS_STUNG = false;
    private static final int DEFAULT_TICKS_SINCE_POLLINATION = 0;
    private static final int DEFAULT_CANNOT_ENTER_HIVE_TICKS = 0;
    private static final int DEFAULT_CROPS_GROWN_SINCE_POLLINATION = 0;
    private EntityReference<LivingEntity> persistentAngerTarget;
    private float rollAmount;
    private float rollAmountO;
    private int timeSinceSting;
    private int ticksWithoutNectarSinceExitingHive;
    private int stayOutOfHiveCountdown;
    private int numCropsGrownSincePollination;
    private static final int COOLDOWN_BEFORE_LOCATING_NEW_HIVE = 200;
    private int remainingCooldownBeforeLocatingNewHive;
    private static final int COOLDOWN_BEFORE_LOCATING_NEW_FLOWER = 200;
    private static final int MIN_FIND_FLOWER_RETRY_COOLDOWN = 20;
    private static final int MAX_FIND_FLOWER_RETRY_COOLDOWN = 60;
    private int remainingCooldownBeforeLocatingNewFlower;
    private BlockPos savedFlowerPos;
    private BlockPos hivePos;
    private BeePollinateGoal beePollinateGoal;
    private BeeGoToHiveGoal goToHiveGoal;
    private BeeGoToKnownFlowerGoal goToKnownFlowerGoal;
    private int underWaterTicks;
    public static final int TICKS_PER_FLAP = Mth.ceil(1.4959966f);
    private static final EntityDataAccessor<Byte> DATA_FLAGS_ID = SynchedEntityData.defineId(Bee.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Long> DATA_ANGER_END_TIME = SynchedEntityData.defineId(Bee.class, EntityDataSerializers.LONG);
    private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);

    public Bee(final EntityType<? extends Bee> type, final Level level) {
        super(type, level);
        this.ticksWithoutNectarSinceExitingHive = 0;
        this.stayOutOfHiveCountdown = 0;
        this.numCropsGrownSincePollination = 0;
        this.remainingCooldownBeforeLocatingNewFlower = Mth.nextInt(this.random, 20, 60);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.lookControl = new BeeLookControl(this, this);
        setPathfindingMalus(PathType.FIRE, -1.0f);
        setPathfindingMalus(PathType.WATER, -1.0f);
        setPathfindingMalus(PathType.WATER_BORDER, 16.0f);
        setPathfindingMalus(PathType.AVOID_IN_AIR, -1.0f);
        setPathfindingMalus(PathType.FENCE, -1.0f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_FLAGS_ID, (byte) 0);
        entityData.define(DATA_ANGER_END_TIME, -1L);
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.PathfinderMob
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        if (level.getBlockState(pos).isAir()) {
            return 10.0f;
        }
        return 0.0f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.goalSelector.addGoal(0, new BeeAttackGoal(this, this, 1.399999976158142d, true));
        this.goalSelector.addGoal(1, new BeeEnterHiveGoal(this));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0d));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.25d, i -> {
            return i.is((TagKey) ItemTags.BEE_FOOD);
        }, false));
        this.goalSelector.addGoal(3, new ValidateHiveGoal(this));
        this.goalSelector.addGoal(3, new ValidateFlowerGoal(this));
        this.beePollinateGoal = new BeePollinateGoal(this);
        this.goalSelector.addGoal(4, this.beePollinateGoal);
        this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.25d));
        this.goalSelector.addGoal(5, new BeeLocateHiveGoal(this));
        this.goToHiveGoal = new BeeGoToHiveGoal(this);
        this.goalSelector.addGoal(5, this.goToHiveGoal);
        this.goToKnownFlowerGoal = new BeeGoToKnownFlowerGoal(this);
        this.goalSelector.addGoal(6, this.goToKnownFlowerGoal);
        this.goalSelector.addGoal(7, new BeeGrowCropGoal(this));
        this.goalSelector.addGoal(8, new BeeWanderGoal(this));
        this.goalSelector.addGoal(9, new FloatGoal(this));
        this.targetSelector.addGoal(1, new BeeHurtByOtherGoal(this, this).setAlertOthers(new Class[0]));
        this.targetSelector.addGoal(2, new BeeBecomeAngryTargetGoal(this));
        this.targetSelector.addGoal(3, new ResetUniversalAngerTargetGoal(this, true));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.storeNullable(TAG_HIVE_POS, BlockPos.CODEC, this.hivePos);
        output.storeNullable(TAG_FLOWER_POS, BlockPos.CODEC, this.savedFlowerPos);
        output.putBoolean(TAG_HAS_NECTAR, hasNectar());
        output.putBoolean(TAG_HAS_STUNG, hasStung());
        output.putInt(TAG_TICKS_SINCE_POLLINATION, this.ticksWithoutNectarSinceExitingHive);
        output.putInt(TAG_CANNOT_ENTER_HIVE_TICKS, this.stayOutOfHiveCountdown);
        output.putInt(TAG_CROPS_GROWN_SINCE_POLLINATION, this.numCropsGrownSincePollination);
        addPersistentAngerSaveData(output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setHasNectar(input.getBooleanOr(TAG_HAS_NECTAR, false));
        setHasStung(input.getBooleanOr(TAG_HAS_STUNG, false));
        this.ticksWithoutNectarSinceExitingHive = input.getIntOr(TAG_TICKS_SINCE_POLLINATION, 0);
        this.stayOutOfHiveCountdown = input.getIntOr(TAG_CANNOT_ENTER_HIVE_TICKS, 0);
        this.numCropsGrownSincePollination = input.getIntOr(TAG_CROPS_GROWN_SINCE_POLLINATION, 0);
        this.hivePos = (BlockPos) input.read(TAG_HIVE_POS, BlockPos.CODEC).orElse(null);
        this.savedFlowerPos = (BlockPos) input.read(TAG_FLOWER_POS, BlockPos.CODEC).orElse(null);
        readPersistentAngerSaveData(level(), input);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean doHurtTarget(final ServerLevel level, final Entity target) {
        DamageSource damageSource = damageSources().sting(this);
        boolean wasHurt = target.hurtServer(level, damageSource, (int) getAttributeValue(Attributes.ATTACK_DAMAGE));
        if (wasHurt) {
            EnchantmentHelper.doPostAttackEffects(level, target, damageSource);
            if (target instanceof LivingEntity) {
                LivingEntity livingTarget = (LivingEntity) target;
                livingTarget.setStingerCount(livingTarget.getStingerCount() + 1);
                int poisonTime = 0;
                if (level().getDifficulty() == Difficulty.NORMAL) {
                    poisonTime = 10;
                } else if (level().getDifficulty() == Difficulty.HARD) {
                    poisonTime = 18;
                }
                if (poisonTime > 0) {
                    livingTarget.addEffect(new MobEffectInstance(MobEffects.POISON, poisonTime * 20, 0), this);
                }
            }
            setHasStung(true);
            stopBeingAngry();
            playSound(SoundEvents.BEE_STING);
        }
        return wasHurt;
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (hasNectar() && getCropsGrownSincePollination() < 10 && this.random.nextFloat() < 0.05f) {
            for (int i = 0; i < this.random.nextInt(2) + 1; i++) {
                spawnFluidParticle(level(), getX() - 0.30000001192092896d, getX() + 0.30000001192092896d, getZ() - 0.30000001192092896d, getZ() + 0.30000001192092896d, getY(0.5d), ParticleTypes.FALLING_NECTAR);
            }
        }
        updateRollAmount();
    }

    private void spawnFluidParticle(final Level level, final double x1, final double x2, final double z1, final double z2, final double y, final ParticleOptions dripParticle) {
        level.addParticle(dripParticle, Mth.lerp(level.getRandom().nextDouble(), x1, x2), y, Mth.lerp(level.getRandom().nextDouble(), z1, z2), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    private void pathfindRandomlyTowards(final BlockPos targetPos) {
        Vec3 targetVec = Vec3.atBottomCenterOf(targetPos);
        int yAdjust = 0;
        BlockPos beePos = blockPosition();
        int yDelta = ((int) targetVec.y) - beePos.getY();
        if (yDelta > 2) {
            yAdjust = 4;
        } else if (yDelta < -2) {
            yAdjust = -4;
        }
        int xzDist = 6;
        int yDist = 8;
        int dist = beePos.distManhattan(targetPos);
        if (dist < 15) {
            xzDist = dist / 2;
            yDist = dist / 2;
        }
        Vec3 nextPosTowards = AirRandomPos.getPosTowards(this, xzDist, yDist, yAdjust, targetVec, 0.3141592741012573d);
        if (nextPosTowards == null) {
            return;
        }
        this.navigation.setMaxVisitedNodesMultiplier(0.5f);
        this.navigation.moveTo(nextPosTowards.x, nextPosTowards.y, nextPosTowards.z, 1.0d);
    }

    public BlockPos getSavedFlowerPos() {
        return this.savedFlowerPos;
    }

    public boolean hasSavedFlowerPos() {
        return this.savedFlowerPos != null;
    }

    public void setSavedFlowerPos(final BlockPos savedFlowerPos) {
        this.savedFlowerPos = savedFlowerPos;
    }

    @VisibleForDebug
    public int getTravellingTicks() {
        return Math.max(this.goToHiveGoal.travellingTicks, this.goToKnownFlowerGoal.travellingTicks);
    }

    @VisibleForDebug
    public List<BlockPos> getBlacklistedHives() {
        return this.goToHiveGoal.blacklistedTargets;
    }

    private boolean isTiredOfLookingForNectar() {
        return this.ticksWithoutNectarSinceExitingHive > TICKS_WITHOUT_NECTAR_BEFORE_GOING_HOME;
    }

    private void dropHive() {
        this.hivePos = null;
        this.remainingCooldownBeforeLocatingNewHive = 200;
    }

    private void dropFlower() {
        this.savedFlowerPos = null;
        this.remainingCooldownBeforeLocatingNewFlower = Mth.nextInt(this.random, 20, 60);
    }

    private boolean wantsToEnterHive() {
        if (this.stayOutOfHiveCountdown > 0 || this.beePollinateGoal.isPollinating() || hasStung() || getTarget() != null) {
            return false;
        }
        boolean wantsToEnterHive = hasNectar() || isTiredOfLookingForNectar() || ((Boolean) level().environmentAttributes().getValue(EnvironmentAttributes.BEES_STAY_IN_HIVE, position())).booleanValue();
        return wantsToEnterHive && !isHiveNearFire();
    }

    public void setStayOutOfHiveCountdown(final int ticks) {
        this.stayOutOfHiveCountdown = ticks;
    }

    public float getRollAmount(final float a) {
        return Mth.lerp(a, this.rollAmountO, this.rollAmount);
    }

    private void updateRollAmount() {
        this.rollAmountO = this.rollAmount;
        if (isRolling()) {
            this.rollAmount = Math.min(1.0f, this.rollAmount + 0.2f);
        } else {
            this.rollAmount = Math.max(0.0f, this.rollAmount - 0.24f);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        boolean hasStung = hasStung();
        if (isInWater()) {
            this.underWaterTicks++;
        } else {
            this.underWaterTicks = 0;
        }
        if (this.underWaterTicks > 20) {
            hurtServer(level, damageSources().drown(), 1.0f);
        }
        if (hasStung) {
            this.timeSinceSting++;
            if (this.timeSinceSting % 5 == 0 && this.random.nextInt(Math.clamp(1200 - this.timeSinceSting, 1, 1200)) == 0) {
                hurtServer(level, damageSources().generic(), getHealth());
            }
        }
        if (!hasNectar()) {
            this.ticksWithoutNectarSinceExitingHive++;
        }
        updatePersistentAnger(level, false);
    }

    public void resetTicksWithoutNectarSinceExitingHive() {
        this.ticksWithoutNectarSinceExitingHive = 0;
    }

    private boolean isHiveNearFire() {
        BeehiveBlockEntity beehiveBlockEntity = getBeehiveBlockEntity();
        return beehiveBlockEntity != null && beehiveBlockEntity.isFireNearby();
    }

    @Override // net.minecraft.world.entity.NeutralMob
    public long getPersistentAngerEndTime() {
        return ((Long) this.entityData.get(DATA_ANGER_END_TIME)).longValue();
    }

    @Override // net.minecraft.world.entity.NeutralMob
    public void setPersistentAngerEndTime(final long endTime) {
        this.entityData.set(DATA_ANGER_END_TIME, Long.valueOf(endTime));
    }

    @Override // net.minecraft.world.entity.NeutralMob
    public EntityReference<LivingEntity> getPersistentAngerTarget() {
        return this.persistentAngerTarget;
    }

    @Override // net.minecraft.world.entity.NeutralMob
    public void setPersistentAngerTarget(final EntityReference<LivingEntity> persistentAngerTarget) {
        this.persistentAngerTarget = persistentAngerTarget;
    }

    @Override // net.minecraft.world.entity.NeutralMob
    public void startPersistentAngerTimer() {
        setTimeToRemainAngry(PERSISTENT_ANGER_TIME.sample(this.random));
    }

    private boolean doesHiveHaveSpace(final BlockPos hivePos) {
        BlockEntity blockEntity = level().getBlockEntity(hivePos);
        if (blockEntity instanceof BeehiveBlockEntity) {
            BeehiveBlockEntity beehiveBlockEntity = (BeehiveBlockEntity) blockEntity;
            return !beehiveBlockEntity.isFull();
        }
        return false;
    }

    @VisibleForDebug
    public boolean hasHive() {
        return this.hivePos != null;
    }

    @VisibleForDebug
    public BlockPos getHivePos() {
        return this.hivePos;
    }

    private int getCropsGrownSincePollination() {
        return this.numCropsGrownSincePollination;
    }

    private void resetNumCropsGrownSincePollination() {
        this.numCropsGrownSincePollination = 0;
    }

    private void incrementNumCropsGrownSincePollination() {
        this.numCropsGrownSincePollination++;
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide()) {
            if (this.stayOutOfHiveCountdown > 0) {
                this.stayOutOfHiveCountdown--;
            }
            if (this.remainingCooldownBeforeLocatingNewHive > 0) {
                this.remainingCooldownBeforeLocatingNewHive--;
            }
            if (this.remainingCooldownBeforeLocatingNewFlower > 0) {
                this.remainingCooldownBeforeLocatingNewFlower--;
            }
            boolean shouldRoll = isAngry() && !hasStung() && getTarget() != null && getTarget().distanceToSqr(this) < 4.0d;
            setRolling(shouldRoll);
            if (this.tickCount % 20 == 0 && !isHiveValid()) {
                this.hivePos = null;
            }
        }
    }

    private BeehiveBlockEntity getBeehiveBlockEntity() {
        if (this.hivePos == null || isTooFarAway(this.hivePos)) {
            return null;
        }
        return (BeehiveBlockEntity) level().getBlockEntity(this.hivePos, BlockEntityTypes.BEEHIVE).orElse(null);
    }

    private boolean isHiveValid() {
        return getBeehiveBlockEntity() != null;
    }

    public boolean hasNectar() {
        return getFlag(8);
    }

    private void setHasNectar(final boolean hasNectar) {
        if (hasNectar) {
            resetTicksWithoutNectarSinceExitingHive();
        }
        setFlag(8, hasNectar);
    }

    public boolean hasStung() {
        return getFlag(4);
    }

    private void setHasStung(final boolean hasStung) {
        setFlag(4, hasStung);
    }

    private boolean isRolling() {
        return getFlag(2);
    }

    private void setRolling(final boolean rolling) {
        setFlag(2, rolling);
    }

    private boolean isTooFarAway(final BlockPos targetPos) {
        return !closerThan(targetPos, 48);
    }

    private void setFlag(final int flag, final boolean value) {
        if (value) {
            this.entityData.set(DATA_FLAGS_ID, Byte.valueOf((byte) (((Byte) this.entityData.get(DATA_FLAGS_ID)).byteValue() | flag)));
        } else {
            this.entityData.set(DATA_FLAGS_ID, Byte.valueOf((byte) (((Byte) this.entityData.get(DATA_FLAGS_ID)).byteValue() & (flag ^ (-1)))));
        }
    }

    private boolean getFlag(final int flag) {
        return (((Byte) this.entityData.get(DATA_FLAGS_ID)).byteValue() & flag) != 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 10.0d).add(Attributes.FLYING_SPEED, 0.6000000238418579d).add(Attributes.MOVEMENT_SPEED, 0.30000001192092896d).add(Attributes.ATTACK_DAMAGE, 2.0d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public PathNavigation createNavigation(final Level level) {
        FlyingPathNavigation flyingPathNavigation = new FlyingPathNavigation(this, this, level) { // from class: net.minecraft.world.entity.animal.bee.Bee.1
            final /* synthetic */ Bee this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.entity.ai.navigation.FlyingPathNavigation, net.minecraft.world.entity.ai.navigation.PathNavigation
            public boolean isStableDestination(final BlockPos pos) {
                return !this.level.getBlockState(pos.below()).isAir();
            }

            @Override // net.minecraft.world.entity.ai.navigation.FlyingPathNavigation, net.minecraft.world.entity.ai.navigation.PathNavigation
            public void tick() {
                if (this.this$0.beePollinateGoal.isPollinating()) {
                    return;
                }
                super.tick();
            }
        };
        flyingPathNavigation.setCanOpenDoors(false);
        flyingPathNavigation.setCanFloat(false);
        flyingPathNavigation.setRequiredPathLength(48.0f);
        return flyingPathNavigation;
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        ItemStack heldItem = player.getItemInHand(hand);
        if (isFood(heldItem)) {
            Item item = heldItem.getItem();
            if (item instanceof BlockItem) {
                BlockItem blockItem = (BlockItem) item;
                Block block = blockItem.getBlock();
                if (block instanceof FlowerBlock) {
                    FlowerBlock flower = (FlowerBlock) block;
                    MobEffectInstance effect = flower.getBeeInteractionEffect();
                    if (effect != null) {
                        usePlayerItem(player, hand, heldItem);
                        if (!level().isClientSide()) {
                            addEffect(effect);
                        }
                        return InteractionResult.SUCCESS;
                    }
                }
            }
        }
        return super.mobInteract(player, hand);
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean isFood(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.BEE_FOOD);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return null;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.BEE_HURT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.BEE_DEATH;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public float getSoundVolume() {
        return 0.4f;
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public Bee getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return EntityTypes.BEE.create(level, EntitySpawnReason.BREEDING);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void checkFallDamage(final boolean onGround, final BlockState onState, final BlockPos pos) {
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isFlapping() {
        return isFlying() && this.tickCount % TICKS_PER_FLAP == 0;
    }

    public boolean isFlying() {
        return !onGround();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public boolean omnidirectionalAirMover() {
        return true;
    }

    public void dropOffNectar() {
        setHasNectar(false);
        resetNumCropsGrownSincePollination();
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        if (isInvulnerableTo(level, source)) {
            return false;
        }
        this.beePollinateGoal.stopPollinating();
        return super.hurtServer(level, source, damage);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void jumpInLiquid(final List<Holder<Fluid>> fluidTypes) {
        addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.01d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    @Override // net.minecraft.world.entity.Leashable
    public Vec3 getLeashOffset() {
        return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.5f * getEyeHeight(), getBbWidth() * 0.2f);
    }

    private boolean closerThan(final BlockPos targetPos, final int distance) {
        return targetPos.closerThan(blockPosition(), distance);
    }

    public void setHivePos(final BlockPos hivePos) {
        this.hivePos = hivePos;
    }

    public static boolean attractsBees(final BlockState state) {
        if (!state.is((TagKey) BlockTags.BEE_ATTRACTIVE) || ((Boolean) state.getValueOrElse(BlockStateProperties.WATERLOGGED, false)).booleanValue()) {
            return false;
        }
        return !state.is((BlockState) Blocks.SUNFLOWER) || state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER;
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Entity, net.minecraft.util.debug.DebugValueSource
    public void registerDebugValues(final ServerLevel level, final DebugValueSource.Registration registration) {
        super.registerDebugValues(level, registration);
        registration.register(DebugSubscriptions.BEES, () -> {
            return new DebugBeeInfo(Optional.ofNullable(getHivePos()), Optional.ofNullable(getSavedFlowerPos()), getTravellingTicks(), getBlacklistedHives());
        });
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/bee/Bee$BeeHurtByOtherGoal.class */
    private class BeeHurtByOtherGoal extends HurtByTargetGoal {
        final /* synthetic */ Bee this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public BeeHurtByOtherGoal(final Bee this$0, final Bee bee) {
            super(bee, new Class[0]);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.target.TargetGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return this.this$0.isAngry() && super.canContinueToUse();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
        public void alertOther(final Mob other, final LivingEntity hurtByMob) {
            if ((other instanceof Bee) && this.mob.hasLineOfSight(hurtByMob)) {
                other.setTarget(hurtByMob);
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/bee/Bee$BeeBecomeAngryTargetGoal.class */
    private static class BeeBecomeAngryTargetGoal extends NearestAttackableTargetGoal<Player> {
        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public BeeBecomeAngryTargetGoal(final Bee bee) {
            super(bee, Player.class, 10, true, false, this::isAngryAt);
            Objects.requireNonNull(bee);
        }

        @Override // net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return beeCanTarget() && super.canUse();
        }

        @Override // net.minecraft.world.entity.ai.goal.target.TargetGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            boolean beeCanTarget = beeCanTarget();
            if (!beeCanTarget || this.mob.getTarget() == null) {
                this.targetMob = null;
                return false;
            }
            return super.canContinueToUse();
        }

        private boolean beeCanTarget() {
            Bee bee = (Bee) this.mob;
            return bee.isAngry() && !bee.hasStung();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/bee/Bee$BaseBeeGoal.class */
    private abstract class BaseBeeGoal extends Goal {
        final /* synthetic */ Bee this$0;

        public abstract boolean canBeeUse();

        public abstract boolean canBeeContinueToUse();

        private BaseBeeGoal(final Bee this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return canBeeUse() && !this.this$0.isAngry();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return canBeeContinueToUse() && !this.this$0.isAngry();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/bee/Bee$BeeWanderGoal.class */
    private class BeeWanderGoal extends Goal {
        final /* synthetic */ Bee this$0;

        public BeeWanderGoal(final Bee this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return this.this$0.navigation.isDone() && this.this$0.random.nextInt(10) == 0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return this.this$0.navigation.isInProgress();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            Vec3 targetPos = findPos();
            if (targetPos != null) {
                this.this$0.navigation.moveTo(this.this$0.navigation.createPath(BlockPos.containing(targetPos), 1), 1.0d);
            }
        }

        private Vec3 findPos() {
            Vec3 wanderDirection;
            if (this.this$0.isHiveValid() && !this.this$0.closerThan(this.this$0.hivePos, getWanderThreshold())) {
                Vec3 hivePosVec = Vec3.atCenterOf(this.this$0.hivePos);
                wanderDirection = hivePosVec.subtract(this.this$0.position()).normalize();
            } else {
                wanderDirection = this.this$0.getViewVector(0.0f);
            }
            Vec3 groundBasedPosition = HoverRandomPos.getPos(this.this$0, 8, 7, wanderDirection.x, wanderDirection.z, 1.5707964f, 3, 1);
            if (groundBasedPosition != null) {
                return groundBasedPosition;
            }
            return AirAndWaterRandomPos.getPos(this.this$0, 8, 4, -2, wanderDirection.x, wanderDirection.z, 1.5707963705062866d);
        }

        private int getWanderThreshold() {
            int distanceReduction = (this.this$0.hasHive() || this.this$0.hasSavedFlowerPos()) ? 24 : 16;
            return 48 - distanceReduction;
        }
    }

    @VisibleForDebug
    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/bee/Bee$BeeGoToHiveGoal.class */
    public class BeeGoToHiveGoal extends BaseBeeGoal {
        public static final int MAX_TRAVELLING_TICKS = 2400;
        private int travellingTicks;
        private static final int MAX_BLACKLISTED_TARGETS = 3;
        private final List<BlockPos> blacklistedTargets;
        private Path lastPath;
        private static final int TICKS_BEFORE_HIVE_DROP = 60;
        private int ticksStuck;
        final /* synthetic */ Bee this$0;

        @Override // net.minecraft.world.entity.animal.bee.Bee.BaseBeeGoal, net.minecraft.world.entity.ai.goal.Goal
        public /* bridge */ /* synthetic */ boolean canContinueToUse() {
            return super.canContinueToUse();
        }

        @Override // net.minecraft.world.entity.animal.bee.Bee.BaseBeeGoal, net.minecraft.world.entity.ai.goal.Goal
        public /* bridge */ /* synthetic */ boolean canUse() {
            return super.canUse();
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public BeeGoToHiveGoal(final Bee this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.blacklistedTargets = new ArrayList();
            setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override // net.minecraft.world.entity.animal.bee.Bee.BaseBeeGoal
        public boolean canBeeUse() {
            return (this.this$0.hivePos == null || this.this$0.isTooFarAway(this.this$0.hivePos) || this.this$0.hasHome() || !this.this$0.wantsToEnterHive() || hasReachedTarget(this.this$0.hivePos) || !this.this$0.level().getBlockState(this.this$0.hivePos).is((TagKey) BlockTags.BEEHIVES)) ? false : true;
        }

        @Override // net.minecraft.world.entity.animal.bee.Bee.BaseBeeGoal
        public boolean canBeeContinueToUse() {
            return canBeeUse();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.travellingTicks = 0;
            this.ticksStuck = 0;
            super.start();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            this.travellingTicks = 0;
            this.ticksStuck = 0;
            this.this$0.navigation.stop();
            this.this$0.navigation.resetMaxVisitedNodesMultiplier();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            if (this.this$0.hivePos == null) {
                return;
            }
            this.travellingTicks++;
            if (this.travellingTicks <= adjustedTickDelay(2400)) {
                if (this.this$0.navigation.isInProgress()) {
                    return;
                }
                if (this.this$0.closerThan(this.this$0.hivePos, 16)) {
                    boolean canReachAllTheWayToTarget = pathfindDirectlyTowards(this.this$0.hivePos);
                    if (!canReachAllTheWayToTarget) {
                        dropAndBlacklistHive();
                        return;
                    } else if (this.lastPath != null && this.this$0.navigation.getPath().sameAs(this.lastPath)) {
                        this.ticksStuck++;
                        if (this.ticksStuck > 60) {
                            this.this$0.dropHive();
                            this.ticksStuck = 0;
                            return;
                        }
                        return;
                    } else {
                        this.lastPath = this.this$0.navigation.getPath();
                        return;
                    }
                } else if (this.this$0.isTooFarAway(this.this$0.hivePos)) {
                    this.this$0.dropHive();
                    return;
                } else {
                    this.this$0.pathfindRandomlyTowards(this.this$0.hivePos);
                    return;
                }
            }
            dropAndBlacklistHive();
        }

        private boolean pathfindDirectlyTowards(final BlockPos targetPos) {
            int closeEnough = this.this$0.closerThan(targetPos, 3) ? 1 : 2;
            this.this$0.navigation.setMaxVisitedNodesMultiplier(10.0f);
            this.this$0.navigation.moveTo(targetPos.getX(), targetPos.getY(), targetPos.getZ(), closeEnough, 1.0d);
            return this.this$0.navigation.getPath() != null && this.this$0.navigation.getPath().canReach();
        }

        private boolean isTargetBlacklisted(final BlockPos targetPos) {
            return this.blacklistedTargets.contains(targetPos);
        }

        private void blacklistTarget(final BlockPos targetPos) {
            this.blacklistedTargets.add(targetPos);
            while (this.blacklistedTargets.size() > 3) {
                this.blacklistedTargets.remove(0);
            }
        }

        private void clearBlacklist() {
            this.blacklistedTargets.clear();
        }

        private void dropAndBlacklistHive() {
            if (this.this$0.hivePos != null) {
                blacklistTarget(this.this$0.hivePos);
            }
            this.this$0.dropHive();
        }

        private boolean hasReachedTarget(final BlockPos targetPos) {
            if (!this.this$0.closerThan(targetPos, 2)) {
                Path path = this.this$0.navigation.getPath();
                return path != null && path.getTarget().equals(targetPos) && path.canReach() && path.isDone();
            }
            return true;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/bee/Bee$BeeGoToKnownFlowerGoal.class */
    public class BeeGoToKnownFlowerGoal extends BaseBeeGoal {
        private static final int MAX_TRAVELLING_TICKS = 2400;
        private int travellingTicks;
        final /* synthetic */ Bee this$0;

        @Override // net.minecraft.world.entity.animal.bee.Bee.BaseBeeGoal, net.minecraft.world.entity.ai.goal.Goal
        public /* bridge */ /* synthetic */ boolean canContinueToUse() {
            return super.canContinueToUse();
        }

        @Override // net.minecraft.world.entity.animal.bee.Bee.BaseBeeGoal, net.minecraft.world.entity.ai.goal.Goal
        public /* bridge */ /* synthetic */ boolean canUse() {
            return super.canUse();
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public BeeGoToKnownFlowerGoal(final Bee this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override // net.minecraft.world.entity.animal.bee.Bee.BaseBeeGoal
        public boolean canBeeUse() {
            return (this.this$0.savedFlowerPos == null || this.this$0.hasHome() || !wantsToGoToKnownFlower() || this.this$0.closerThan(this.this$0.savedFlowerPos, 2)) ? false : true;
        }

        @Override // net.minecraft.world.entity.animal.bee.Bee.BaseBeeGoal
        public boolean canBeeContinueToUse() {
            return canBeeUse();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.travellingTicks = 0;
            super.start();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            this.travellingTicks = 0;
            this.this$0.navigation.stop();
            this.this$0.navigation.resetMaxVisitedNodesMultiplier();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            if (this.this$0.savedFlowerPos == null) {
                return;
            }
            this.travellingTicks++;
            if (this.travellingTicks <= adjustedTickDelay(2400)) {
                if (this.this$0.navigation.isInProgress()) {
                    return;
                }
                if (this.this$0.isTooFarAway(this.this$0.savedFlowerPos)) {
                    this.this$0.dropFlower();
                    return;
                } else {
                    this.this$0.pathfindRandomlyTowards(this.this$0.savedFlowerPos);
                    return;
                }
            }
            this.this$0.dropFlower();
        }

        private boolean wantsToGoToKnownFlower() {
            return this.this$0.ticksWithoutNectarSinceExitingHive > 600;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/bee/Bee$BeeLookControl.class */
    private class BeeLookControl extends StandardLookControl {
        final /* synthetic */ Bee this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public BeeLookControl(final Bee this$0, final Mob mob) {
            super(mob);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.control.StandardLookControl, net.minecraft.world.entity.ai.control.LookControl
        public void tick() {
            if (this.this$0.isAngry()) {
                return;
            }
            super.tick();
        }

        @Override // net.minecraft.world.entity.ai.control.StandardLookControl
        protected boolean resetXRotOnTick() {
            return !this.this$0.beePollinateGoal.isPollinating();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/bee/Bee$BeePollinateGoal.class */
    public class BeePollinateGoal extends BaseBeeGoal {
        private static final int MIN_POLLINATION_TICKS = 400;
        private static final double ARRIVAL_THRESHOLD = 0.1d;
        private static final int POSITION_CHANGE_CHANCE = 25;
        private static final float SPEED_MODIFIER = 0.35f;
        private static final float HOVER_HEIGHT_WITHIN_FLOWER = 0.6f;
        private static final float HOVER_POS_OFFSET = 0.33333334f;
        private static final int FLOWER_SEARCH_RADIUS = 5;
        private int successfulPollinatingTicks;
        private int lastSoundPlayedTick;
        private boolean pollinating;
        private Vec3 hoverPos;
        private int pollinatingTicks;
        private static final int MAX_POLLINATING_TICKS = 600;
        private Long2LongOpenHashMap unreachableFlowerCache;
        final /* synthetic */ Bee this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public BeePollinateGoal(final Bee this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.unreachableFlowerCache = new Long2LongOpenHashMap();
            setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override // net.minecraft.world.entity.animal.bee.Bee.BaseBeeGoal
        public boolean canBeeUse() {
            if (this.this$0.remainingCooldownBeforeLocatingNewFlower > 0 || this.this$0.hasNectar() || this.this$0.level().isRaining()) {
                return false;
            }
            Optional<BlockPos> nearbyPos = findNearbyFlower();
            if (nearbyPos.isPresent()) {
                this.this$0.savedFlowerPos = nearbyPos.get();
                this.this$0.navigation.moveTo(this.this$0.savedFlowerPos.getX() + 0.5d, this.this$0.savedFlowerPos.getY() + 0.5d, this.this$0.savedFlowerPos.getZ() + 0.5d, 1.2000000476837158d);
                return true;
            }
            this.this$0.remainingCooldownBeforeLocatingNewFlower = Mth.nextInt(this.this$0.random, 20, 60);
            return false;
        }

        @Override // net.minecraft.world.entity.animal.bee.Bee.BaseBeeGoal
        public boolean canBeeContinueToUse() {
            if (this.pollinating && this.this$0.hasSavedFlowerPos() && !this.this$0.level().isRaining()) {
                return !hasPollinatedLongEnough() || this.this$0.random.nextFloat() < 0.2f;
            }
            return false;
        }

        private boolean hasPollinatedLongEnough() {
            return this.successfulPollinatingTicks > 400;
        }

        private boolean isPollinating() {
            return this.pollinating;
        }

        private void stopPollinating() {
            this.pollinating = false;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.successfulPollinatingTicks = 0;
            this.pollinatingTicks = 0;
            this.lastSoundPlayedTick = 0;
            this.pollinating = true;
            this.this$0.resetTicksWithoutNectarSinceExitingHive();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            if (hasPollinatedLongEnough()) {
                this.this$0.setHasNectar(true);
            }
            this.pollinating = false;
            this.this$0.navigation.stop();
            this.this$0.remainingCooldownBeforeLocatingNewFlower = 200;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            if (!this.this$0.hasSavedFlowerPos()) {
                return;
            }
            this.pollinatingTicks++;
            if (this.pollinatingTicks > 600) {
                this.this$0.dropFlower();
                this.pollinating = false;
                this.this$0.remainingCooldownBeforeLocatingNewFlower = 200;
                return;
            }
            Vec3 flowerPos = Vec3.atBottomCenterOf(this.this$0.savedFlowerPos).add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.6000000238418579d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            if (flowerPos.distanceTo(this.this$0.position()) > 1.0d) {
                this.hoverPos = flowerPos;
                setWantedPos();
                return;
            }
            if (this.hoverPos == null) {
                this.hoverPos = flowerPos;
            }
            boolean arrivedAtHoverPos = this.this$0.position().distanceTo(this.hoverPos) <= 0.1d;
            boolean shouldSetWantedPos = true;
            if (!arrivedAtHoverPos && this.pollinatingTicks > 600) {
                this.this$0.dropFlower();
                return;
            }
            if (arrivedAtHoverPos) {
                boolean shouldChangeHoverPositions = this.this$0.random.nextInt(25) == 0;
                if (shouldChangeHoverPositions) {
                    this.hoverPos = new Vec3(flowerPos.x() + getOffset(), flowerPos.y(), flowerPos.z() + getOffset());
                    this.this$0.navigation.stop();
                } else {
                    shouldSetWantedPos = false;
                }
                this.this$0.getLookControl().setLookAt(flowerPos.x(), flowerPos.y(), flowerPos.z());
            }
            if (shouldSetWantedPos) {
                setWantedPos();
            }
            this.successfulPollinatingTicks++;
            if (this.this$0.random.nextFloat() < 0.05f && this.successfulPollinatingTicks > this.lastSoundPlayedTick + 60) {
                this.lastSoundPlayedTick = this.successfulPollinatingTicks;
                this.this$0.playSound(SoundEvents.BEE_POLLINATE);
            }
        }

        private void setWantedPos() {
            this.this$0.getMoveControl().setWantedPosition(this.hoverPos.x(), this.hoverPos.y(), this.hoverPos.z(), 0.3499999940395355d);
        }

        private float getOffset() {
            return ((this.this$0.random.nextFloat() * 2.0f) - 1.0f) * HOVER_POS_OFFSET;
        }

        private Optional<BlockPos> findNearbyFlower() {
            Long2LongOpenHashMap tempCache = new Long2LongOpenHashMap();
            Optional<BlockPos> result = this.this$0.level().findBlocksInBoxByManhattanDistance(this.this$0.blockPosition(), 5).filterState(Bee::attractsBees).findFirst(pos, blockState -> {
                long unreachableUntilTime = this.unreachableFlowerCache.getOrDefault(pos.asLong(), Long.MIN_VALUE);
                if (this.this$0.level().getGameTime() >= unreachableUntilTime) {
                    Path path = this.this$0.navigation.createPath(pos, 1);
                    if (path != null && path.canReach()) {
                        return true;
                    }
                    tempCache.put(pos.asLong(), this.this$0.level().getGameTime() + 600);
                    return false;
                }
                tempCache.put(pos.asLong(), unreachableUntilTime);
                return false;
            });
            this.unreachableFlowerCache = tempCache;
            return result;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/bee/Bee$BeeLocateHiveGoal.class */
    private class BeeLocateHiveGoal extends BaseBeeGoal {
        final /* synthetic */ Bee this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private BeeLocateHiveGoal(final Bee this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.animal.bee.Bee.BaseBeeGoal
        public boolean canBeeUse() {
            return this.this$0.remainingCooldownBeforeLocatingNewHive == 0 && !this.this$0.hasHive() && this.this$0.wantsToEnterHive();
        }

        @Override // net.minecraft.world.entity.animal.bee.Bee.BaseBeeGoal
        public boolean canBeeContinueToUse() {
            return false;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.this$0.remainingCooldownBeforeLocatingNewHive = 200;
            List<BlockPos> hivesWithSpace = findNearbyHivesWithSpace();
            if (hivesWithSpace.isEmpty()) {
                return;
            }
            for (BlockPos posToCheck : hivesWithSpace) {
                if (!this.this$0.goToHiveGoal.isTargetBlacklisted(posToCheck)) {
                    this.this$0.hivePos = posToCheck;
                    return;
                }
            }
            this.this$0.goToHiveGoal.clearBlacklist();
            this.this$0.hivePos = hivesWithSpace.get(0);
        }

        private List<BlockPos> findNearbyHivesWithSpace() {
            BlockPos beePos = this.this$0.blockPosition();
            PoiManager poiManager = ((ServerLevel) this.this$0.level()).getPoiManager();
            Stream<PoiRecord> nearbyHives = poiManager.getInRange(p -> {
                return p.is(PoiTypeTags.BEE_HOME);
            }, beePos, 20, PoiManager.Occupancy.ANY);
            Stream<R> map = nearbyHives.map((v0) -> {
                return v0.getPos();
            });
            Bee bee = this.this$0;
            Objects.requireNonNull(bee);
            return (List) map.filter(this::doesHiveHaveSpace).sorted(Comparator.comparingDouble(pos -> {
                return pos.distSqr(beePos);
            })).collect(Collectors.toList());
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/bee/Bee$BeeGrowCropGoal.class */
    private class BeeGrowCropGoal extends BaseBeeGoal {
        private static final int GROW_CHANCE = 30;
        final /* synthetic */ Bee this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private BeeGrowCropGoal(final Bee this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.animal.bee.Bee.BaseBeeGoal
        public boolean canBeeUse() {
            return this.this$0.getCropsGrownSincePollination() < 10 && this.this$0.random.nextFloat() >= 0.3f && this.this$0.hasNectar() && this.this$0.isHiveValid();
        }

        @Override // net.minecraft.world.entity.animal.bee.Bee.BaseBeeGoal
        public boolean canBeeContinueToUse() {
            return canBeeUse();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            if (this.this$0.random.nextInt(adjustedTickDelay(30)) != 0) {
                return;
            }
            for (int i = 1; i <= 2; i++) {
                BlockPos belowPos = this.this$0.blockPosition().below(i);
                BlockState belowState = this.this$0.level().getBlockState(belowPos);
                Block belowBlock = belowState.getBlock();
                BlockState growState = null;
                if (belowState.is((TagKey) BlockTags.BEE_GROWABLES)) {
                    if (belowBlock instanceof CropBlock) {
                        CropBlock cropBlockBelow = (CropBlock) belowBlock;
                        if (!cropBlockBelow.isMaxAge(belowState)) {
                            growState = cropBlockBelow.getStateForAge(cropBlockBelow.getAge(belowState) + 1);
                        }
                    } else if (belowBlock instanceof StemBlock) {
                        int age = ((Integer) belowState.getValue(StemBlock.AGE)).intValue();
                        if (age < 7) {
                            growState = belowState.setValue(StemBlock.AGE, Integer.valueOf(age + 1));
                        }
                    } else if (belowState.is((BlockState) Blocks.SWEET_BERRY_BUSH)) {
                        int age2 = ((Integer) belowState.getValue(SweetBerryBushBlock.AGE)).intValue();
                        if (age2 < 3) {
                            growState = belowState.setValue(SweetBerryBushBlock.AGE, Integer.valueOf(age2 + 1));
                        }
                    } else if (belowState.is((BlockState) Blocks.CAVE_VINES) || belowState.is((BlockState) Blocks.CAVE_VINES_PLANT)) {
                        BonemealableBlock bonemealableBlock = (BonemealableBlock) belowState.getBlock();
                        if (bonemealableBlock.isValidBonemealTarget(this.this$0.level(), belowPos, belowState, BonemealSource.MOB)) {
                            bonemealableBlock.performBonemeal((ServerLevel) this.this$0.level(), this.this$0.random, belowPos, belowState, BonemealSource.MOB);
                            growState = this.this$0.level().getBlockState(belowPos);
                        }
                    }
                    if (growState != null) {
                        this.this$0.level().levelEvent(LevelEvent.PARTICLES_BEE_GROWTH, belowPos, 15);
                        this.this$0.level().setBlockAndUpdate(belowPos, growState);
                        this.this$0.incrementNumCropsGrownSincePollination();
                    }
                }
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/bee/Bee$BeeAttackGoal.class */
    private class BeeAttackGoal extends MeleeAttackGoal {
        final /* synthetic */ Bee this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public BeeAttackGoal(final Bee this$0, final PathfinderMob mob, final double speedModifier, final boolean trackTarget) {
            super(mob, speedModifier, trackTarget);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.MeleeAttackGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return super.canUse() && this.this$0.isAngry() && !this.this$0.hasStung();
        }

        @Override // net.minecraft.world.entity.ai.goal.MeleeAttackGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return super.canContinueToUse() && this.this$0.isAngry() && !this.this$0.hasStung();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/bee/Bee$BeeEnterHiveGoal.class */
    private class BeeEnterHiveGoal extends BaseBeeGoal {
        final /* synthetic */ Bee this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private BeeEnterHiveGoal(final Bee this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.animal.bee.Bee.BaseBeeGoal
        public boolean canBeeUse() {
            BeehiveBlockEntity beehiveBlockEntity;
            if (this.this$0.hivePos != null && this.this$0.wantsToEnterHive() && this.this$0.hivePos.closerToCenterThan(this.this$0.position(), 2.0d) && (beehiveBlockEntity = this.this$0.getBeehiveBlockEntity()) != null) {
                if (beehiveBlockEntity.isFull()) {
                    this.this$0.hivePos = null;
                    return false;
                }
                return true;
            }
            return false;
        }

        @Override // net.minecraft.world.entity.animal.bee.Bee.BaseBeeGoal
        public boolean canBeeContinueToUse() {
            return false;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            BeehiveBlockEntity beehiveBlockEntity = this.this$0.getBeehiveBlockEntity();
            if (beehiveBlockEntity != null) {
                beehiveBlockEntity.addOccupant(this.this$0);
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/bee/Bee$ValidateFlowerGoal.class */
    private class ValidateFlowerGoal extends BaseBeeGoal {
        private final int validateFlowerCooldown;
        private long lastValidateTick;
        final /* synthetic */ Bee this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private ValidateFlowerGoal(final Bee this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.validateFlowerCooldown = Mth.nextInt(this.this$0.random, 20, 40);
            this.lastValidateTick = -1L;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            if (this.this$0.savedFlowerPos != null && this.this$0.level().isLoaded(this.this$0.savedFlowerPos) && !isFlower(this.this$0.savedFlowerPos)) {
                this.this$0.dropFlower();
            }
            this.lastValidateTick = this.this$0.level().getGameTime();
        }

        @Override // net.minecraft.world.entity.animal.bee.Bee.BaseBeeGoal
        public boolean canBeeUse() {
            return this.this$0.level().getGameTime() > this.lastValidateTick + ((long) this.validateFlowerCooldown);
        }

        @Override // net.minecraft.world.entity.animal.bee.Bee.BaseBeeGoal
        public boolean canBeeContinueToUse() {
            return false;
        }

        private boolean isFlower(final BlockPos flowerPos) {
            return Bee.attractsBees(this.this$0.level().getBlockState(flowerPos));
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/bee/Bee$ValidateHiveGoal.class */
    private class ValidateHiveGoal extends BaseBeeGoal {
        private final int VALIDATE_HIVE_COOLDOWN;
        private long lastValidateTick;
        final /* synthetic */ Bee this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private ValidateHiveGoal(final Bee this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.VALIDATE_HIVE_COOLDOWN = Mth.nextInt(this.this$0.random, 20, 40);
            this.lastValidateTick = -1L;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            if (this.this$0.hivePos != null && this.this$0.level().isLoaded(this.this$0.hivePos) && !this.this$0.isHiveValid()) {
                this.this$0.dropHive();
            }
            this.lastValidateTick = this.this$0.level().getGameTime();
        }

        @Override // net.minecraft.world.entity.animal.bee.Bee.BaseBeeGoal
        public boolean canBeeUse() {
            return this.this$0.level().getGameTime() > this.lastValidateTick + ((long) this.VALIDATE_HIVE_COOLDOWN);
        }

        @Override // net.minecraft.world.entity.animal.bee.Bee.BaseBeeGoal
        public boolean canBeeContinueToUse() {
            return false;
        }
    }
}
