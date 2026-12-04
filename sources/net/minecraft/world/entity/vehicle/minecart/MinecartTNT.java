package net.minecraft.world.entity.vehicle.minecart;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/entity/vehicle/minecart/MinecartTNT.class */
public class MinecartTNT extends AbstractMinecart {
    private static final String TAG_EXPLOSION_POWER = "explosion_power";
    private static final String TAG_EXPLOSION_SPEED_FACTOR = "explosion_speed_factor";
    private static final float DEFAULT_EXPLOSION_POWER_BASE = 4.0f;
    private static final float DEFAULT_EXPLOSION_SPEED_FACTOR = 1.0f;
    private DamageSource ignitionSource;
    private int fuse;
    private float explosionPowerBase;
    private float explosionSpeedFactor;

    public MinecartTNT(final EntityType<? extends MinecartTNT> type, final Level level) {
        super(type, level);
        this.fuse = -1;
        this.explosionPowerBase = 4.0f;
        this.explosionSpeedFactor = 1.0f;
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart
    public BlockState getDefaultDisplayBlockState() {
        return Blocks.TNT.defaultBlockState();
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (this.fuse > 0) {
            this.fuse--;
            level().addParticle(ParticleTypes.SMOKE, getX(), getY() + 0.5d, getZ(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        } else if (this.fuse == 0) {
            explode(this.ignitionSource, getDeltaMovement().horizontalDistanceSqr());
        }
        if (this.horizontalCollision) {
            double speedSqr = getDeltaMovement().horizontalDistanceSqr();
            if (speedSqr >= 0.009999999776482582d) {
                explode(this.ignitionSource, speedSqr);
            }
        }
    }

    @Override // net.minecraft.world.entity.vehicle.VehicleEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        Entity sourceEntity = source.getDirectEntity();
        if (sourceEntity instanceof AbstractArrow) {
            AbstractArrow projectile = (AbstractArrow) sourceEntity;
            if (projectile.isOnFire()) {
                DamageSource damageSource = damageSources().explosion(this, source.getEntity());
                explode(damageSource, projectile.getDeltaMovement().lengthSqr());
            }
        }
        return super.hurtServer(level, source, damage);
    }

    @Override // net.minecraft.world.entity.vehicle.VehicleEntity
    public void destroy(final ServerLevel level, final DamageSource source) {
        double speedSqr = getDeltaMovement().horizontalDistanceSqr();
        if (damageSourceIgnitesTnt(source) || speedSqr >= 0.009999999776482582d) {
            if (this.fuse < 0) {
                primeFuse(source);
                this.fuse = this.random.nextInt(20) + this.random.nextInt(20);
                return;
            }
            return;
        }
        destroy(level, getDropItem());
    }

    @Override // net.minecraft.world.entity.vehicle.VehicleEntity
    protected Item getDropItem() {
        return Items.TNT_MINECART;
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.Entity
    public ItemStack getPickResult() {
        return new ItemStack(Items.TNT_MINECART);
    }

    protected void explode(final DamageSource damageSource, final double speedSqr) {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            if (((Boolean) level2.getGameRules().get(GameRules.TNT_EXPLODES)).booleanValue()) {
                double speed = Math.min(Math.sqrt(speedSqr), 5.0d);
                level2.explode(this, damageSource, null, getX(), getY(), getZ(), (float) (this.explosionPowerBase + (this.explosionSpeedFactor * this.random.nextDouble() * 1.5d * speed)), false, Level.ExplosionInteraction.TNT);
                discard();
            } else if (isPrimed()) {
                discard();
            }
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean causeFallDamage(final double fallDistance, final float damageModifier, final DamageSource damageSource) {
        if (fallDistance >= 3.0d) {
            double power = fallDistance / 10.0d;
            explode(this.ignitionSource, power * power);
        }
        return super.causeFallDamage(fallDistance, damageModifier, damageSource);
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart
    public void activateMinecart(final ServerLevel level, final int xt, final int yt, final int zt, final boolean state) {
        if (state && this.fuse < 0) {
            primeFuse(null);
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 70) {
            primeFuse(null);
        } else {
            super.handleEntityEvent(id);
        }
    }

    public void primeFuse(final DamageSource source) {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (!((Boolean) serverLevel.getGameRules().get(GameRules.TNT_EXPLODES)).booleanValue()) {
                return;
            }
        }
        this.fuse = 80;
        if (!level().isClientSide()) {
            if (source != null && this.ignitionSource == null) {
                this.ignitionSource = damageSources().explosion(this, source.getEntity());
            }
            level().broadcastEntityEvent(this, (byte) 70);
            if (!isSilent()) {
                level().playSound((Entity) null, getX(), getY(), getZ(), SoundEvents.TNT_PRIMED, SoundSource.BLOCKS);
            }
        }
    }

    public int getFuse() {
        return this.fuse;
    }

    public boolean isPrimed() {
        return this.fuse > -1;
    }

    @Override // net.minecraft.world.entity.Entity
    public float getBlockExplosionResistance(final Explosion explosion, final BlockGetter level, final BlockPos pos, final BlockState block, final FluidState fluid, final float resistance) {
        if (isPrimed() && (block.is((TagKey) BlockTags.RAILS) || level.getBlockState(pos.above()).is((TagKey) BlockTags.RAILS))) {
            return 0.0f;
        }
        return super.getBlockExplosionResistance(explosion, level, pos, block, fluid, resistance);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean shouldBlockExplode(final Explosion explosion, final BlockGetter level, final BlockPos pos, final BlockState state, final float power) {
        if (isPrimed() && (state.is((TagKey) BlockTags.RAILS) || level.getBlockState(pos.above()).is((TagKey) BlockTags.RAILS))) {
            return false;
        }
        return super.shouldBlockExplode(explosion, level, pos, state, power);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.fuse = input.getIntOr(PrimedTnt.TAG_FUSE, -1);
        this.explosionPowerBase = Math.clamp(input.getFloatOr(TAG_EXPLOSION_POWER, 4.0f), 0.0f, 128.0f);
        this.explosionSpeedFactor = Math.clamp(input.getFloatOr(TAG_EXPLOSION_SPEED_FACTOR, 1.0f), 0.0f, 128.0f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt(PrimedTnt.TAG_FUSE, this.fuse);
        if (this.explosionPowerBase != 4.0f) {
            output.putFloat(TAG_EXPLOSION_POWER, this.explosionPowerBase);
        }
        if (this.explosionSpeedFactor != 1.0f) {
            output.putFloat(TAG_EXPLOSION_SPEED_FACTOR, this.explosionSpeedFactor);
        }
    }

    @Override // net.minecraft.world.entity.vehicle.VehicleEntity
    protected boolean shouldSourceDestroy(final DamageSource source) {
        return damageSourceIgnitesTnt(source);
    }

    private static boolean damageSourceIgnitesTnt(final DamageSource source) {
        Entity directEntity = source.getDirectEntity();
        if (!(directEntity instanceof Projectile)) {
            return source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_EXPLOSION);
        }
        Projectile projectile = (Projectile) directEntity;
        return projectile.isOnFire();
    }
}
