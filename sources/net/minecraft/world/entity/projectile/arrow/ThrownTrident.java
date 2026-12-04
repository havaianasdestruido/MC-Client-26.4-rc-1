package net.minecraft.world.entity.projectile.arrow;

import java.util.Collection;
import java.util.List;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/projectile/arrow/ThrownTrident.class */
public class ThrownTrident extends AbstractArrow {
    private static final EntityDataAccessor<Byte> ID_LOYALTY = SynchedEntityData.defineId(ThrownTrident.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> ID_FOIL = SynchedEntityData.defineId(ThrownTrident.class, EntityDataSerializers.BOOLEAN);
    private static final float WATER_INERTIA = 0.99f;
    private static final boolean DEFAULT_DEALT_DAMAGE = false;
    private boolean dealtDamage;
    public int clientSideReturnTridentTickCount;

    public ThrownTrident(final EntityType<? extends ThrownTrident> type, final Level level) {
        super(type, level);
        this.dealtDamage = false;
    }

    public ThrownTrident(final Level level, final LivingEntity owner, final ItemStack tridentItem) {
        super(EntityTypes.TRIDENT, owner, level, tridentItem, null);
        this.dealtDamage = false;
        this.entityData.set(ID_LOYALTY, Byte.valueOf(getLoyaltyFromItem(tridentItem)));
        this.entityData.set(ID_FOIL, Boolean.valueOf(tridentItem.hasFoil()));
    }

    public ThrownTrident(final Level level, final double x, final double y, final double z, final ItemStack tridentItem) {
        super(EntityTypes.TRIDENT, x, y, z, level, tridentItem, tridentItem);
        this.dealtDamage = false;
        this.entityData.set(ID_LOYALTY, Byte.valueOf(getLoyaltyFromItem(tridentItem)));
        this.entityData.set(ID_FOIL, Boolean.valueOf(tridentItem.hasFoil()));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.arrow.AbstractArrow, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(ID_LOYALTY, (byte) 0);
        entityData.define(ID_FOIL, false);
    }

    @Override // net.minecraft.world.entity.projectile.arrow.AbstractArrow, net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void tick() {
        if (this.inGroundTime > 4) {
            this.dealtDamage = true;
        }
        Entity currentOwner = getOwner();
        int loyalty = ((Byte) this.entityData.get(ID_LOYALTY)).byteValue();
        if (loyalty > 0 && ((this.dealtDamage || isNoPhysics()) && currentOwner != null)) {
            if (!isAcceptibleReturnOwner()) {
                Level level = level();
                if (level instanceof ServerLevel) {
                    ServerLevel level2 = (ServerLevel) level;
                    if (this.pickup == AbstractArrow.Pickup.ALLOWED) {
                        spawnAtLocation(level2, getPickupItem(), 0.1f);
                    }
                }
                discard();
            } else if (!(currentOwner instanceof Player) && position().distanceTo(currentOwner.getEyePosition()) < currentOwner.getBbWidth() + 1.0d) {
                discard();
                return;
            } else {
                setNoPhysics(true);
                Vec3 vec = currentOwner.getEyePosition().subtract(position());
                setPosRaw(getX(), getY() + (vec.y * 0.015d * loyalty), getZ());
                double accel = 0.05d * loyalty;
                setDeltaMovement(getDeltaMovement().scale(0.95d).add(vec.normalize().scale(accel)));
                if (this.clientSideReturnTridentTickCount == 0) {
                    playSound(SoundEvents.TRIDENT_RETURN, 10.0f, 1.0f);
                }
                this.clientSideReturnTridentTickCount++;
            }
        }
        super.tick();
    }

    private boolean isAcceptibleReturnOwner() {
        Entity currentOwner = getOwner();
        if (currentOwner == null || !currentOwner.isAlive()) {
            return false;
        }
        if ((currentOwner instanceof ServerPlayer) && currentOwner.isSpectator()) {
            return false;
        }
        return true;
    }

