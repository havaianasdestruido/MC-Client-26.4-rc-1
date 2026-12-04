package net.minecraft.world.entity.monster.spider;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/spider/Spider.class */
public class Spider extends Monster {
    private static final EntityDataAccessor<Byte> DATA_FLAGS_ID = SynchedEntityData.defineId(Spider.class, EntityDataSerializers.BYTE);
    private static final float SPIDER_SPECIAL_EFFECT_CHANCE = 0.1f;

    public Spider(final EntityType<? extends Spider> type, final Level level) {
        super(type, level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new AvoidEntityGoal(this, Armadillo.class, 6.0f, 1.0d, 1.2d, entity -> {
            return !((Armadillo) entity).isScared();
        }));
        this.goalSelector.addGoal(3, new LeapAtTargetGoal(this, 0.4f));
        this.goalSelector.addGoal(4, new SpiderAttackGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8d));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
        this.targetSelector.addGoal(2, new SpiderTargetGoal(this, Player.class));
        this.targetSelector.addGoal(3, new SpiderTargetGoal(this, IronGolem.class));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public PathNavigation createNavigation(final Level level) {
        return new WallClimberNavigation(this, level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_FLAGS_ID, (byte) 0);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (!level().isClientSide()) {
            setClimbing(this.horizontalCollision);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 16.0d).add(Attributes.MOVEMENT_SPEED, 0.30000001192092896d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return SoundEvents.SPIDER_AMBIENT;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    public SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.SPIDER_HURT;
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.SPIDER_DEATH;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
        playSound(SoundEvents.SPIDER_STEP, 0.15f, 1.0f);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean onClimbable() {
        return isClimbing();
    }

    @Override // net.minecraft.world.entity.Entity
    public void makeStuckInBlock(final BlockState state, final Vec3 speedMultiplier) {
        if (!state.is((BlockState) Blocks.COBWEB)) {
            super.makeStuckInBlock(state, speedMultiplier);
        }
    }

    public boolean isClimbing() {
        return (((Byte) this.entityData.get(DATA_FLAGS_ID)).byteValue() & 1) != 0;
    }

    public void setClimbing(final boolean value) {
        byte flags;
        byte flags2 = ((Byte) this.entityData.get(DATA_FLAGS_ID)).byteValue();
        if (value) {
            flags = (byte) (flags2 | 1);
        } else {
            flags = (byte) (flags2 & (-2));
        }
        this.entityData.set(DATA_FLAGS_ID, Byte.valueOf(flags));
    }

    @Override // net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        Skeleton skeleton;
        SpawnGroupData groupData2 = super.finalizeSpawn(level, difficulty, spawnReason, groupData);
        RandomSource random = level.getRandom();
        if (random.nextInt(100) == 0 && (skeleton = EntityTypes.SKELETON.create(level(), EntitySpawnReason.JOCKEY)) != null) {
            skeleton.snapTo(getX(), getY(), getZ(), getYRot(), 0.0f);
            skeleton.finalizeSpawn(level, difficulty, spawnReason, null);
            skeleton.startRiding(this, false, false);
        }
        if (groupData2 == null) {
            groupData2 = new SpiderEffectsGroupData();
            if (level.getDifficulty() == Difficulty.HARD && random.nextFloat() < 0.1f * difficulty.getSpecialMultiplier()) {
                ((SpiderEffectsGroupData) groupData2).setRandomEffect(random);
            }
        }
        if (groupData2 instanceof SpiderEffectsGroupData) {
            SpiderEffectsGroupData spiderEffectsGroupData = (SpiderEffectsGroupData) groupData2;
            Holder<MobEffect> effect = spiderEffectsGroupData.effect;
            if (effect != null) {
                addEffect(new MobEffectInstance(effect, -1));
            }
        }
        return groupData2;
    }

    @Override // net.minecraft.world.entity.Entity
    public Vec3 getVehicleAttachmentPoint(final Entity vehicle) {
        if (vehicle.getBbWidth() <= getBbWidth()) {
            return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.3125d * getScale(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
        return super.getVehicleAttachmentPoint(vehicle);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/spider/Spider$SpiderEffectsGroupData.class */
    public static class SpiderEffectsGroupData implements SpawnGroupData {
        public Holder<MobEffect> effect;

        public void setRandomEffect(final RandomSource random) {
            int selection = random.nextInt(5);
            if (selection <= 1) {
                this.effect = MobEffects.SPEED;
            } else if (selection <= 2) {
                this.effect = MobEffects.STRENGTH;
            } else if (selection <= 3) {
                this.effect = MobEffects.REGENERATION;
            } else if (selection <= 4) {
                this.effect = MobEffects.INVISIBILITY;
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/spider/Spider$SpiderAttackGoal.class */
    private static class SpiderAttackGoal extends MeleeAttackGoal {
        public SpiderAttackGoal(final Spider mob) {
            super(mob, 1.0d, true);
        }

        @Override // net.minecraft.world.entity.ai.goal.MeleeAttackGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return super.canUse() && !this.mob.isVehicle();
        }

        @Override // net.minecraft.world.entity.ai.goal.MeleeAttackGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            float br = this.mob.getLightLevelDependentMagicValue();
            if (br >= 0.5f && this.mob.getRandom().nextInt(100) == 0) {
                this.mob.setTarget(null);
                return false;
            }
            return super.canContinueToUse();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/spider/Spider$SpiderTargetGoal.class */
    private static class SpiderTargetGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {
        public SpiderTargetGoal(final Spider mob, final Class<T> targetType) {
            super(mob, targetType, true);
        }

        @Override // net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            float br = this.mob.getLightLevelDependentMagicValue();
            if (br >= 0.5f) {
                return false;
            }
            return super.canUse();
        }
    }
}
