package net.minecraft.world.entity.projectile.hurtingprojectile.windcharge;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SimpleExplosionDamageCalculator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/projectile/hurtingprojectile/windcharge/AbstractWindCharge.class */
public abstract class AbstractWindCharge extends AbstractHurtingProjectile implements ItemSupplier {
    public static final ExplosionDamageCalculator EXPLOSION_DAMAGE_CALCULATOR = new SimpleExplosionDamageCalculator(true, false, Optional.empty(), BuiltInRegistries.BLOCK.get(BlockTags.BLOCKS_WIND_CHARGE_EXPLOSIONS).map(Function.identity()));
    public static final double JUMP_SCALE = 0.25d;

    protected abstract void explode(final Vec3 position);

    public AbstractWindCharge(final EntityType<? extends AbstractWindCharge> type, final Level level) {
        super(type, level);
        this.accelerationPower = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
    }

    public AbstractWindCharge(final EntityType<? extends AbstractWindCharge> type, final Level level, final Entity owner, final double x, final double y, final double z) {
        super(type, x, y, z, level);
        setOwner(owner);
        this.accelerationPower = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractWindCharge(final EntityType<? extends AbstractWindCharge> type, final double x, final double y, final double z, final Vec3 direction, final Level level) {
        super(type, x, y, z, direction, level);
        this.accelerationPower = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public AABB makeBoundingBox(final Vec3 position) {
        float width = getType().getDimensions().width() / 2.0f;
        float height = getType().getDimensions().height();
        return new AABB(position.x - width, position.y - 0.15000000596046448d, position.z - width, position.x + width, (position.y - 0.15000000596046448d) + height, position.z + width);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean canCollideWith(final Entity entity) {
        if (entity instanceof AbstractWindCharge) {
            return false;
        }
        return super.canCollideWith(entity);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile, net.minecraft.world.entity.projectile.Projectile
    public boolean canHitEntity(final Entity entity) {
        if ((entity instanceof AbstractWindCharge) || entity.is((Entity) EntityTypes.END_CRYSTAL)) {
            return false;
        }
        return super.canHitEntity(entity);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHitEntity(final EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        Level level = level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        Entity owner = getOwner();
        LivingEntity owner2 = owner instanceof LivingEntity ? (LivingEntity) owner : null;
        Entity entity = hitResult.getEntity();
        if (owner2 != null) {
            owner2.setLastHurtMob(entity);
        }
        DamageSource source = damageSources().windCharge(this, owner2);
        if (entity.hurtServer(serverLevel, source, 1.0f) && (entity instanceof LivingEntity)) {
            LivingEntity mob = (LivingEntity) entity;
            EnchantmentHelper.doPostAttackEffects(serverLevel, mob, source);
        }
        explode(position());
    }

    @Override // net.minecraft.world.entity.Entity
    public void push(final double xa, final double ya, final double za) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHitBlock(final BlockHitResult hitResult) {
        super.onHitBlock(hitResult);
        if (!level().isClientSide()) {
            Vec3i collisionNormal = hitResult.getDirection().getUnitVec3i();
            Vec3 scaledNormal = Vec3.atLowerCornerOf(collisionNormal).multiply(0.25d, 0.25d, 0.25d);
            Vec3 explosionPos = hitResult.getLocation().add(scaledNormal);
            explode(explosionPos);
            discard();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHit(final HitResult hitResult) {
        super.onHit(hitResult);
        if (!level().isClientSide()) {
            discard();
        }
    }

    @Override // net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile
    protected boolean shouldBurn() {
        return false;
    }

    @Override // net.minecraft.world.entity.projectile.ItemSupplier
    public ItemStack getItem() {
        return ItemStack.EMPTY;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile
    public float getInertia() {
        return 1.0f;
    }

    @Override // net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile
    protected float getLiquidInertia() {
        return getInertia();
    }

    @Override // net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile
    protected ParticleOptions getTrailParticle() {
        return null;
    }

    @Override // net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile
    public void killFromHeight() {
        explode(position());
        super.killFromHeight();
    }
}
