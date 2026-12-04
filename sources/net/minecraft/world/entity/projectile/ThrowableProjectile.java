package net.minecraft.world.entity.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/projectile/ThrowableProjectile.class */
public abstract class ThrowableProjectile extends Projectile {
    private static final float MIN_CAMERA_DISTANCE_SQUARED = 12.25f;

    /* JADX INFO: Access modifiers changed from: protected */
    public ThrowableProjectile(final EntityType<? extends ThrowableProjectile> type, final Level level) {
        super(type, level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ThrowableProjectile(final EntityType<? extends ThrowableProjectile> type, final double x, final double y, final double z, final Level level) {
        this(type, level);
        setPos(x, y, z);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean shouldRenderAtSqrDistance(final double distance) {
        if (this.tickCount < 2 && distance < 12.25d) {
            return false;
        }
        double size = getBoundingBox().getSize() * 4.0d;
        if (Double.isNaN(size)) {
            size = 4.0d;
        }
        double size2 = size * 64.0d;
        return distance < size2 * size2;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean canUsePortal(final boolean ignorePassenger) {
        return true;
    }

    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void tick() {
        Vec3 newPosition;
        handleFirstTickBubbleColumn();
        applyGravity();
        applyInertia();
        HitResult result = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (result.getType() != HitResult.Type.MISS) {
            newPosition = result.getLocation();
        } else {
            newPosition = position().add(getDeltaMovement());
        }
        setPos(newPosition);
        updateRotation();
        applyEffectsFromBlocks();
        super.tick();
        if (result.getType() != HitResult.Type.MISS && isAlive()) {
            hitTargetOrDeflectSelf(result);
        }
    }

    private void applyInertia() {
        float inertia;
        Vec3 movement = getDeltaMovement();
        Vec3 position = position();
        if (isInWater()) {
            addBubbleParticles(position);
            inertia = 0.8f;
        } else {
            inertia = getAirDrag();
        }
        setDeltaMovement(movement.scale(inertia));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public float getAirDrag() {
        return 0.99f;
    }

    private void handleFirstTickBubbleColumn() {
        if (this.firstTick) {
            level().findBlocksIn(getBoundingBox()).filterState(state -> {
                return state.is((BlockState) Blocks.BUBBLE_COLUMN);
            }).forEach(pos, state2 -> {
                state2.entityInside(level(), pos, this, InsideBlockEffectApplier.NOOP, true);
            });
        }
    }

    @Override // net.minecraft.world.entity.Entity
    protected double getDefaultGravity() {
        return 0.03d;
    }
}
