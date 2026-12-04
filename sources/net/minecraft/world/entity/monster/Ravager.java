package net.minecraft.world.entity.monster;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/Ravager.class */
public class Ravager extends Raider {
    private static final Predicate<Entity> ROAR_TARGET_WITH_GRIEFING = entity -> {
        return !(entity instanceof Ravager) && entity.isAlive();
    };
    private static final Predicate<Entity> ROAR_TARGET_WITHOUT_GRIEFING = entity -> {
        return ROAR_TARGET_WITH_GRIEFING.test(entity) && !entity.is((Entity) EntityTypes.ARMOR_STAND);
    };
    private static final Predicate<LivingEntity> ROAR_TARGET_ON_CLIENT = e -> {
        return !(e instanceof Ravager) && e.isAlive() && e.isLocalInstanceAuthoritative();
    };
    private static final double BASE_MOVEMENT_SPEED = 0.3d;
    private static final double ATTACK_MOVEMENT_SPEED = 0.35d;
    private static final int STUNNED_COLOR = 8356754;
    private static final float STUNNED_COLOR_BLUE = 0.57254905f;
    private static final float STUNNED_COLOR_GREEN = 0.5137255f;
    private static final float STUNNED_COLOR_RED = 0.49803922f;
    public static final int ATTACK_DURATION = 10;
    public static final int STUN_DURATION = 40;
    private static final int DEFAULT_ATTACK_TICK = 0;
    private static final int DEFAULT_STUN_TICK = 0;
    private static final int DEFAULT_ROAR_TICK = 0;
    private int attackTick;
    private int stunnedTick;
    private int roarTick;

