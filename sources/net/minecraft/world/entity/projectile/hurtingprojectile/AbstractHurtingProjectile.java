package net.minecraft.world.entity.projectile.hurtingprojectile;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/projectile/hurtingprojectile/AbstractHurtingProjectile.class */
public abstract class AbstractHurtingProjectile extends Projectile {
    public static final double INITAL_ACCELERATION_POWER = 0.1d;
    public static final double DEFLECTION_SCALE = 0.5d;
    public double accelerationPower;

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractHurtingProjectile(final EntityType<? extends AbstractHurtingProjectile> type, final Level level) {
        super(type, level);
        this.accelerationPower = 0.1d;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractHurtingProjectile(final EntityType<? extends AbstractHurtingProjectile> type, final double x, final double y, final double z, final Level level) {
        this(type, level);
        setPos(x, y, z);
    }

    public AbstractHurtingProjectile(final EntityType<? extends AbstractHurtingProjectile> type, final double x, final double y, final double z, final Vec3 direction, final Level level) {
        this(type, level);
        snapTo(x, y, z, getYRot(), getXRot());
        reapplyPosition();
        assignDirectionalMovement(direction, this.accelerationPower);
    }

    public AbstractHurtingProjectile(final EntityType<? extends AbstractHurtingProjectile> type, final LivingEntity mob, final Vec3 direction, final Level level) {
        this(type, mob.getX(), mob.getY(), mob.getZ(), direction, level);
        setOwner(mob);
        setRot(mob.getYRot(), mob.getXRot());
    }

    @Override // net.minecraft.world.entity.Entity
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean shouldRenderAtSqrDistance(final double distance) {
        double size = getBoundingBox().getSize() * 4.0d;
        if (Double.isNaN(size)) {
            size = 4.0d;
        }
        double size2 = size * 64.0d;
        return distance < size2 * size2;
    }

    protected ClipContext.Block getClipType() {
        return ClipContext.Block.COLLIDER;
    }

    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void tick() {
        Vec3 newPosition;
        Entity owner = getOwner();
        applyInertia();
        if (!level().isClientSide()) {
            if ((owner != null && owner.isRemoved()) || !level().hasChunkAt(blockPosition())) {
                discard();
                return;
            } else if (killIfTooHigh()) {
                return;
            }
        }
        HitResult hitResult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity, getClipType());
        if (hitResult.getType() != HitResult.Type.MISS) {
            newPosition = hitResult.getLocation();
        } else {
            newPosition = position().add(getDeltaMovement());
        }
        ProjectileUtil.rotateTowardsMovement(this, 0.2f);
        setPos(newPosition);
        applyEffectsFromBlocks();
        super.tick();
        if (shouldBurn()) {
            igniteForSeconds(1.0f);
        }
        if (hitResult.getType() != HitResult.Type.MISS && isAlive()) {
            hitTargetOrDeflectSelf(hitResult);
        }
        createParticleTrail();
    }

    private boolean killIfTooHigh() {
        if (getBlockY() > level().getMaxY() + 30) {
            killFromHeight();
            return true;
        }
        return false;
    }

    public void killFromHeight() {
        discard();
    }

    private void applyInertia() {
        float inertia;
        Vec3 movement = getDeltaMovement();
        Vec3 position = position();
        if (isInWater()) {
            addBubbleParticles(position);
            inertia = getLiquidInertia();
        } else {
            inertia = getInertia();
        }
        setDeltaMovement(movement.add(movement.normalize().scale(this.accelerationPower)).scale(inertia));
    }

    private void createParticleTrail() {
        ParticleOptions trailParticle = getTrailParticle();
        Vec3 position = position();
        if (trailParticle != null) {
            level().addParticle(trailParticle, position.x, position.y + 0.5d, position.z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
    }

    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public boolean canHitEntity(final Entity entity) {
        return super.canHitEntity(entity) && !entity.noPhysics;
    }

    protected boolean shouldBurn() {
        return true;
    }

    protected ParticleOptions getTrailParticle() {
        return ParticleTypes.SMOKE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public float getInertia() {
        return 0.95f;
    }

    protected float getLiquidInertia() {
        return 0.8f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putDouble("acceleration_power", this.accelerationPower);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.accelerationPower = input.getDoubleOr("acceleration_power", 0.1d);
    }

    @Override // net.minecraft.world.entity.Entity
    public float getLightLevelDependentMagicValue() {
        return 1.0f;
    }

    private void assignDirectionalMovement(final Vec3 direction, final double speed) {
        setDeltaMovement(direction.normalize().scale(speed));
        this.needsSync = true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onDeflection(final boolean byAttack) {
        super.onDeflection(byAttack);
        if (byAttack) {
            this.accelerationPower = 0.1d;
        } else {
            this.accelerationPower *= 0.5d;
        }
    }
}
