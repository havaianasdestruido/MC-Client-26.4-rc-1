package net.minecraft.world.entity.animal.squid;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.AgeableWaterCreature;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/squid/Squid.class */
public class Squid extends AgeableWaterCreature {
    public float xBodyRot;
    public float xBodyRotO;
    public float zBodyRot;
    public float zBodyRotO;
    public float tentacleMovement;
    public float oldTentacleMovement;
    public float tentacleAngle;
    public float oldTentacleAngle;
    private float speed;
    private float tentacleSpeed;
    private float rotateSpeed;
    private Vec3 movementVector;
    private static final EntityDimensions BABY_DIMENSIONS = EntityDimensions.scalable(0.5f, 0.5f).withEyeHeight(0.37f);

    public Squid(final EntityType<? extends Squid> type, final Level level) {
        super(type, level);
        this.movementVector = Vec3.ZERO;
        this.tentacleSpeed = (1.0f / (this.random.nextFloat() + 1.0f)) * 0.2f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.goalSelector.addGoal(0, new SquidRandomMovementGoal(this));
        this.goalSelector.addGoal(1, new SquidFleeGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return SoundEvents.SQUID_AMBIENT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.SQUID_HURT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.SQUID_DEATH;
    }

    protected SoundEvent getSquirtSound() {
        return SoundEvents.SQUID_SQUIRT;
    }

    @Override // net.minecraft.world.entity.animal.AgeableWaterCreature, net.minecraft.world.entity.Mob, net.minecraft.world.entity.Leashable
    public boolean canBeLeashed() {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public float getSoundVolume() {
        return 0.4f;
    }

    @Override // net.minecraft.world.entity.Entity
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.EVENTS;
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return EntityTypes.SQUID.create(level, EntitySpawnReason.BREEDING);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    protected double getDefaultGravity() {
        return 0.08d;
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        double yd;
        super.aiStep();
        this.xBodyRotO = this.xBodyRot;
        this.zBodyRotO = this.zBodyRot;
        this.oldTentacleMovement = this.tentacleMovement;
        this.oldTentacleAngle = this.tentacleAngle;
        this.tentacleMovement += this.tentacleSpeed;
        if (this.tentacleMovement > 6.283185307179586d) {
            if (level().isClientSide()) {
                this.tentacleMovement = 6.2831855f;
            } else {
                this.tentacleMovement -= 6.2831855f;
                if (this.random.nextInt(10) == 0) {
                    this.tentacleSpeed = (1.0f / (this.random.nextFloat() + 1.0f)) * 0.2f;
                }
                level().broadcastEntityEvent(this, (byte) 19);
            }
        }
        if (isInWater()) {
            if (this.tentacleMovement < 3.1415927f) {
                float tentacleScale = this.tentacleMovement / 3.1415927f;
                this.tentacleAngle = Mth.sin(tentacleScale * tentacleScale * 3.1415927f) * 3.1415927f * 0.25f;
                if (tentacleScale > 0.75d) {
                    if (isLocalInstanceAuthoritative()) {
                        setDeltaMovement(this.movementVector);
                    }
                    this.rotateSpeed = 1.0f;
                } else {
                    this.rotateSpeed *= 0.8f;
                }
            } else {
                this.tentacleAngle = 0.0f;
                if (isLocalInstanceAuthoritative()) {
                    setDeltaMovement(getDeltaMovement().scale(0.9d));
                }
                this.rotateSpeed *= 0.99f;
            }
            Vec3 movement = getDeltaMovement();
            double horizontalMovement = movement.horizontalDistance();
            this.yBodyRot += (((-((float) Mth.atan2(movement.x, movement.z))) * 57.295776f) - this.yBodyRot) * 0.1f;
            setYRot(this.yBodyRot);
            this.zBodyRot += 3.1415927f * this.rotateSpeed * 1.5f;
            this.xBodyRot += (((-((float) Mth.atan2(horizontalMovement, movement.y))) * 57.295776f) - this.xBodyRot) * 0.1f;
            return;
        }
        this.tentacleAngle = Mth.abs(Mth.sin(this.tentacleMovement)) * 3.1415927f * 0.25f;
        if (!level().isClientSide()) {
            double yd2 = getDeltaMovement().y;
            if (hasEffect(MobEffects.LEVITATION)) {
                yd = 0.05d * (getEffect(MobEffects.LEVITATION).getAmplifier() + 1);
            } else {
                yd = yd2 - getGravity();
            }
            setDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, yd * getAirDrag(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
        this.xBodyRot += ((-90.0f) - this.xBodyRot) * 0.02f;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        if (super.hurtServer(level, source, damage) && getLastHurtByMob() != null) {
            spawnInk();
            return true;
        }
        return false;
    }

    private Vec3 rotateVector(final Vec3 vec) {
        Vec3 v = vec.xRot(this.xBodyRotO * 0.017453292f);
        return v.yRot((-this.yBodyRotO) * 0.017453292f);
    }

    private void spawnInk() {
        makeSound(getSquirtSound());
        Vec3 pos = rotateVector(new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -1.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE)).add(getX(), getY(), getZ());
        for (int i = 0; i < 30; i++) {
            Vec3 dir = rotateVector(new Vec3((this.random.nextFloat() * 0.6d) - 0.3d, -1.0d, (this.random.nextFloat() * 0.6d) - 0.3d));
            float inkPosOffsetScale = isBaby() ? 0.1f : 0.3f;
            Vec3 dirOffset = dir.scale(inkPosOffsetScale + (this.random.nextFloat() * 2.0f));
            ((ServerLevel) level()).sendParticles(getInkParticle(), pos.x, pos.y + 0.5d, pos.z, 0, dirOffset.x, dirOffset.y, dirOffset.z, 0.10000000149011612d);
        }
    }

    protected ParticleOptions getInkParticle() {
        return ParticleTypes.SQUID_INK;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void travel(final Vec3 input) {
        move(MoverType.SELF, getDeltaMovement());
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 19) {
            this.tentacleMovement = 0.0f;
        } else {
            super.handleEntityEvent(id);
        }
    }

    public boolean hasMovementVector() {
        return this.movementVector.lengthSqr() > 9.999999747378752E-6d;
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        SpawnGroupData spawnGroupData = (SpawnGroupData) Objects.requireNonNullElseGet(groupData, () -> {
            return new AgeableMob.AgeableMobGroupData(0.05f);
        });
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/squid/Squid$SquidRandomMovementGoal.class */
    private static class SquidRandomMovementGoal extends Goal {
        private final Squid squid;

        public SquidRandomMovementGoal(final Squid squid) {
            this.squid = squid;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            int noActionTime = this.squid.getNoActionTime();
            if (noActionTime > 100) {
                this.squid.movementVector = Vec3.ZERO;
            } else if (this.squid.getRandom().nextInt(reducedTickDelay(50)) == 0 || !this.squid.isInWater() || !this.squid.hasMovementVector()) {
                float angle = this.squid.getRandom().nextFloat() * 6.2831855f;
                this.squid.movementVector = new Vec3(Mth.cos(angle) * 0.2f, (-0.1f) + (this.squid.getRandom().nextFloat() * 0.2f), Mth.sin(angle) * 0.2f);
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/squid/Squid$SquidFleeGoal.class */
    private class SquidFleeGoal extends Goal {
        private static final float SQUID_FLEE_SPEED = 3.0f;
        private static final float SQUID_FLEE_MIN_DISTANCE = 5.0f;
        private static final float SQUID_FLEE_MAX_DISTANCE = 10.0f;
        private int fleeTicks;
        final /* synthetic */ Squid this$0;

        private SquidFleeGoal(final Squid this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            LivingEntity entity = this.this$0.getLastHurtByMob();
            return this.this$0.isInWater() && entity != null && this.this$0.distanceToSqr(entity) < 100.0d;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.fleeTicks = 0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            this.fleeTicks++;
            LivingEntity lastHurtByMob = this.this$0.getLastHurtByMob();
            if (lastHurtByMob == null) {
                return;
            }
            Vec3 fleeTo = new Vec3(this.this$0.getX() - lastHurtByMob.getX(), this.this$0.getY() - lastHurtByMob.getY(), this.this$0.getZ() - lastHurtByMob.getZ());
            BlockState blockState = this.this$0.level().getBlockState(BlockPos.containing(this.this$0.getX() + fleeTo.x, this.this$0.getY() + fleeTo.y, this.this$0.getZ() + fleeTo.z));
            FluidState fluidState = this.this$0.level().getFluidState(BlockPos.containing(this.this$0.getX() + fleeTo.x, this.this$0.getY() + fleeTo.y, this.this$0.getZ() + fleeTo.z));
            if (fluidState.is((TagKey) FluidTags.WATER) || blockState.isAir()) {
                double length = fleeTo.length();
                if (length > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                    fleeTo.normalize();
                    double avoidSpeed = 3.0d;
                    if (length > 5.0d) {
                        avoidSpeed = 3.0d - ((length - 5.0d) / 5.0d);
                    }
                    if (avoidSpeed > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                        fleeTo = fleeTo.scale(avoidSpeed);
                    }
                }
                if (blockState.isAir()) {
                    fleeTo = fleeTo.subtract(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, fleeTo.y, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                }
                this.this$0.movementVector = new Vec3(fleeTo.x / 20.0d, fleeTo.y / 20.0d, fleeTo.z / 20.0d);
            }
            if (this.fleeTicks % 10 == 5) {
                this.this$0.level().addParticle(ParticleTypes.BUBBLE, this.this$0.getX(), this.this$0.getY(), this.this$0.getZ(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
        }
    }
}
