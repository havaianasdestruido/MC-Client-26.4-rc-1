package net.minecraft.world.entity.animal.axolotl;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.EnumStreamCodec;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.BinaryAnimator;
import net.minecraft.util.EasingType;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Bucketable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/axolotl/Axolotl.class */
public class Axolotl extends Animal implements Bucketable {
    public static final int TOTAL_PLAYDEAD_TIME = 200;
    private static final int POSE_ANIMATION_TICKS = 10;
    public static final double PLAYER_REGEN_DETECTION_RANGE = 20.0d;
    public static final int RARE_VARIANT_CHANCE = 1200;
    private static final int AXOLOTL_TOTAL_AIR_SUPPLY = 6000;
    public static final String VARIANT_TAG = "Variant";
    private static final int REHYDRATE_AIR_SUPPLY = 1800;
    private static final int REGEN_BUFF_MAX_DURATION = 2400;
    private static final boolean DEFAULT_FROM_BUCKET = false;
    public final BinaryAnimator playingDeadAnimator;
    public final BinaryAnimator inWaterAnimator;
    public final BinaryAnimator onGroundAnimator;
    public final BinaryAnimator movingAnimator;
    public final AnimationState swimAnimationState;
    public final AnimationState walkAnimationState;
    public final AnimationState walkUnderWaterAnimationState;
    public final AnimationState idleUnderWaterAnimationState;
    public final AnimationState idleUnderWaterOnGroundAnimationState;
    public final AnimationState idleOnGroundAnimationState;
    public final AnimationState playDeadAnimationState;
    private final ImmutableList<AnimationState> ALL_ANIMATIONS;
    private static final int REGEN_BUFF_BASE_DURATION = 100;
    private static final Brain.Provider<Axolotl> BRAIN_PROVIDER = Brain.provider(List.of(SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_ADULT, SensorType.HURT_BY, SensorType.AXOLOTL_ATTACKABLES, SensorType.FOOD_TEMPTATIONS), axolotl -> {
        return AxolotlAi.getActivities();
    });
    private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(Axolotl.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_PLAYING_DEAD = SynchedEntityData.defineId(Axolotl.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> FROM_BUCKET = SynchedEntityData.defineId(Axolotl.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDimensions BABY_DIMENSIONS = EntityDimensions.scalable(0.375f, 0.21f).withEyeHeight(0.09375f).withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, 0.1875f, 0.0f));

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/axolotl/Axolotl$AxolotlAnimationState.class */
    public enum AxolotlAnimationState {
        PLAYING_DEAD,
        IN_WATER,
        ON_GROUND,
        IN_AIR
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/axolotl/Axolotl$Variant.class */
    public enum Variant implements StringRepresentable {
        LUCY(0, "lucy", true),
        WILD(1, "wild", true),
        GOLD(2, "gold", true),
        CYAN(3, "cyan", true),
        BLUE(4, "blue", false);
        
        private final int id;
        private final String name;
        private final boolean common;
        public static final Variant DEFAULT = LUCY;
        public static final EnumStreamCodec<Variant> STREAM_CODEC = ByteBufCodecs.enumCodec(Variant.class, (v0) -> {
            return v0.getId();
        });
        public static final Codec<Variant> CODEC = StringRepresentable.fromEnum(Variant::values);
        @Deprecated
        public static final Codec<Variant> LEGACY_CODEC = Codec.INT.xmap((v0) -> {
            return byId(v0);
        }, (v0) -> {
            return v0.getId();
        });

        Variant(final int id, final String name, final boolean common) {
            this.id = id;
            this.name = name;
            this.common = common;
        }

        public int getId() {
            return this.id;
        }

        public String getName() {
            return this.name;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }

        public static Variant byId(final int id) {
            return STREAM_CODEC.byId(id);
        }

        public static Variant getCommonSpawnVariant(final RandomSource random) {
            return getSpawnVariant(random, true);
        }

        public static Variant getRareSpawnVariant(final RandomSource random) {
            return getSpawnVariant(random, false);
        }

        private static Variant getSpawnVariant(final RandomSource random, final boolean common) {
            Variant[] validVariants = (Variant[]) Arrays.stream(values()).filter(v -> {
                return v.common == common;
            }).toArray(x$0 -> {
                return new Variant[x$0];
            });
            return (Variant) Util.getRandom(validVariants, random);
        }
    }

    public Axolotl(final EntityType<? extends Axolotl> type, final Level level) {
        super(type, level);
        this.playingDeadAnimator = new BinaryAnimator(10, EasingType.IN_OUT_SINE);
        this.inWaterAnimator = new BinaryAnimator(10, EasingType.IN_OUT_SINE);
        this.onGroundAnimator = new BinaryAnimator(10, EasingType.IN_OUT_SINE);
        this.movingAnimator = new BinaryAnimator(10, EasingType.IN_OUT_SINE);
        this.swimAnimationState = new AnimationState();
        this.walkAnimationState = new AnimationState();
        this.walkUnderWaterAnimationState = new AnimationState();
        this.idleUnderWaterAnimationState = new AnimationState();
        this.idleUnderWaterOnGroundAnimationState = new AnimationState();
        this.idleOnGroundAnimationState = new AnimationState();
        this.playDeadAnimationState = new AnimationState();
        this.ALL_ANIMATIONS = ImmutableList.of(this.swimAnimationState, this.walkAnimationState, this.walkUnderWaterAnimationState, this.idleUnderWaterAnimationState, this.idleUnderWaterOnGroundAnimationState, this.idleOnGroundAnimationState, this.playDeadAnimationState);
        setPathfindingMalus(PathType.WATER, 0.0f);
        this.moveControl = new AxolotlMoveControl(this);
        this.lookControl = new AxolotlLookControl(this, this, 20);
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.PathfinderMob
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        return 0.0f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_VARIANT, 0);
        entityData.define(DATA_PLAYING_DEAD, false);
        entityData.define(FROM_BUCKET, false);
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store(VARIANT_TAG, Variant.LEGACY_CODEC, getVariant());
        output.putBoolean("FromBucket", fromBucket());
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setVariant((Variant) input.read(VARIANT_TAG, Variant.LEGACY_CODEC).orElse(Variant.DEFAULT));
        setFromBucket(input.getBooleanOr("FromBucket", false));
    }

    @Override // net.minecraft.world.entity.Mob
    public void playAmbientSound() {
        if (isPlayingDead()) {
            return;
        }
        super.playAmbientSound();
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        boolean isBaby = false;
        if (spawnReason == EntitySpawnReason.BUCKET) {
            return groupData;
        }
        RandomSource random = level.getRandom();
        if (groupData instanceof AxolotlGroupData) {
            if (((AxolotlGroupData) groupData).getGroupSize() >= 2) {
                isBaby = true;
            }
        } else {
            groupData = new AxolotlGroupData(Variant.getCommonSpawnVariant(random), Variant.getCommonSpawnVariant(random));
        }
        setVariant(((AxolotlGroupData) groupData).getVariant(random));
        if (isBaby) {
            setAge(AgeableMob.BABY_START_AGE);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void baseTick() {
        int airSupply = getAirSupply();
        super.baseTick();
        if (!isNoAi()) {
            Level level = level();
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                handleAirSupply(serverLevel, airSupply);
            }
        }
        if (level().isClientSide()) {
            if (isBaby()) {
                tickBabyAnimations();
            } else {
                tickAdultAnimations();
            }
        }
    }

    private void tickBabyAnimations() {
        boolean isPlayingDead = isPlayingDead();
        boolean isInWater = isInWater();
        boolean onGround = onGround();
        boolean isMoving = (!this.walkAnimation.isMoving() && getXRot() == this.xRotO && getYRot() == this.yRotO) ? false : true;
        this.movingAnimator.tick(isMoving);
        if (isPlayingDead) {
            soloAnimation(this.playDeadAnimationState);
        } else if (isMoving) {
            if (isInWater && !onGround) {
                soloAnimation(this.swimAnimationState);
            } else if (!isInWater && onGround) {
                soloAnimation(this.walkAnimationState);
            } else {
                soloAnimation(this.walkUnderWaterAnimationState);
            }
        } else if (isInWater && !onGround) {
            soloAnimation(this.idleUnderWaterAnimationState);
        } else if (isInWater && onGround) {
            soloAnimation(this.idleUnderWaterOnGroundAnimationState);
        } else {
            soloAnimation(this.idleOnGroundAnimationState);
        }
    }

    private void soloAnimation(final AnimationState toStart) {
        UnmodifiableIterator it = this.ALL_ANIMATIONS.iterator();
        while (it.hasNext()) {
            AnimationState animation = (AnimationState) it.next();
            if (animation == toStart) {
                animation.startIfStopped(this.tickCount);
            } else {
                animation.stop();
            }
        }
    }

    private void tickAdultAnimations() {
        AxolotlAnimationState animationState;
        if (isPlayingDead()) {
            animationState = AxolotlAnimationState.PLAYING_DEAD;
        } else if (isInWater()) {
            animationState = AxolotlAnimationState.IN_WATER;
        } else if (onGround()) {
            animationState = AxolotlAnimationState.ON_GROUND;
        } else {
            animationState = AxolotlAnimationState.IN_AIR;
        }
        this.playingDeadAnimator.tick(animationState == AxolotlAnimationState.PLAYING_DEAD);
        this.inWaterAnimator.tick(animationState == AxolotlAnimationState.IN_WATER);
        this.onGroundAnimator.tick(animationState == AxolotlAnimationState.ON_GROUND);
        boolean isMoving = (!this.walkAnimation.isMoving() && getXRot() == this.xRotO && getYRot() == this.yRotO) ? false : true;
        this.movingAnimator.tick(isMoving);
    }

    protected void handleAirSupply(final ServerLevel level, final int preTickAirSupply) {
        if (isAlive() && !isInWaterOrRain()) {
            setAirSupply(preTickAirSupply - 1);
            if (shouldTakeDrowningDamage()) {
                setAirSupply(0);
                hurtServer(level, damageSources().dryOut(), 2.0f);
                return;
            }
            return;
        }
        setAirSupply(getMaxAirSupply());
    }

    public void rehydrate() {
        int newAirSupply = getAirSupply() + REHYDRATE_AIR_SUPPLY;
        setAirSupply(Math.min(newAirSupply, getMaxAirSupply()));
    }

    @Override // net.minecraft.world.entity.Entity
    public int getMaxAirSupply() {
        return AXOLOTL_TOTAL_AIR_SUPPLY;
    }

    public Variant getVariant() {
        return Variant.byId(((Integer) this.entityData.get(DATA_VARIANT)).intValue());
    }

    private void setVariant(final Variant variant) {
        this.entityData.set(DATA_VARIANT, Integer.valueOf(variant.getId()));
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.core.component.DataComponentGetter
    public <T> T get(final DataComponentType<? extends T> type) {
        if (type == DataComponents.AXOLOTL_VARIANT) {
            return (T) castComponentValue(type, getVariant());
        }
        return (T) super.get(type);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void applyImplicitComponents(final DataComponentGetter components) {
        applyImplicitComponentIfPresent(components, DataComponents.AXOLOTL_VARIANT);
        super.applyImplicitComponents(components);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public <T> boolean applyImplicitComponent(final DataComponentType<T> type, final T value) {
        if (type == DataComponents.AXOLOTL_VARIANT) {
            setVariant((Variant) castComponentValue(DataComponents.AXOLOTL_VARIANT, value));
            return true;
        }
        return super.applyImplicitComponent(type, value);
    }

    private static boolean useRareVariant(final RandomSource random) {
        return random.nextInt(1200) == 0;
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean checkSpawnObstruction(final LevelReader level) {
        return level.isUnobstructed(this);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isPushedByFluid() {
        return false;
    }

    public void setPlayingDead(final boolean playingDead) {
        this.entityData.set(DATA_PLAYING_DEAD, Boolean.valueOf(playingDead));
    }

    public boolean isPlayingDead() {
        return ((Boolean) this.entityData.get(DATA_PLAYING_DEAD)).booleanValue();
    }

    @Override // net.minecraft.world.entity.Bucketable
    public boolean fromBucket() {
        return ((Boolean) this.entityData.get(FROM_BUCKET)).booleanValue();
    }

    @Override // net.minecraft.world.entity.Bucketable
    public void setFromBucket(final boolean fromBucket) {
        this.entityData.set(FROM_BUCKET, Boolean.valueOf(fromBucket));
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        Variant variant;
        Axolotl baby = EntityTypes.AXOLOTL.create(level, EntitySpawnReason.BREEDING);
        if (baby != null) {
            if (useRareVariant(this.random)) {
                variant = Variant.getRareSpawnVariant(this.random);
            } else {
                variant = this.random.nextBoolean() ? getVariant() : ((Axolotl) partner).getVariant();
            }
            baby.setVariant(variant);
            baby.setPersistenceRequired();
        }
        return baby;
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean isFood(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.AXOLOTL_FOOD);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Leashable
    public boolean canBeLeashed() {
        return true;
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob
    protected void customServerAiStep(final ServerLevel level) {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("axolotlBrain");
        getBrain().tick(level, this);
        profiler.pop();
        profiler.push("axolotlActivityUpdate");
        AxolotlAi.updateActivity(this);
        profiler.pop();
        if (!isNoAi()) {
            Optional<U> memory = getBrain().getMemory(MemoryModuleType.PLAY_DEAD_TICKS);
            setPlayingDead(memory.isPresent() && ((Integer) memory.get()).intValue() > 0);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 14.0d).add(Attributes.MOVEMENT_SPEED, 1.0d).add(Attributes.ATTACK_DAMAGE, 2.0d).add(Attributes.STEP_HEIGHT, 1.0d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public PathNavigation createNavigation(final Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void playAttackSound() {
        playSound(SoundEvents.AXOLOTL_ATTACK);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        float currentHealth = getHealth();
        if (!isNoAi() && this.random.nextInt(3) == 0 && ((this.random.nextInt(3) < damage || currentHealth / getMaxHealth() < 0.5f) && damage < currentHealth && isInWater() && ((source.getEntity() != null || source.getDirectEntity() != null) && !isPlayingDead()))) {
            this.brain.setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.PLAY_DEAD_TICKS, (MemoryModuleType) 200);
        }
        return super.hurtServer(level, source, damage);
    }

    @Override // net.minecraft.world.entity.Mob
    public int getMaxHeadXRot() {
        return 1;
    }

    @Override // net.minecraft.world.entity.Mob
    public int getMaxHeadYRot() {
        return 1;
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        return Bucketable.bucketMobPickup(player, hand, this).orElse(super.mobInteract(player, hand));
    }

    @Override // net.minecraft.world.entity.Bucketable
    public void saveToBucketTag(final ItemStack bucket) {
        Bucketable.saveDefaultDataToBucketTag(this, bucket);
        bucket.copyFrom(DataComponents.AXOLOTL_VARIANT, this);
        CustomData.update(DataComponents.BUCKET_ENTITY_DATA, bucket, tag -> {
            tag.putInt("Age", getAge());
            tag.putBoolean("AgeLocked", isAgeLocked());
            Brain<?> brain = getBrain();
            if (brain.hasMemoryValue(MemoryModuleType.HAS_HUNTING_COOLDOWN)) {
                tag.putLong("HuntingCooldown", brain.getTimeUntilExpiry(MemoryModuleType.HAS_HUNTING_COOLDOWN));
            }
        });
    }

    @Override // net.minecraft.world.entity.Bucketable
    public void loadFromBucketTag(final CompoundTag tag) {
        Bucketable.loadDefaultDataFromBucketTag(this, tag);
        setAge(tag.getIntOr("Age", 0));
        setAgeLocked(tag.getBooleanOr("AgeLocked", false));
        tag.getLong("HuntingCooldown").ifPresentOrElse(huntingCooldown -> {
            getBrain().setMemoryWithExpiry(MemoryModuleType.HAS_HUNTING_COOLDOWN, true, tag.getLongOr("HuntingCooldown", 0L));
        }, () -> {
            getBrain().setMemory(MemoryModuleType.HAS_HUNTING_COOLDOWN, (Optional) Optional.empty());
        });
    }

    @Override // net.minecraft.world.entity.Bucketable
    public ItemStack getBucketItemStack() {
        return new ItemStack(Items.AXOLOTL_BUCKET);
    }

    @Override // net.minecraft.world.entity.Bucketable
    public SoundEvent getPickupSound() {
        return SoundEvents.BUCKET_FILL_AXOLOTL;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean canBeSeenAsEnemy() {
        return !isPlayingDead() && super.canBeSeenAsEnemy();
    }

    public static void onStopAttacking(final ServerLevel level, final Axolotl body, final LivingEntity target) {
        DamageSource lastDamageSource;
        if (target.isDeadOrDying() && (lastDamageSource = target.getLastDamageSource()) != null) {
            Entity entity = lastDamageSource.getEntity();
            if (entity instanceof Player) {
                Player player = (Player) entity;
                List<Player> playersInRange = level.getEntitiesOfClass(Player.class, body.getBoundingBox().inflate(20.0d));
                if (playersInRange.contains(player)) {
                    body.applySupportingEffects(player);
                }
            }
        }
    }

    public void applySupportingEffects(final Player player) {
        MobEffectInstance regenEffect = player.getEffect(MobEffects.REGENERATION);
        if (regenEffect == null || regenEffect.endsWithin(2399)) {
            int previousDuration = regenEffect != null ? regenEffect.getDuration() : 0;
            int regenDuration = Math.min(2400, 100 + previousDuration);
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, regenDuration, 0), this);
        }
        player.removeEffect(MobEffects.MINING_FATIGUE);
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || fromBucket();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.AXOLOTL_HURT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.AXOLOTL_DEATH;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return isInWater() ? SoundEvents.AXOLOTL_IDLE_WATER : SoundEvents.AXOLOTL_IDLE_AIR;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public SoundEvent getSwimSplashSound() {
        return SoundEvents.AXOLOTL_SPLASH;
    }

    @Override // net.minecraft.world.entity.Entity
    protected SoundEvent getSwimSound() {
        return SoundEvents.AXOLOTL_SWIM;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected Brain<Axolotl> makeBrain(final Brain.Packed packedBrain) {
        return BRAIN_PROVIDER.makeBrain(this, packedBrain);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public Brain<Axolotl> getBrain() {
        return super.getBrain();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void travelInWater(final Vec3 input, final double baseGravity, final boolean isFalling, final double oldY) {
        moveRelative(getSpeed(), input);
        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(getDeltaMovement().scale(0.9d));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void usePlayerItem(final Player player, final InteractionHand hand, final ItemStack itemStack) {
        if (itemStack.is((ItemStack) Items.TROPICAL_FISH_BUCKET)) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(itemStack, player, new ItemStack(Items.WATER_BUCKET)));
        } else {
            super.usePlayerItem(player, hand, itemStack);
        }
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob
    public boolean removeWhenFarAway(final double distSqr) {
        return (fromBucket() || hasCustomName()) ? false : true;
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Targeting
    public LivingEntity getTarget() {
        return getTargetFromBrain();
    }

    public static boolean checkAxolotlSpawnRules(final EntityType<? extends LivingEntity> type, final ServerLevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getBlockState(pos.below()).is((TagKey) BlockTags.AXOLOTLS_SPAWNABLE_ON);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/axolotl/Axolotl$AxolotlMoveControl.class */
    private static class AxolotlMoveControl<T extends Axolotl> extends SmoothSwimmingMoveControl<T> {
        public AxolotlMoveControl(final T axolotl) {
            super(axolotl, 85, 10, 0.1f, 0.5f, false);
        }

        @Override // net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl, net.minecraft.world.entity.ai.control.MoveControl
        public void tick() {
            if (!((Axolotl) this.mob).isPlayingDead()) {
                super.tick();
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/axolotl/Axolotl$AxolotlLookControl.class */
    private class AxolotlLookControl extends SmoothSwimmingLookControl {
        final /* synthetic */ Axolotl this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public AxolotlLookControl(final Axolotl this$0, final Axolotl axolotl, final int maxYRotFromCenter) {
            super(axolotl, maxYRotFromCenter);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl, net.minecraft.world.entity.ai.control.StandardLookControl, net.minecraft.world.entity.ai.control.LookControl
        public void tick() {
            if (!this.this$0.isPlayingDead()) {
                super.tick();
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/axolotl/Axolotl$AxolotlGroupData.class */
    public static class AxolotlGroupData extends AgeableMob.AgeableMobGroupData {
        public final Variant[] types;

        public AxolotlGroupData(final Variant... types) {
            super(false);
            this.types = types;
        }

        public Variant getVariant(final RandomSource random) {
            return this.types[random.nextInt(this.types.length)];
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }
}
