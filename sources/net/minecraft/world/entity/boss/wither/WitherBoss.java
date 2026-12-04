package net.minecraft.world.entity.boss.wither;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge;
import net.minecraft.world.entity.projectile.throwableitemprojectile.IceBall;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/boss/wither/WitherBoss.class */
public class WitherBoss extends Monster implements RangedAttackMob {
    private static final int INVULNERABLE_TICKS = 220;
    private static final int DEFAULT_INVULNERABLE_TICKS = 0;
    private final float[] xRotHeads;
    private final float[] yRotHeads;
    private final float[] xRotOHeads;
    private final float[] yRotOHeads;
    private final int[] nextHeadUpdate;
    private final int[] idleHeadUpdates;
    private int destroyBlocksTick;
    private final ServerBossEvent bossEvent;
    private static final EntityDataAccessor<Integer> DATA_TARGET_A = SynchedEntityData.defineId(WitherBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_TARGET_B = SynchedEntityData.defineId(WitherBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_TARGET_C = SynchedEntityData.defineId(WitherBoss.class, EntityDataSerializers.INT);
    private static final List<EntityDataAccessor<Integer>> DATA_TARGETS = ImmutableList.of(DATA_TARGET_A, DATA_TARGET_B, DATA_TARGET_C);
    private static final EntityDataAccessor<Integer> DATA_ID_INV = SynchedEntityData.defineId(WitherBoss.class, EntityDataSerializers.INT);
    private static final TargetingConditions.Selector LIVING_ENTITY_SELECTOR = target, level -> {
        return !target.is((TagKey) EntityTypeTags.WITHER_FRIENDS) && target.attackable();
    };
    private static final TargetingConditions TARGETING_CONDITIONS = TargetingConditions.forCombat().range(20.0d).selector(LIVING_ENTITY_SELECTOR);

    public WitherBoss(final EntityType<? extends WitherBoss> type, final Level level) {
        super(type, level);
        this.xRotHeads = new float[2];
        this.yRotHeads = new float[2];
        this.xRotOHeads = new float[2];
        this.yRotOHeads = new float[2];
        this.nextHeadUpdate = new int[2];
        this.idleHeadUpdates = new int[2];
        this.bossEvent = (ServerBossEvent) Util.make(new ServerBossEvent(Mth.createInsecureUUID(this.random), getDisplayName(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS), e -> {
            e.setDarkenScreen(true);
        });
        this.moveControl = new FlyingMoveControl(this, 10, false);
        setHealth(getMaxHealth());
        this.xpReward = 50;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public PathNavigation createNavigation(final Level level) {
        FlyingPathNavigation flyingPathNavigation = new FlyingPathNavigation(this, level);
        flyingPathNavigation.setCanOpenDoors(false);
        flyingPathNavigation.setCanFloat(true);
        return flyingPathNavigation;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.goalSelector.addGoal(0, new WitherDoNothingGoal(this));
        this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0d, 40, 20.0f));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, 1.0d));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, LivingEntity.class, 0, false, false, LIVING_ENTITY_SELECTOR));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_TARGET_A, 0);
        entityData.define(DATA_TARGET_B, 0);
        entityData.define(DATA_TARGET_C, 0);
        entityData.define(DATA_ID_INV, 0);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Invul", getInvulnerableTicks());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setInvulnerableTicks(input.getIntOr("Invul", 0));
        if (hasCustomName()) {
            this.bossEvent.setName(getDisplayName());
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public void setCustomName(final Component name) {
        super.setCustomName(name);
        this.bossEvent.setName(getDisplayName());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return SoundEvents.WITHER_AMBIENT;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    public SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.WITHER_HURT;
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_DEATH;
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        Entity entity;
        Vec3 deltaMovement = getDeltaMovement().multiply(1.0d, 0.6d, 1.0d);
        if (!level().isClientSide() && getAlternativeTarget(0) > 0 && (entity = level().getEntity(getAlternativeTarget(0))) != null) {
            double yd = deltaMovement.y;
            if (getY() < entity.getY() || (!isPowered() && getY() < entity.getY() + 5.0d)) {
                double yd2 = Math.max((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, yd);
                yd = yd2 + (0.3d - (yd2 * 0.6000000238418579d));
            }
            deltaMovement = new Vec3(deltaMovement.x, yd, deltaMovement.z);
            Vec3 delta = new Vec3(entity.getX() - getX(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, entity.getZ() - getZ());
            if (delta.horizontalDistanceSqr() > 9.0d) {
                Vec3 scale = delta.normalize();
                deltaMovement = deltaMovement.add((scale.x * 0.3d) - (deltaMovement.x * 0.6d), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, (scale.z * 0.3d) - (deltaMovement.z * 0.6d));
            }
        }
        setDeltaMovement(deltaMovement);
        if (deltaMovement.horizontalDistanceSqr() > 0.05d) {
            setYRot((((float) Mth.atan2(deltaMovement.z, deltaMovement.x)) * 57.295776f) - 90.0f);
        }
        super.aiStep();
        for (int i = 0; i < 2; i++) {
            this.yRotOHeads[i] = this.yRotHeads[i];
            this.xRotOHeads[i] = this.xRotHeads[i];
        }
        for (int i2 = 0; i2 < 2; i2++) {
            int entityId = getAlternativeTarget(i2 + 1);
            Entity entity2 = null;
            if (entityId > 0) {
                entity2 = level().getEntity(entityId);
            }
            if (entity2 != null) {
                double hx = getHeadX(i2 + 1);
                double hy = getHeadY(i2 + 1);
                double hz = getHeadZ(i2 + 1);
                double xd = entity2.getX() - hx;
                double yd3 = entity2.getEyeY() - hy;
                double zd = entity2.getZ() - hz;
                double sd = Math.sqrt((xd * xd) + (zd * zd));
                float yRotD = ((float) (Mth.atan2(zd, xd) * 57.2957763671875d)) - 90.0f;
                float xRotD = (float) (-(Mth.atan2(yd3, sd) * 57.2957763671875d));
                this.xRotHeads[i2] = rotlerp(this.xRotHeads[i2], xRotD, 40.0f);
                this.yRotHeads[i2] = rotlerp(this.yRotHeads[i2], yRotD, 10.0f);
            } else {
                this.yRotHeads[i2] = rotlerp(this.yRotHeads[i2], this.yBodyRot, 10.0f);
            }
        }
        boolean isPowered = isPowered();
        for (int i3 = 0; i3 < 3; i3++) {
            double hx2 = getHeadX(i3);
            double hy2 = getHeadY(i3);
            double hz2 = getHeadZ(i3);
            float radius = 0.3f * getScale();
            level().addParticle(ParticleTypes.SMOKE, hx2 + (this.random.nextGaussian() * radius), hy2 + (this.random.nextGaussian() * radius), hz2 + (this.random.nextGaussian() * radius), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            if (isPowered && level().getRandom().nextInt(4) == 0) {
                level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0.7f, 0.7f, 0.5f), hx2 + (this.random.nextGaussian() * radius), hy2 + (this.random.nextGaussian() * radius), hz2 + (this.random.nextGaussian() * radius), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
        }
        if (getInvulnerableTicks() > 0) {
            float height = 3.3f * getScale();
            for (int i4 = 0; i4 < 3; i4++) {
                level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0.7f, 0.7f, 0.9f), getX() + this.random.nextGaussian(), getY() + (this.random.nextFloat() * height), getZ() + this.random.nextGaussian(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        if (getInvulnerableTicks() > 0) {
            int newCount = getInvulnerableTicks() - 1;
            this.bossEvent.setProgress(1.0f - (newCount / 220.0f));
            if (newCount <= 0) {
                level.explode((Entity) this, getX(), getEyeY(), getZ(), 7.0f, false, Level.ExplosionInteraction.MOB);
                if (!isSilent()) {
                    level.globalLevelEvent(LevelEvent.SOUND_WITHER_BOSS_SPAWN, blockPosition(), 0);
                }
            }
            setInvulnerableTicks(newCount);
            if (this.tickCount % 10 == 0) {
                healNaturally(10.0f);
                return;
            }
            return;
        }
        super.customServerAiStep(level);
        for (int i = 1; i < 3; i++) {
            if (this.tickCount >= this.nextHeadUpdate[i - 1]) {
                this.nextHeadUpdate[i - 1] = this.tickCount + 10 + this.random.nextInt(10);
                if (level.getDifficulty() == Difficulty.NORMAL || level.getDifficulty() == Difficulty.HARD) {
                    int[] iArr = this.idleHeadUpdates;
                    int i2 = i - 1;
                    int i3 = iArr[i2];
                    iArr[i2] = i3 + 1;
                    if (i3 > 15) {
                        double xt = Mth.nextDouble(this.random, getX() - 10.0d, getX() + 10.0d);
                        double yt = Mth.nextDouble(this.random, getY() - 5.0d, getY() + 5.0d);
                        double zt = Mth.nextDouble(this.random, getZ() - 10.0d, getZ() + 10.0d);
                        performRangedAttack(i + 1, xt, yt, zt, true);
                        this.idleHeadUpdates[i - 1] = 0;
                    }
                }
                int headTarget = getAlternativeTarget(i);
                if (headTarget > 0) {
                    LivingEntity current = (LivingEntity) level.getEntity(headTarget);
                    if (current == null || !canAttack(current) || distanceToSqr(current) > 900.0d || !hasLineOfSight(current)) {
                        setAlternativeTarget(i, 0);
                    } else {
                        performRangedAttack(i + 1, current);
                        this.nextHeadUpdate[i - 1] = this.tickCount + 40 + this.random.nextInt(20);
                        this.idleHeadUpdates[i - 1] = 0;
                    }
                } else {
                    List<LivingEntity> entities = level.getNearbyEntities(LivingEntity.class, TARGETING_CONDITIONS, this, getBoundingBox().inflate(20.0d, 8.0d, 20.0d));
                    if (!entities.isEmpty()) {
                        LivingEntity selected = entities.get(this.random.nextInt(entities.size()));
                        setAlternativeTarget(i, selected.getId());
                    }
                }
            }
        }
        if (getTarget() != null) {
            setAlternativeTarget(0, getTarget().getId());
        } else {
            setAlternativeTarget(0, 0);
        }
        if (this.destroyBlocksTick > 0) {
            this.destroyBlocksTick--;
            if (this.destroyBlocksTick == 0 && ((Boolean) level.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue()) {
                boolean destroyed = false;
                int width = Mth.floor((getBbWidth() / 2.0f) + 1.0f);
                int height = Mth.floor(getBbHeight());
                for (BlockPos blockPos : BlockPos.betweenClosed(getBlockX() - width, getBlockY(), getBlockZ() - width, getBlockX() + width, getBlockY() + height, getBlockZ() + width)) {
                    BlockState state = level.getBlockState(blockPos);
                    if (canDestroy(state)) {
                        destroyed = level.destroyBlock(blockPos, true, this) || destroyed;
                    }
                }
                if (destroyed && !isSilent()) {
                    level.levelEvent(null, LevelEvent.SOUND_WITHER_BLOCK_BREAK, blockPosition(), 0);
                }
            }
        }
        if (this.tickCount % 20 == 0) {
            healNaturally(1.0f);
        }
        this.bossEvent.setProgress(getHealth() / getMaxHealth());
    }

    public static boolean canDestroy(final BlockState state) {
        return (state.isAir() || state.is((TagKey) BlockTags.WITHER_IMMUNE)) ? false : true;
    }

    public void makeInvulnerable() {
        setInvulnerableTicks(220);
        this.bossEvent.setProgress(0.0f);
        setHealth(getMaxHealth() / 3.0f);
    }

    @Override // net.minecraft.world.entity.Entity
    public void makeStuckInBlock(final BlockState blockState, final Vec3 speedMultiplier) {
    }

    @Override // net.minecraft.world.entity.Entity
    public void startSeenByPlayer(final ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override // net.minecraft.world.entity.Entity
    public void stopSeenByPlayer(final ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    private double getHeadX(final int index) {
        if (index <= 0) {
            return getX();
        }
        float headAngle = (this.yBodyRot + (180 * (index - 1))) * 0.017453292f;
        float cos = Mth.cos(headAngle);
        return getX() + (cos * 1.3d * getScale());
    }

    private double getHeadY(final int index) {
        float height = index <= 0 ? 3.0f : 2.2f;
        return getY() + (height * getScale());
    }

    private double getHeadZ(final int index) {
        if (index <= 0) {
            return getZ();
        }
        float headAngle = (this.yBodyRot + (180 * (index - 1))) * 0.017453292f;
        float sin = Mth.sin(headAngle);
        return getZ() + (sin * 1.3d * getScale());
    }

    private float rotlerp(final float a, final float b, final float max) {
        float diff = Mth.wrapDegrees(b - a);
        if (diff > max) {
            diff = max;
        }
        if (diff < (-max)) {
            diff = -max;
        }
        return a + diff;
    }

    private void performRangedAttack(final int head, final LivingEntity target) {
        performRangedAttack(head, target.getX(), target.getY() + (target.getEyeHeight() * 0.5d), target.getZ(), head == 0 && this.random.nextFloat() < 0.001f);
    }

    private void performRangedAttack(final int head, final double tx, final double ty, final double tz, final boolean dangerous) {
        if (!isSilent()) {
            level().levelEvent(null, 1024, blockPosition(), 0);
        }
        double hx = getHeadX(head);
        double hy = getHeadY(head);
        double hz = getHeadZ(head);
        double xd = tx - hx;
        double yd = ty - hy;
        double zd = tz - hz;
        Vec3 direction = new Vec3(xd, yd, zd);
        WitherSkull entity = new WitherSkull(level(), this, direction.normalize());
        entity.setOwner(this);
        if (dangerous) {
            entity.setDangerous(true);
        }
        entity.setPos(hx, hy, hz);
        level().addFreshEntity(entity);
    }

    @Override // net.minecraft.world.entity.monster.RangedAttackMob
    public void performRangedAttack(final LivingEntity target, final float power) {
        performRangedAttack(0, target);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        if (isInvulnerableTo(level, source) || source.is(DamageTypeTags.WITHER_IMMUNE_TO) || (source.getEntity() instanceof WitherBoss)) {
            return false;
        }
        if (getInvulnerableTicks() > 0 && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        if (isPowered()) {
            Entity directEntity = source.getDirectEntity();
            if ((directEntity instanceof AbstractArrow) || (directEntity instanceof WindCharge) || (directEntity instanceof IceBall)) {
                return false;
            }
        }
        Entity sourceEntity = source.getEntity();
        if (sourceEntity != null && sourceEntity.is((TagKey) EntityTypeTags.WITHER_FRIENDS)) {
            return false;
        }
        if (this.destroyBlocksTick <= 0) {
            this.destroyBlocksTick = 20;
        }
        for (int i = 0; i < this.idleHeadUpdates.length; i++) {
            int[] iArr = this.idleHeadUpdates;
            int i2 = i;
            iArr[i2] = iArr[i2] + 3;
        }
        return super.hurtServer(level, source, damage);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void dropCustomDeathLoot(final ServerLevel level, final DamageSource source, final boolean killedByPlayer) {
        super.dropCustomDeathLoot(level, source, killedByPlayer);
        ItemEntity netherStar = spawnAtLocation(level, Items.NETHER_STAR);
        if (netherStar != null) {
            netherStar.setExtendedLifetime();
        }
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Entity
    public void checkDespawn() {
        if (level().getDifficulty() == Difficulty.PEACEFUL && !getType().isAllowedInPeaceful()) {
            discard();
        } else {
            this.noActionTime = 0;
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean addEffect(final MobEffectInstance newEffect, final Entity source) {
        return false;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 300.0d).add(Attributes.MOVEMENT_SPEED, 0.6000000238418579d).add(Attributes.FLYING_SPEED, 0.6000000238418579d).add(Attributes.FOLLOW_RANGE, 40.0d).add(Attributes.ARMOR, 4.0d);
    }

    public float[] getHeadYRots() {
        return this.yRotHeads;
    }

    public float[] getHeadXRots() {
        return this.xRotHeads;
    }

    public int getInvulnerableTicks() {
        return ((Integer) this.entityData.get(DATA_ID_INV)).intValue();
    }

    public void setInvulnerableTicks(final int invulnerableTicks) {
        this.entityData.set(DATA_ID_INV, Integer.valueOf(invulnerableTicks));
    }

    public int getAlternativeTarget(final int headIndex) {
        return ((Integer) this.entityData.get(DATA_TARGETS.get(headIndex))).intValue();
    }

    public void setAlternativeTarget(final int headIndex, final int entityId) {
        this.entityData.set(DATA_TARGETS.get(headIndex), Integer.valueOf(entityId));
    }

    public boolean isPowered() {
        return getHealth() <= getMaxHealth() / 2.0f;
    }

    @Override // net.minecraft.world.entity.Entity
    protected boolean canRide(final Entity vehicle) {
        return false;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean canUsePortal(final boolean ignorePassenger) {
        return false;
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/boss/wither/WitherBoss$WitherDoNothingGoal.class */
    private class WitherDoNothingGoal extends Goal {
        final /* synthetic */ WitherBoss this$0;

        public WitherDoNothingGoal(final WitherBoss this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP, Goal.Flag.LOOK));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return this.this$0.getInvulnerableTicks() > 0;
        }
    }
}