    public Ravager(final EntityType<? extends Ravager> type, final Level level) {
        super(type, level);
        this.attackTick = 0;
        this.stunnedTick = 0;
        this.roarTick = 0;
        this.xpReward = 20;
        setPathfindingMalus(PathType.LEAVES, 0.0f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.raid.Raider, net.minecraft.world.entity.monster.PatrollingMonster, net.minecraft.world.entity.Mob
    public void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0d, true));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.4d));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0f));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0f));
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this, Raider.class).setAlertOthers(new Class[0]));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Player.class, true));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal((Mob) this, AbstractVillager.class, true, target, level -> {
            return !target.isBaby();
        }));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal(this, IronGolem.class, true));
    }

    @Override // net.minecraft.world.entity.Mob
    protected void updateControlFlags() {
        boolean noController = !(getControllingPassenger() instanceof Mob) || getControllingPassenger().is((TagKey) EntityTypeTags.RAIDERS);
        boolean notInBoat = !(getVehicle() instanceof AbstractBoat);
        this.goalSelector.setControlFlag(Goal.Flag.MOVE, noController);
        this.goalSelector.setControlFlag(Goal.Flag.JUMP, noController && notInBoat);
        this.goalSelector.setControlFlag(Goal.Flag.LOOK, noController);
        this.goalSelector.setControlFlag(Goal.Flag.TARGET, noController);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 100.0d).add(Attributes.MOVEMENT_SPEED, BASE_MOVEMENT_SPEED).add(Attributes.KNOCKBACK_RESISTANCE, 0.75d).add(Attributes.ATTACK_DAMAGE, 12.0d).add(Attributes.ATTACK_KNOCKBACK, 1.5d).add(Attributes.FOLLOW_RANGE, 32.0d).add(Attributes.STEP_HEIGHT, 1.0d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.raid.Raider, net.minecraft.world.entity.monster.PatrollingMonster, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("AttackTick", this.attackTick);
        output.putInt("StunTick", this.stunnedTick);
        output.putInt("RoarTick", this.roarTick);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.raid.Raider, net.minecraft.world.entity.monster.PatrollingMonster, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.attackTick = input.getIntOr("AttackTick", 0);
        this.stunnedTick = input.getIntOr("StunTick", 0);
        this.roarTick = input.getIntOr("RoarTick", 0);
    }

    @Override // net.minecraft.world.entity.raid.Raider
    public SoundEvent getCelebrateSound() {
        return SoundEvents.RAVAGER_CELEBRATE;
    }

    @Override // net.minecraft.world.entity.Mob
    public int getMaxHeadYRot() {
        return 45;
    }

    @Override // net.minecraft.world.entity.raid.Raider, net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        super.aiStep();
        if (!isAlive()) {
            return;
        }
        if (isImmobile()) {
            getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        } else {
            double maxSpeed = getTarget() != null ? ATTACK_MOVEMENT_SPEED : BASE_MOVEMENT_SPEED;
            double baseValue = getAttribute(Attributes.MOVEMENT_SPEED).getBaseValue();
            getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(Mth.lerp(0.1d, baseValue, maxSpeed));
        }
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (this.horizontalCollision && ((Boolean) serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue()) {
                boolean destroyedBlock = false;
                AABB bb = getBoundingBox().inflate(0.2d);
                for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(bb.minX), Mth.floor(bb.minY), Mth.floor(bb.minZ), Mth.floor(bb.maxX), Mth.floor(bb.maxY), Mth.floor(bb.maxZ))) {
                    BlockState state = serverLevel.getBlockState(pos);
                    Block block = state.getBlock();
                    if (block instanceof LeavesBlock) {
                        destroyedBlock = serverLevel.destroyBlock(pos, true, this) || destroyedBlock;
                    }
                }
                if (!destroyedBlock && onGround()) {
                    jumpFromGround();
                }
            }
        }
        if (this.roarTick > 0) {
            this.roarTick--;
            if (this.roarTick == 10) {
                roar();
            }
        }
        if (this.attackTick > 0) {
            this.attackTick--;
        }
        if (this.stunnedTick > 0) {
            this.stunnedTick--;
            stunEffect();
            if (this.stunnedTick == 0) {
                playSound(SoundEvents.RAVAGER_ROAR);
                this.roarTick = 20;
            }
        }
    }

    private void stunEffect() {
        if (this.random.nextInt(6) == 0) {
            double headX = (getX() - (getBbWidth() * Math.sin(this.yBodyRot * 0.017453292f))) + ((this.random.nextDouble() * 0.6d) - BASE_MOVEMENT_SPEED);
            double headY = (getY() + getBbHeight()) - BASE_MOVEMENT_SPEED;
            double headZ = getZ() + (getBbWidth() * Math.cos(this.yBodyRot * 0.017453292f)) + ((this.random.nextDouble() * 0.6d) - BASE_MOVEMENT_SPEED);
            level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, STUNNED_COLOR_RED, STUNNED_COLOR_GREEN, STUNNED_COLOR_BLUE), headX, headY, headZ, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public boolean isImmobile() {
        return super.isImmobile() || this.attackTick > 0 || this.stunnedTick > 0 || this.roarTick > 0;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean hasLineOfSight(final Entity target) {
        if (this.stunnedTick > 0 || this.roarTick > 0) {
            return false;
        }
        return super.hasLineOfSight(target);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected void blockedByItem(final LivingEntity defender, final DamageSource source, final float damage, final boolean fullyBlocked) {
        if (this.roarTick == 0) {
            if (this.random.nextDouble() < 0.5d) {
                this.stunnedTick = 40;
                playSound(SoundEvents.RAVAGER_STUNNED);
                level().broadcastEntityEvent(this, (byte) 39);
                defender.push(this);
            } else {
                strongKnockback(defender);
            }
            defender.syncVelocity = true;
        }
    }

    private void roar() {
        if (isAlive()) {
            Level level = level();
            if (level instanceof ServerLevel) {
                ServerLevel level2 = (ServerLevel) level;
                Predicate<Entity> targetSelector = ((Boolean) level2.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue() ? ROAR_TARGET_WITH_GRIEFING : ROAR_TARGET_WITHOUT_GRIEFING;
                List<? extends LivingEntity> entities = level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(4.0d), targetSelector);
                for (LivingEntity entity : entities) {
                    if (!(entity instanceof AbstractIllager)) {
                        entity.hurtServer(level2, damageSources().mobAttack(this), 6.0f);
                    }
                    if (!(entity instanceof Player)) {
                        strongKnockback(entity);
                    }
                }
                gameEvent(GameEvent.ENTITY_ACTION);
                level2.broadcastEntityEvent(this, (byte) 69);
            }
        }
    }

    private void applyRoarKnockbackClient() {
        List<? extends LivingEntity> entities = level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(4.0d), ROAR_TARGET_ON_CLIENT);
        for (LivingEntity entity : entities) {
            strongKnockback(entity);
        }
    }

    private void strongKnockback(final Entity entity) {
        double xd = entity.getX() - getX();
        double zd = entity.getZ() - getZ();
        double dd = Math.max((xd * xd) + (zd * zd), 0.001d);
        entity.push((xd / dd) * 4.0d, 0.2d, (zd / dd) * 4.0d);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 4) {
            this.attackTick = 10;
            playSound(SoundEvents.RAVAGER_ATTACK);
        } else if (id == 39) {
            this.stunnedTick = 40;
        } else if (id == 69) {
            addRoarParticleEffects();
            applyRoarKnockbackClient();
        }
        super.handleEntityEvent(id);
    }

    private void addRoarParticleEffects() {
        Vec3 center = getBoundingBox().getCenter();
        for (int i = 0; i < 40; i++) {
            double velocityX = this.random.nextGaussian() * 0.2d;
            double velocityY = this.random.nextGaussian() * 0.2d;
            double velocityZ = this.random.nextGaussian() * 0.2d;
            level().addParticle(ParticleTypes.POOF, center.x, center.y, center.z, velocityX, velocityY, velocityZ);
        }
    }

    public int getAttackTick() {
        return this.attackTick;
    }

    public int getStunnedTick() {
        return this.stunnedTick;
    }

    public int getRoarTick() {
        return this.roarTick;
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean doHurtTarget(final ServerLevel level, final Entity target) {
        this.attackTick = 10;
        level.broadcastEntityEvent(this, (byte) 4);
        playSound(SoundEvents.RAVAGER_ATTACK);
        return super.doHurtTarget(level, target);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return SoundEvents.RAVAGER_AMBIENT;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    public SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
        playSound(SoundEvents.RAVAGER_STEP, 0.15f, 1.0f);
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean checkSpawnObstruction(final LevelReader level) {
        return !level.containsAnyLiquid(getBoundingBox());
    }

    @Override // net.minecraft.world.entity.raid.Raider
    public void applyRaidBuffs(final ServerLevel level, final int wave, final boolean isCaptain) {
    }

    @Override // net.minecraft.world.entity.monster.PatrollingMonster
    public boolean canBeLeader() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public AABB getAttackBoundingBox(final double horizontalExpansion) {
        AABB defaultBB = super.getAttackBoundingBox(horizontalExpansion);
        return defaultBB.deflate(0.05d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.05d);
    }
}
