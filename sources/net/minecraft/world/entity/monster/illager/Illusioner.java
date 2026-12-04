package net.minecraft.world.entity.monster.illager;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Objects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.OfferFlowerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.illager.SpellcasterIllager;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/illager/Illusioner.class */
public class Illusioner extends SpellcasterIllager implements RangedAttackMob {
    private static final int NUM_ILLUSIONS = 4;
    private static final int ILLUSION_TRANSITION_TICKS = 3;
    public static final int ILLUSION_SPREAD = 3;
    private int clientSideIllusionTicks;
    private final Vec3[][] clientSideIllusionOffsets;

    public Illusioner(final EntityType<? extends Illusioner> type, final Level level) {
        super(type, level);
        this.xpReward = 5;
        this.clientSideIllusionOffsets = new Vec3[2][4];
        for (int i = 0; i < 4; i++) {
            this.clientSideIllusionOffsets[0][i] = Vec3.ZERO;
            this.clientSideIllusionOffsets[1][i] = Vec3.ZERO;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.illager.AbstractIllager, net.minecraft.world.entity.raid.Raider, net.minecraft.world.entity.monster.PatrollingMonster, net.minecraft.world.entity.Mob
    public void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new SpellcasterIllager.SpellcasterCastingSpellGoal(this));
        this.goalSelector.addGoal(3, new AvoidEntityGoal(this, Creaking.class, 8.0f, 1.0d, 1.2d));
        this.goalSelector.addGoal(4, new IllusionerMirrorSpellGoal(this));
        this.goalSelector.addGoal(5, new IllusionerBlindnessSpellGoal(this));
        this.goalSelector.addGoal(6, new RangedBowAttackGoal(this, 0.5d, 20, 15.0f));
        this.goalSelector.addGoal(8, new RandomStrollGoal(this, 0.6d));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0f, 1.0f));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Raider.class).setAlertOthers(new Class[0]));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true).setUnseenMemoryTicks(300));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, AbstractVillager.class, false).setUnseenMemoryTicks(300));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, false).setUnseenMemoryTicks(300));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MOVEMENT_SPEED, 0.5d).add(Attributes.FOLLOW_RANGE, 18.0d).add(Attributes.MAX_HEALTH, 32.0d);
    }

    @Override // net.minecraft.world.entity.raid.Raider, net.minecraft.world.entity.monster.PatrollingMonster, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    @Override // net.minecraft.world.entity.raid.Raider, net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide() && isInvisible()) {
            this.clientSideIllusionTicks--;
            if (this.clientSideIllusionTicks < 0) {
                this.clientSideIllusionTicks = 0;
            }
            if (this.hurtTime != 1 && this.tickCount % 1200 != 0) {
                if (this.hurtTime == this.hurtDuration - 1) {
                    this.clientSideIllusionTicks = 3;
                    for (int i = 0; i < 4; i++) {
                        this.clientSideIllusionOffsets[0][i] = this.clientSideIllusionOffsets[1][i];
                        this.clientSideIllusionOffsets[1][i] = new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                    }
                    return;
                }
                return;
            }
            this.clientSideIllusionTicks = 3;
            for (int i2 = 0; i2 < 4; i2++) {
                this.clientSideIllusionOffsets[0][i2] = this.clientSideIllusionOffsets[1][i2];
                this.clientSideIllusionOffsets[1][i2] = new Vec3(((-6.0f) + this.random.nextInt(13)) * 0.5d, Math.max(0, this.random.nextInt(6) - 4), ((-6.0f) + this.random.nextInt(13)) * 0.5d);
            }
            for (int i3 = 0; i3 < 16; i3++) {
                level().addParticle(ParticleTypes.CLOUD, getRandomX(0.5d), getRandomY(), getZ(0.5d), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
            level().playLocalSound(getX(), getY(), getZ(), SoundEvents.ILLUSIONER_MIRROR_MOVE, getSoundSource(), 1.0f, 1.0f, false);
        }
    }

    @Override // net.minecraft.world.entity.raid.Raider
    public SoundEvent getCelebrateSound() {
        return SoundEvents.ILLUSIONER_AMBIENT;
    }

    public Vec3[] getIllusionOffsets(final float a) {
        if (this.clientSideIllusionTicks <= 0) {
            return this.clientSideIllusionOffsets[1];
        }
        double scale = Math.pow((this.clientSideIllusionTicks - a) / 3.0f, 0.25d);
        Vec3[] offsets = new Vec3[4];
        for (int i = 0; i < 4; i++) {
            offsets[i] = this.clientSideIllusionOffsets[1][i].scale(1.0d - scale).add(this.clientSideIllusionOffsets[0][i].scale(scale));
        }
        return offsets;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return SoundEvents.ILLUSIONER_AMBIENT;
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.ILLUSIONER_DEATH;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    public SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.ILLUSIONER_HURT;
    }

    @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager
    protected SoundEvent getCastingSoundEvent() {
        return SoundEvents.ILLUSIONER_CAST_SPELL;
    }

    @Override // net.minecraft.world.entity.raid.Raider
    public void applyRaidBuffs(final ServerLevel level, final int wave, final boolean isCaptain) {
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/illager/Illusioner$IllusionerMirrorSpellGoal.class */
    private class IllusionerMirrorSpellGoal extends SpellcasterIllager.SpellcasterUseSpellGoal {
        final /* synthetic */ Illusioner this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private IllusionerMirrorSpellGoal(final Illusioner this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (!super.canUse() || this.this$0.hasEffect(MobEffects.INVISIBILITY)) {
                return false;
            }
            return true;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected int getCastingTime() {
            return 20;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected int getCastingInterval() {
            return 340;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected void performSpellCasting() {
            this.this$0.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 1200));
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected SoundEvent getSpellPrepareSound() {
            return SoundEvents.ILLUSIONER_PREPARE_MIRROR;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected SpellcasterIllager.IllagerSpell getSpell() {
            return SpellcasterIllager.IllagerSpell.DISAPPEAR;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/illager/Illusioner$IllusionerBlindnessSpellGoal.class */
    private class IllusionerBlindnessSpellGoal extends SpellcasterIllager.SpellcasterUseSpellGoal {
        private int lastTargetId;
        final /* synthetic */ Illusioner this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private IllusionerBlindnessSpellGoal(final Illusioner this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (!super.canUse() || this.this$0.getTarget() == null || this.this$0.getTarget().getId() == this.lastTargetId || !getServerLevel(this.this$0).getCurrentDifficultyAt(this.this$0.blockPosition()).isHarderThan(Difficulty.NORMAL.ordinal())) {
                return false;
            }
            return true;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal, net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            super.start();
            LivingEntity target = this.this$0.getTarget();
            if (target != null) {
                this.lastTargetId = target.getId();
            }
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected int getCastingTime() {
            return 20;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected int getCastingInterval() {
            return 180;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected void performSpellCasting() {
            this.this$0.getTarget().addEffect(new MobEffectInstance(MobEffects.BLINDNESS, (int) OfferFlowerGoal.OFFER_TICKS), this.this$0);
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected SoundEvent getSpellPrepareSound() {
            return SoundEvents.ILLUSIONER_PREPARE_BLINDNESS;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected SpellcasterIllager.IllagerSpell getSpell() {
            return SpellcasterIllager.IllagerSpell.BLINDNESS;
        }
    }

    @Override // net.minecraft.world.entity.monster.RangedAttackMob
    public void performRangedAttack(final LivingEntity target, final float power) {
        ItemStack bowItem = getItemInHand(ProjectileUtil.getWeaponHoldingHand(this, Items.BOW));
        ItemStack projectile = getProjectile(bowItem);
        AbstractArrow arrow = ProjectileUtil.getMobArrow(this, projectile, power, bowItem);
        double xd = target.getX() - getX();
        double yd = target.getY(0.3333333333333333d) - arrow.getY();
        double zd = target.getZ() - getZ();
        double distanceToTarget = Math.sqrt((xd * xd) + (zd * zd));
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            Projectile.spawnProjectileUsingShoot(arrow, serverLevel, projectile, xd, yd + (distanceToTarget * arrow.getTrajectoryCorrectionFactor()), zd, 1.6f, rangedAttackUncertainty(serverLevel));
        }
        playSound(SoundEvents.SKELETON_SHOOT, 1.0f, 1.0f / ((getRandom().nextFloat() * 0.4f) + 0.8f));
    }

    @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager, net.minecraft.world.entity.monster.illager.AbstractIllager
    public AbstractIllager.IllagerArmPose getArmPose() {
        if (isCastingSpell()) {
            return AbstractIllager.IllagerArmPose.SPELLCASTING;
        }
        if (isAggressive()) {
            return AbstractIllager.IllagerArmPose.BOW_AND_ARROW;
        }
        return AbstractIllager.IllagerArmPose.CROSSED;
    }
}