    public boolean isFoil() {
        return ((Boolean) this.entityData.get(ID_FOIL)).booleanValue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.arrow.AbstractArrow
    public EntityHitResult findHitEntity(final Vec3 from, final Vec3 to) {
        if (this.dealtDamage) {
            return null;
        }
        return super.findHitEntity(from, to);
    }

    @Override // net.minecraft.world.entity.projectile.arrow.AbstractArrow
    protected Collection<EntityHitResult> findHitEntities(final Vec3 from, final Vec3 to) {
        EntityHitResult e = findHitEntity(from, to);
        if (e != null) {
            return List.of(e);
        }
        return List.of();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.arrow.AbstractArrow, net.minecraft.world.entity.projectile.Projectile
    public void onHitEntity(final EntityHitResult hitResult) {
        Entity entity = hitResult.getEntity();
        float dmg = 8.0f;
        Entity currentOwner = getOwner();
        DamageSource damageSource = damageSources().trident(this, currentOwner == null ? this : currentOwner);
        Level level = level();
        if (level instanceof ServerLevel) {
            dmg = EnchantmentHelper.modifyDamage((ServerLevel) level, getWeaponItem(), entity, damageSource, 8.0f);
        }
        this.dealtDamage = true;
        boolean wasHurt = entity.hurtOrSimulate(damageSource, dmg);
        if (wasHurt) {
            Level level2 = level();
            if (level2 instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level2;
                EnchantmentHelper.doPostAttackEffectsWithItemSourceOnBreak(serverLevel, entity, damageSource, getWeaponItem(), weapon -> {
                    kill(serverLevel);
                });
            }
            if (entity instanceof LivingEntity) {
                LivingEntity mob = (LivingEntity) entity;
                doKnockback(mob, damageSource);
                doPostHurtEffects(mob);
            }
        }
        if (entity.projectileReceivesSideEffectsOnHit(wasHurt)) {
            playSound(SoundEvents.TRIDENT_HIT, 1.0f, 1.0f);
            deflect(ProjectileDeflection.REVERSE, entity, this.owner, false, new Vec3(0.02d, 0.2d, 0.02d));
        }
    }

    @Override // net.minecraft.world.entity.projectile.arrow.AbstractArrow
    protected void hitBlockEnchantmentEffects(final ServerLevel level, final BlockHitResult hitResult, final ItemStack weapon) {
        LivingEntity livingEntity;
        Vec3 compensatedHitPosition = hitResult.getBlockPos().clampLocationWithin(hitResult.getLocation());
        Entity owner = getOwner();
        if (owner instanceof LivingEntity) {
            LivingEntity livingOwner = (LivingEntity) owner;
            livingEntity = livingOwner;
        } else {
            livingEntity = null;
        }
        EnchantmentHelper.onHitBlock(level, weapon, livingEntity, this, null, compensatedHitPosition, level.getBlockState(hitResult.getBlockPos()), item -> {
            kill(level);
        });
    }

    @Override // net.minecraft.world.entity.projectile.arrow.AbstractArrow, net.minecraft.world.entity.Entity
    public ItemStack getWeaponItem() {
        return getPickupItemStackOrigin();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.arrow.AbstractArrow
    public boolean tryPickup(final Player player) {
        return super.tryPickup(player) || (isNoPhysics() && ownedBy(player) && player.getInventory().add(getPickupItem()));
    }

    @Override // net.minecraft.world.entity.projectile.arrow.AbstractArrow
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(Items.TRIDENT);
    }

    @Override // net.minecraft.world.entity.projectile.arrow.AbstractArrow
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.TRIDENT_HIT_GROUND;
    }

    @Override // net.minecraft.world.entity.projectile.arrow.AbstractArrow, net.minecraft.world.entity.Entity
    public void playerTouch(final Player player) {
        if (ownedBy(player) || getOwner() == null) {
            super.playerTouch(player);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.arrow.AbstractArrow, net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.dealtDamage = input.getBooleanOr("DealtDamage", false);
        this.entityData.set(ID_LOYALTY, Byte.valueOf(getLoyaltyFromItem(getPickupItemStackOrigin())));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.arrow.AbstractArrow, net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("DealtDamage", this.dealtDamage);
    }

    private byte getLoyaltyFromItem(final ItemStack tridentItem) {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            return (byte) Math.clamp(EnchantmentHelper.getTridentReturnToOwnerAcceleration(serverLevel, tridentItem, this), 0, 127);
        }
        return (byte) 0;
    }

    @Override // net.minecraft.world.entity.projectile.arrow.AbstractArrow
    public void tickDespawn() {
        int loyalty = ((Byte) this.entityData.get(ID_LOYALTY)).byteValue();
        if (this.pickup != AbstractArrow.Pickup.ALLOWED || loyalty <= 0) {
            super.tickDespawn();
        }
    }

    @Override // net.minecraft.world.entity.projectile.arrow.AbstractArrow
    protected float getWaterInertia() {
        return 0.99f;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean shouldRender(final double camX, final double camY, final double camZ) {
        return true;
    }
}
