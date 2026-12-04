package net.minecraft.world.entity.monster;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.squid.Squid;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/Guardian.class */
public class Guardian extends Monster {
    protected static final int ATTACK_TIME = 80;
    private static final EntityDataAccessor<Boolean> DATA_ID_MOVING = SynchedEntityData.defineId(Guardian.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_ID_ATTACK_TARGET = SynchedEntityData.defineId(Guardian.class, EntityDataSerializers.INT);
    private float clientSideTailAnimation;
    private float clientSideTailAnimationO;
    private float clientSideTailAnimationSpeed;
    private float clientSideSpikesAnimation;
    private float clientSideSpikesAnimationO;
    private LivingEntity clientSideCachedAttackTarget;
    private int clientSideAttackTime;
    private boolean clientSideTouchedGround;
    protected RandomStrollGoal randomStrollGoal;

    public Guardian(final EntityType<? extends Guardian> type, final Level level) {
        super(type, level);
        this.xpReward = 10;
        setPathfindingMalus(PathType.WATER, 0.0f);
        this.moveControl = new GuardianMoveControl(this);
        this.clientSideTailAnimation = this.random.nextFloat();
        this.clientSideTailAnimationO = this.clientSideTailAnimation;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        MoveTowardsRestrictionGoal goal = new MoveTowardsRestrictionGoal(this, 1.0d);
        this.randomStrollGoal = new RandomStrollGoal(this, 1.0d, 80);
        this.goalSelector.addGoal(4, new GuardianAttackGoal(this));
        this.goalSelector.addGoal(5, goal);
        this.goalSelector.addGoal(7, this.randomStrollGoal);
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Guardian.class, 12.0f, 0.01f));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.randomStrollGoal.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        goal.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal(this, LivingEntity.class, 10, true, false, new GuardianAttackSelector(this)));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.ATTACK_DAMAGE, 6.0d).add(Attributes.MOVEMENT_SPEED, 0.5d).add(Attributes.MAX_HEALTH, 30.0d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public PathNavigation createNavigation(final Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_ID_MOVING, false);
        entityData.define(DATA_ID_ATTACK_TARGET, 0);
    }

    public boolean isMoving() {
        return ((Boolean) this.entityData.get(DATA_ID_MOVING)).booleanValue();
    }

    public void setMoving(final boolean value) {
        this.entityData.set(DATA_ID_MOVING, Boolean.valueOf(value));
    }

    public int getAttackDuration() {
        return 80;
    }

    private void setActiveAttackTarget(final int entityId) {
        this.entityData.set(DATA_ID_ATTACK_TARGET, Integer.valueOf(entityId));
    }

    public boolean hasActiveAttackTarget() {
        return ((Integer) this.entityData.get(DATA_ID_ATTACK_TARGET)).intValue() != 0;
    }

    public LivingEntity getActiveAttackTarget() {
        if (!hasActiveAttackTarget()) {
            return null;
        }
        if (level().isClientSide()) {
            if (this.clientSideCachedAttackTarget != null) {
                return this.clientSideCachedAttackTarget;
            }
            Entity entity = level().getEntity(((Integer) this.entityData.get(DATA_ID_ATTACK_TARGET)).intValue());
            if (entity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) entity;
                this.clientSideCachedAttackTarget = livingEntity;
                return this.clientSideCachedAttackTarget;
            }
            return null;
        }
        return getTarget();
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (DATA_ID_ATTACK_TARGET.equals(accessor)) {
            this.clientSideAttackTime = 0;
            this.clientSideCachedAttackTarget = null;
        }
    }

    @Override // net.minecraft.world.entity.Mob
    public int getAmbientSoundInterval() {
        return 160;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return isInWater() ? SoundEvents.GUARDIAN_AMBIENT : SoundEvents.GUARDIAN_AMBIENT_LAND;
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return isInWater() ? SoundEvents.GUARDIAN_HURT : SoundEvents.GUARDIAN_HURT_LAND;
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return isInWater() ? SoundEvents.GUARDIAN_DEATH : SoundEvents.GUARDIAN_DEATH_LAND;
    }

    @Override // net.minecraft.world.entity.Entity
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.EVENTS;
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.PathfinderMob
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        if (level.getFluidState(pos).is((TagKey) FluidTags.WATER)) {
            return 10.0f + level.getPathfindingCostFromLightLevels(pos);
        }
        return super.getWalkTargetValue(pos, level);
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        if (isAlive()) {
            if (level().isClientSide()) {
                this.clientSideTailAnimationO = this.clientSideTailAnimation;
                if (!isInWater()) {
                    this.clientSideTailAnimationSpeed = 2.0f;
                    Vec3 movement = getDeltaMovement();
                    if (movement.y > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && this.clientSideTouchedGround && !isSilent()) {
                        level().playLocalSound(getX(), getY(), getZ(), getFlopSound(), getSoundSource(), 1.0f, 1.0f, false);
                    }
                    this.clientSideTouchedGround = movement.y < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && level().loadedAndEntityCanStandOn(blockPosition().below(), this);
                } else if (!isMoving()) {
                    this.clientSideTailAnimationSpeed += (0.125f - this.clientSideTailAnimationSpeed) * 0.2f;
                } else if (this.clientSideTailAnimationSpeed < 0.5f) {
                    this.clientSideTailAnimationSpeed = 4.0f;
                } else {
                    this.clientSideTailAnimationSpeed += (0.5f - this.clientSideTailAnimationSpeed) * 0.1f;
                }
                this.clientSideTailAnimation += this.clientSideTailAnimationSpeed;
                this.clientSideSpikesAnimationO = this.clientSideSpikesAnimation;
                if (!isInWater()) {
                    this.clientSideSpikesAnimation = this.random.nextFloat();
                } else if (isMoving()) {
                    this.clientSideSpikesAnimation += (0.0f - this.clientSideSpikesAnimation) * 0.25f;
                } else {
                    this.clientSideSpikesAnimation += (1.0f - this.clientSideSpikesAnimation) * 0.06f;
                }
                if (isMoving() && isInWater()) {
                    Vec3 viewVector = getViewVector(0.0f);
                    for (int i = 0; i < 2; i++) {
                        level().addParticle(ParticleTypes.BUBBLE, getRandomX(0.5d) - (viewVector.x * 1.5d), getRandomY() - (viewVector.y * 1.5d), getRandomZ(0.5d) - (viewVector.z * 1.5d), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                    }
                }
                if (hasActiveAttackTarget()) {
                    if (this.clientSideAttackTime < getAttackDuration()) {
                        this.clientSideAttackTime++;
                    }
                    LivingEntity attackTarget = getActiveAttackTarget();
                    if (attackTarget != null) {
                        getLookControl().setLookAt(attackTarget, 90.0f, 90.0f);
                        getLookControl().tick();
                        double at = getAttackAnimationScale(0.0f);
                        double dx = attackTarget.getX() - getX();
                        double dy = attackTarget.getY(0.5d) - getEyeY();
                        double dz = attackTarget.getZ() - getZ();
                        double dd = Math.sqrt((dx * dx) + (dy * dy) + (dz * dz));
                        double dx2 = dx / dd;
                        double dy2 = dy / dd;
                        double dz2 = dz / dd;
                        double dist = this.random.nextDouble();
                        while (dist < dd) {
                            dist += (1.8d - at) + (this.random.nextDouble() * (1.7d - at));
                            level().addParticle(ParticleTypes.BUBBLE, getX() + (dx2 * dist), getEyeY() + (dy2 * dist), getZ() + (dz2 * dist), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                        }
                    }
                }
            }
            if (isInWater()) {
                setAirSupply(300);
            } else if (onGround()) {
                addDeltaMovement(((this.random.nextFloat() * 2.0f) - 1.0f) * 0.4f, 0.5d, ((this.random.nextFloat() * 2.0f) - 1.0f) * 0.4f);
                setYRot(this.random.nextFloat() * 360.0f);
                setOnGround(false);
                this.needsSync = true;
            }
            if (hasActiveAttackTarget()) {
                setYRot(this.yHeadRot);
            }
        }
        super.aiStep();
    }

    protected SoundEvent getFlopSound() {
        return SoundEvents.GUARDIAN_FLOP;
    }

    public float getTailAnimation(final float a) {
        return Mth.lerp(a, this.clientSideTailAnimationO, this.clientSideTailAnimation);
    }

    public float getSpikesAnimation(final float a) {
        return Mth.lerp(a, this.clientSideSpikesAnimationO, this.clientSideSpikesAnimation);
    }

    public float getAttackAnimationScale(final float a) {
        return (this.clientSideAttackTime + a) / getAttackDuration();
    }

    public float getClientSideAttackTime() {
        return this.clientSideAttackTime;
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean checkSpawnObstruction(final LevelReader level) {
        return level.isUnobstructed(this);
    }

    public static boolean checkGuardianSpawnRules(final EntityType<? extends Guardian> type, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return (random.nextInt(20) == 0 || !level.canSeeSkyFromBelowWater(pos)) && level.getDifficulty() != Difficulty.PEACEFUL && (EntitySpawnReason.isSpawner(spawnReason) || level.getFluidState(pos).is((TagKey) FluidTags.WATER)) && level.getFluidState(pos.below()).is((TagKey) FluidTags.WATER);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        if (!isMoving() && !source.is(DamageTypeTags.AVOIDS_GUARDIAN_THORNS) && !source.is(DamageTypes.THORNS)) {
            Entity directEntity = source.getDirectEntity();
            if (directEntity instanceof LivingEntity) {
                LivingEntity cause = (LivingEntity) directEntity;
                cause.hurtServer(level, damageSources().thorns(this), 2.0f);
            }
        }
        if (this.randomStrollGoal != null) {
            this.randomStrollGoal.trigger();
        }
        return super.hurtServer(level, source, damage);
    }

    @Override // net.minecraft.world.entity.Mob
    public int getMaxHeadXRot() {
        return 180;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void travelInWater(final Vec3 input, final double baseGravity, final boolean isFalling, final double oldY) {
        moveRelative(0.1f, input);
        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(getDeltaMovement().scale(0.9d));
        if (!isMoving() && getTarget() == null) {
            addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -0.005d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Guardian$GuardianAttackSelector.class */
    private static class GuardianAttackSelector implements TargetingConditions.Selector {
        private final Guardian guardian;

        public GuardianAttackSelector(final Guardian guardian) {
            this.guardian = guardian;
        }

        @Override // net.minecraft.world.entity.ai.targeting.TargetingConditions.Selector
        public boolean test(final LivingEntity target, final ServerLevel level) {
            return ((target instanceof Player) || (target instanceof Squid) || (target instanceof Axolotl)) && target.distanceToSqr(this.guardian) > 9.0d;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Guardian$GuardianAttackGoal.class */
    private static class GuardianAttackGoal extends Goal {
        private final Guardian guardian;
        private int attackTime;
        private final boolean elder;

        public GuardianAttackGoal(final Guardian guardian) {
            this.guardian = guardian;
            this.elder = guardian instanceof ElderGuardian;
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            LivingEntity target = this.guardian.getTarget();
            return target != null && target.isAlive();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return super.canContinueToUse() && (this.elder || (this.guardian.getTarget() != null && this.guardian.distanceToSqr(this.guardian.getTarget()) > 9.0d));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.attackTime = -10;
            this.guardian.getNavigation().stop();
            LivingEntity target = this.guardian.getTarget();
            if (target != null) {
                this.guardian.getLookControl().setLookAt(target, 90.0f, 90.0f);
            }
            this.guardian.needsSync = true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            this.guardian.setActiveAttackTarget(0);
            this.guardian.setTarget(null);
            this.guardian.randomStrollGoal.trigger();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            LivingEntity target = this.guardian.getTarget();
            if (target == null) {
                return;
            }
            this.guardian.getNavigation().stop();
            this.guardian.getLookControl().setLookAt(target, 90.0f, 90.0f);
            if (!this.guardian.hasLineOfSight(target)) {
                this.guardian.setTarget(null);
                return;
            }
            this.attackTime++;
            if (this.attackTime == 0) {
                this.guardian.setActiveAttackTarget(target.getId());
                if (!this.guardian.isSilent()) {
                    this.guardian.level().broadcastEntityEvent(this.guardian, (byte) 21);
                }
            } else if (this.attackTime >= this.guardian.getAttackDuration()) {
                float magicDamage = 1.0f;
                if (this.guardian.level().getDifficulty() == Difficulty.HARD) {
                    magicDamage = 1.0f + 2.0f;
                }
                if (this.elder) {
                    magicDamage += 2.0f;
                }
                ServerLevel serverLevel = getServerLevel(this.guardian);
                target.hurtServer(serverLevel, this.guardian.damageSources().indirectMagic(this.guardian, this.guardian), magicDamage);
                this.guardian.doHurtTarget(serverLevel, target);
                this.guardian.setTarget(null);
            }
            super.tick();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Guardian$GuardianMoveControl.class */
    private static class GuardianMoveControl<T extends Guardian> extends MoveControl<T> {
        public GuardianMoveControl(final T guardian) {
            super(guardian);
        }

        @Override // net.minecraft.world.entity.ai.control.MoveControl
        public void tick() {
            if (this.operation != MoveControl.Operation.MOVE_TO || ((Guardian) this.mob).getNavigation().isDone()) {
                ((Guardian) this.mob).setSpeed(0.0f);
                ((Guardian) this.mob).setMoving(false);
                return;
            }
            Vec3 delta = new Vec3(this.wantedX - ((Guardian) this.mob).getX(), this.wantedY - ((Guardian) this.mob).getY(), this.wantedZ - ((Guardian) this.mob).getZ());
            double length = delta.length();
            double xd = delta.x / length;
            double yd = delta.y / length;
            double zd = delta.z / length;
            float yRotD = ((float) (Mth.atan2(delta.z, delta.x) * 57.2957763671875d)) - 90.0f;
            ((Guardian) this.mob).setYRot(rotlerp(((Guardian) this.mob).getYRot(), yRotD, 90.0f));
            ((Guardian) this.mob).yBodyRot = ((Guardian) this.mob).getYRot();
            float targetSpeed = (float) (this.speedModifier * ((Guardian) this.mob).getAttributeValue(Attributes.MOVEMENT_SPEED));
            float newSpeed = Mth.lerp(0.125f, ((Guardian) this.mob).getSpeed(), targetSpeed);
            ((Guardian) this.mob).setSpeed(newSpeed);
            double push = Math.sin((((Guardian) this.mob).tickCount + ((Guardian) this.mob).getId()) * 0.5d) * 0.05d;
            double cos = Math.cos(((Guardian) this.mob).getYRot() * 0.017453292f);
            double sin = Math.sin(((Guardian) this.mob).getYRot() * 0.017453292f);
            double yPush = Math.sin((((Guardian) this.mob).tickCount + ((Guardian) this.mob).getId()) * 0.75d) * 0.05d;
            ((Guardian) this.mob).addDeltaMovement(push * cos, (yPush * (sin + cos) * 0.25d) + (newSpeed * yd * 0.1d), push * sin);
            LookControl control = ((Guardian) this.mob).getLookControl();
            double newLookX = ((Guardian) this.mob).getX() + (xd * 2.0d);
            double newLookY = ((Guardian) this.mob).getEyeY() + (yd / length);
            double newLookZ = ((Guardian) this.mob).getZ() + (zd * 2.0d);
            Vec3 oldLook = control.getWantedPosition();
            if (oldLook == null || !control.isLookingAtTarget()) {
                oldLook = new Vec3(newLookX, newLookY, newLookZ);
            }
            ((Guardian) this.mob).getLookControl().setLookAt(Mth.lerp(0.125d, oldLook.x, newLookX), Mth.lerp(0.125d, oldLook.y, newLookY), Mth.lerp(0.125d, oldLook.z, newLookZ), 10.0f, 40.0f);
            ((Guardian) this.mob).setMoving(true);
        }
    }
}
