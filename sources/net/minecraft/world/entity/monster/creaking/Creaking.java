package net.minecraft.world.entity.monster.creaking;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.JumpControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.StandardLookControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CreakingHeartBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CreakingHeartBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.CreakingHeartState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/creaking/Creaking.class */
public class Creaking extends Monster {
    private static final EntityDataAccessor<Boolean> CAN_MOVE = SynchedEntityData.defineId(Creaking.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_ACTIVE = SynchedEntityData.defineId(Creaking.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_TEARING_DOWN = SynchedEntityData.defineId(Creaking.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<BlockPos>> HOME_POS = SynchedEntityData.defineId(Creaking.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    private static final Brain.Provider<Creaking> BRAIN_PROVIDER = Brain.provider(List.of(SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_PLAYERS), CreakingAi::getActivities);
    private static final int ATTACK_ANIMATION_DURATION = 15;
    private static final int MAX_HEALTH = 1;
    private static final float ATTACK_DAMAGE = 3.0f;
    private static final float FOLLOW_RANGE = 32.0f;
    private static final float ACTIVATION_RANGE_SQ = 144.0f;
    public static final int ATTACK_INTERVAL = 40;
    private static final float MOVEMENT_SPEED_WHEN_FIGHTING = 0.4f;
    public static final float SPEED_MULTIPLIER_WHEN_IDLING = 0.3f;
    public static final int CREAKING_ORANGE = 16545810;
    public static final int CREAKING_GRAY = 6250335;
    public static final int INVULNERABILITY_ANIMATION_DURATION = 8;
    public static final int TWITCH_DEATH_DURATION = 45;
    private static final int MAX_PLAYER_STUCK_COUNTER = 4;
    private int attackAnimationRemainingTicks;
    public final AnimationState attackAnimationState;
    public final AnimationState invulnerabilityAnimationState;
    public final AnimationState deathAnimationState;
    private int invulnerabilityAnimationRemainingTicks;
    private boolean eyesGlowing;
    private int nextFlickerTime;
    private int playerStuckCounter;

    public Creaking(final EntityType<? extends Creaking> type, final Level level) {
        super(type, level);
        this.attackAnimationState = new AnimationState();
        this.invulnerabilityAnimationState = new AnimationState();
        this.deathAnimationState = new AnimationState();
        this.lookControl = new CreakingLookControl(this, this);
        this.moveControl = new CreakingMoveControl(this);
        this.jumpControl = new CreakingJumpControl(this, this);
        GroundPathNavigation navigation = (GroundPathNavigation) getNavigation();
        navigation.setCanFloat(true);
        this.xpReward = 0;
    }

    public void setTransient(final BlockPos pos) {
        setHomePos(pos);
        setPathfindingMalus(PathType.DAMAGING, 8.0f);
        setPathfindingMalus(PathType.POWDER_SNOW, 8.0f);
        setPathfindingMalus(PathType.LAVA, 8.0f);
        setPathfindingMalus(PathType.FIRE, 0.0f);
        setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, 0.0f);
    }

    public boolean isHeartBound() {
        return getHomePos() != null;
    }

    @Override // net.minecraft.world.entity.Mob
    protected BodyRotationControl createBodyControl() {
        return new CreakingBodyRotationControl(this, this);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected Brain<Creaking> makeBrain(final Brain.Packed packedBrain) {
        return BRAIN_PROVIDER.makeBrain(this, packedBrain);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(CAN_MOVE, true);
        entityData.define(IS_ACTIVE, false);
        entityData.define(IS_TEARING_DOWN, false);
        entityData.define(HOME_POS, Optional.empty());
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 1.0d).add(Attributes.MOVEMENT_SPEED, 0.4000000059604645d).add(Attributes.ATTACK_DAMAGE, 3.0d).add(Attributes.FOLLOW_RANGE, 32.0d).add(Attributes.STEP_HEIGHT, 1.0625d);
    }

    public boolean canMove() {
        return ((Boolean) this.entityData.get(CAN_MOVE)).booleanValue();
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean doHurtTarget(final ServerLevel level, final Entity target) {
        if (!(target instanceof LivingEntity)) {
            return false;
        }
        this.attackAnimationRemainingTicks = 15;
        level().broadcastEntityEvent(this, (byte) 4);
        return super.doHurtTarget(level, target);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        BlockPos homePos = getHomePos();
        if (homePos == null || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurtServer(level, source, damage);
        }
        if (isInvulnerableTo(level, source) || this.invulnerabilityAnimationRemainingTicks > 0 || isDeadOrDying()) {
            return false;
        }
        Player responsiblePlayer = blameSourceForDamage(source);
        Entity directEntity = source.getDirectEntity();
        if (!(directEntity instanceof LivingEntity) && !(directEntity instanceof Projectile) && responsiblePlayer == null) {
            return false;
        }
        this.invulnerabilityAnimationRemainingTicks = 8;
        level().broadcastEntityEvent(this, (byte) 66);
        gameEvent(GameEvent.ENTITY_ACTION);
        BlockEntity blockEntity = level().getBlockEntity(homePos);
        if (blockEntity instanceof CreakingHeartBlockEntity) {
            CreakingHeartBlockEntity creakingHeartBlockEntity = (CreakingHeartBlockEntity) blockEntity;
            if (creakingHeartBlockEntity.isProtector(this)) {
                if (responsiblePlayer != null) {
                    creakingHeartBlockEntity.creakingHurt();
                }
                playHurtSound(source);
                return true;
            }
            return true;
        }
        return true;
    }

    public Player blameSourceForDamage(final DamageSource source) {
        resolveMobResponsibleForDamage(source);
        return resolvePlayerResponsibleForDamage(source);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean isPushable() {
        return super.isPushable() && canMove();
    }

    @Override // net.minecraft.world.entity.Entity
    public void push(final double xa, final double ya, final double za) {
        if (!canMove()) {
            return;
        }
        super.push(xa, ya, za);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public Brain<Creaking> getBrain() {
        return super.getBrain();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("creakingBrain");
        getBrain().tick((ServerLevel) level(), this);
        profiler.pop();
        CreakingAi.updateActivity(this);
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        if (this.invulnerabilityAnimationRemainingTicks > 0) {
            this.invulnerabilityAnimationRemainingTicks--;
        }
        if (this.attackAnimationRemainingTicks > 0) {
            this.attackAnimationRemainingTicks--;
        }
        if (!level().isClientSide()) {
            boolean canMove = ((Boolean) this.entityData.get(CAN_MOVE)).booleanValue();
            boolean nowCanMove = checkCanMove();
            if (nowCanMove != canMove) {
                gameEvent(GameEvent.ENTITY_ACTION);
                if (nowCanMove) {
                    makeSound(SoundEvents.CREAKING_UNFREEZE);
                } else {
                    stopInPlace();
                    makeSound(SoundEvents.CREAKING_FREEZE);
                }
            }
            this.entityData.set(CAN_MOVE, Boolean.valueOf(nowCanMove));
        }
        super.aiStep();
    }

    /* JADX WARN: Removed duplicated region for block: B:14:0x003d  */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void tick() {
        /*
            r3 = this;
            r0 = r3
            net.minecraft.world.level.Level r0 = r0.level()
            boolean r0 = r0.isClientSide()
            if (r0 != 0) goto L42
            r0 = r3
            net.minecraft.core.BlockPos r0 = r0.getHomePos()
            r4 = r0
            r0 = r4
            if (r0 == 0) goto L42
            r0 = r3
            net.minecraft.world.level.Level r0 = r0.level()
            r1 = r4
            net.minecraft.world.level.block.entity.BlockEntity r0 = r0.getBlockEntity(r1)
            r7 = r0
            r0 = r7
            boolean r0 = r0 instanceof net.minecraft.world.level.block.entity.CreakingHeartBlockEntity
            if (r0 == 0) goto L37
            r0 = r7
            net.minecraft.world.level.block.entity.CreakingHeartBlockEntity r0 = (net.minecraft.world.level.block.entity.CreakingHeartBlockEntity) r0
            r6 = r0
            r0 = r6
            r1 = r3
            boolean r0 = r0.isProtector(r1)
            if (r0 == 0) goto L37
            r0 = 1
            goto L38
        L37:
            r0 = 0
        L38:
            r5 = r0
            r0 = r5
            if (r0 != 0) goto L42
            r0 = r3
            r1 = 0
            r0.setHealth(r1)
        L42:
            r0 = r3
            super.tick()
            r0 = r3
            net.minecraft.world.level.Level r0 = r0.level()
            boolean r0 = r0.isClientSide()
            if (r0 == 0) goto L58
            r0 = r3
            r0.setupAnimationStates()
            r0 = r3
            r0.checkEyeBlink()
        L58:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.monster.creaking.Creaking.tick():void");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void tickDeath() {
        if (isHeartBound() && isTearingDown()) {
            this.deathTime++;
            if (!level().isClientSide() && this.deathTime > 45 && !isRemoved()) {
                tearDown();
                return;
            }
            return;
        }
        super.tickDeath();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected void updateWalkAnimation(final float distance) {
        float targetSpeed = Math.min(distance * 25.0f, 3.0f);
        this.walkAnimation.update(targetSpeed, 0.4f, 1.0f);
    }

    private void setupAnimationStates() {
        this.attackAnimationState.animateWhen(this.attackAnimationRemainingTicks > 0, this.tickCount);
        this.invulnerabilityAnimationState.animateWhen(this.invulnerabilityAnimationRemainingTicks > 0, this.tickCount);
        this.deathAnimationState.animateWhen(isTearingDown(), this.tickCount);
    }

    public void tearDown() {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            AABB box = getBoundingBox();
            Vec3 center = box.getCenter();
            double xSpread = box.getXsize() * 0.3d;
            double ySpread = box.getYsize() * 0.3d;
            double zSpread = box.getZsize() * 0.3d;
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK_CRUMBLE, Blocks.PALE_OAK_WOOD.defaultBlockState()), center.x, center.y, center.z, 100, xSpread, ySpread, zSpread, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK_CRUMBLE, Blocks.CREAKING_HEART.defaultBlockState().setValue(CreakingHeartBlock.STATE, CreakingHeartState.AWAKE)), center.x, center.y, center.z, 10, xSpread, ySpread, zSpread, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
        makeSound(getDeathSound());
        remove(Entity.RemovalReason.DISCARDED);
    }

    public void creakingDeathEffects(final DamageSource source) {
        blameSourceForDamage(source);
        die(source);
        makeSound(SoundEvents.CREAKING_TWITCH);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 66) {
            this.invulnerabilityAnimationRemainingTicks = 8;
            playHurtSound(damageSources().generic());
        } else if (id == 4) {
            this.attackAnimationRemainingTicks = 15;
            playAttackSound();
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean fireImmune() {
        return isHeartBound() || super.fireImmune();
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean canUsePortal(final boolean ignorePassenger) {
        return !isHeartBound() && super.canUsePortal(ignorePassenger);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public PathNavigation createNavigation(final Level level) {
        return new CreakingPathNavigation(this, this, level);
    }

    public boolean playerIsStuckInYou() {
        List<Player> players = (List) this.brain.getMemory(MemoryModuleType.NEAREST_PLAYERS).orElse(List.of());
        if (players.isEmpty()) {
            this.playerStuckCounter = 0;
            return false;
        }
        AABB ownBox = getBoundingBox();
        for (Player player : players) {
            if (ownBox.contains(player.getEyePosition())) {
                this.playerStuckCounter++;
                return this.playerStuckCounter > 4;
            }
        }
        this.playerStuckCounter = 0;
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        input.read("home_pos", BlockPos.CODEC).ifPresent(this::setTransient);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.storeNullable("home_pos", BlockPos.CODEC, getHomePos());
    }

    public void setHomePos(final BlockPos pos) {
        this.entityData.set(HOME_POS, Optional.of(pos));
    }

    public BlockPos getHomePos() {
        return (BlockPos) ((Optional) this.entityData.get(HOME_POS)).orElse(null);
    }

    public void setTearingDown() {
        this.entityData.set(IS_TEARING_DOWN, true);
    }

    public boolean isTearingDown() {
        return ((Boolean) this.entityData.get(IS_TEARING_DOWN)).booleanValue();
    }

    public boolean hasGlowingEyes() {
        return this.eyesGlowing;
    }

    public void checkEyeBlink() {
        if (this.deathTime > this.nextFlickerTime) {
            this.nextFlickerTime = this.deathTime + getRandom().nextIntBetweenInclusive(this.eyesGlowing ? 2 : this.deathTime / 4, this.eyesGlowing ? 8 : this.deathTime / 2);
            this.eyesGlowing = !this.eyesGlowing;
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void playAttackSound() {
        makeSound(SoundEvents.CREAKING_ATTACK);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        if (isActive()) {
            return null;
        }
        return SoundEvents.CREAKING_AMBIENT;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    public SoundEvent getHurtSound(final DamageSource source) {
        return isHeartBound() ? SoundEvents.CREAKING_SWAY : super.getHurtSound(source);
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.CREAKING_DEATH;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
        playSound(SoundEvents.CREAKING_STEP, 0.15f, 1.0f);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Targeting
    public LivingEntity getTarget() {
        return getTargetFromBrain();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void knockback(final double power, final double xd, final double zd, final DamageSource source, final float damage, final boolean comesFromEffect) {
        if (!canMove()) {
            return;
        }
        super.knockback(power, xd, zd, source, damage, comesFromEffect);
    }

    public boolean checkCanMove() {
        List<Player> players = (List) this.brain.getMemory(MemoryModuleType.NEAREST_PLAYERS).orElse(List.of());
        boolean active = isActive();
        if (players.isEmpty()) {
            if (active) {
                deactivate();
                return true;
            }
            return true;
        }
        boolean hasPotentialTarget = false;
        for (Player player : players) {
            if (canAttack(player) && !isAlliedTo(player)) {
                hasPotentialTarget = true;
                if (!active || LivingEntity.PLAYER_NOT_WEARING_DISGUISE_ITEM.test(player)) {
                    if (!isLookingAtMe(player, 0.5d, false, true, getEyeY(), getY() + (0.5d * getScale()), (getEyeY() + getY()) / 2.0d)) {
                        continue;
                    } else if (active) {
                        return false;
                    } else {
                        if (player.distanceToSqr(this) < 144.0d) {
                            activate(player);
                            return false;
                        }
                    }
                }
            }
        }
        if (!hasPotentialTarget && active) {
            deactivate();
            return true;
        }
        return true;
    }

    public void activate(final Player player) {
        getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.ATTACK_TARGET, (MemoryModuleType) player);
        gameEvent(GameEvent.ENTITY_ACTION);
        makeSound(SoundEvents.CREAKING_ACTIVATE);
        setIsActive(true);
    }

    public void deactivate() {
        getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
        gameEvent(GameEvent.ENTITY_ACTION);
        makeSound(SoundEvents.CREAKING_DEACTIVATE);
        setIsActive(false);
    }

    public void setIsActive(final boolean active) {
        this.entityData.set(IS_ACTIVE, Boolean.valueOf(active));
    }

    public boolean isActive() {
        return ((Boolean) this.entityData.get(IS_ACTIVE)).booleanValue();
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.PathfinderMob
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        return 0.0f;
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/creaking/Creaking$CreakingLookControl.class */
    private class CreakingLookControl extends StandardLookControl {
        final /* synthetic */ Creaking this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public CreakingLookControl(final Creaking this$0, final Creaking creaking) {
            super(creaking);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.control.StandardLookControl, net.minecraft.world.entity.ai.control.LookControl
        public void tick() {
            if (this.this$0.canMove()) {
                super.tick();
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/creaking/Creaking$CreakingMoveControl.class */
    private static class CreakingMoveControl<T extends Creaking> extends MoveControl<T> {
        public CreakingMoveControl(final T creaking) {
            super(creaking);
        }

        @Override // net.minecraft.world.entity.ai.control.MoveControl
        public void tick() {
            if (((Creaking) this.mob).canMove()) {
                super.tick();
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/creaking/Creaking$CreakingJumpControl.class */
    private class CreakingJumpControl extends JumpControl {
        final /* synthetic */ Creaking this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public CreakingJumpControl(final Creaking this$0, final Creaking creaking) {
            super(creaking);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.control.JumpControl
        public void tick() {
            if (this.this$0.canMove()) {
                super.tick();
            } else {
                this.this$0.setJumping(false);
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/creaking/Creaking$CreakingBodyRotationControl.class */
    private class CreakingBodyRotationControl extends BodyRotationControl {
        final /* synthetic */ Creaking this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public CreakingBodyRotationControl(final Creaking this$0, final Creaking creaking) {
            super(creaking);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.control.BodyRotationControl
        public void clientTick() {
            if (this.this$0.canMove()) {
                super.clientTick();
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/creaking/Creaking$HomeNodeEvaluator.class */
    private class HomeNodeEvaluator extends WalkNodeEvaluator {
        private static final int MAX_DISTANCE_TO_HOME_SQ = 1024;
        final /* synthetic */ Creaking this$0;

        private HomeNodeEvaluator(final Creaking this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.level.pathfinder.WalkNodeEvaluator, net.minecraft.world.level.pathfinder.NodeEvaluator
        public PathType getPathType(final PathfindingContext context, final int x, final int y, final int z) {
            BlockPos homePos = this.this$0.getHomePos();
            if (homePos == null) {
                return super.getPathType(context, x, y, z);
            }
            double homeDistance = homePos.distSqr(new Vec3i(x, y, z));
            if (homeDistance > 1024.0d && homeDistance >= homePos.distSqr(context.mobPosition())) {
                return PathType.BLOCKED;
            }
            return super.getPathType(context, x, y, z);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/creaking/Creaking$CreakingPathNavigation.class */
    private class CreakingPathNavigation extends GroundPathNavigation {
        final /* synthetic */ Creaking this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public CreakingPathNavigation(final Creaking this$0, final Creaking mob, final Level level) {
            super(mob, level);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.navigation.PathNavigation
        public void tick() {
            if (this.this$0.canMove()) {
                super.tick();
            }
        }

        @Override // net.minecraft.world.entity.ai.navigation.GroundPathNavigation, net.minecraft.world.entity.ai.navigation.PathNavigation
        protected PathFinder createPathFinder(final int maxVisitedNodes) {
            this.nodeEvaluator = new HomeNodeEvaluator(this.this$0);
            this.nodeEvaluator.setCanPassDoors(true);
            return new PathFinder(this.nodeEvaluator, maxVisitedNodes);
        }
    }
}
