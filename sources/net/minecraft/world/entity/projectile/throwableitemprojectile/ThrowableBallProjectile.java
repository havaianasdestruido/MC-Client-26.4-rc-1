package net.minecraft.world.entity.projectile.throwableitemprojectile;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/projectile/throwableitemprojectile/ThrowableBallProjectile.class */
public abstract class ThrowableBallProjectile extends ThrowableItemProjectile {
    protected abstract int getDamage(final EntityHitResult hitResult);

    public ThrowableBallProjectile(final EntityType<? extends ThrowableItemProjectile> type, final Level level) {
        super(type, level);
    }

    public ThrowableBallProjectile(final EntityType<? extends ThrowableItemProjectile> type, final LivingEntity mob, final Level level, final ItemStack itemStack) {
        super(type, mob, level, itemStack);
    }

    public ThrowableBallProjectile(final EntityType<? extends ThrowableItemProjectile> type, final double x, final double y, final double z, final Level level, final ItemStack itemStack) {
        super(type, x, y, z, level, itemStack);
    }

    protected ParticleOptions getParticle() {
        return new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(getItem()));
    }

    @Override // net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 3) {
            ParticleOptions particle = getParticle();
            for (int i = 0; i < 8; i++) {
                level().addParticle(particle, getX(), getY(), getZ(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHitEntity(final EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            int damage = getDamage(hitResult);
            Entity entity = hitResult.getEntity();
            DamageSource source = damageSources().thrown(this, getOwner());
            boolean wasHurt = entity.hurtServer(serverLevel, source, damage);
            if (wasHurt && damage > 0 && (entity instanceof LivingEntity)) {
                LivingEntity mob = (LivingEntity) entity;
                EnchantmentHelper.doPostAttackEffectsWithItemSource(serverLevel, mob, source, getWeaponItem());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHit(final HitResult hitResult) {
        SoundEvent hitSound;
        super.onHit(hitResult);
        if (!level().isClientSide()) {
            level().broadcastEntityEvent(this, (byte) 3);
            Vec3 hitLocation = hitResult.getLocation();
            if (!isSilent() && (hitSound = getHitSound()) != null) {
                level().playSound((Entity) null, hitLocation.x, hitLocation.y, hitLocation.z, hitSound, SoundSource.NEUTRAL, 0.5f, 0.4f / ((level().getRandom().nextFloat() * 0.4f) + 0.8f));
            }
            discard();
        }
    }

    protected SoundEvent getHitSound() {
        return null;
    }

    @Override // net.minecraft.world.entity.Entity
    public ItemStack getWeaponItem() {
        return getItem();
    }
}
