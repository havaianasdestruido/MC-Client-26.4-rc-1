package net.minecraft.world.entity.projectile.hurtingprojectile;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/projectile/hurtingprojectile/WitherSkull.class */
public class WitherSkull extends AbstractHurtingProjectile {
    private static final EntityDataAccessor<Boolean> DATA_DANGEROUS = SynchedEntityData.defineId(WitherSkull.class, EntityDataSerializers.BOOLEAN);
    private static final boolean DEFAULT_DANGEROUS = false;

    public WitherSkull(final EntityType<? extends WitherSkull> type, final Level level) {
        super(type, level);
    }

    public WitherSkull(final Level level, final LivingEntity mob, final Vec3 direction) {
        super(EntityTypes.WITHER_SKULL, mob, direction, level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile
    public float getInertia() {
        if (isDangerous()) {
            return 0.73f;
        }
        return super.getInertia();
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isOnFire() {
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    public float getBlockExplosionResistance(final Explosion explosion, final BlockGetter level, final BlockPos pos, final BlockState block, final FluidState fluid, final float resistance) {
        if (isDangerous() && WitherBoss.canDestroy(block)) {
            return Math.min(0.8f, resistance);
        }
        return resistance;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHitEntity(final EntityHitResult hitResult) {
        boolean wasHurt;
        super.onHitEntity(hitResult);
        Level level = level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        Entity entity = hitResult.getEntity();
        Entity owner = getOwner();
        if (owner instanceof LivingEntity) {
            LivingEntity livingOwner = (LivingEntity) owner;
            DamageSource damageSource = damageSources().witherSkull(this, livingOwner);
            wasHurt = entity.hurtServer(serverLevel, damageSource, 8.0f);
            if (wasHurt) {
                if (entity.isAlive()) {
                    EnchantmentHelper.doPostAttackEffects(serverLevel, entity, damageSource);
                } else {
                    livingOwner.heal(5.0f);
                }
            }
        } else {
            wasHurt = entity.hurtServer(serverLevel, damageSources().magic(), 5.0f);
        }
        if (wasHurt && (entity instanceof LivingEntity)) {
            LivingEntity livingEntity = (LivingEntity) entity;
            int witherSeconds = 0;
            if (level().getDifficulty() == Difficulty.NORMAL) {
                witherSeconds = 10;
            } else if (level().getDifficulty() == Difficulty.HARD) {
                witherSeconds = 40;
            }
            if (witherSeconds > 0) {
                livingEntity.addEffect(new MobEffectInstance(MobEffects.WITHER, 20 * witherSeconds, 1), getEffectSource());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHit(final HitResult hitResult) {
        super.onHit(hitResult);
        if (!level().isClientSide()) {
            explode();
        }
    }

    private void explode() {
        level().explode((Entity) this, getX(), getY(), getZ(), 1.0f, false, Level.ExplosionInteraction.MOB);
        discard();
    }

    @Override // net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile
    public void killFromHeight() {
        explode();
        super.killFromHeight();
    }

    @Override // net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile, net.minecraft.world.entity.Entity
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
        entityData.define(DATA_DANGEROUS, false);
    }

    public boolean isDangerous() {
        return ((Boolean) this.entityData.get(DATA_DANGEROUS)).booleanValue();
    }

    public void setDangerous(final boolean value) {
        this.entityData.set(DATA_DANGEROUS, Boolean.valueOf(value));
    }

    @Override // net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile
    protected boolean shouldBurn() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile, net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("dangerous", isDangerous());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile, net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setDangerous(input.getBooleanOr("dangerous", false));
    }
}
