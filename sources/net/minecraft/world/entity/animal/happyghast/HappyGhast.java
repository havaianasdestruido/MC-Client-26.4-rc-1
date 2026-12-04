package net.minecraft.world.entity.animal.happyghast;

import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.StandardLookControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/happyghast/HappyGhast.class */
public class HappyGhast extends Animal {
    public static final float BABY_SCALE = 0.2375f;
    public static final int WANDER_GROUND_DISTANCE = 16;
    public static final int SMALL_RESTRICTION_RADIUS = 32;
    public static final int LARGE_RESTRICTION_RADIUS = 64;
    public static final int RESTRICTION_RADIUS_BUFFER = 16;
    public static final int FAST_HEALING_TICKS = 20;
    public static final int SLOW_HEALING_TICKS = 600;
    public static final int MAX_PASSANGERS = 4;
    private static final int STILL_TIMEOUT_ON_LOAD_GRACE_PERIOD = 60;
    private static final int MAX_STILL_TIMEOUT = 10;
    public static final float SPEED_MULTIPLIER_WHEN_PANICKING = 2.0f;
    private int leashHolderTime;
    private int serverStillTimeout;
    private static final float MAX_SCALE = 1.0f;
    private static final Brain.Provider<HappyGhast> BRAIN_PROVIDER = Brain.provider(List.of(SensorType.NEAREST_LIVING_ENTITIES, SensorType.HURT_BY, SensorType.FOOD_TEMPTATIONS, SensorType.NEAREST_ADULT_ANY_TYPE, SensorType.NEAREST_PLAYERS), happyGhast -> {
        return HappyGhastAi.getActivities();
    });
    private static final EntityDataAccessor<Boolean> IS_LEASH_HOLDER = SynchedEntityData.defineId(HappyGhast.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> STAYS_STILL = SynchedEntityData.defineId(HappyGhast.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDimensions BABY_DIMENSIONS = EntityTypes.HAPPY_GHAST.getDimensions().scale(0.2375f).withEyeHeight(0.46875f);

    public HappyGhast(final EntityType<? extends HappyGhast> type, final Level level) {
        super(type, level);
        this.leashHolderTime = 0;
        this.moveControl = new Ghast.GhastMoveControl(this, true, this::isOnStillTimeout);
        this.lookControl = new HappyGhastLookControl(this);
    }

    private void setServerStillTimeout(final int serverStillTimeout) {
        if (this.serverStillTimeout <= 0 && serverStillTimeout > 0) {
            Level level = level();
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                syncPacketPositionCodec(getX(), getY(), getZ());
                serverLevel.getChunkSource().chunkMap.sendToTrackingPlayers(this, ClientboundEntityPositionSyncPacket.of(this));
            }
        }
        this.serverStillTimeout = serverStillTimeout;
        syncStayStillFlag();
    }

    private PathNavigation createBabyNavigation(final Level level) {
        return new BabyFlyingPathNavigation(this, level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.goalSelector.addGoal(3, new HappyGhastFloatGoal(this));
        this.goalSelector.addGoal(4, new TemptGoal.ForNonPathfinders(this, 1.0d, itemStack -> {
            return (isWearingBodyArmor() || isBaby()) ? itemStack.is((TagKey) ItemTags.HAPPY_GHAST_FOOD) : itemStack.is((TagKey) ItemTags.HAPPY_GHAST_TEMPT_ITEMS);
        }, false, 7.0d));
        this.goalSelector.addGoal(5, new Ghast.RandomFloatAroundGoal(this, 16));
    }

    private void adultGhastSetup() {
        this.moveControl = new Ghast.GhastMoveControl(this, true, this::isOnStillTimeout);
        this.lookControl = new HappyGhastLookControl(this);
        this.navigation = createNavigation(level());
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            removeAllGoals(goal -> {
                return true;
            });
            registerGoals();
            getBrain().stopAll(serverLevel, this);
            this.brain.clearMemories();
        }
    }

    private void babyGhastSetup() {
        this.moveControl = new FlyingMoveControl(this, 180, true);
        this.lookControl = new StandardLookControl(this);
        this.navigation = createBabyNavigation(level());
        setServerStillTimeout(0);
        removeAllGoals(goal -> {
            return true;
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob
    public void ageBoundaryReached() {
        if (isBaby()) {
            babyGhastSetup();
        } else {
            adultGhastSetup();
        }
        super.ageBoundaryReached();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 20.0d).add(Attributes.TEMPT_RANGE, 16.0d).add(Attributes.FLYING_SPEED, 0.05d).add(Attributes.MOVEMENT_SPEED, 0.05d).add(Attributes.FOLLOW_RANGE, 16.0d).add(Attributes.CAMERA_DISTANCE, 8.0d);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected float sanitizeScale(final float scale) {
        return Math.min(scale, 1.0f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void checkFallDamage(final boolean onGround, final BlockState onState, final BlockPos pos) {
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean onClimbable() {
        return false;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void travel(final Vec3 input) {
        float speed = (((float) getAttributeValue(Attributes.FLYING_SPEED)) * 5.0f) / 3.0f;
        travelFlying(input, speed, speed);
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.PathfinderMob
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        if (!level.isEmptyBlock(pos)) {
            return 0.0f;
        }
        if (level.isEmptyBlock(pos.below()) && !level.isEmptyBlock(pos.below(2))) {
            return 10.0f;
        }
        return 5.0f;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean canBreatheUnderwater() {
        if (isBaby()) {
            return true;
        }
        return super.canBreatheUnderwater();
    }

    @Override // net.minecraft.world.entity.PathfinderMob
    protected boolean shouldStayCloseToLeashHolder() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public float getVoicePitch() {
        return 1.0f;
    }

    @Override // net.minecraft.world.entity.Entity
    public SoundSource getSoundSource() {
        return SoundSource.NEUTRAL;
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob
    public int getAmbientSoundInterval() {
        int interval = super.getAmbientSoundInterval();
        if (isVehicle()) {
            return interval * 6;
        }
        return interval;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return isBaby() ? SoundEvents.GHASTLING_AMBIENT : SoundEvents.HAPPY_GHAST_AMBIENT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return isBaby() ? SoundEvents.GHASTLING_HURT : SoundEvents.HAPPY_GHAST_HURT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return isBaby() ? SoundEvents.GHASTLING_DEATH : SoundEvents.HAPPY_GHAST_DEATH;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public float getSoundVolume() {
        return isBaby() ? 1.0f : 4.0f;
    }

    @Override // net.minecraft.world.entity.Mob
    public int getMaxSpawnClusterSize() {
        return 1;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return EntityTypes.HAPPY_GHAST.create(level, EntitySpawnReason.BREEDING);
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean canFallInLove() {
        return false;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public float getAgeScale() {
        return isBaby() ? 0.2375f : 1.0f;
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean isFood(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.HAPPY_GHAST_FOOD);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean canUseSlot(final EquipmentSlot slot) {
        if (slot == EquipmentSlot.BODY) {
            return isAlive() && !isBaby();
        }
        return super.canUseSlot(slot);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean canDispenserEquipIntoSlot(final EquipmentSlot slot) {
        return slot == EquipmentSlot.BODY;
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        if (isBaby()) {
            return super.mobInteract(player, hand);
        }
        ItemStack itemStack = player.getItemInHand(hand);
        if (!itemStack.isEmpty()) {
            InteractionResult interactionResult = itemStack.interactLivingEntity(player, this, hand);
            if (interactionResult.consumesAction()) {
                return interactionResult;
            }
        }
        if (isWearingBodyArmor() && !player.isSecondaryUseActive()) {
            doPlayerRide(player);
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    private void doPlayerRide(final Player player) {
        if (!level().isClientSide()) {
            player.startRiding(this);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void addPassenger(final Entity passenger) {
        if (!isVehicle()) {
            playSound(SoundEvents.HARNESS_GOGGLES_DOWN);
        }
        super.addPassenger(passenger);
        if (!level().isClientSide()) {
            if (!scanPlayerAboveGhast()) {
                setServerStillTimeout(0);
            } else if (this.serverStillTimeout > 10) {
                setServerStillTimeout(10);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void removePassenger(final Entity passenger) {
        super.removePassenger(passenger);
        if (!level().isClientSide()) {
            setServerStillTimeout(10);
        }
        if (!isVehicle()) {
            clearHome();
            playSound(SoundEvents.HARNESS_GOGGLES_UP);
        }
    }

    @Override // net.minecraft.world.entity.Entity
    protected boolean canAddPassenger(final Entity passenger) {
        return getPassengers().size() < 4;
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Entity
    public LivingEntity getControllingPassenger() {
        Entity firstPassenger = getFirstPassenger();
        if (isWearingBodyArmor() && !isOnStillTimeout() && (firstPassenger instanceof Player)) {
            Player player = (Player) firstPassenger;
            return player;
        }
        return super.getControllingPassenger();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected Vec3 getRiddenInput(final Player controller, final Vec3 selfInput) {
        float strafe = controller.xxa;
        float forward = 0.0f;
        float up = 0.0f;
        if (controller.zza != 0.0f) {
            float forwardLook = Mth.cos(controller.getXRot() * 0.017453292f);
            float upLook = -Mth.sin(controller.getXRot() * 0.017453292f);
            if (controller.zza < 0.0f) {
                forwardLook *= -0.5f;
                upLook *= -0.5f;
            }
            up = upLook;
            forward = forwardLook;
        }
        if (controller.isJumping()) {
            up += 0.5f;
        }
        return new Vec3(strafe, up, forward).scale(3.9000000953674316d * getAttributeValue(Attributes.FLYING_SPEED));
    }

    protected Vec2 getRiddenRotation(final LivingEntity controller) {
        return new Vec2(controller.getXRot() * 0.5f, controller.getYRot());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void tickRidden(final Player controller, final Vec3 riddenInput) {
        super.tickRidden(controller, riddenInput);
        Vec2 rotation = getRiddenRotation(controller);
        float yRot = getYRot();
        float diff = Mth.wrapDegrees(rotation.y - yRot);
        float yRot2 = yRot + (diff * 0.08f);
        setRot(yRot2, rotation.x);
        this.yHeadRot = yRot2;
        this.yBodyRot = yRot2;
        this.yRotO = yRot2;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected Brain<HappyGhast> makeBrain(final Brain.Packed packedBrain) {
        return BRAIN_PROVIDER.makeBrain(this, packedBrain);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public Brain<HappyGhast> getBrain() {
        return super.getBrain();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        if (isBaby()) {
            ProfilerFiller profiler = Profiler.get();
            profiler.push("happyGhastBrain");
            getBrain().tick(level, this);
            profiler.pop();
            profiler.push("happyGhastActivityUpdate");
            HappyGhastAi.updateActivity(this);
            profiler.pop();
        }
        checkRestriction();
        super.customServerAiStep(level);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            return;
        }
        if (this.leashHolderTime > 0) {
            this.leashHolderTime--;
        }
        setLeashHolder(this.leashHolderTime > 0);
        if (this.serverStillTimeout > 0) {
            if (this.tickCount > 60) {
                this.serverStillTimeout--;
            }
            setServerStillTimeout(this.serverStillTimeout);
        }
        if (scanPlayerAboveGhast()) {
            setServerStillTimeout(10);
        }
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        if (!level().isClientSide()) {
            setRequiresPrecisePosition(isOnStillTimeout());
        }
        super.aiStep();
        continuousHeal();
    }

    private int getHappyGhastRestrictionRadius() {
        if (!isBaby() && getItemBySlot(EquipmentSlot.BODY).isEmpty()) {
            return 64;
        }
        return 32;
    }

    private void checkRestriction() {
        if (isLeashed() || isVehicle()) {
            return;
        }
        int radius = getHappyGhastRestrictionRadius();
        if (hasHome() && getHomePosition().closerThan(blockPosition(), radius + 16) && radius == getHomeRadius()) {
            return;
        }
        setHomeTo(blockPosition(), radius);
    }

    private void continuousHeal() {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            if (!isAlive() || this.deathTime != 0 || getMaxHealth() == getHealth()) {
                return;
            }
            boolean isFastHealing = isInClouds() || level2.precipitationAt(blockPosition()) != Biome.Precipitation.NONE;
            if (this.tickCount % (isFastHealing ? 20 : 600) == 0) {
                healNaturally(1.0f);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(IS_LEASH_HOLDER, false);
        entityData.define(STAYS_STILL, false);
    }

    private void setLeashHolder(final boolean isLeashHolder) {
        this.entityData.set(IS_LEASH_HOLDER, Boolean.valueOf(isLeashHolder));
    }

    public boolean isLeashHolder() {
        return ((Boolean) this.entityData.get(IS_LEASH_HOLDER)).booleanValue();
    }

    private void syncStayStillFlag() {
        this.entityData.set(STAYS_STILL, Boolean.valueOf(this.serverStillTimeout > 0));
    }

    public boolean staysStill() {
        return ((Boolean) this.entityData.get(STAYS_STILL)).booleanValue();
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean supportQuadLeashAsHolder() {
        return true;
    }

    @Override // net.minecraft.world.entity.Entity
    public Vec3[] getQuadLeashHolderOffsets() {
        return Leashable.createQuadLeashOffsets(this, -0.03125d, 0.4375d, 0.46875d, 0.03125d);
    }

    @Override // net.minecraft.world.entity.Leashable
    public Vec3 getLeashOffset() {
        return Vec3.ZERO;
    }

    @Override // net.minecraft.world.entity.Leashable
    public double leashElasticDistance() {
        return 10.0d;
    }

    @Override // net.minecraft.world.entity.Leashable
    public double leashSnapDistance() {
        return 16.0d;
    }

    @Override // net.minecraft.world.entity.Leashable
    public void onElasticLeashPull() {
        super.onElasticLeashPull();
        getMoveControl().setWait();
    }

    @Override // net.minecraft.world.entity.Entity
    public void notifyLeashHolder(final Leashable entity) {
        if (entity.supportQuadLeash()) {
            this.leashHolderTime = 5;
        }
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("still_timeout", this.serverStillTimeout);
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput tag) {
        super.readAdditionalSaveData(tag);
        setServerStillTimeout(tag.getIntOr("still_timeout", 0));
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/happyghast/HappyGhast$BabyFlyingPathNavigation.class */
    public static class BabyFlyingPathNavigation extends FlyingPathNavigation {
        public BabyFlyingPathNavigation(final HappyGhast mob, final Level level) {
            super(mob, level);
            setCanOpenDoors(false);
            setCanFloat(true);
            setRequiredPathLength(48.0f);
        }

        @Override // net.minecraft.world.entity.ai.navigation.FlyingPathNavigation, net.minecraft.world.entity.ai.navigation.PathNavigation
        protected boolean canMoveDirectly(final Vec3 startPos, final Vec3 stopPos) {
            return isClearForMovementBetween(this.mob, startPos, stopPos, false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/happyghast/HappyGhast$HappyGhastFloatGoal.class */
    public class HappyGhastFloatGoal extends FloatGoal {
        final /* synthetic */ HappyGhast this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public HappyGhastFloatGoal(final HappyGhast this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.FloatGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return !this.this$0.isOnStillTimeout() && super.canUse();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/happyghast/HappyGhast$HappyGhastLookControl.class */
    public class HappyGhastLookControl extends StandardLookControl {
        final /* synthetic */ HappyGhast this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private HappyGhastLookControl(final HappyGhast this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.control.StandardLookControl, net.minecraft.world.entity.ai.control.LookControl
        public void tick() {
            if (this.this$0.isOnStillTimeout()) {
                float closeAngle = Mth.wrapDegrees90(this.this$0.getYRot());
                this.this$0.setYRot(this.this$0.getYRot() - closeAngle);
                this.this$0.setYHeadRot(this.this$0.getYRot());
            } else if (this.lookAtCooldown > 0) {
                this.lookAtCooldown--;
                double xdd = this.wantedX - this.this$0.getX();
                double zdd = this.wantedZ - this.this$0.getZ();
                this.this$0.setYRot((-((float) Mth.atan2(xdd, zdd))) * 57.295776f);
                this.this$0.yBodyRot = this.this$0.getYRot();
                this.this$0.yHeadRot = this.this$0.yBodyRot;
            } else {
                Ghast.faceMovementDirection(this.mob);
            }
        }
    }

    public boolean isOnStillTimeout() {
        return staysStill() || this.serverStillTimeout > 0;
    }

    private boolean scanPlayerAboveGhast() {
        AABB happyGhastBb = getBoundingBox();
        AABB ghastDetectionBox = new AABB(happyGhastBb.minX - 1.0d, happyGhastBb.maxY - 9.999999747378752E-6d, happyGhastBb.minZ - 1.0d, happyGhastBb.maxX + 1.0d, happyGhastBb.maxY + (happyGhastBb.getYsize() / 2.0d), happyGhastBb.maxZ + 1.0d);
        for (Player player : level().players()) {
            if (!player.isSpectator()) {
                Entity rootVehicle = player.getRootVehicle();
                if (!(rootVehicle instanceof HappyGhast) && ghastDetectionBox.contains(rootVehicle.position())) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override // net.minecraft.world.entity.Mob
    protected BodyRotationControl createBodyControl() {
        return new HappyGhastBodyRotationControl(this);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/happyghast/HappyGhast$HappyGhastBodyRotationControl.class */
    private class HappyGhastBodyRotationControl extends BodyRotationControl {
        final /* synthetic */ HappyGhast this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public HappyGhastBodyRotationControl(final HappyGhast this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.control.BodyRotationControl
        public void clientTick() {
            if (this.this$0.isVehicle()) {
                this.this$0.yHeadRot = this.this$0.getYRot();
                this.this$0.yBodyRot = this.this$0.yHeadRot;
            }
            super.clientTick();
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean canBeCollidedWith(final Entity other) {
        if (isBaby() || !isAlive()) {
            return false;
        }
        if (level().isClientSide() && (other instanceof Player) && other.position().y >= getBoundingBox().maxY) {
            return true;
        }
        if (isVehicle() && (other instanceof HappyGhast)) {
            return true;
        }
        return isOnStillTimeout();
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isFlyingVehicle() {
        return !isBaby();
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Entity
    public Vec3 getDismountLocationForPassenger(final LivingEntity passenger) {
        return new Vec3(getX(), getBoundingBox().maxY, getZ());
    }
}
