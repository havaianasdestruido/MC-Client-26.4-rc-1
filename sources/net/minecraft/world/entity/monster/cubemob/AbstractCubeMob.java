package net.minecraft.world.entity.monster.cubemob;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.EnumSet;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.ConversionType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/cubemob/AbstractCubeMob.class */
public abstract class AbstractCubeMob extends AgeableMob {
    protected static final EntityDataAccessor<Integer> ID_SIZE = SynchedEntityData.defineId(AbstractCubeMob.class, EntityDataSerializers.INT);
    public static final int MIN_SIZE = 1;
    public static final int MAX_SIZE = 127;
    public static final int MAX_NATURAL_SIZE = 4;
    private static final boolean DEFAULT_WAS_ON_GROUND = false;
    public float targetSquish;
    public float squish;
    public float oSquish;
    private boolean wasOnGround;

    protected abstract void addBehaviourGoals();

    protected abstract void addTargetingGoals();

    protected abstract ParticleOptions getParticleType();

    protected abstract SoundEvent getJumpSound();

    @Override // net.minecraft.world.entity.LivingEntity
    protected abstract SoundEvent getHurtSound(final DamageSource source);

    @Override // net.minecraft.world.entity.LivingEntity
    protected abstract SoundEvent getDeathSound();

    protected abstract SoundEvent getSquishSound();

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractCubeMob(final EntityType<? extends AbstractCubeMob> type, final Level level) {
        super(type, level);
        this.wasOnGround = false;
        fixupDimensions();
        this.moveControl = new CubeMobMoveControl(this);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.goalSelector.addGoal(1, new CubeMobFloatGoal(this));
        this.goalSelector.addGoal(4, new CubeMobRandomDirectionGoal(this));
        this.goalSelector.addGoal(5, new CubeMobKeepOnJumpingGoal(this));
        addBehaviourGoals();
        addTargetingGoals();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(ID_SIZE, 1);
    }

