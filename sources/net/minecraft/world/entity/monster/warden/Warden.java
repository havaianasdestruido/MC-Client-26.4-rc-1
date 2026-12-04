package net.minecraft.world.entity.monster.warden;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.GameEventTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.warden.SonicBoom;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.SculkShriekerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Contract;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/warden/Warden.class */
public class Warden extends Monster implements VibrationSystem {
    private static final int VIBRATION_COOLDOWN_TICKS = 40;
    private static final int TIME_TO_USE_MELEE_UNTIL_SONIC_BOOM = 200;
    private static final int MAX_HEALTH = 500;
    private static final float MOVEMENT_SPEED_WHEN_FIGHTING = 0.3f;
    private static final float KNOCKBACK_RESISTANCE = 1.0f;
    private static final float ATTACK_KNOCKBACK = 1.5f;
    private static final int ATTACK_DAMAGE = 30;
    private static final int FOLLOW_RANGE = 24;
    private static final int DARKNESS_DISPLAY_LIMIT = 200;
    private static final int DARKNESS_DURATION = 260;
    private static final int DARKNESS_RADIUS = 20;
    private static final int DARKNESS_INTERVAL = 120;
    private static final int ANGERMANAGEMENT_TICK_DELAY = 20;
    private static final int DEFAULT_ANGER = 35;
    private static final int PROJECTILE_ANGER = 10;
    private static final int ON_HURT_ANGER_BOOST = 20;
    private static final int RECENT_PROJECTILE_TICK_THRESHOLD = 100;
    private static final int TOUCH_COOLDOWN_TICKS = 20;
    private static final int DIGGING_PARTICLES_AMOUNT = 30;
    private static final float DIGGING_PARTICLES_DURATION = 4.5f;
    private static final float DIGGING_PARTICLES_OFFSET = 0.7f;
    private static final int PROJECTILE_ANGER_DISTANCE = 30;
    private int tendrilAnimation;
    private int tendrilAnimationO;
    private int heartAnimation;
    private int heartAnimationO;
    public final AnimationState roarAnimationState;
    public final AnimationState sniffAnimationState;
    public final AnimationState emergeAnimationState;
    public final AnimationState diggingAnimationState;
    public final AnimationState attackAnimationState;
    public final AnimationState sonicBoomAnimationState;
    private final DynamicGameEventListener<VibrationSystem.Listener> dynamicGameEventListener;
    private final VibrationSystem.User vibrationUser;
    private VibrationSystem.Data vibrationData;
    private AngerManagement angerManagement;
    private static final EntityDataAccessor<Integer> CLIENT_ANGER_LEVEL = SynchedEntityData.defineId(Warden.class, EntityDataSerializers.INT);
    private static final Brain.Provider<Warden> BRAIN_PROVIDER = Brain.provider(List.of(MemoryModuleType.NEAREST_VISIBLE_NEMESIS, MemoryModuleType.RECENT_PROJECTILE, MemoryModuleType.TOUCH_COOLDOWN, MemoryModuleType.VIBRATION_COOLDOWN), List.of(SensorType.NEAREST_PLAYERS, SensorType.WARDEN_ENTITY_SENSOR), WardenAi::getActivities);

