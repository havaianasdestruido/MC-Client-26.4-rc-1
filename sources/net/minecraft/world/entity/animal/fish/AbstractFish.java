package net.minecraft.world.entity.animal.fish;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Bucketable;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/fish/AbstractFish.class */
public abstract class AbstractFish extends WaterAnimal implements Bucketable {
    private static final EntityDataAccessor<Boolean> FROM_BUCKET = SynchedEntityData.defineId(AbstractFish.class, EntityDataSerializers.BOOLEAN);
    private static final boolean DEFAULT_FROM_BUCKET = false;

    protected abstract SoundEvent getFlopSound();

    public AbstractFish(final EntityType<? extends AbstractFish> type, final Level level) {
        super(type, level);
        this.moveControl = new FishMoveControl(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 3.0d);
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || fromBucket();
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean removeWhenFarAway(final double distSqr) {
        return (fromBucket() || hasCustomName()) ? false : true;
    }

    @Override // net.minecraft.world.entity.Mob
    public int getMaxSpawnClusterSize() {
        return 8;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(FROM_BUCKET, false);
    }

    @Override // net.minecraft.world.entity.Bucketable
    public boolean fromBucket() {
        return ((Boolean) this.entityData.get(FROM_BUCKET)).booleanValue();
    }

    @Override // net.minecraft.world.entity.Bucketable
    public void setFromBucket(final boolean fromBucket) {
        this.entityData.set(FROM_BUCKET, Boolean.valueOf(fromBucket));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("FromBucket", fromBucket());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setFromBucket(input.getBooleanOr("FromBucket", false));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new PanicGoal(this, 1.25d));
        this.goalSelector.addGoal(2, new AvoidEntityGoal(this, Player.class, 8.0f, 1.6d, 1.4d, EntitySelector.NO_SPECTATORS));
        this.goalSelector.addGoal(4, new FishSwimGoal(this));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public PathNavigation createNavigation(final Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void travelInWater(final Vec3 input, final double baseGravity, final boolean isFalling, final double oldY) {
        moveRelative(0.01f, input);
        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(getDeltaMovement().scale(0.9d));
        if (getTarget() == null) {
            addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -0.005d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        if (!isInWater() && onGround() && this.verticalCollision) {
            addDeltaMovement(((this.random.nextFloat() * 2.0f) - 1.0f) * 0.05f, 0.4000000059604645d, ((this.random.nextFloat() * 2.0f) - 1.0f) * 0.05f);
            setOnGround(false);
            this.needsSync = true;
            makeSound(getFlopSound());
        }
        super.aiStep();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        return Bucketable.bucketMobPickup(player, hand, this).orElse(super.mobInteract(player, hand));
    }

    @Override // net.minecraft.world.entity.Bucketable
    public void saveToBucketTag(final ItemStack bucket) {
        Bucketable.saveDefaultDataToBucketTag(this, bucket);
    }

    @Override // net.minecraft.world.entity.Bucketable
    public void loadFromBucketTag(final CompoundTag tag) {
        Bucketable.loadDefaultDataFromBucketTag(this, tag);
    }

    @Override // net.minecraft.world.entity.Bucketable
    public SoundEvent getPickupSound() {
        return SoundEvents.BUCKET_FILL_FISH;
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fish/AbstractFish$FishSwimGoal.class */
    private static class FishSwimGoal extends RandomSwimmingGoal {
        private final AbstractFish fish;

        public FishSwimGoal(final AbstractFish fish) {
            super(fish, 1.0d, 40);
            this.fish = fish;
        }

        @Override // net.minecraft.world.entity.ai.goal.RandomStrollGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return this.fish.canRandomSwim() && super.canUse();
        }
    }

    protected boolean canRandomSwim() {
        return true;
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fish/AbstractFish$FishMoveControl.class */
    private static class FishMoveControl<T extends AbstractFish> extends MoveControl<T> {
        public FishMoveControl(final T fish) {
            super(fish);
        }

        @Override // net.minecraft.world.entity.ai.control.MoveControl
        public void tick() {
            if (((AbstractFish) this.mob).isEyeInFluid(FluidTags.WATER)) {
                ((AbstractFish) this.mob).addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.005d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
            if (this.operation != MoveControl.Operation.MOVE_TO || ((AbstractFish) this.mob).getNavigation().isDone()) {
                ((AbstractFish) this.mob).setSpeed(0.0f);
                return;
            }
            float targetSpeed = (float) (this.speedModifier * ((AbstractFish) this.mob).getAttributeValue(Attributes.MOVEMENT_SPEED));
            ((AbstractFish) this.mob).setSpeed(Mth.lerp(0.125f, ((AbstractFish) this.mob).getSpeed(), targetSpeed));
            double xd = this.wantedX - ((AbstractFish) this.mob).getX();
            double yd = this.wantedY - ((AbstractFish) this.mob).getY();
            double zd = this.wantedZ - ((AbstractFish) this.mob).getZ();
            if (yd != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                double dd = Math.sqrt((xd * xd) + (yd * yd) + (zd * zd));
                ((AbstractFish) this.mob).addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, ((AbstractFish) this.mob).getSpeed() * (yd / dd) * 0.1d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
            if (xd != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE || zd != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                float yRotD = ((float) (Mth.atan2(zd, xd) * 57.2957763671875d)) - 90.0f;
                ((AbstractFish) this.mob).setYRot(rotlerp(((AbstractFish) this.mob).getYRot(), yRotD, 90.0f));
                ((AbstractFish) this.mob).yBodyRot = ((AbstractFish) this.mob).getYRot();
            }
        }
    }

    @Override // net.minecraft.world.entity.Entity
    protected SoundEvent getSwimSound() {
        return SoundEvents.FISH_SWIM;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
    }
}
