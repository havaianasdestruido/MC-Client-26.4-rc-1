package net.minecraft.world.entity.monster.breeze;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.debug.DebugBreezeInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/breeze/Breeze.class */
public class Breeze extends Monster {
    private static final int SLIDE_PARTICLES_AMOUNT = 20;
    private static final int IDLE_PARTICLES_AMOUNT = 1;
    private static final int JUMP_TRAIL_PARTICLES_AMOUNT = 3;
    private static final int JUMP_TRAIL_DURATION_TICKS = 5;
    private static final int JUMP_CIRCLE_DISTANCE_Y = 10;
    private static final float FALL_DISTANCE_SOUND_TRIGGER_THRESHOLD = 3.0f;
    private static final int WHIRL_SOUND_FREQUENCY_MIN = 1;
    private static final int WHIRL_SOUND_FREQUENCY_MAX = 80;
    public final AnimationState idle;
    public final AnimationState slide;
    public final AnimationState slideBack;
    public final AnimationState longJump;
    public final AnimationState shoot;
    public final AnimationState inhale;
    private int jumpTrailStartedTick;
    private int soundTick;
    private static final Brain.Provider<Breeze> BRAIN_PROVIDER = Brain.provider(List.of(SensorType.NEAREST_LIVING_ENTITIES, SensorType.HURT_BY, SensorType.NEAREST_PLAYERS, SensorType.BREEZE_ATTACK_ENTITY_SENSOR), BreezeAi::getActivities);
    private static final ProjectileDeflection PROJECTILE_DEFLECTION = projectile, entity, random, power -> {
        entity.level().playSound((Entity) null, entity, SoundEvents.BREEZE_DEFLECT, entity.getSoundSource());
        ProjectileDeflection.REVERSE.deflect(projectile, entity, random, power);
    };

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.6299999952316284d).add(Attributes.MAX_HEALTH, 30.0d).add(Attributes.FOLLOW_RANGE, 24.0d).add(Attributes.ATTACK_DAMAGE, 3.0d);
    }

    public Breeze(final EntityType<? extends Monster> type, final Level level) {
        super(type, level);
        this.idle = new AnimationState();
        this.slide = new AnimationState();
        this.slideBack = new AnimationState();
        this.longJump = new AnimationState();
        this.shoot = new AnimationState();
        this.inhale = new AnimationState();
        this.jumpTrailStartedTick = 0;
        this.soundTick = 0;
        setPathfindingMalus(PathType.ON_TOP_OF_DROP_DOWN, -1.0f);
        setPathfindingMalus(PathType.FIRE, -1.0f);
        this.xpReward = 10;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public Brain<Breeze> getBrain() {
        return super.getBrain();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected Brain<Breeze> makeBrain(final Brain.Packed input) {
        Brain<Breeze> brain = BRAIN_PROVIDER.makeBrain(this, input);
        brain.setDefaultActivity(Activity.FIGHT);
        brain.useDefaultActivity();
        return brain;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        if (level().isClientSide() && DATA_POSE.equals(accessor)) {
            resetAnimations();
            Pose pose = getPose();
            switch (pose) {
                case SHOOTING:
                    this.shoot.startIfStopped(this.tickCount);
                    break;
                case INHALING:
                    this.inhale.startIfStopped(this.tickCount);
                    break;
                case SLIDING:
                    this.slide.startIfStopped(this.tickCount);
                    break;
            }
        }
        super.onSyncedDataUpdated(accessor);
    }

    private void resetAnimations() {
        this.shoot.stop();
        this.idle.stop();
        this.inhale.stop();
        this.longJump.stop();
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        Pose pose = getPose();
        switch (pose) {
            case SHOOTING:
            case INHALING:
            case STANDING:
                resetJumpTrail().emitGroundParticles(1 + getRandom().nextInt(1));
                break;
            case SLIDING:
                emitGroundParticles(20);
                break;
            case LONG_JUMPING:
                this.longJump.startIfStopped(this.tickCount);
                emitJumpTrailParticles();
                break;
        }
        this.idle.startIfStopped(this.tickCount);
        if (pose != Pose.SLIDING && this.slide.isStarted()) {
            this.slideBack.start(this.tickCount);
            this.slide.stop();
        }
        this.soundTick = this.soundTick == 0 ? this.random.nextIntBetweenInclusive(1, 80) : this.soundTick - 1;
        if (this.soundTick == 0) {
            playWhirlSound();
        }
        super.tick();
    }

    public Breeze resetJumpTrail() {
        this.jumpTrailStartedTick = 0;
        return this;
    }

    public void emitJumpTrailParticles() {
        int i = this.jumpTrailStartedTick + 1;
        this.jumpTrailStartedTick = i;
        if (i > 5) {
            return;
        }
        BlockState ground = !getInBlockState().isAir() ? getInBlockState() : getBlockStateOn();
        Vec3 movement = getDeltaMovement();
        Vec3 centered = position().add(movement).add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.10000000149011612d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        for (int i2 = 0; i2 < 3; i2++) {
            level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, ground), centered.x, centered.y, centered.z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
    }

    public void emitGroundParticles(final int amount) {
        if (isPassenger()) {
            return;
        }
        Vec3 boundingBoxCenter = getBoundingBox().getCenter();
        Vec3 position = new Vec3(boundingBoxCenter.x, position().y, boundingBoxCenter.z);
        BlockState ground = !getInBlockState().isAir() ? getInBlockState() : getBlockStateOn();
        if (ground.getRenderShape() == RenderShape.INVISIBLE) {
            return;
        }
        for (int i = 0; i < amount; i++) {
            level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, ground), position.x, position.y, position.z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
    }

    @Override // net.minecraft.world.entity.Mob
    public void playAmbientSound() {
        if (getTarget() != null && onGround()) {
            return;
        }
        level().playLocalSound(this, getAmbientSound(), getSoundSource(), 1.0f, 1.0f);
    }

    public void playWhirlSound() {
        float pitch = 0.7f + (0.4f * this.random.nextFloat());
        float volume = 0.8f + (0.2f * this.random.nextFloat());
        level().playLocalSound(this, SoundEvents.BREEZE_WHIRL, getSoundSource(), volume, pitch);
    }

    @Override // net.minecraft.world.entity.Entity
    public ProjectileDeflection deflection(final Projectile projectile) {
        if (projectile.is((Projectile) EntityTypes.BREEZE_WIND_CHARGE) || projectile.is((Projectile) EntityTypes.WIND_CHARGE)) {
            return ProjectileDeflection.NONE;
        }
        return is((TagKey) EntityTypeTags.DEFLECTS_PROJECTILES) ? PROJECTILE_DEFLECTION : ProjectileDeflection.NONE;
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.BREEZE_DEATH;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    public SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.BREEZE_HURT;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return onGround() ? SoundEvents.BREEZE_IDLE_GROUND : SoundEvents.BREEZE_IDLE_AIR;
    }

    public Optional<LivingEntity> getHurtBy() {
        return getBrain().getMemory(MemoryModuleType.HURT_BY).map((v0) -> {
            return v0.getEntity();
        }).filter(entity -> {
            return entity instanceof LivingEntity;
        }).map(entity2 -> {
            return (LivingEntity) entity2;
        });
    }

    public boolean withinInnerCircleRange(final Vec3 target) {
        Vec3 ourPosition = Vec3.atCenterOf(blockPosition());
        return target.closerThan(ourPosition, 4.0d, 10.0d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("breezeBrain");
        getBrain().tick(level, this);
        profiler.popPush("breezeActivityUpdate");
        BreezeAi.updateActivity(this);
        profiler.pop();
        super.customServerAiStep(level);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean canAttack(final LivingEntity target) {
        return (target.is((LivingEntity) EntityTypes.PLAYER) || target.is((LivingEntity) EntityTypes.IRON_GOLEM)) && super.canAttack(target);
    }

    @Override // net.minecraft.world.entity.Mob
    public int getMaxHeadYRot() {
        return 30;
    }

    @Override // net.minecraft.world.entity.Mob
    public int getHeadRotSpeed() {
        return 25;
    }

    public double getFiringYPosition() {
        return getY() + (getBbHeight() / 2.0f) + 0.30000001192092896d;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean isInvulnerableTo(final ServerLevel level, final DamageSource source) {
        return (source.getEntity() instanceof Breeze) || super.isInvulnerableTo(level, source);
    }

    @Override // net.minecraft.world.entity.Entity
    public double getFluidJumpThreshold() {
        return getEyeHeight();
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean causeFallDamage(final double fallDistance, final float damageModifier, final DamageSource damageSource) {
        if (fallDistance > 3.0d) {
            playSound(SoundEvents.BREEZE_LAND);
        }
        return super.causeFallDamage(fallDistance, damageModifier, damageSource);
    }

    @Override // net.minecraft.world.entity.Entity
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.EVENTS;
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Targeting
    public LivingEntity getTarget() {
        return getTargetFromBrain();
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Entity, net.minecraft.util.debug.DebugValueSource
    public void registerDebugValues(final ServerLevel level, final DebugValueSource.Registration registration) {
        super.registerDebugValues(level, registration);
        registration.register(DebugSubscriptions.BREEZES, () -> {
            return new DebugBreezeInfo(getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).map((v0) -> {
                return v0.getId();
            }), getBrain().getMemory(MemoryModuleType.BREEZE_JUMP_TARGET));
        });
    }
}