    public Warden(final EntityType<? extends Monster> type, final Level level) {
        super(type, level);
        this.roarAnimationState = new AnimationState();
        this.sniffAnimationState = new AnimationState();
        this.emergeAnimationState = new AnimationState();
        this.diggingAnimationState = new AnimationState();
        this.attackAnimationState = new AnimationState();
        this.sonicBoomAnimationState = new AnimationState();
        this.angerManagement = new AngerManagement(this::canTargetEntity, Collections.emptyList());
        this.vibrationUser = new VibrationUser(this);
        this.vibrationData = new VibrationSystem.Data();
        this.dynamicGameEventListener = new DynamicGameEventListener<>(new VibrationSystem.Listener(this));
        this.xpReward = 5;
        getNavigation().setCanFloat(true);
        setPathfindingMalus(PathType.UNPASSABLE_RAIL, 0.0f);
        setPathfindingMalus(PathType.DAMAGING, 8.0f);
        setPathfindingMalus(PathType.POWDER_SNOW, 8.0f);
        setPathfindingMalus(PathType.LAVA, 8.0f);
        setPathfindingMalus(PathType.FIRE, 0.0f);
        setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, 0.0f);
    }

    @Override // net.minecraft.world.entity.Entity
    public Packet<ClientGamePacketListener> getAddEntityPacket(final ServerEntity serverEntity) {
        return new ClientboundAddEntityPacket(this, serverEntity, hasPose(Pose.EMERGING) ? 1 : 0);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        if (packet.getData() == 1) {
            setPose(Pose.EMERGING);
        }
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean checkSpawnObstruction(final LevelReader level) {
        return super.checkSpawnObstruction(level) && level.noCollision(this, getType().getDimensions().makeBoundingBox(position()));
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.PathfinderMob
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        return 0.0f;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean isInvulnerableTo(final ServerLevel level, final DamageSource source) {
        if (isDiggingOrEmerging() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return true;
        }
        return super.isInvulnerableTo(level, source);
    }

    private boolean isDiggingOrEmerging() {
        return hasPose(Pose.DIGGING) || hasPose(Pose.EMERGING);
    }

    @Override // net.minecraft.world.entity.Entity
    protected boolean canRide(final Entity vehicle) {
        return false;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public float getSecondsToDisableBlocking() {
        return 5.0f;
    }

    @Override // net.minecraft.world.entity.Entity
    protected float nextStep() {
        return this.moveDist + 0.55f;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 500.0d).add(Attributes.MOVEMENT_SPEED, 0.30000001192092896d).add(Attributes.KNOCKBACK_RESISTANCE, 1.0d).add(Attributes.ATTACK_KNOCKBACK, 1.5d).add(Attributes.ATTACK_DAMAGE, 30.0d).add(Attributes.FOLLOW_RANGE, 24.0d);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean dampensVibrations() {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public float getSoundVolume() {
        return 4.0f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        if (hasPose(Pose.ROARING) || isDiggingOrEmerging()) {
            return null;
        }
        return getAngerLevel().getAmbientSound();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    public SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.WARDEN_HURT;
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.WARDEN_DEATH;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
        playSound(SoundEvents.WARDEN_STEP, 10.0f, 1.0f);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean doHurtTarget(final ServerLevel level, final Entity target) {
        level.broadcastEntityEvent(this, (byte) 4);
        playSound(SoundEvents.WARDEN_ATTACK_IMPACT, 10.0f, getVoicePitch());
        SonicBoom.setCooldown(this, 40);
        return super.doHurtTarget(level, target);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(CLIENT_ANGER_LEVEL, 0);
    }

    public int getClientAngerLevel() {
        return ((Integer) this.entityData.get(CLIENT_ANGER_LEVEL)).intValue();
    }

    private void syncClientAngerLevel() {
        this.entityData.set(CLIENT_ANGER_LEVEL, Integer.valueOf(getActiveAnger()));
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            VibrationSystem.Ticker.tick(serverLevel, this.vibrationData, this.vibrationUser);
            if (isPersistenceRequired() || requiresCustomPersistence()) {
                WardenAi.setDigCooldown(this);
            }
        }
        super.tick();
        if (level().isClientSide()) {
            if (this.tickCount % getHeartBeatDelay() == 0) {
                this.heartAnimation = 10;
                if (!isSilent()) {
                    level().playLocalSound(getX(), getY(), getZ(), SoundEvents.WARDEN_HEARTBEAT, getSoundSource(), 5.0f, getVoicePitch(), false);
                }
            }
            this.tendrilAnimationO = this.tendrilAnimation;
            if (this.tendrilAnimation > 0) {
                this.tendrilAnimation--;
            }
            this.heartAnimationO = this.heartAnimation;
            if (this.heartAnimation > 0) {
                this.heartAnimation--;
            }
            switch (getPose()) {
                case EMERGING:
                    clientDiggingParticles(this.emergeAnimationState);
                    return;
                case DIGGING:
                    clientDiggingParticles(this.diggingAnimationState);
                    return;
                default:
                    return;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("wardenBrain");
        getBrain().tick(level, this);
        profiler.pop();
        super.customServerAiStep(level);
        if ((this.tickCount + getId()) % 120 == 0) {
            applyDarknessAround(level, position(), this, 20);
        }
        if (this.tickCount % 20 == 0) {
            this.angerManagement.tick(level, this::canTargetEntity);
            syncClientAngerLevel();
        }
        WardenAi.updateActivity(getBrain());
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 4) {
            this.roarAnimationState.stop();
            this.attackAnimationState.start(this.tickCount);
        } else if (id == 61) {
            this.tendrilAnimation = 10;
        } else if (id == 62) {
            this.sonicBoomAnimationState.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    private int getHeartBeatDelay() {
        float anger = getClientAngerLevel() / AngerLevel.ANGRY.getMinimumAnger();
        return 40 - Mth.floor(Math.clamp(anger, 0.0f, 1.0f) * 30.0f);
    }

    public float getTendrilAnimation(final float a) {
        return Mth.lerp(a, this.tendrilAnimationO, this.tendrilAnimation) / 10.0f;
    }

    public float getHeartAnimation(final float a) {
        return Mth.lerp(a, this.heartAnimationO, this.heartAnimation) / 10.0f;
    }

    private void clientDiggingParticles(final AnimationState state) {
        if (((float) state.getTimeInMillis(this.tickCount)) < 4500.0f) {
            RandomSource random = getRandom();
            BlockState stateBelow = getBlockStateOn();
            if (stateBelow.getRenderShape() != RenderShape.INVISIBLE) {
                for (int i = 0; i < 30; i++) {
                    double xx = getX() + Mth.randomBetween(random, -0.7f, 0.7f);
                    double yy = getY();
                    double zz = getZ() + Mth.randomBetween(random, -0.7f, 0.7f);
                    level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, stateBelow), xx, yy, zz, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                }
            }
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        if (DATA_POSE.equals(accessor)) {
            switch (getPose()) {
                case EMERGING:
                    this.emergeAnimationState.start(this.tickCount);
                    break;
                case DIGGING:
                    this.diggingAnimationState.start(this.tickCount);
                    break;
                case ROARING:
                    this.roarAnimationState.start(this.tickCount);
                    break;
                case SNIFFING:
                    this.sniffAnimationState.start(this.tickCount);
                    break;
            }
        }
        super.onSyncedDataUpdated(accessor);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean ignoreExplosion(final Explosion explosion) {
        return isDiggingOrEmerging();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected Brain<Warden> makeBrain(final Brain.Packed packedBrain) {
        return BRAIN_PROVIDER.makeBrain(this, packedBrain);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public Brain<Warden> getBrain() {
        return super.getBrain();
    }

    @Override // net.minecraft.world.entity.Entity
    public void updateDynamicGameEventListener(final BiConsumer<DynamicGameEventListener<?>, ServerLevel> action) {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            action.accept(this.dynamicGameEventListener, serverLevel);
        }
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean canAttack(final LivingEntity target) {
        return canTargetEntity(target);
    }

    @Contract("null->false")
    public boolean canTargetEntity(final Entity entity) {
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity) entity;
            if (level() == entity.level() && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity) && !isAlliedTo(entity) && !livingEntity.is((LivingEntity) EntityTypes.ARMOR_STAND) && !livingEntity.is((LivingEntity) EntityTypes.WARDEN) && !livingEntity.isInvulnerable() && !livingEntity.isDeadOrDying() && level().getWorldBorder().isWithinBounds(livingEntity.getBoundingBox())) {
                return true;
            }
        }
        return false;
    }

    public static void applyDarknessAround(final ServerLevel level, final Vec3 position, final Entity source, final int darknessRadius) {
        MobEffectInstance darkness = new MobEffectInstance(MobEffects.DARKNESS, 260, 0, false, false);
        MobEffectUtil.addEffectToPlayersAround(level, source, position, darknessRadius, darkness, 200);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("anger", AngerManagement.codec(this::canTargetEntity), this.angerManagement);
        output.store(VibrationSystem.Data.NBT_TAG_KEY, VibrationSystem.Data.CODEC, this.vibrationData);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.angerManagement = (AngerManagement) input.read("anger", AngerManagement.codec(this::canTargetEntity)).orElseGet(() -> {
            return new AngerManagement(this::canTargetEntity, Collections.emptyList());
        });
        syncClientAngerLevel();
        this.vibrationData = (VibrationSystem.Data) input.read(VibrationSystem.Data.NBT_TAG_KEY, VibrationSystem.Data.CODEC).orElseGet(VibrationSystem.Data::new);
    }

    private void playListeningSound() {
        if (!hasPose(Pose.ROARING)) {
            playSound(getAngerLevel().getListeningSound(), 10.0f, getVoicePitch());
        }
    }

    public AngerLevel getAngerLevel() {
        return AngerLevel.byAnger(getActiveAnger());
    }

    private int getActiveAnger() {
        return this.angerManagement.getActiveAnger(getTarget());
    }

    public void clearAnger(final Entity entity) {
        this.angerManagement.clearAnger(entity);
    }

    public void increaseAngerAt(final Entity entity) {
        increaseAngerAt(entity, 35, true);
    }

    @VisibleForTesting
    public void increaseAngerAt(final Entity entity, final int amount, final boolean playSound) {
        if (!isNoAi() && canTargetEntity(entity)) {
            WardenAi.setDigCooldown(this);
            boolean maybeSwitchTarget = !(getTarget() instanceof Player);
            int newAnger = this.angerManagement.increaseAnger(entity, amount);
            if ((entity instanceof Player) && maybeSwitchTarget && AngerLevel.byAnger(newAnger).isAngry()) {
                getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
            }
            if (playSound) {
                playListeningSound();
            }
        }
    }

    public Optional<LivingEntity> getEntityAngryAt() {
        if (getAngerLevel().isAngry()) {
            return this.angerManagement.getActiveEntity();
        }
        return Optional.empty();
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Targeting
    public LivingEntity getTarget() {
        return getTargetFromBrain();
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean removeWhenFarAway(final double distSqr) {
        return false;
    }

    @Override // net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        getBrain().setMemoryWithExpiry(MemoryModuleType.DIG_COOLDOWN, Unit.INSTANCE, 1200L);
        if (spawnReason == EntitySpawnReason.TRIGGERED) {
            setPose(Pose.EMERGING);
            getBrain().setMemoryWithExpiry(MemoryModuleType.IS_EMERGING, Unit.INSTANCE, WardenAi.EMERGE_DURATION);
            playSound(SoundEvents.WARDEN_AGITATED, 5.0f, 1.0f);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        boolean wasHurt = super.hurtServer(level, source, damage);
        if (!isNoAi() && !isDiggingOrEmerging()) {
            Entity attacker = source.getEntity();
            increaseAngerAt(attacker, AngerLevel.ANGRY.getMinimumAnger() + 20, false);
            if (this.brain.getMemory(MemoryModuleType.ATTACK_TARGET).isEmpty() && (attacker instanceof LivingEntity)) {
                LivingEntity livingAttacker = (LivingEntity) attacker;
                if (source.isDirect() || closerThan(livingAttacker, 5.0d)) {
                    setAttackTarget(livingAttacker);
                }
            }
        }
        return wasHurt;
    }

    public void setAttackTarget(final LivingEntity target) {
        getBrain().eraseMemory(MemoryModuleType.ROAR_TARGET);
        getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.ATTACK_TARGET, (MemoryModuleType) target);
        getBrain().eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
        SonicBoom.setCooldown(this, 200);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        EntityDimensions dimensions = super.getDefaultDimensions(pose);
        if (isDiggingOrEmerging()) {
            return EntityDimensions.fixed(dimensions.width(), 1.0f);
        }
        return dimensions;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean isPushable() {
        return !isDiggingOrEmerging() && super.isPushable();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void doPush(final Entity entity) {
        if (!isNoAi() && !getBrain().hasMemoryValue(MemoryModuleType.TOUCH_COOLDOWN)) {
            getBrain().setMemoryWithExpiry(MemoryModuleType.TOUCH_COOLDOWN, Unit.INSTANCE, 20L);
            increaseAngerAt(entity);
            WardenAi.setDisturbanceLocation(this, entity.blockPosition());
        }
        super.doPush(entity);
    }

    @VisibleForTesting
    public AngerManagement getAngerManagement() {
        return this.angerManagement;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public PathNavigation createNavigation(final Level level) {
        return new GroundPathNavigation(this, this, level) { // from class: net.minecraft.world.entity.monster.warden.Warden.1
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.world.entity.ai.navigation.GroundPathNavigation, net.minecraft.world.entity.ai.navigation.PathNavigation
            protected PathFinder createPathFinder(final int maxVisitedNodes) {
                this.nodeEvaluator = new WalkNodeEvaluator();
                return new PathFinder(this, this.nodeEvaluator, maxVisitedNodes) { // from class: net.minecraft.world.entity.monster.warden.Warden.1.1
                    {
                        Objects.requireNonNull(this);
                    }

                    @Override // net.minecraft.world.level.pathfinder.PathFinder
                    protected float distance(final Node from, final Node to) {
                        return from.distanceToXZ(to);
                    }
                };
            }
        };
    }

    @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem
    public VibrationSystem.Data getVibrationData() {
        return this.vibrationData;
    }

    @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem
    public VibrationSystem.User getVibrationUser() {
        return this.vibrationUser;
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/warden/Warden$VibrationUser.class */
    private class VibrationUser implements VibrationSystem.User {
        private static final int GAME_EVENT_LISTENER_RANGE = 16;
        private final PositionSource positionSource;
        final /* synthetic */ Warden this$0;

        private VibrationUser(final Warden this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.positionSource = new EntityPositionSource(this.this$0, this.this$0.getEyeHeight());
        }

        @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem.User
        public int getListenerRadius() {
            return 16;
        }

        @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem.User
        public PositionSource getPositionSource() {
            return this.positionSource;
        }

        @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem.User
        public TagKey<GameEvent> getListenableEvents() {
            return GameEventTags.WARDEN_CAN_LISTEN;
        }

        @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem.User
        public boolean canTriggerAvoidVibration() {
            return true;
        }

        @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem.User
        public boolean canReceiveVibration(final ServerLevel level, final BlockPos pos, final Holder<GameEvent> event, final GameEvent.Context context) {
            if (this.this$0.isNoAi() || this.this$0.isDeadOrDying() || this.this$0.getBrain().hasMemoryValue(MemoryModuleType.VIBRATION_COOLDOWN) || this.this$0.isDiggingOrEmerging() || !level.getWorldBorder().isWithinBounds(pos)) {
                return false;
            }
            Entity sourceEntity = context.sourceEntity();
            if (sourceEntity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) sourceEntity;
                if (!this.this$0.canTargetEntity(livingEntity)) {
                    return false;
                }
            }
            return true;
        }

        @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem.User
        public void onReceiveVibration(final ServerLevel level, final BlockPos pos, final Holder<GameEvent> event, final Entity sourceEntity, final Entity projectileOwner, final float receivingDistance) {
            if (!this.this$0.isDeadOrDying()) {
                this.this$0.brain.setMemoryWithExpiry(MemoryModuleType.VIBRATION_COOLDOWN, Unit.INSTANCE, 40L);
                level.broadcastEntityEvent(this.this$0, (byte) 61);
                this.this$0.playSound(SoundEvents.WARDEN_TENDRIL_CLICKS, 5.0f, this.this$0.getVoicePitch());
                BlockPos suspiciousPos = pos;
                Entity responsibleEntity = sourceEntity;
                if (projectileOwner != null) {
                    if (this.this$0.closerThan(projectileOwner, 30.0d)) {
                        if (this.this$0.getBrain().hasMemoryValue(MemoryModuleType.RECENT_PROJECTILE)) {
                            if (this.this$0.canTargetEntity(projectileOwner)) {
                                suspiciousPos = projectileOwner.blockPosition();
                            }
                            this.this$0.increaseAngerAt(projectileOwner);
                        } else {
                            this.this$0.increaseAngerAt(projectileOwner, 10, true);
                        }
                    }
                    this.this$0.getBrain().setMemoryWithExpiry(MemoryModuleType.RECENT_PROJECTILE, Unit.INSTANCE, 100L);
                } else {
                    Entity lastDamagingEntity = SculkShriekerBlockEntity.getLastDamagingEntity(sourceEntity);
                    if (lastDamagingEntity != null) {
                        responsibleEntity = lastDamagingEntity;
                    }
                    this.this$0.increaseAngerAt(responsibleEntity);
                }
                if (!this.this$0.getAngerLevel().isAngry()) {
                    Optional<LivingEntity> activeEntity = this.this$0.angerManagement.getActiveEntity();
                    if (projectileOwner != null || activeEntity.isEmpty() || activeEntity.get() == responsibleEntity) {
                        WardenAi.setDisturbanceLocation(this.this$0, suspiciousPos);
                    }
                }
            }
        }
    }
}
