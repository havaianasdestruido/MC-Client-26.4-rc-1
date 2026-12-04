package net.minecraft.world.entity.monster;

import com.google.common.collect.UnmodifiableIterator;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ItemBasedSteering;
import net.minecraft.world.entity.ItemSteerable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/Strider.class */
public class Strider extends Animal implements ItemSteerable {
    private static final float SUFFOCATE_STEERING_MODIFIER = 0.35f;
    private static final float STEERING_MODIFIER = 0.55f;
    private final ItemBasedSteering steering;
    private TemptGoal temptGoal;
    private static final Identifier SUFFOCATING_MODIFIER_ID = Identifier.withDefaultNamespace("suffocating");
    private static final AttributeModifier SUFFOCATING_MODIFIER = new AttributeModifier(SUFFOCATING_MODIFIER_ID, -0.3400000035762787d, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    private static final EntityDataAccessor<Integer> DATA_BOOST_TIME = SynchedEntityData.defineId(Strider.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_SUFFOCATING = SynchedEntityData.defineId(Strider.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDimensions BABY_DIMENSIONS = EntityDimensions.scalable(0.45f, 0.85f).withEyeHeight(0.4375f).withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, 0.65625f, 0.0f));

    public Strider(final EntityType<? extends Strider> strider, final Level level) {
        super(strider, level);
        this.steering = new ItemBasedSteering(this.entityData, DATA_BOOST_TIME);
        this.blocksBuilding = true;
        setPathfindingMalus(PathType.WATER, -1.0f);
        setPathfindingMalus(PathType.LAVA, 0.0f);
        setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, 0.0f);
        setPathfindingMalus(PathType.FIRE, 0.0f);
    }