    @VisibleForTesting
    public void setSize(final int size, final boolean updateHealth) {
        int actualSize = Math.clamp(size, 1, 127);
        this.entityData.set(ID_SIZE, Integer.valueOf(actualSize));
        reapplyPosition();
        refreshDimensions();
        setCubeMobHealth(actualSize);
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.2f + (0.1f * actualSize));
        if (updateHealth) {
            setHealth(getMaxHealth());
        }
    }

    protected void setCubeMobHealth(final int actualSize) {
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(actualSize * actualSize);
    }

    public int getSize() {
        return ((Integer) this.entityData.get(ID_SIZE)).intValue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Size", getSize() - 1);
        output.putBoolean("wasOnGround", this.wasOnGround);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        setSize(input.getIntOr("Size", 0) + 1, false);
        super.readAdditionalSaveData(input);
        this.wasOnGround = input.getBooleanOr("wasOnGround", false);
    }

    public boolean isTiny() {
        return getSize() <= 1;
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        this.oSquish = this.squish;
        this.squish += (this.targetSquish - this.squish) * 0.5f;
        super.tick();
        if (onGround() && !this.wasOnGround) {
            float size = getDimensions(getPose()).width() * 2.0f;
            float radius = size / 2.0f;
            for (int i = 0; i < size * 16.0f; i++) {
                float dir = this.random.nextFloat() * 6.2831855f;
                float d = (this.random.nextFloat() * 0.5f) + 0.5f;
                float xd = Mth.sin(dir) * radius * d;
                float zd = Mth.cos(dir) * radius * d;
                ParticleOptions particleType = getParticleType();
                if (particleType != null) {
                    level().addParticle(particleType, getX() + xd, getY(), getZ() + zd, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                }
            }
            playSound(getSquishSound(), getSoundVolume(), (((this.random.nextFloat() - this.random.nextFloat()) * 0.2f) + 1.0f) / 0.8f);
            this.targetSquish = -0.5f;
        } else if (!onGround() && this.wasOnGround) {
            this.targetSquish = 1.0f;
        }
        this.wasOnGround = onGround();
        decreaseSquish();
    }

    protected void decreaseSquish() {
        this.targetSquish *= 0.6f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getJumpDelay() {
        return this.random.nextInt(20) + 10;
    }

    @Override // net.minecraft.world.entity.Entity
    public void refreshDimensions() {
        double oldX = getX();
        double oldY = getY();
        double oldZ = getZ();
        super.refreshDimensions();
        setPos(oldX, oldY, oldZ);
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        if (ID_SIZE.equals(accessor)) {
            refreshDimensions();
            setYRot(this.yHeadRot);
            this.yBodyRot = this.yHeadRot;
            if (isInWater() && this.random.nextInt(20) == 0) {
                doWaterSplashEffect();
            }
        }
        super.onSyncedDataUpdated(accessor);
    }

    @Override // net.minecraft.world.entity.Entity
    public EntityType<? extends AbstractCubeMob> getType() {
        return super.getType();
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void remove(final Entity.RemovalReason reason) {
        int size = getSize();
        if (!level().isClientSide() && size > 1 && isDeadOrDying()) {
            float width = getDimensions(getPose()).width();
            float xzCubeSpawnOffset = width / 2.0f;
            int halfSize = size / 2;
            int count = getSplitCount();
            PlayerTeam team = getTeam();
            for (int i = 0; i < count; i++) {
                float xd = ((i % 2) - 0.5f) * xzCubeSpawnOffset;
                float zd = ((i / 2) - 0.5f) * xzCubeSpawnOffset;
                convertTo(getType(), new ConversionParams(ConversionType.SPLIT_ON_DEATH, false, false, team), EntitySpawnReason.TRIGGERED, cubeMob -> {
                    setUpSplitCube(cubeMob, halfSize, xd, zd);
                });
            }
        }
        super.remove(reason);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setUpSplitCube(final AbstractCubeMob cubeMob, final int halfSize, final float xd, final float zd) {
        cubeMob.setSize(halfSize, true);
        cubeMob.snapTo(getX() + xd, getY() + 0.5d, getZ() + zd, this.random.nextFloat() * 360.0f, 0.0f);
    }

    protected int getSplitCount() {
        return 2 + this.random.nextInt(3);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void push(final Entity entity) {
        super.push(entity);
        if ((entity instanceof IronGolem) && canDealDamage()) {
            dealDamage((LivingEntity) entity);
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public void playerTouch(final Player player) {
        if (canDealDamage()) {
            dealDamage(player);
        }
    }

    protected void dealDamage(final LivingEntity target) {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            if (isAlive() && doTeamsAllowDamage(target) && isWithinMeleeAttackRange(target) && hasLineOfSight(target)) {
                DamageSource damageSource = damageSources().mobAttack(this);
                if (target.hurtServer(level2, damageSource, getAttackDamage())) {
                    playSound(SoundEvents.SLIME_ATTACK, 1.0f, ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f) + 1.0f);
                    EnchantmentHelper.doPostAttackEffects(level2, target, damageSource);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public Vec3 getPassengerAttachmentPoint(final Entity passenger, final EntityDimensions dimensions, final float scale) {
        return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, dimensions.height() - ((0.015625d * getSize()) * scale), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    protected boolean canDealDamage() {
        return !isTiny() && isEffectiveAi();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public float getAttackDamage() {
        return (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/cubemob/AbstractCubeMob$CubeMobMoveControl.class */
    protected static class CubeMobMoveControl<T extends AbstractCubeMob> extends MoveControl<T> {
        private float yRot;
        private int jumpDelay;
        private boolean isAggressive;

        public CubeMobMoveControl(final T cubeMob) {
            super(cubeMob);
            this.yRot = (180.0f * cubeMob.getYRot()) / 3.1415927f;
        }

        public void setDirection(final float yRot, final boolean isAggressive) {
            this.yRot = yRot;
            this.isAggressive = isAggressive;
        }

        public void setWantedMovement(final double speedModifier) {
            this.speedModifier = speedModifier;
            this.operation = MoveControl.Operation.MOVE_TO;
        }

        @Override // net.minecraft.world.entity.ai.control.MoveControl
        public void tick() {
            ((AbstractCubeMob) this.mob).setYRot(rotlerp(((AbstractCubeMob) this.mob).getYRot(), this.yRot, 90.0f));
            ((AbstractCubeMob) this.mob).yHeadRot = ((AbstractCubeMob) this.mob).getYRot();
            ((AbstractCubeMob) this.mob).yBodyRot = ((AbstractCubeMob) this.mob).getYRot();
            if (this.operation != MoveControl.Operation.MOVE_TO) {
                ((AbstractCubeMob) this.mob).setZza(0.0f);
                return;
            }
            this.operation = MoveControl.Operation.WAIT;
            if (((AbstractCubeMob) this.mob).onGround()) {
                ((AbstractCubeMob) this.mob).setSpeed((float) (this.speedModifier * ((AbstractCubeMob) this.mob).getAttributeValue(Attributes.MOVEMENT_SPEED)));
                int i = this.jumpDelay;
                this.jumpDelay = i - 1;
                if (i <= 0) {
                    this.jumpDelay = ((AbstractCubeMob) this.mob).getJumpDelay();
                    if (this.isAggressive) {
                        this.jumpDelay /= 3;
                    }
                    ((AbstractCubeMob) this.mob).getJumpControl().jump();
                    if (((AbstractCubeMob) this.mob).doPlayJumpSound()) {
                        ((AbstractCubeMob) this.mob).playSound(((AbstractCubeMob) this.mob).getJumpSound(), ((AbstractCubeMob) this.mob).getSoundVolume(), ((AbstractCubeMob) this.mob).getSoundPitch());
                        return;
                    }
                    return;
                }
                ((AbstractCubeMob) this.mob).xxa = 0.0f;
                ((AbstractCubeMob) this.mob).zza = 0.0f;
                ((AbstractCubeMob) this.mob).setSpeed(0.0f);
                return;
            }
            ((AbstractCubeMob) this.mob).setSpeed((float) (this.speedModifier * ((AbstractCubeMob) this.mob).getAttributeValue(Attributes.MOVEMENT_SPEED)));
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return getType().getDimensions().scale(getSize());
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/cubemob/AbstractCubeMob$CubeMobAttackGoal.class */
    protected static class CubeMobAttackGoal extends Goal {
        private final AbstractCubeMob cubeMob;
        private int growTiredTimer;

        public CubeMobAttackGoal(final AbstractCubeMob cubeMob) {
            this.cubeMob = cubeMob;
            setFlags(EnumSet.of(Goal.Flag.LOOK));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            LivingEntity target = this.cubeMob.getTarget();
            if (target == null || !this.cubeMob.canAttack(target)) {
                return false;
            }
            return this.cubeMob.getMoveControl() instanceof CubeMobMoveControl;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.growTiredTimer = reducedTickDelay(300);
            super.start();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            LivingEntity target = this.cubeMob.getTarget();
            if (target == null || !this.cubeMob.canAttack(target)) {
                return false;
            }
            int i = this.growTiredTimer - 1;
            this.growTiredTimer = i;
            if (i <= 0) {
                return false;
            }
            return true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            LivingEntity target = this.cubeMob.getTarget();
            if (target != null) {
                this.cubeMob.lookAt(target, 10.0f, 10.0f);
            }
            MoveControl moveControl = this.cubeMob.getMoveControl();
            if (moveControl instanceof CubeMobMoveControl) {
                CubeMobMoveControl cubeMobMoveControl = (CubeMobMoveControl) moveControl;
                cubeMobMoveControl.setDirection(this.cubeMob.getYRot(), this.cubeMob.canDealDamage());
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/cubemob/AbstractCubeMob$CubeMobRandomDirectionGoal.class */
    private static class CubeMobRandomDirectionGoal extends Goal {
        private final AbstractCubeMob cubeMob;
        private float chosenDegrees;
        private int nextRandomizeTime;

        public CubeMobRandomDirectionGoal(final AbstractCubeMob cubeMob) {
            this.cubeMob = cubeMob;
            setFlags(EnumSet.of(Goal.Flag.LOOK));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return this.cubeMob.getTarget() == null && (this.cubeMob.onGround() || this.cubeMob.isInLiquid() || this.cubeMob.hasEffect(MobEffects.LEVITATION)) && (this.cubeMob.getMoveControl() instanceof CubeMobMoveControl);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            int i = this.nextRandomizeTime - 1;
            this.nextRandomizeTime = i;
            if (i <= 0) {
                this.nextRandomizeTime = adjustedTickDelay(40 + this.cubeMob.getRandom().nextInt(60));
                this.chosenDegrees = this.cubeMob.getRandom().nextInt(360);
            }
            MoveControl moveControl = this.cubeMob.getMoveControl();
            if (moveControl instanceof CubeMobMoveControl) {
                CubeMobMoveControl cubeMobMoveControl = (CubeMobMoveControl) moveControl;
                cubeMobMoveControl.setDirection(this.chosenDegrees, false);
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/cubemob/AbstractCubeMob$CubeMobFloatGoal.class */
    private static class CubeMobFloatGoal extends Goal {
        private final AbstractCubeMob cubeMob;

        public CubeMobFloatGoal(final AbstractCubeMob mob) {
            this.cubeMob = mob;
            setFlags(EnumSet.of(Goal.Flag.JUMP, Goal.Flag.MOVE));
            mob.getNavigation().setCanFloat(true);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return this.cubeMob.isInLiquid() && (this.cubeMob.getMoveControl() instanceof CubeMobMoveControl);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            if (this.cubeMob.getRandom().nextFloat() < 0.8f) {
                this.cubeMob.getJumpControl().jump();
            }
            MoveControl moveControl = this.cubeMob.getMoveControl();
            if (moveControl instanceof CubeMobMoveControl) {
                CubeMobMoveControl cubeMobMoveControl = (CubeMobMoveControl) moveControl;
                cubeMobMoveControl.setWantedMovement(1.2d);
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/cubemob/AbstractCubeMob$CubeMobKeepOnJumpingGoal.class */
    private static class CubeMobKeepOnJumpingGoal extends Goal {
        private final AbstractCubeMob cubeMob;

        public CubeMobKeepOnJumpingGoal(final AbstractCubeMob mob) {
            this.cubeMob = mob;
            setFlags(EnumSet.of(Goal.Flag.JUMP, Goal.Flag.MOVE));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return !this.cubeMob.isPassenger();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            MoveControl moveControl = this.cubeMob.getMoveControl();
            if (moveControl instanceof CubeMobMoveControl) {
                CubeMobMoveControl cubeMobMoveControl = (CubeMobMoveControl) moveControl;
                cubeMobMoveControl.setWantedMovement(1.0d);
            }
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void jumpFromGround() {
        Vec3 movement = getDeltaMovement();
        setDeltaMovement(movement.x, getJumpPower(), movement.z);
        this.needsSync = true;
    }

    @Override // net.minecraft.world.entity.Entity
    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public float getSoundVolume() {
        return 0.4f * getSize();
    }

    @Override // net.minecraft.world.entity.Mob
    public int getMaxHeadXRot() {
        return 0;
    }

    protected boolean doPlayJumpSound() {
        return getSize() > 0;
    }

    public float getSoundPitch() {
        float pitchAdjuster = isTiny() ? 1.4f : 0.8f;
        return (((this.random.nextFloat() - this.random.nextFloat()) * 0.2f) + 1.0f) * pitchAdjuster;
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public AbstractCubeMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return null;
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnReason, groupData);
        setSpawnSize(level, difficulty);
        return data;
    }

    protected void setSpawnSize(final ServerLevelAccessor level, final DifficultyInstance difficulty) {
        RandomSource random = level.getRandom();
        int sizeScale = random.nextInt(3);
        if (sizeScale < 2 && random.nextFloat() < 0.5f * difficulty.getSpecialMultiplier()) {
            sizeScale++;
        }
        int size = 1 << sizeScale;
        setSize(size, true);
    }
}
