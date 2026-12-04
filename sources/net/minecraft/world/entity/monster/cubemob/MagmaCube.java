package net.minecraft.world.entity.monster.cubemob;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidIds;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/cubemob/MagmaCube.class */
public class MagmaCube extends AbstractCubeMob implements Enemy {
    public MagmaCube(final EntityType<? extends MagmaCube> type, final Level level) {
        super(type, level);
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    protected void addBehaviourGoals() {
        this.goalSelector.addGoal(2, new AbstractCubeMob.CubeMobAttackGoal(this));
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    protected void addTargetingGoals() {
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal(this, Player.class, 10, true, false, target, level -> {
            return Math.abs(target.getY() - getY()) <= 4.0d;
        }));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MOVEMENT_SPEED, 0.20000000298023224d);
    }

    public static boolean checkMagmaCubeSpawnRules(final EntityType<MagmaCube> type, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL;
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    public void setSize(final int size, final boolean updateHealth) {
        super.setSize(size, updateHealth);
        int actualSize = ((Integer) this.entityData.get(ID_SIZE)).intValue();
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(actualSize);
        getAttribute(Attributes.ARMOR).setBaseValue(size * 3);
        this.xpReward = actualSize;
    }

    @Override // net.minecraft.world.entity.Entity
    public float getLightLevelDependentMagicValue() {
        return 1.0f;
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    protected ParticleOptions getParticleType() {
        return ParticleTypes.FLAME;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isOnFire() {
        return false;
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    protected int getJumpDelay() {
        return super.getJumpDelay() * 4;
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    protected void decreaseSquish() {
        this.targetSquish *= 0.9f;
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob, net.minecraft.world.entity.LivingEntity
    public void jumpFromGround() {
        Vec3 movement = getDeltaMovement();
        float sizeJumpBoostPower = getSize() * 0.1f;
        setDeltaMovement(movement.x, getJumpPower() + sizeJumpBoostPower, movement.z);
        this.needsSync = true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void jumpInLiquid(final List<Holder<Fluid>> fluidTypes) {
        if (fluidTypes.size() == 1 && ((Holder) fluidTypes.getFirst()).is(FluidIds.LAVA)) {
            Vec3 movement = getDeltaMovement();
            setDeltaMovement(movement.x, 0.22f + (getSize() * 0.05f), movement.z);
            this.needsSync = true;
            return;
        }
        super.jumpInLiquid(fluidTypes);
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    protected boolean canDealDamage() {
        return isEffectiveAi();
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    protected float getAttackDamage() {
        return super.getAttackDamage() + 2.0f;
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        if (isTiny()) {
            return SoundEvents.MAGMA_CUBE_HURT_SMALL;
        }
        return SoundEvents.MAGMA_CUBE_HURT;
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        if (isTiny()) {
            return SoundEvents.MAGMA_CUBE_DEATH_SMALL;
        }
        return SoundEvents.MAGMA_CUBE_DEATH;
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    protected SoundEvent getSquishSound() {
        if (isTiny()) {
            return SoundEvents.MAGMA_CUBE_SQUISH_SMALL;
        }
        return SoundEvents.MAGMA_CUBE_SQUISH;
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    protected SoundEvent getJumpSound() {
        return SoundEvents.MAGMA_CUBE_JUMP;
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public boolean canBeABaby() {
        return false;
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        if (groupData == null) {
            groupData = new AgeableMob.AgeableMobGroupData(false);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }
}
