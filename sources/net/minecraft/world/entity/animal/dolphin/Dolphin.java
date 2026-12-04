package net.minecraft.world.entity.animal.dolphin;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreathAirGoal;
import net.minecraft.world.entity.ai.goal.DolphinJumpGoal;
import net.minecraft.world.entity.ai.goal.FollowPlayerRiddenEntityGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TryFindLiquidGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.AgeableWaterCreature;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/dolphin/Dolphin.class */
public class Dolphin extends AgeableWaterCreature {
    public static final int TOTAL_AIR_SUPPLY = 4800;
    private static final int TOTAL_MOISTNESS_LEVEL = 2400;
    public static final float BABY_SCALE = 0.65f;
    private static final boolean DEFAULT_GOT_FISH = false;
    private BlockPos treasurePos;
    private static final EntityDataAccessor<Boolean> GOT_FISH = SynchedEntityData.defineId(Dolphin.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> MOISTNESS_LEVEL = SynchedEntityData.defineId(Dolphin.class, EntityDataSerializers.INT);
    private static final TargetingConditions SWIM_WITH_PLAYER_TARGETING = TargetingConditions.forNonCombat().range(10.0d).ignoreLineOfSight();
    public static final Predicate<ItemEntity> ALLOWED_ITEMS = e -> {
        return !e.hasPickUpDelay() && e.isAlive() && e.isInWater();
    };
    private static final EntityDimensions BABY_DIMENSIONS = EntityTypes.DOLPHIN.getDimensions().scale(0.65f).withEyeHeight(0.09375f).withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, 0.3125f, 0.0f));

    public Dolphin(final EntityType<? extends Dolphin> type, final Level level) {
        super(type, level);
        this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.02f, 0.1f, true);
        this.lookControl = new SmoothSwimmingLookControl(this, 10);
        setCanPickUpLoot(true);
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        setAirSupply(getMaxAirSupply());
        setXRot(0.0f);
        SpawnGroupData spawnGroupData = (SpawnGroupData) Objects.requireNonNullElseGet(groupData, () -> {
            return new AgeableMob.AgeableMobGroupData(0.1f);
        });
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public Dolphin getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return EntityTypes.DOLPHIN.create(level, EntitySpawnReason.BREEDING);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public float getAgeScale() {
        return isBaby() ? 0.65f : 1.0f;
    }

    @Override // net.minecraft.world.entity.animal.AgeableWaterCreature
    protected void handleAirSupply(final int preTickAirSupply) {
    }

    public boolean gotFish() {
        return ((Boolean) this.entityData.get(GOT_FISH)).booleanValue();
    }

    public void setGotFish(final boolean gotFish) {
        this.entityData.set(GOT_FISH, Boolean.valueOf(gotFish));
    }

    public int getMoistnessLevel() {
        return ((Integer) this.entityData.get(MOISTNESS_LEVEL)).intValue();
    }

    public void setMoisntessLevel(final int level) {
        this.entityData.set(MOISTNESS_LEVEL, Integer.valueOf(level));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(GOT_FISH, false);
        entityData.define(MOISTNESS_LEVEL, 2400);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("GotFish", gotFish());
        output.putInt("Moistness", getMoistnessLevel());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setGotFish(input.getBooleanOr("GotFish", false));
        setMoisntessLevel(input.getIntOr("Moistness", 2400));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.goalSelector.addGoal(0, new BreathAirGoal(this));
        this.goalSelector.addGoal(0, new TryFindLiquidGoal(this, FluidTags.DOLPHIN_TRIES_TO_FIND));
        this.goalSelector.addGoal(1, new DolphinSwimToTreasureGoal(this));
        this.goalSelector.addGoal(2, new DolphinSwimWithPlayerGoal(this, 4.0d));
        this.goalSelector.addGoal(4, new RandomSwimmingGoal(this, 1.0d, 10));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6.0f));
        this.goalSelector.addGoal(5, new DolphinJumpGoal(this, 10));
        this.goalSelector.addGoal(6, new MeleeAttackGoal(this, 1.2000000476837158d, true));
        this.goalSelector.addGoal(7, new MoveToItemGoal(this));
        this.goalSelector.addGoal(8, new PlayWithItemsGoal(this));
        this.goalSelector.addGoal(8, new FollowPlayerRiddenEntityGoal(this, AbstractBoat.class));
        this.goalSelector.addGoal(8, new FollowPlayerRiddenEntityGoal(this, AbstractNautilus.class));
        this.goalSelector.addGoal(9, new AvoidEntityGoal(this, Guardian.class, 8.0f, 1.0d, 1.0d));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Guardian.class).setAlertOthers(new Class[0]));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0d).add(Attributes.MOVEMENT_SPEED, 1.2000000476837158d).add(Attributes.ATTACK_DAMAGE, 3.0d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public PathNavigation createNavigation(final Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void playAttackSound() {
        playSound(SoundEvents.DOLPHIN_ATTACK);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean canAttack(final LivingEntity target) {
        return !isBaby() && super.canAttack(target);
    }

    @Override // net.minecraft.world.entity.Entity
    public int getMaxAirSupply() {
        return TOTAL_AIR_SUPPLY;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected int increaseAirSupply(final int currentSupply) {
        return getMaxAirSupply();
    }

    @Override // net.minecraft.world.entity.Mob
    public int getMaxHeadXRot() {
        return 1;
    }

    @Override // net.minecraft.world.entity.Mob
    public int getMaxHeadYRot() {
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean canDispenserEquipIntoSlot(final EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND && canPickUpLoot();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void pickUpItem(final ServerLevel level, final ItemEntity entity) {
        if (getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
            ItemStack itemStack = entity.getItem();
            if (canHoldItem(itemStack)) {
                onItemPickup(entity);
                setItemSlot(EquipmentSlot.MAINHAND, itemStack);
                setGuaranteedDrop(EquipmentSlot.MAINHAND);
                take(entity, itemStack.getCount());
                entity.discard();
            }
        }
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (isNoAi()) {
            setAirSupply(getMaxAirSupply());
            return;
        }
        if (isInWaterOrRain()) {
            setMoisntessLevel(2400);
        } else {
            setMoisntessLevel(getMoistnessLevel() - 1);
            if (getMoistnessLevel() <= 0) {
                hurt(damageSources().dryOut(), 1.0f);
            }
            if (onGround()) {
                addDeltaMovement(((this.random.nextFloat() * 2.0f) - 1.0f) * 0.2f, 0.5d, ((this.random.nextFloat() * 2.0f) - 1.0f) * 0.2f);
                setYRot(this.random.nextFloat() * 360.0f);
                setOnGround(false);
                this.needsSync = true;
            }
        }
        if (level().isClientSide() && isInWater() && getDeltaMovement().lengthSqr() > 0.03d) {
            Vec3 viewVector = getViewVector(0.0f);
            float c = Mth.cos(getYRot() * 0.017453292f) * 0.3f;
            float s = Mth.sin(getYRot() * 0.017453292f) * 0.3f;
            float multiplier = 1.2f - (this.random.nextFloat() * 0.7f);
            for (int i = 0; i < 2; i++) {
                level().addParticle(ParticleTypes.DOLPHIN, (getX() - (viewVector.x * multiplier)) + c, getY() - viewVector.y, (getZ() - (viewVector.z * multiplier)) + s, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                level().addParticle(ParticleTypes.DOLPHIN, (getX() - (viewVector.x * multiplier)) - c, getY() - viewVector.y, (getZ() - (viewVector.z * multiplier)) - s, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
        }
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 38) {
            addParticlesAroundSelf(ParticleTypes.HAPPY_VILLAGER);
        } else {
            super.handleEntityEvent(id);
        }
    }

    private void addParticlesAroundSelf(final ParticleOptions particle) {
        for (int i = 0; i < 7; i++) {
            double xa = this.random.nextGaussian() * 0.01d;
            double ya = this.random.nextGaussian() * 0.01d;
            double za = this.random.nextGaussian() * 0.01d;
            level().addParticle(particle, getRandomX(1.0d), getRandomY() + 0.2d, getRandomZ(1.0d), xa, ya, za);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (!itemStack.isEmpty() && itemStack.is((TagKey) ItemTags.FISHES)) {
            if (!level().isClientSide()) {
                playSound(SoundEvents.DOLPHIN_EAT);
            }
            if (canAgeUp()) {
                itemStack.consume(1, player);
                ageUp(getSpeedUpSecondsWhenFeeding(-this.age), true);
            } else {
                setGotFish(true);
                itemStack.consume(1, player);
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.DOLPHIN_HURT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.DOLPHIN_DEATH;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return isInWater() ? SoundEvents.DOLPHIN_AMBIENT_WATER : SoundEvents.DOLPHIN_AMBIENT;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public SoundEvent getSwimSplashSound() {
        return SoundEvents.DOLPHIN_SPLASH;
    }

    @Override // net.minecraft.world.entity.Entity
    protected SoundEvent getSwimSound() {
        return SoundEvents.DOLPHIN_SWIM;
    }

    protected boolean closeToNextPos() {
        BlockPos target = getNavigation().getTargetPos();
        if (target != null) {
            return target.closerToCenterThan(position(), 12.0d);
        }
        return false;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void travelInWater(final Vec3 input, final double baseGravity, final boolean isFalling, final double oldY) {
        moveRelative(getSpeed(), input);
        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(getDeltaMovement().scale(0.9d));
        if (getTarget() == null) {
            addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -0.005d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
    }

    @Override // net.minecraft.world.entity.animal.AgeableWaterCreature, net.minecraft.world.entity.Mob, net.minecraft.world.entity.Leashable
    public boolean canBeLeashed() {
        return true;
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/dolphin/Dolphin$ItemGoal.class */
    private abstract class ItemGoal extends Goal {
        final /* synthetic */ Dolphin this$0;

        private ItemGoal(final Dolphin this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        protected void drop(final ItemStack itemStack) {
            if (itemStack.isEmpty()) {
                return;
            }
            double yHandPos = this.this$0.getEyeY() - 0.30000001192092896d;
            ItemEntity thrownItem = new ItemEntity(this.this$0.level(), this.this$0.getX(), yHandPos, this.this$0.getZ(), itemStack);
            thrownItem.setPickUpDelay(40);
            thrownItem.setThrower(this.this$0);
            float dir = this.this$0.random.nextFloat() * 6.2831855f;
            float pow2 = 0.02f * this.this$0.random.nextFloat();
            thrownItem.setDeltaMovement((0.3f * (-Mth.sin(this.this$0.getYRot() * 0.017453292f)) * Mth.cos(this.this$0.getXRot() * 0.017453292f)) + (Mth.cos(dir) * pow2), 0.3f * Mth.sin(this.this$0.getXRot() * 0.017453292f) * 1.5f, (0.3f * Mth.cos(this.this$0.getYRot() * 0.017453292f) * Mth.cos(this.this$0.getXRot() * 0.017453292f)) + (Mth.sin(dir) * pow2));
            this.this$0.level().addFreshEntity(thrownItem);
        }

        protected boolean dropItem() {
            ItemStack itemStack = this.this$0.getItemBySlot(EquipmentSlot.MAINHAND);
            if (itemStack.isEmpty()) {
                return false;
            }
            drop(itemStack);
            this.this$0.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            return true;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/dolphin/Dolphin$MoveToItemGoal.class */
    private class MoveToItemGoal extends ItemGoal {
        private int cooldown;
        final /* synthetic */ Dolphin this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public MoveToItemGoal(final Dolphin this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (this.cooldown > this.this$0.tickCount) {
                return false;
            }
            List<ItemEntity> items = this.this$0.level().getEntitiesOfClass(ItemEntity.class, this.this$0.getBoundingBox().inflate(8.0d, 8.0d, 8.0d), Dolphin.ALLOWED_ITEMS);
            return !items.isEmpty();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            if (dropItem()) {
                this.cooldown = this.this$0.tickCount + this.this$0.random.nextInt(100);
            }
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            List<ItemEntity> items = this.this$0.level().getEntitiesOfClass(ItemEntity.class, this.this$0.getBoundingBox().inflate(8.0d, 8.0d, 8.0d), Dolphin.ALLOWED_ITEMS);
            if (!items.isEmpty()) {
                this.this$0.getNavigation().moveTo(items.get(0), 1.2000000476837158d);
                this.this$0.playSound(SoundEvents.DOLPHIN_PLAY);
            }
            this.cooldown = 0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            List<ItemEntity> items = this.this$0.level().getEntitiesOfClass(ItemEntity.class, this.this$0.getBoundingBox().inflate(8.0d, 8.0d, 8.0d), Dolphin.ALLOWED_ITEMS);
            if (!items.isEmpty()) {
                this.this$0.getNavigation().moveTo(items.get(0), 1.2000000476837158d);
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/dolphin/Dolphin$PlayWithItemsGoal.class */
    private class PlayWithItemsGoal extends ItemGoal {
        final /* synthetic */ Dolphin this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private PlayWithItemsGoal(final Dolphin this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return !this.this$0.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            dropItem();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            dropItem();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/dolphin/Dolphin$DolphinSwimWithPlayerGoal.class */
    private static class DolphinSwimWithPlayerGoal extends Goal {
        private final Dolphin dolphin;
        private final double speedModifier;
        private Player player;

        public DolphinSwimWithPlayerGoal(final Dolphin dolphin, final double speedModifier) {
            this.dolphin = dolphin;
            this.speedModifier = speedModifier;
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            this.player = getServerLevel(this.dolphin).getNearestPlayer(Dolphin.SWIM_WITH_PLAYER_TARGETING, this.dolphin);
            return (this.player == null || !this.player.isSwimming() || this.dolphin.getTarget() == this.player) ? false : true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return this.player != null && this.player.isSwimming() && this.dolphin.distanceToSqr(this.player) < 256.0d;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 100), this.dolphin);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            this.player = null;
            this.dolphin.getNavigation().stop();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            this.dolphin.getLookControl().setLookAt(this.player, this.dolphin.getMaxHeadYRot() + 20, this.dolphin.getMaxHeadXRot());
            if (this.dolphin.distanceToSqr(this.player) < 6.25d) {
                this.dolphin.getNavigation().stop();
            } else {
                this.dolphin.getNavigation().moveTo(this.player, this.speedModifier);
            }
            if (this.player.isSwimming() && this.player.level().getRandom().nextInt(6) == 0) {
                this.player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 100), this.dolphin);
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/dolphin/Dolphin$DolphinSwimToTreasureGoal.class */
    private static class DolphinSwimToTreasureGoal extends Goal {
        private final Dolphin dolphin;
        private boolean stuck;

        public DolphinSwimToTreasureGoal(final Dolphin dolphin) {
            this.dolphin = dolphin;
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean isInterruptable() {
            return false;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return this.dolphin.gotFish() && this.dolphin.getAirSupply() >= 100;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            BlockPos treasurePos = this.dolphin.treasurePos;
            return (treasurePos == null || BlockPos.containing((double) treasurePos.getX(), this.dolphin.getY(), (double) treasurePos.getZ()).closerToCenterThan(this.dolphin.position(), 4.0d) || this.stuck || this.dolphin.getAirSupply() < 100) ? false : true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            if (!(this.dolphin.level() instanceof ServerLevel)) {
                return;
            }
            ServerLevel level = (ServerLevel) this.dolphin.level();
            this.stuck = false;
            this.dolphin.getNavigation().stop();
            BlockPos dolphinPos = this.dolphin.blockPosition();
            BlockPos treasurePos = level.findNearestMapStructure(StructureTags.DOLPHIN_LOCATED, dolphinPos, 50, false);
            if (treasurePos != null) {
                this.dolphin.treasurePos = treasurePos;
                level.broadcastEntityEvent(this.dolphin, (byte) 38);
                return;
            }
            this.stuck = true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            BlockPos treasurePos = this.dolphin.treasurePos;
            if (treasurePos == null || BlockPos.containing(treasurePos.getX(), this.dolphin.getY(), treasurePos.getZ()).closerToCenterThan(this.dolphin.position(), 4.0d) || this.stuck) {
                this.dolphin.setGotFish(false);
            }
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            if (this.dolphin.treasurePos == null) {
                return;
            }
            Level level = this.dolphin.level();
            if (this.dolphin.closeToNextPos() || this.dolphin.getNavigation().isDone()) {
                Vec3 treasurePos = Vec3.atCenterOf(this.dolphin.treasurePos);
                Vec3 nextPos = DefaultRandomPos.getPosTowards(this.dolphin, 16, 1, treasurePos, 0.39269909262657166d);
                if (nextPos == null) {
                    nextPos = DefaultRandomPos.getPosTowards(this.dolphin, 8, 4, treasurePos, 1.5707963705062866d);
                }
                if (nextPos != null) {
                    BlockPos next = BlockPos.containing(nextPos);
                    if (!level.getFluidState(next).is((TagKey) FluidTags.WATER) || !level.getBlockState(next).isPathfindable(PathComputationType.WATER)) {
                        nextPos = DefaultRandomPos.getPosTowards(this.dolphin, 8, 5, treasurePos, 1.5707963705062866d);
                    }
                }
                if (nextPos == null) {
                    this.stuck = true;
                    return;
                }
                this.dolphin.getLookControl().setLookAt(nextPos.x, nextPos.y, nextPos.z, this.dolphin.getMaxHeadYRot() + 20, this.dolphin.getMaxHeadXRot());
                this.dolphin.getNavigation().moveTo(nextPos.x, nextPos.y, nextPos.z, 1.3d);
                if (level.getRandom().nextInt(adjustedTickDelay(80)) == 0) {
                    level.broadcastEntityEvent(this.dolphin, (byte) 38);
                }
            }
        }
    }
}