    public static boolean checkStriderSpawnRules(final EntityType<Strider> ignoredType, final LevelAccessor level, final EntitySpawnReason ignoredSpawnType, final BlockPos pos, final RandomSource ignoredRandom) {
        BlockPos.MutableBlockPos checkPos = pos.mutable();
        do {
            checkPos.move(Direction.UP);
        } while (level.getFluidState(checkPos).is((TagKey) FluidTags.LAVA));
        return level.getBlockState(checkPos).isAir();
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        if (DATA_BOOST_TIME.equals(accessor) && level().isClientSide()) {
            this.steering.onSynced();
        }
        super.onSyncedDataUpdated(accessor);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_BOOST_TIME, 0);
        entityData.define(DATA_SUFFOCATING, false);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        this.steering.save(output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.steering.load(input);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean canUseSlot(final EquipmentSlot slot) {
        if (slot == EquipmentSlot.SADDLE) {
            return isAlive() && !isBaby();
        }
        return super.canUseSlot(slot);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean canDispenserEquipIntoSlot(final EquipmentSlot slot) {
        return slot == EquipmentSlot.SADDLE || super.canDispenserEquipIntoSlot(slot);
    }

    @Override // net.minecraft.world.entity.Saddleable
    public Holder<SoundEvent> getSaddleEquipSound() {
        return SoundEvents.STRIDER_SADDLE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.65d));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0d));
        this.temptGoal = new TemptGoal(this, 1.4d, i -> {
            return i.is((TagKey) ItemTags.STRIDER_TEMPT_ITEMS);
        }, false);
        this.goalSelector.addGoal(3, this.temptGoal);
        this.goalSelector.addGoal(4, new StriderGoToLavaGoal(this, 1.0d));
        this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.0d));
        this.goalSelector.addGoal(7, new RandomStrollGoal(this, 1.0d, 60));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Strider.class, 8.0f));
    }

    public void setSuffocating(final boolean flag) {
        this.entityData.set(DATA_SUFFOCATING, Boolean.valueOf(flag));
        AttributeInstance attribute = getAttribute(Attributes.MOVEMENT_SPEED);
        if (attribute != null) {
            if (flag) {
                attribute.addOrUpdateTransientModifier(SUFFOCATING_MODIFIER);
            } else {
                attribute.removeModifier(SUFFOCATING_MODIFIER_ID);
            }
        }
    }

    public boolean isSuffocating() {
        return ((Boolean) this.entityData.get(DATA_SUFFOCATING)).booleanValue();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean canStandOnFluid(final FluidState fluid) {
        return fluid.is((TagKey) FluidTags.LAVA);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public Vec3 getPassengerAttachmentPoint(final Entity passenger, final EntityDimensions dimensions, final float scale) {
        if (!level().isClientSide()) {
            return super.getPassengerAttachmentPoint(passenger, dimensions, scale);
        }
        float animSpeed = Math.min(0.25f, this.walkAnimation.speed());
        float animPos = this.walkAnimation.position();
        float offset = 0.12f * Mth.cos(animPos * 1.5f) * 2.0f * animSpeed;
        return super.getPassengerAttachmentPoint(passenger, dimensions, scale).add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, offset * scale, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean checkSpawnObstruction(final LevelReader level) {
        return level.isUnobstructed(this);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Entity
    public LivingEntity getControllingPassenger() {
        if (isSaddled()) {
            Entity firstPassenger = getFirstPassenger();
            if (firstPassenger instanceof Player) {
                Player player = (Player) firstPassenger;
                if (player.isHolding(Items.WARPED_FUNGUS_ON_A_STICK)) {
                    return player;
                }
            }
        }
        return super.getControllingPassenger();
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Entity
    public Vec3 getDismountLocationForPassenger(final LivingEntity passenger) {
        Vec3[] directions = {getCollisionHorizontalEscapeVector(getBbWidth(), passenger.getBbWidth(), passenger.getYRot()), getCollisionHorizontalEscapeVector(getBbWidth(), passenger.getBbWidth(), passenger.getYRot() - 22.5f), getCollisionHorizontalEscapeVector(getBbWidth(), passenger.getBbWidth(), passenger.getYRot() + 22.5f), getCollisionHorizontalEscapeVector(getBbWidth(), passenger.getBbWidth(), passenger.getYRot() - 45.0f), getCollisionHorizontalEscapeVector(getBbWidth(), passenger.getBbWidth(), passenger.getYRot() + 45.0f)};
        Set<BlockPos> targetBlockPositions = new LinkedHashSet<>();
        double colliderTop = getBoundingBox().maxY;
        double colliderBottom = getBoundingBox().minY - 0.5d;
        BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
        for (Vec3 direction : directions) {
            blockPos.set(getX() + direction.x, colliderTop, getZ() + direction.z);
            double d = colliderTop;
            while (true) {
                double y = d;
                if (y > colliderBottom) {
                    targetBlockPositions.add(blockPos.immutable());
                    blockPos.move(Direction.DOWN);
                    d = y - 1.0d;
                }
            }
        }
        for (BlockPos targetBlockPos : targetBlockPositions) {
            if (!level().getFluidState(targetBlockPos).is((TagKey) FluidTags.LAVA)) {
                double blockFloorHeight = level().getBlockFloorHeight(targetBlockPos);
                if (DismountHelper.isBlockFloorValid(blockFloorHeight)) {
                    Vec3 location = Vec3.upFromBottomCenterOf(targetBlockPos, blockFloorHeight);
                    UnmodifiableIterator it = passenger.getDismountPoses().iterator();
                    while (it.hasNext()) {
                        Pose dismountPose = (Pose) it.next();
                        AABB poseCollisionBox = passenger.getLocalBoundsForPose(dismountPose);
                        if (DismountHelper.canDismountTo(level(), passenger, poseCollisionBox.move(location))) {
                            passenger.setPose(dismountPose);
                            return location;
                        }
                    }
                    continue;
                } else {
                    continue;
                }
            }
        }
        return new Vec3(getX(), getBoundingBox().maxY, getZ());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void tickRidden(final Player controller, final Vec3 riddenInput) {
        setRot(controller.getYRot(), controller.getXRot() * 0.5f);
        float yRot = getYRot();
        this.yHeadRot = yRot;
        this.yBodyRot = yRot;
        this.yRotO = yRot;
        this.steering.tickBoost();
        super.tickRidden(controller, riddenInput);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected Vec3 getRiddenInput(final Player controller, final Vec3 selfInput) {
        return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected float getRiddenSpeed(final Player controller) {
        return (float) (getAttributeValue(Attributes.MOVEMENT_SPEED) * (isSuffocating() ? SUFFOCATE_STEERING_MODIFIER : 0.55f) * this.steering.boostFactor());
    }

    @Override // net.minecraft.world.entity.Entity
    protected float nextStep() {
        return this.moveDist + 0.6f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
        playSound(isInLava() ? SoundEvents.STRIDER_STEP_LAVA : SoundEvents.STRIDER_STEP, 1.0f, 1.0f);
    }

    @Override // net.minecraft.world.entity.ItemSteerable
    public boolean boost() {
        return this.steering.boost(getRandom());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void checkFallDamage(final boolean onGround, final BlockState onState, final BlockPos pos) {
        if (isInLava()) {
            resetFallDistance();
        } else {
            super.checkFallDamage(onGround, onState, pos);
        }
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        boolean z;
        if (isBeingTempted() && this.random.nextInt(140) == 0) {
            makeSound(SoundEvents.STRIDER_HAPPY);
        } else if (isPanicking() && this.random.nextInt(60) == 0) {
            makeSound(SoundEvents.STRIDER_RETREAT);
        }
        if (!isNoAi()) {
            BlockState stateInside = level().getBlockState(blockPosition());
            BlockState stateOn = getBlockStateOnLegacy();
            boolean inWarmBlocks = stateInside.is((TagKey) BlockTags.STRIDER_WARM_BLOCKS) || stateOn.is((TagKey) BlockTags.STRIDER_WARM_BLOCKS) || getFluidHeight(FluidTags.LAVA) > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            Entity vehicle = getVehicle();
            if (vehicle instanceof Strider) {
                Strider strider = (Strider) vehicle;
                if (!strider.isSuffocating()) {
                    z = true;
                    boolean onWarmStrider = z;
                    setSuffocating(inWarmBlocks && !onWarmStrider);
                }
            }
            z = false;
            boolean onWarmStrider2 = z;
            setSuffocating(inWarmBlocks && !onWarmStrider2);
        }
        super.tick();
        floatStrider();
    }

    private boolean isBeingTempted() {
        return this.temptGoal != null && this.temptGoal.isRunning();
    }

    @Override // net.minecraft.world.entity.Mob
    protected boolean shouldPassengersInheritMalus() {
        return true;
    }

    private void floatStrider() {
        if (isInLava()) {
            CollisionContext context = CollisionContext.of(this);
            if (!context.isAbove(getLiquidCollisionShape(), blockPosition(), true) || level().getFluidState(blockPosition().above()).is((TagKey) FluidTags.LAVA)) {
                setDeltaMovement(getDeltaMovement().scale(0.5d).add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.05d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
            } else {
                setOnGround(true);
            }
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public VoxelShape getLiquidCollisionShape() {
        return Block.column(16.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 8.0d);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MOVEMENT_SPEED, 0.17499999701976776d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        if (isPanicking() || isBeingTempted()) {
            return null;
        }
        return SoundEvents.STRIDER_AMBIENT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.STRIDER_HURT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.STRIDER_DEATH;
    }

    @Override // net.minecraft.world.entity.Entity
    protected boolean canAddPassenger(final Entity passenger) {
        return (isVehicle() || isEyeInFluid(FluidTags.LAVA)) ? false : true;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean isSensitiveToWater() {
        return true;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isOnFire() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public PathNavigation createNavigation(final Level level) {
        return new StriderPathNavigation(this, level);
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.PathfinderMob
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        if (level.getBlockState(pos).getFluidState().is((TagKey) FluidTags.LAVA)) {
            return 10.0f;
        }
        return isInLava() ? Float.NEGATIVE_INFINITY : 0.0f;
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public Strider getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return EntityTypes.STRIDER.create(level, EntitySpawnReason.BREEDING);
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean isFood(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.STRIDER_FOOD);
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        boolean hasFood = isFood(player.getItemInHand(hand));
        if (!hasFood && isSaddled() && !isVehicle() && !player.isSecondaryUseActive()) {
            if (!level().isClientSide()) {
                player.startRiding(this);
            }
            return InteractionResult.SUCCESS;
        }
        InteractionResult interactionResult = super.mobInteract(player, hand);
        if (!interactionResult.consumesAction()) {
            ItemStack itemStack = player.getItemInHand(hand);
            if (isEquippableInSlot(itemStack, EquipmentSlot.SADDLE)) {
                return itemStack.interactLivingEntity(player, this, hand);
            }
            return InteractionResult.PASS;
        }
        if (hasFood && !isSilent()) {
            level().playSound((Entity) null, getX(), getY(), getZ(), SoundEvents.STRIDER_EAT, getSoundSource(), 1.0f, 1.0f + ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f));
        }
        return interactionResult;
    }

    @Override // net.minecraft.world.entity.Leashable
    public Vec3 getLeashOffset() {
        return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.6f * getEyeHeight(), getBbWidth() * 0.4f);
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        if (isBaby()) {
            return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
        }
        RandomSource random = level.getRandom();
        if (random.nextInt(30) == 0 && level.getLevel().isSpawningMonsters()) {
            Mob jockey = EntityTypes.ZOMBIFIED_PIGLIN.create(level.getLevel(), EntitySpawnReason.JOCKEY);
            if (jockey != null) {
                groupData = spawnJockey(level, difficulty, jockey, new Zombie.ZombieGroupData(Zombie.getSpawnAsBabyOdds(random), false));
                jockey.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.WARPED_FUNGUS_ON_A_STICK));
                setItemSlot(EquipmentSlot.SADDLE, new ItemStack(Items.SADDLE));
                setGuaranteedDrop(EquipmentSlot.SADDLE);
            }
        } else if (random.nextInt(10) == 0) {
            AgeableMob jockey2 = EntityTypes.STRIDER.create(level.getLevel(), EntitySpawnReason.JOCKEY);
            if (jockey2 != null) {
                jockey2.setAge(AgeableMob.BABY_START_AGE);
                groupData = spawnJockey(level, difficulty, jockey2, null);
            }
        } else {
            groupData = new AgeableMob.AgeableMobGroupData(0.5f);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    private SpawnGroupData spawnJockey(final ServerLevelAccessor level, final DifficultyInstance difficulty, final Mob jockey, final SpawnGroupData jockeyGroupData) {
        jockey.snapTo(getX(), getY(), getZ(), getYRot(), 0.0f);
        jockey.finalizeSpawn(level, difficulty, EntitySpawnReason.JOCKEY, jockeyGroupData);
        jockey.startRiding(this, true, false);
        return new AgeableMob.AgeableMobGroupData(0.0f);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Strider$StriderPathNavigation.class */
    private static class StriderPathNavigation extends GroundPathNavigation {
        public StriderPathNavigation(final Strider mob, final Level level) {
            super(mob, level);
        }

        @Override // net.minecraft.world.entity.ai.navigation.GroundPathNavigation, net.minecraft.world.entity.ai.navigation.PathNavigation
        protected PathFinder createPathFinder(final int maxVisitedNodes) {
            this.nodeEvaluator = new WalkNodeEvaluator();
            return new PathFinder(this.nodeEvaluator, maxVisitedNodes);
        }

        @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
        public boolean isStableDestination(final BlockPos pos) {
            return this.level.getBlockState(pos).is((BlockState) Blocks.LAVA) || super.isStableDestination(pos);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Strider$StriderGoToLavaGoal.class */
    private static class StriderGoToLavaGoal extends MoveToBlockGoal {
        private final Strider strider;

        private StriderGoToLavaGoal(final Strider strider, final double speedModifier) {
            super(strider, speedModifier, 8, 2);
            this.strider = strider;
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal
        public BlockPos getMoveToTarget() {
            return this.blockPos;
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return !this.strider.isInLava() && isValidTarget(this.strider.level(), this.blockPos);
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return !this.strider.isInLava() && super.canUse();
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal
        public boolean shouldRecalculatePath() {
            return this.tryTicks % 20 == 0;
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal
        protected boolean isValidTarget(final LevelReader level, final BlockPos pos) {
            return level.getBlockState(pos).is((BlockState) Blocks.LAVA) && level.getBlockState(pos.above()).isPathfindable(PathComputationType.LAND);
        }
    }
}
