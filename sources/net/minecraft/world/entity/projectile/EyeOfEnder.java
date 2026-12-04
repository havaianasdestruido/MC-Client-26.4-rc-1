package net.minecraft.world.entity.projectile;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/projectile/EyeOfEnder.class */
public class EyeOfEnder extends Entity implements ItemSupplier {
    private static final float MIN_CAMERA_DISTANCE_SQUARED = 12.25f;
    private static final float TOO_FAR_SIGNAL_HEIGHT = 8.0f;
    private static final float TOO_FAR_DISTANCE = 12.0f;
    private static final EntityDataAccessor<ItemStack> DATA_ITEM_STACK = SynchedEntityData.defineId(EyeOfEnder.class, EntityDataSerializers.ITEM_STACK);
    private Vec3 target;
    private int life;
    private boolean surviveAfterDeath;

    public EyeOfEnder(final EntityType<? extends EyeOfEnder> type, final Level level) {
        super(type, level);
    }

    public EyeOfEnder(final Level level, final double x, final double y, final double z) {
        this(EntityTypes.EYE_OF_ENDER, level);
        setPos(x, y, z);
    }

    public void setItem(final ItemStack source) {
        if (source.isEmpty()) {
            getEntityData().set(DATA_ITEM_STACK, getDefaultItem());
        } else {
            getEntityData().set(DATA_ITEM_STACK, source.copyWithCount(1));
        }
    }

    @Override // net.minecraft.world.entity.projectile.ItemSupplier
    public ItemStack getItem() {
        return (ItemStack) getEntityData().get(DATA_ITEM_STACK);
    }

    @Override // net.minecraft.world.entity.Entity
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
        entityData.define(DATA_ITEM_STACK, getDefaultItem());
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

    public void signalTo(final Vec3 target) {
        Vec3 delta = target.subtract(position());
        double horizontalDistance = delta.horizontalDistance();
        if (horizontalDistance > 12.0d) {
            this.target = position().add((delta.x / horizontalDistance) * 12.0d, 8.0d, (delta.z / horizontalDistance) * 12.0d);
        } else {
            this.target = target;
        }
        this.life = 0;
        this.surviveAfterDeath = this.random.nextInt(5) > 0;
    }

    @Override // net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        Vec3 newPosition = position().add(getDeltaMovement());
        if (!level().isClientSide() && this.target != null) {
            setDeltaMovement(updateDeltaMovement(getDeltaMovement(), newPosition, this.target));
        }
        if (level().isClientSide()) {
            Vec3 particleOrigin = newPosition.subtract(getDeltaMovement().scale(0.25d));
            spawnParticles(particleOrigin, getDeltaMovement());
        }
        setPos(newPosition);
        if (!level().isClientSide()) {
            this.life++;
            if (this.life > 80 && !level().isClientSide()) {
                playSound(SoundEvents.ENDER_EYE_DEATH);
                discard();
                if (this.surviveAfterDeath) {
                    level().addFreshEntity(new ItemEntity(level(), getX(), getY(), getZ(), getItem()));
                } else {
                    level().levelEvent(LevelEvent.PARTICLES_EYE_OF_ENDER_DEATH, blockPosition(), 0);
                }
            }
        }
    }

    private void spawnParticles(final Vec3 origin, final Vec3 movement) {
        if (isInWater()) {
            for (int i = 0; i < 4; i++) {
                level().addParticle(ParticleTypes.BUBBLE, origin.x, origin.y, origin.z, movement.x, movement.y, movement.z);
            }
            return;
        }
        level().addParticle(ParticleTypes.PORTAL, (origin.x + (this.random.nextDouble() * 0.6d)) - 0.3d, origin.y - 0.5d, (origin.z + (this.random.nextDouble() * 0.6d)) - 0.3d, movement.x, movement.y, movement.z);
    }

    private static Vec3 updateDeltaMovement(final Vec3 oldMovement, final Vec3 position, final Vec3 target) {
        Vec3 horizontalDelta = new Vec3(target.x - position.x, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, target.z - position.z);
        double horizontalLength = horizontalDelta.length();
        double wantedSpeed = Mth.lerp(0.0025d, oldMovement.horizontalDistance(), horizontalLength);
        double movementY = oldMovement.y;
        if (horizontalLength < 1.0d) {
            wantedSpeed *= 0.8d;
            movementY *= 0.8d;
        }
        double wantedMovementY = position.y - oldMovement.y < target.y ? 1.0d : -1.0d;
        return horizontalDelta.scale(wantedSpeed / horizontalLength).add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, movementY + ((wantedMovementY - movementY) * 0.015d), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    @Override // net.minecraft.world.entity.Entity
    protected void addAdditionalSaveData(final ValueOutput output) {
        output.store("Item", ItemStack.CODEC, getItem());
    }

    @Override // net.minecraft.world.entity.Entity
    protected void readAdditionalSaveData(final ValueInput input) {
        setItem((ItemStack) input.read("Item", ItemStack.CODEC).orElse(getDefaultItem()));
    }

    private ItemStack getDefaultItem() {
        return new ItemStack(Items.ENDER_EYE);
    }

    @Override // net.minecraft.world.entity.Entity
    public float getLightLevelDependentMagicValue() {
        return 1.0f;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isAttackable() {
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        return false;
    }
}
