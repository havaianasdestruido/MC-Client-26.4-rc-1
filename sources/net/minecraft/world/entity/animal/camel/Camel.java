package net.minecraft.world.entity.animal.camel;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.StandardLookControl;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/camel/Camel.class */
public class Camel extends AbstractHorse {
    public static final float BABY_SCALE = 0.6f;
    public static final int DASH_COOLDOWN_TICKS = 55;
    public static final int MAX_HEAD_Y_ROT = 30;
    private static final float RUNNING_SPEED_BONUS = 0.1f;
    private static final float DASH_VERTICAL_MOMENTUM = 1.4285f;
    private static final float DASH_HORIZONTAL_MOMENTUM = 22.2222f;
    private static final int DASH_MINIMUM_DURATION_TICKS = 5;
    private static final int SITDOWN_DURATION_TICKS = 40;
    private static final int STANDUP_DURATION_TICKS = 52;
    private static final int IDLE_MINIMAL_DURATION_TICKS = 80;
    private static final long DEFAULT_LAST_POSE_CHANGE_TICK = 0;
    public final AnimationState sitAnimationState;
    public final AnimationState sitPoseAnimationState;
    public final AnimationState sitUpAnimationState;
    public final AnimationState idleAnimationState;
    public final AnimationState dashAnimationState;
    private int dashCooldown;
    private int idleAnimationTimeout;
    private static final Brain.Provider<Camel> BRAIN_PROVIDER = Brain.provider(List.of(SensorType.NEAREST_LIVING_ENTITIES, SensorType.HURT_BY, SensorType.FOOD_TEMPTATIONS, SensorType.NEAREST_ADULT), camel -> {
        return CamelAi.getActivities();
    });
    public static final EntityDataAccessor<Boolean> DASH = SynchedEntityData.defineId(Camel.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Long> LAST_POSE_CHANGE_TICK = SynchedEntityData.defineId(Camel.class, EntityDataSerializers.LONG);
    private static final EntityDimensions BABY_STANDING_DIMENSIONS = EntityDimensions.scalable(0.95f, 1.4f).withEyeHeight(1.38f);
    private static final EntityDimensions BABY_SITTING_DIMENSIONS = EntityDimensions.scalable(0.95f, 0.425f).withEyeHeight(0.41f);
    private static final float SITTING_HEIGHT_DIFFERENCE = 1.43f;
    private static final EntityDimensions ADULT_SITTING_DIMENSIONS = EntityDimensions.scalable(EntityTypes.CAMEL.getWidth(), EntityTypes.CAMEL.getHeight() - SITTING_HEIGHT_DIFFERENCE).withEyeHeight(0.845f);

    public Camel(final EntityType<? extends Camel> type, final Level level) {
        super(type, level);
        this.sitAnimationState = new AnimationState();
        this.sitPoseAnimationState = new AnimationState();
        this.sitUpAnimationState = new AnimationState();
        this.idleAnimationState = new AnimationState();
        this.dashAnimationState = new AnimationState();
        this.dashCooldown = 0;
        this.idleAnimationTimeout = 0;
        this.moveControl = new CamelMoveControl(this);
        this.lookControl = new CamelLookControl(this);
        GroundPathNavigation navigation = (GroundPathNavigation) getNavigation();
        navigation.setCanFloat(true);
        navigation.setCanWalkOverFences(true);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putLong("LastPoseTick", ((Long) this.entityData.get(LAST_POSE_CHANGE_TICK)).longValue());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        long poseTick = input.getLongOr("LastPoseTick", 0L);
        if (poseTick < 0) {
            setPose(Pose.SITTING);
        }
        resetLastPoseChangeTick(poseTick);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createBaseHorseAttributes().add(Attributes.MAX_HEALTH, 32.0d).add(Attributes.MOVEMENT_SPEED, 0.09000000357627869d).add(Attributes.JUMP_STRENGTH, 0.41999998688697815d).add(Attributes.STEP_HEIGHT, 1.5d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DASH, false);
        entityData.define(LAST_POSE_CHANGE_TICK, 0L);
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        CamelAi.initMemories(this, level.getRandom());
        resetLastPoseChangeTickToFullStand(level.getLevel().getGameTime());
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    public static boolean checkCamelSpawnRules(final EntityType<Camel> type, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getBlockState(pos.below()).is((TagKey) BlockTags.CAMELS_SPAWNABLE_ON) && isBrightEnoughToSpawn(level, pos);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected Brain<Camel> makeBrain(final Brain.Packed packedBrain) {
        return BRAIN_PROVIDER.makeBrain(this, packedBrain);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public Brain<Camel> getBrain() {
        return super.getBrain();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.Mob
    public void registerGoals() {
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return pose == Pose.SITTING ? isBaby() ? BABY_SITTING_DIMENSIONS : ADULT_SITTING_DIMENSIONS : isBaby() ? BABY_STANDING_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("camelBrain");
        Brain<Camel> brain = getBrain();
        brain.tick(level, this);
        profiler.pop();
        profiler.push("camelActivityUpdate");
        CamelAi.updateActivity(this);
        profiler.pop();
        super.customServerAiStep(level);
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (isDashing() && this.dashCooldown < 50 && (onGround() || isInLiquid() || isPassenger())) {
            setDashing(false);
        }
        if (this.dashCooldown > 0) {
            this.dashCooldown--;
            if (this.dashCooldown == 0) {
                playSound(getDashReadySound());
            }
        }
        if (level().isClientSide()) {
            setupAnimationStates();
        }
        if (refuseToMove()) {
            clampHeadRotationToBody();
        }
        if (isCamelSitting() && isInWater()) {
            standUpInstantly();
        }
    }

    private void setupAnimationStates() {
        if (this.idleAnimationTimeout <= 0) {
            this.idleAnimationTimeout = this.random.nextInt(40) + 80;
            this.idleAnimationState.start(this.tickCount);
        } else {
            this.idleAnimationTimeout--;
        }
        if (isCamelVisuallySitting()) {
            this.sitUpAnimationState.stop();
            this.dashAnimationState.stop();
            if (isVisuallySittingDown()) {
                this.sitAnimationState.startIfStopped(this.tickCount);
                this.sitPoseAnimationState.stop();
                return;
            }
            this.sitAnimationState.stop();
            this.sitPoseAnimationState.startIfStopped(this.tickCount);
            return;
        }
        this.sitAnimationState.stop();
        this.sitPoseAnimationState.stop();
        this.dashAnimationState.animateWhen(isDashing(), this.tickCount);
        this.sitUpAnimationState.animateWhen(isInPoseTransition() && getPoseTime() >= 0, this.tickCount);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected void updateWalkAnimation(final float distance) {
        float targetSpeed;
        if (getPose() == Pose.STANDING && !this.dashAnimationState.isStarted()) {
            targetSpeed = Math.min(distance * 6.0f, 1.0f);
        } else {
            targetSpeed = 0.0f;
        }
        this.walkAnimation.update(targetSpeed, 0.2f, isBaby() ? 3.0f : 1.0f);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void travel(Vec3 input) {
        if (refuseToMove() && onGround()) {
            setDeltaMovement(getDeltaMovement().multiply(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
            input = input.multiply(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
        super.travel(input);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.LivingEntity
    public void tickRidden(final Player controller, final Vec3 riddenInput) {
        super.tickRidden(controller, riddenInput);
        if (controller.zza > 0.0f && isCamelSitting() && !isInPoseTransition()) {
            standUp();
        }
    }

    public boolean refuseToMove() {
        return isCamelSitting() || isInPoseTransition();
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.LivingEntity
    protected float getRiddenSpeed(final Player controller) {
        float movementBonus = (controller.isSprinting() && getJumpCooldown() == 0) ? 0.1f : 0.0f;
        return ((float) getAttributeValue(Attributes.MOVEMENT_SPEED)) + movementBonus;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    public Vec2 getRiddenRotation(final LivingEntity controller) {
        if (refuseToMove()) {
            return new Vec2(getXRot(), getYRot());
        }
        return super.getRiddenRotation(controller);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.LivingEntity
    public Vec3 getRiddenInput(final Player controller, final Vec3 selfInput) {
        if (refuseToMove()) {
            return Vec3.ZERO;
        }
        return super.getRiddenInput(controller, selfInput);
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.PlayerRideableJumping
    public boolean canJump() {
        return !refuseToMove() && super.canJump();
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.PlayerRideableJumping
    public void onPlayerJump(final int jumpAmount) {
        if (!isSaddled() || this.dashCooldown > 0 || !onGround()) {
            return;
        }
        super.onPlayerJump(jumpAmount);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean canSprint() {
        return true;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    protected void executeRidersJump(final float amount, final Vec3 input) {
        double jumpMomentum = getJumpPower();
        addDeltaMovement(getLookAngle().multiply(1.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d).normalize().scale(DASH_HORIZONTAL_MOMENTUM * amount * getAttributeValue(Attributes.MOVEMENT_SPEED) * getBlockSpeedFactor()).add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, DASH_VERTICAL_MOMENTUM * amount * jumpMomentum, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
        this.dashCooldown = 55;
        setDashing(true);
        this.needsSync = true;
    }

    public boolean isDashing() {
        return ((Boolean) this.entityData.get(DASH)).booleanValue();
    }

    public void setDashing(final boolean isDashing) {
        this.entityData.set(DASH, Boolean.valueOf(isDashing));
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.PlayerRideableJumping
    public void handleStartJump(final int jumpScale) {
        makeSound(getDashingSound());
        gameEvent(GameEvent.ENTITY_ACTION);
        setDashing(true);
    }

    protected SoundEvent getDashingSound() {
        return SoundEvents.CAMEL_DASH;
    }

    protected SoundEvent getDashReadySound() {
        return SoundEvents.CAMEL_DASH_READY;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.PlayerRideableJumping
    public void handleStopJump() {
    }

    @Override // net.minecraft.world.entity.PlayerRideableJumping
    public int getJumpCooldown() {
        return this.dashCooldown;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return SoundEvents.CAMEL_AMBIENT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.CAMEL_DEATH;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.CAMEL_HURT;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
        if (blockState.is((TagKey) BlockTags.CAMEL_SAND_STEP_SOUND_BLOCKS)) {
            playSound(SoundEvents.CAMEL_STEP_SAND);
        } else {
            playSound(SoundEvents.CAMEL_STEP);
        }
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal
    public boolean isFood(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.CAMEL_FOOD);
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (player.isSecondaryUseActive() && !isBaby()) {
            openCustomInventoryScreen(player);
            return InteractionResult.SUCCESS;
        }
        InteractionResult interactionResult = itemStack.interactLivingEntity(player, this, hand);
        if (interactionResult.consumesAction()) {
            return interactionResult;
        }
        if (isFood(itemStack)) {
            return fedFood(player, itemStack);
        }
        if (getPassengers().size() < 2 && !isBaby()) {
            doPlayerRide(player);
            return InteractionResult.CONSUME;
        } else if (isBaby() && player.isHolding(Items.GOLDEN_DANDELION)) {
            return super.mobInteract(player, hand);
        } else {
            return InteractionResult.FAIL;
        }
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.Leashable
    public void onElasticLeashPull() {
        super.onElasticLeashPull();
        if (isCamelSitting() && !isInPoseTransition() && canCamelChangePose()) {
            standUp();
        }
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.Leashable
    public Vec3[] getQuadLeashOffsets() {
        return Leashable.createQuadLeashOffsets(this, 0.02d, 0.48d, 0.25d, 0.82d);
    }

    public boolean canCamelChangePose() {
        return wouldNotSuffocateAtTargetPose(isCamelSitting() ? Pose.STANDING : Pose.SITTING);
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    protected boolean handleEating(final Player player, final ItemStack itemStack) {
        SoundEvent eatingSound;
        if (!isFood(itemStack)) {
            return false;
        }
        boolean canHealNaturally = canHealNaturally();
        if (canHealNaturally) {
            healNaturally(2.0f);
        }
        boolean couldSetInLove = isTamed() && getAge() == 0 && canFallInLove();
        if (couldSetInLove) {
            setInLove(player);
        }
        boolean couldAgeUp = canAgeUp();
        if (couldAgeUp) {
            level().addParticle(ParticleTypes.HAPPY_VILLAGER, getRandomX(1.0d), getRandomY() + 0.5d, getRandomZ(1.0d), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            if (!level().isClientSide()) {
                ageUp(10);
            }
        }
        if (canHealNaturally || couldSetInLove || couldAgeUp) {
            if (!isSilent() && (eatingSound = getEatingSound()) != null) {
                playSound(eatingSound, 1.0f, 1.0f + ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f));
            }
            gameEvent(GameEvent.EAT);
            return true;
        }
        return false;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    protected boolean canPerformRearing() {
        return false;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal
    public boolean canMate(final Animal partner) {
        if (partner != this && (partner instanceof Camel)) {
            Camel camel = (Camel) partner;
            if (canParent() && camel.canParent()) {
                return true;
            }
        }
        return false;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.AgeableMob
    public Camel getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return EntityTypes.CAMEL.create(level, EntitySpawnReason.BREEDING);
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    protected SoundEvent getEatingSound() {
        return SoundEvents.CAMEL_EAT;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.LivingEntity
    public void actuallyHurt(final ServerLevel level, final DamageSource source, final float dmg) {
        standUpInstantly();
        super.actuallyHurt(level, source, dmg);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.Entity
    public Vec3 getPassengerAttachmentPoint(final Entity passenger, final EntityDimensions dimensions, final float scale) {
        int index = Math.max(getPassengers().indexOf(passenger), 0);
        boolean driver = index == 0;
        float offset = 0.5f;
        float height = (float) (isRemoved() ? 0.009999999776482582d : getBodyAnchorAnimationYOffset(driver, 0.0f, dimensions, scale));
        if (getPassengers().size() > 1) {
            if (!driver) {
                offset = -0.7f;
            }
            if (passenger instanceof Animal) {
                offset += 0.2f;
            }
        }
        return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, height, offset * scale).yRot((-getYRot()) * 0.017453292f);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public float getAgeScale() {
        return isBaby() ? 0.6f : 1.0f;
    }

    private double getBodyAnchorAnimationYOffset(final boolean isFront, final float partialTicks, final EntityDimensions dimensions, final float scale) {
        int halfPoint;
        float flexPointOffset;
        double lerp;
        double ageSitYOffset = isBaby() ? 0.09375d : 0.375d;
        double baseSitOffset = dimensions.height() - ageSitYOffset;
        float sittingHeightDifference = scale * SITTING_HEIGHT_DIFFERENCE;
        float verticalDrop = sittingHeightDifference - (scale * 0.2f);
        float bottomPoint = sittingHeightDifference - verticalDrop;
        boolean isInTransition = isInPoseTransition();
        boolean isSitting = isCamelSitting();
        if (isInTransition) {
            int animationDuration = isSitting ? 40 : 52;
            if (isSitting) {
                halfPoint = 28;
                flexPointOffset = isFront ? 0.5f : 0.1f;
            } else {
                halfPoint = isFront ? 24 : 32;
                flexPointOffset = isFront ? 0.6f : 0.35f;
            }
            float poseTime = Math.clamp(((float) getPoseTime()) + partialTicks, 0.0f, animationDuration);
            boolean isFirstPart = poseTime < ((float) halfPoint);
            float part = isFirstPart ? poseTime / halfPoint : (poseTime - halfPoint) / (animationDuration - halfPoint);
            float flexPoint = sittingHeightDifference - (flexPointOffset * verticalDrop);
            if (isSitting) {
                lerp = Mth.lerp(part, isFirstPart ? sittingHeightDifference : flexPoint, isFirstPart ? flexPoint : bottomPoint);
            } else {
                lerp = Mth.lerp(part, isFirstPart ? bottomPoint - sittingHeightDifference : bottomPoint - flexPoint, isFirstPart ? bottomPoint - flexPoint : 0.0f);
            }
            baseSitOffset += lerp;
        }
        if (isSitting && !isInTransition) {
            baseSitOffset += bottomPoint;
        }
        return baseSitOffset;
    }

    @Override // net.minecraft.world.entity.Leashable
    public Vec3 getLeashOffset(final float partialTicks) {
        EntityDimensions dimensions = getDimensions(getPose());
        float scale = getAgeScale();
        return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, getBodyAnchorAnimationYOffset(true, partialTicks, dimensions, scale) - (0.2f * scale), dimensions.width() * 0.56f);
    }

    @Override // net.minecraft.world.entity.Mob
    public int getMaxHeadYRot() {
        return 30;
    }

    @Override // net.minecraft.world.entity.Entity
    protected boolean canAddPassenger(final Entity passenger) {
        return getPassengers().size() <= 2;
    }

    public boolean isCamelSitting() {
        return ((Long) this.entityData.get(LAST_POSE_CHANGE_TICK)).longValue() < 0;
    }

    public boolean isCamelVisuallySitting() {
        return ((getPoseTime() > 0L ? 1 : (getPoseTime() == 0L ? 0 : -1)) < 0) != isCamelSitting();
    }

    public boolean isInPoseTransition() {
        long poseTime = getPoseTime();
        return poseTime < ((long) (isCamelSitting() ? 40 : 52));
    }

    private boolean isVisuallySittingDown() {
        return isCamelSitting() && getPoseTime() < 40 && getPoseTime() >= 0;
    }

    public void sitDown() {
        if (isCamelSitting()) {
            return;
        }
        makeSound(getSitDownSound());
        setPose(Pose.SITTING);
        gameEvent(GameEvent.ENTITY_ACTION);
        resetLastPoseChangeTick(-level().getGameTime());
    }

    public void standUp() {
        if (!isCamelSitting()) {
            return;
        }
        makeSound(getStandUpSound());
        setPose(Pose.STANDING);
        gameEvent(GameEvent.ENTITY_ACTION);
        resetLastPoseChangeTick(level().getGameTime());
    }

    protected SoundEvent getStandUpSound() {
        return SoundEvents.CAMEL_STAND;
    }

    protected SoundEvent getSitDownSound() {
        return SoundEvents.CAMEL_SIT;
    }

    public void standUpInstantly() {
        setPose(Pose.STANDING);
        gameEvent(GameEvent.ENTITY_ACTION);
        resetLastPoseChangeTickToFullStand(level().getGameTime());
    }

    @VisibleForTesting
    public void resetLastPoseChangeTick(final long syncedPoseTickTime) {
        this.entityData.set(LAST_POSE_CHANGE_TICK, Long.valueOf(syncedPoseTickTime));
    }

    private void resetLastPoseChangeTickToFullStand(final long currentTime) {
        resetLastPoseChangeTick(Math.max(0L, (currentTime - 52) - 1));
    }

    public long getPoseTime() {
        return level().getGameTime() - Math.abs(((Long) this.entityData.get(LAST_POSE_CHANGE_TICK)).longValue());
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.Saddleable
    public Holder<SoundEvent> getSaddleEquipSound() {
        return SoundEvents.CAMEL_SADDLE;
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        if (!this.firstTick && DASH.equals(accessor)) {
            this.dashCooldown = this.dashCooldown == 0 ? 55 : this.dashCooldown;
        }
        super.onSyncedDataUpdated(accessor);
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    public boolean isTamed() {
        return true;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.HasCustomInventoryScreen
    public void openCustomInventoryScreen(final Player player) {
        if (!level().isClientSide()) {
            player.openHorseInventory(this, this.inventory);
        }
    }

    @Override // net.minecraft.world.entity.Mob
    protected BodyRotationControl createBodyControl() {
        return new CamelBodyRotationControl(this, this);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/camel/Camel$CamelBodyRotationControl.class */
    private class CamelBodyRotationControl extends BodyRotationControl {
        final /* synthetic */ Camel this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public CamelBodyRotationControl(final Camel this$0, final Camel camel) {
            super(camel);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.control.BodyRotationControl
        public void clientTick() {
            if (!this.this$0.refuseToMove()) {
                super.clientTick();
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/camel/Camel$CamelLookControl.class */
    private class CamelLookControl extends StandardLookControl {
        final /* synthetic */ Camel this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private CamelLookControl(final Camel this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.control.StandardLookControl, net.minecraft.world.entity.ai.control.LookControl
        public void tick() {
            if (!this.this$0.hasControllingPassenger()) {
                super.tick();
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/camel/Camel$CamelMoveControl.class */
    private static class CamelMoveControl<T extends Camel> extends MoveControl<T> {
        public CamelMoveControl(final T camel) {
            super(camel);
        }

        @Override // net.minecraft.world.entity.ai.control.MoveControl
        public void tick() {
            if (this.operation == MoveControl.Operation.MOVE_TO && !((Camel) this.mob).isLeashed() && ((Camel) this.mob).isCamelSitting() && !((Camel) this.mob).isInPoseTransition() && ((Camel) this.mob).canCamelChangePose()) {
                ((Camel) this.mob).standUp();
            }
            super.tick();
        }
    }
}
