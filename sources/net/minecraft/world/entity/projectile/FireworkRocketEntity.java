package net.minecraft.world.entity.projectile;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.doubles.DoubleDoubleImmutablePair;
import java.util.List;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/projectile/FireworkRocketEntity.class */
public class FireworkRocketEntity extends Projectile implements ItemSupplier {
    private static final EntityDataAccessor<ItemStack> DATA_ID_FIREWORKS_ITEM = SynchedEntityData.defineId(FireworkRocketEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<OptionalInt> DATA_ATTACHED_TO_TARGET = SynchedEntityData.defineId(FireworkRocketEntity.class, EntityDataSerializers.OPTIONAL_UNSIGNED_INT);
    private static final EntityDataAccessor<Boolean> DATA_SHOT_AT_ANGLE = SynchedEntityData.defineId(FireworkRocketEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int DEFAULT_LIFE = 0;
    private static final int DEFAULT_LIFE_TIME = 0;
    private static final boolean DEFAULT_SHOT_AT_ANGLE = false;
    private int life;
    private int lifetime;
    private LivingEntity attachedToEntity;

    public FireworkRocketEntity(final EntityType<? extends FireworkRocketEntity> type, final Level level) {
        super(type, level);
        this.life = 0;
        this.lifetime = 0;
    }

    public FireworkRocketEntity(final Level level, final double x, final double y, final double z, final ItemStack sourceItemStack) {
        super(EntityTypes.FIREWORK_ROCKET, level);
        this.life = 0;
        this.lifetime = 0;
        this.life = 0;
        setPos(x, y, z);
        this.entityData.set(DATA_ID_FIREWORKS_ITEM, sourceItemStack.copy());
        int flightCount = 1;
        Fireworks fireworks = (Fireworks) sourceItemStack.get(DataComponents.FIREWORKS);
        flightCount = fireworks != null ? 1 + fireworks.flightDuration() : flightCount;
        setDeltaMovement(this.random.triangle(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.002297d), 0.05d, this.random.triangle(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.002297d));
        this.lifetime = (10 * flightCount) + this.random.nextInt(6) + this.random.nextInt(7);
    }

    public FireworkRocketEntity(final Level level, final Entity owner, final double x, final double y, final double z, final ItemStack sourceItemStack) {
        this(level, x, y, z, sourceItemStack);
        setOwner(owner);
    }

    public FireworkRocketEntity(final Level level, final ItemStack sourceItemStack, final LivingEntity stuckTo) {
        this(level, stuckTo, stuckTo.getX(), stuckTo.getY(), stuckTo.getZ(), sourceItemStack);
        this.entityData.set(DATA_ATTACHED_TO_TARGET, OptionalInt.of(stuckTo.getId()));
        this.attachedToEntity = stuckTo;
    }

    public FireworkRocketEntity(final Level level, final ItemStack sourceItemStack, final double x, final double y, final double z, final boolean shotAtAngle) {
        this(level, x, y, z, sourceItemStack);
        this.entityData.set(DATA_SHOT_AT_ANGLE, Boolean.valueOf(shotAtAngle));
    }

    public FireworkRocketEntity(final Level level, final ItemStack sourceItemStack, final Entity owner, final double x, final double y, final double z, final boolean shotAtAngle) {
        this(level, sourceItemStack, x, y, z, shotAtAngle);
        setOwner(owner);
    }

    @Override // net.minecraft.world.entity.Entity
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
        entityData.define(DATA_ID_FIREWORKS_ITEM, getDefaultItem());
        entityData.define(DATA_ATTACHED_TO_TARGET, OptionalInt.empty());
        entityData.define(DATA_SHOT_AT_ANGLE, false);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean shouldRenderAtSqrDistance(final double distance) {
        return distance < 4096.0d && !isAttachedToEntity();
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean shouldRender(final double camX, final double camY, final double camZ) {
        return super.shouldRender(camX, camY, camZ) && !isAttachedToEntity();
    }

    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void tick() {
        HitResult hitResult;
        Vec3 handAngle;
        super.tick();
        if (isAttachedToEntity()) {
            if (this.attachedToEntity == null) {
                ((OptionalInt) this.entityData.get(DATA_ATTACHED_TO_TARGET)).ifPresent(id -> {
                    Entity ent = level().getEntity(id);
                    if (ent instanceof LivingEntity) {
                        LivingEntity livingEntity = (LivingEntity) ent;
                        this.attachedToEntity = livingEntity;
                    }
                });
            }
            if (this.attachedToEntity != null) {
                if (this.attachedToEntity.isFallFlying()) {
                    Vec3 lookAngle = this.attachedToEntity.getLookAngle();
                    Vec3 movement = this.attachedToEntity.getDeltaMovement();
                    this.attachedToEntity.addDeltaMovement((lookAngle.x * 0.1d) + (((lookAngle.x * 1.5d) - movement.x) * 0.5d), (lookAngle.y * 0.1d) + (((lookAngle.y * 1.5d) - movement.y) * 0.5d), (lookAngle.z * 0.1d) + (((lookAngle.z * 1.5d) - movement.z) * 0.5d));
                    handAngle = this.attachedToEntity.getHandHoldingItemAngle(Items.FIREWORK_ROCKET);
                } else {
                    handAngle = Vec3.ZERO;
                }
                setPos(this.attachedToEntity.getX() + handAngle.x, this.attachedToEntity.getY() + handAngle.y, this.attachedToEntity.getZ() + handAngle.z);
                setDeltaMovement(this.attachedToEntity.getDeltaMovement());
            }
            hitResult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        } else {
            if (!isShotAtAngle()) {
                double horizontalAcceleration = this.horizontalCollision ? 1.0d : 1.15d;
                setDeltaMovement(getDeltaMovement().multiply(horizontalAcceleration, 1.0d, horizontalAcceleration).add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.04d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
            }
            Vec3 movement2 = getDeltaMovement();
            hitResult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            move(MoverType.SELF, movement2);
            applyEffectsFromBlocks();
            setDeltaMovement(movement2);
        }
        if (!this.noPhysics && isAlive() && hitResult.getType() != HitResult.Type.MISS) {
            hitTargetOrDeflectSelf(hitResult);
            this.needsSync = true;
        }
        updateRotation();
        if (this.life == 0 && !isSilent()) {
            level().playSound((Entity) null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.AMBIENT, 3.0f, 1.0f);
        }
        this.life++;
        if (level().isClientSide() && this.life % 2 < 2) {
            level().addParticle(ParticleTypes.FIREWORK, getX(), getY(), getZ(), this.random.nextGaussian() * 0.05d, (-getDeltaMovement().y) * 0.5d, this.random.nextGaussian() * 0.05d);
        }
        if (this.life > this.lifetime) {
            Level level = level();
            if (level instanceof ServerLevel) {
                ServerLevel level2 = (ServerLevel) level;
                explode(level2);
            }
        }
    }

    private void explode(final ServerLevel level) {
        level.broadcastEntityEvent(this, (byte) 17);
        gameEvent(GameEvent.EXPLODE, getOwner());
        dealExplosionDamage(level);
        discard();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHitEntity(final EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            explode(level2);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHitBlock(final BlockHitResult hitResult) {
        BlockPos pos = hitResult.getBlockPos().immutable();
        level().getBlockState(pos).entityInside(level(), pos, this, InsideBlockEffectApplier.NOOP, true);
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            if (hasExplosion()) {
                explode(level2);
            }
        }
        super.onHitBlock(hitResult);
    }

    private boolean hasExplosion() {
        return !getExplosions().isEmpty();
    }

    private void dealExplosionDamage(final ServerLevel level) {
        float damageAmount = 0.0f;
        List<FireworkExplosion> explosions = getExplosions();
        if (!explosions.isEmpty()) {
            damageAmount = 5.0f + (explosions.size() * 2);
        }
        if (damageAmount > 0.0f) {
            if (this.attachedToEntity != null) {
                this.attachedToEntity.hurtServer(level, damageSources().fireworks(this, getOwner()), 5.0f + (explosions.size() * 2));
            }
            Vec3 rocketPos = position();
            List<LivingEntity> targets = level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(5.0d));
            for (LivingEntity target : targets) {
                if (target != this.attachedToEntity && distanceToSqr(target) <= 25.0d) {
                    boolean canSee = false;
                    int testStep = 0;
                    while (true) {
                        if (testStep >= 2) {
                            break;
                        }
                        Vec3 to = new Vec3(target.getX(), target.getY(0.5d * testStep), target.getZ());
                        HitResult clip = level().clip(new ClipContext(rocketPos, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
                        if (clip.getType() != HitResult.Type.MISS) {
                            testStep++;
                        } else {
                            canSee = true;
                            break;
                        }
                    }
                    if (canSee) {
                        float damage = damageAmount * ((float) Math.sqrt((5.0d - distanceTo(target)) / 5.0d));
                        target.hurtServer(level, damageSources().fireworks(this, getOwner()), damage);
                    }
                }
            }
        }
    }

    private boolean isAttachedToEntity() {
        return ((OptionalInt) this.entityData.get(DATA_ATTACHED_TO_TARGET)).isPresent();
    }

    public boolean isShotAtAngle() {
        return ((Boolean) this.entityData.get(DATA_SHOT_AT_ANGLE)).booleanValue();
    }

    @Override // net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 17 && level().isClientSide()) {
            Vec3 movement = getDeltaMovement();
            level().createFireworks(getX(), getY(), getZ(), movement.x, movement.y, movement.z, getExplosions(), !isSilent());
        }
        super.handleEntityEvent(id);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Life", this.life);
        output.putInt("LifeTime", this.lifetime);
        output.store("FireworksItem", ItemStack.CODEC, getItem());
        output.putBoolean("ShotAtAngle", ((Boolean) this.entityData.get(DATA_SHOT_AT_ANGLE)).booleanValue());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.life = input.getIntOr("Life", 0);
        this.lifetime = input.getIntOr("LifeTime", 0);
        this.entityData.set(DATA_ID_FIREWORKS_ITEM, (ItemStack) input.read("FireworksItem", ItemStack.CODEC).orElse(getDefaultItem()));
        this.entityData.set(DATA_SHOT_AT_ANGLE, Boolean.valueOf(input.getBooleanOr("ShotAtAngle", false)));
    }

    private List<FireworkExplosion> getExplosions() {
        ItemStack sourceItemStack = (ItemStack) this.entityData.get(DATA_ID_FIREWORKS_ITEM);
        Fireworks fireworks = (Fireworks) sourceItemStack.get(DataComponents.FIREWORKS);
        return fireworks != null ? fireworks.explosions() : List.of();
    }

    @Override // net.minecraft.world.entity.projectile.ItemSupplier
    public ItemStack getItem() {
        return (ItemStack) this.entityData.get(DATA_ID_FIREWORKS_ITEM);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isAttackable() {
        return false;
    }

    private static ItemStack getDefaultItem() {
        return new ItemStack(Items.FIREWORK_ROCKET);
    }

    @Override // net.minecraft.world.entity.projectile.Projectile
    public DoubleDoubleImmutablePair calculateHorizontalHurtKnockbackDirection(final LivingEntity hurtEntity, final DamageSource damageSource) {
        double dx = hurtEntity.position().x - position().x;
        double dz = hurtEntity.position().z - position().z;
        return DoubleDoubleImmutablePair.of(dx, dz);
    }
}
