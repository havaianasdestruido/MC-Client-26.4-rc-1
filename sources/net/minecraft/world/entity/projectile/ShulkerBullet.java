package net.minecraft.world.entity.projectile;

import com.google.common.base.MoreObjects;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/projectile/ShulkerBullet.class */
public class ShulkerBullet extends Projectile {
    private static final double SPEED = 0.15d;
    private EntityReference<Entity> finalTarget;
    private Direction currentMoveDirection;
    private int flightSteps;
    private double targetDeltaX;
    private double targetDeltaY;
    private double targetDeltaZ;

    public ShulkerBullet(final EntityType<? extends ShulkerBullet> type, final Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public ShulkerBullet(final Level level, final LivingEntity owner, final Entity target, final Direction.Axis invalidStartAxis) {
        this(EntityTypes.SHULKER_BULLET, level);
        setOwner(owner);
        Vec3 position = owner.getBoundingBox().getCenter();
        snapTo(position.x, position.y, position.z, getYRot(), getXRot());
        this.finalTarget = EntityReference.of(target);
        this.currentMoveDirection = Direction.UP;
        selectNextMoveDirection(invalidStartAxis, target);
    }

    @Override // net.minecraft.world.entity.Entity
    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (this.finalTarget != null) {
            output.store("Target", UUIDUtil.CODEC, this.finalTarget.getUUID());
        }
        output.storeNullable("Dir", Direction.LEGACY_ID_CODEC, this.currentMoveDirection);
        output.putInt("Steps", this.flightSteps);
        output.putDouble("TXD", this.targetDeltaX);
        output.putDouble("TYD", this.targetDeltaY);
        output.putDouble("TZD", this.targetDeltaZ);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.flightSteps = input.getIntOr("Steps", 0);
        this.targetDeltaX = input.getDoubleOr("TXD", RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        this.targetDeltaY = input.getDoubleOr("TYD", RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        this.targetDeltaZ = input.getDoubleOr("TZD", RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        this.currentMoveDirection = (Direction) input.read("Dir", Direction.LEGACY_ID_CODEC).orElse(null);
        this.finalTarget = EntityReference.read(input, "Target");
    }

    @Override // net.minecraft.world.entity.Entity
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
    }

    private Direction getMoveDirection() {
        return this.currentMoveDirection;
    }

    private void setMoveDirection(final Direction direction) {
        this.currentMoveDirection = direction;
    }

    private void selectNextMoveDirection(final Direction.Axis avoidAxis, final Entity target) {
        BlockPos targetPos;
        double yOffset = 0.5d;
        if (target == null) {
            targetPos = blockPosition().below();
        } else {
            yOffset = target.getBbHeight() * 0.5d;
            targetPos = BlockPos.containing(target.getX(), target.getY() + yOffset, target.getZ());
        }
        double targetX = targetPos.getX() + 0.5d;
        double targetY = targetPos.getY() + yOffset;
        double targetZ = targetPos.getZ() + 0.5d;
        Direction selection = null;
        if (!targetPos.closerToCenterThan(position(), 2.0d)) {
            BlockPos current = blockPosition();
            List<Direction> options = new ArrayList<>();
            if (avoidAxis != Direction.Axis.X) {
                if (current.getX() < targetPos.getX() && level().isEmptyBlock(current.east())) {
                    options.add(Direction.EAST);
                } else if (current.getX() > targetPos.getX() && level().isEmptyBlock(current.west())) {
                    options.add(Direction.WEST);
                }
            }
            if (avoidAxis != Direction.Axis.Y) {
                if (current.getY() < targetPos.getY() && level().isEmptyBlock(current.above())) {
                    options.add(Direction.UP);
                } else if (current.getY() > targetPos.getY() && level().isEmptyBlock(current.below())) {
                    options.add(Direction.DOWN);
                }
            }
            if (avoidAxis != Direction.Axis.Z) {
                if (current.getZ() < targetPos.getZ() && level().isEmptyBlock(current.south())) {
                    options.add(Direction.SOUTH);
                } else if (current.getZ() > targetPos.getZ() && level().isEmptyBlock(current.north())) {
                    options.add(Direction.NORTH);
                }
            }
            selection = Direction.getRandom(this.random);
            if (options.isEmpty()) {
                for (int attempts = 5; !level().isEmptyBlock(current.relative(selection)) && attempts > 0; attempts--) {
                    selection = Direction.getRandom(this.random);
                }
            } else {
                selection = options.get(this.random.nextInt(options.size()));
            }
            targetX = getX() + selection.getStepX();
            targetY = getY() + selection.getStepY();
            targetZ = getZ() + selection.getStepZ();
        }
        setMoveDirection(selection);
        double xa = targetX - getX();
        double ya = targetY - getY();
        double za = targetZ - getZ();
        double distance = Math.sqrt((xa * xa) + (ya * ya) + (za * za));
        if (distance == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            this.targetDeltaX = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            this.targetDeltaY = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            this.targetDeltaZ = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        } else {
            this.targetDeltaX = (xa / distance) * 0.15d;
            this.targetDeltaY = (ya / distance) * 0.15d;
            this.targetDeltaZ = (za / distance) * 0.15d;
        }
        this.needsSync = true;
        this.flightSteps = 10 + (this.random.nextInt(5) * 10);
    }

    @Override // net.minecraft.world.entity.Entity
    public void checkDespawn() {
        if (level().getDifficulty() == Difficulty.PEACEFUL) {
            discard();
        }
    }

    @Override // net.minecraft.world.entity.Entity
    protected double getDefaultGravity() {
        return 0.04d;
    }

    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        Entity finalTarget = !level().isClientSide() ? EntityReference.getEntity(this.finalTarget, level()) : null;
        HitResult hitResult = null;
        if (!level().isClientSide()) {
            if (finalTarget == null) {
                this.finalTarget = null;
            }
            if (finalTarget != null && finalTarget.isAlive() && (!(finalTarget instanceof Player) || !finalTarget.isSpectator())) {
                this.targetDeltaX = Math.clamp(this.targetDeltaX * 1.025d, -1.0d, 1.0d);
                this.targetDeltaY = Math.clamp(this.targetDeltaY * 1.025d, -1.0d, 1.0d);
                this.targetDeltaZ = Math.clamp(this.targetDeltaZ * 1.025d, -1.0d, 1.0d);
                Vec3 movement = getDeltaMovement();
                addDeltaMovement((this.targetDeltaX - movement.x) * 0.2d, (this.targetDeltaY - movement.y) * 0.2d, (this.targetDeltaZ - movement.z) * 0.2d);
            } else {
                applyGravity();
            }
            hitResult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        }
        Vec3 movement2 = getDeltaMovement();
        setPos(position().add(movement2));
        applyEffectsFromBlocks();
        if (this.portalProcess != null && this.portalProcess.isInsidePortalThisTick()) {
            handlePortal();
        }
        if (hitResult != null && isAlive() && hitResult.getType() != HitResult.Type.MISS) {
            hitTargetOrDeflectSelf(hitResult);
        }
        ProjectileUtil.rotateTowardsMovement(this, 0.5f);
        if (level().isClientSide()) {
            level().addParticle(ParticleTypes.END_ROD, getX() - movement2.x, (getY() - movement2.y) + 0.15d, getZ() - movement2.z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        } else if (finalTarget != null) {
            if (this.flightSteps > 0) {
                this.flightSteps--;
                if (this.flightSteps == 0) {
                    selectNextMoveDirection(this.currentMoveDirection == null ? null : this.currentMoveDirection.getAxis(), finalTarget);
                }
            }
            if (this.currentMoveDirection != null) {
                BlockPos current = blockPosition();
                Direction.Axis axis = this.currentMoveDirection.getAxis();
                if (level().loadedAndEntityCanStandOn(current.relative(this.currentMoveDirection), this)) {
                    selectNextMoveDirection(axis, finalTarget);
                    return;
                }
                BlockPos targetPos = finalTarget.blockPosition();
                if ((axis == Direction.Axis.X && current.getX() == targetPos.getX()) || ((axis == Direction.Axis.Z && current.getZ() == targetPos.getZ()) || (axis == Direction.Axis.Y && current.getY() == targetPos.getY()))) {
                    selectNextMoveDirection(axis, finalTarget);
                }
            }
        }
    }

    @Override // net.minecraft.world.entity.Entity
    protected boolean isAffectedByBlocks() {
        return !isRemoved();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public boolean canHitEntity(final Entity entity) {
        return super.canHitEntity(entity) && !entity.noPhysics;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isOnFire() {
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean shouldRenderAtSqrDistance(final double distance) {
        return distance < 16384.0d;
    }

    @Override // net.minecraft.world.entity.Entity
    public float getLightLevelDependentMagicValue() {
        return 1.0f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHitEntity(final EntityHitResult hitResult) {
        LivingEntity livingEntity;
        super.onHitEntity(hitResult);
        Entity target = hitResult.getEntity();
        Entity owner = getOwner();
        if (owner instanceof LivingEntity) {
            LivingEntity livingEntity2 = (LivingEntity) owner;
            livingEntity = livingEntity2;
        } else {
            livingEntity = null;
        }
        LivingEntity livingOwner = livingEntity;
        DamageSource damageSource = damageSources().mobProjectile(this, livingOwner);
        boolean wasHurt = target.hurtOrSimulate(damageSource, 4.0f);
        if (wasHurt) {
            Level level = level();
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                EnchantmentHelper.doPostAttackEffects(serverLevel, target, damageSource);
            }
            if (target instanceof LivingEntity) {
                LivingEntity livingTarget = (LivingEntity) target;
                livingTarget.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 200), (Entity) MoreObjects.firstNonNull(owner, this));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHitBlock(final BlockHitResult hitResult) {
        super.onHitBlock(hitResult);
        ((ServerLevel) level()).sendParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 2, 0.2d, 0.2d, 0.2d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        playSound(SoundEvents.SHULKER_BULLET_HIT);
    }

    @Override // net.minecraft.world.entity.projectile.Projectile
    protected void onRedirectProjectile(final Projectile hitProjectile) {
        hitProjectile.deflect(ProjectileDeflection.MOMENTUM_DEFLECT, (Entity) this, this.owner, true, 1.0d);
    }

    private void destroy() {
        discard();
        level().gameEvent(GameEvent.ENTITY_DAMAGE, position(), GameEvent.Context.of(this));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHit(final HitResult hitResult) {
        super.onHit(hitResult);
        destroy();
    }

    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public boolean isPickable() {
        return true;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean hurtClient(final DamageSource source) {
        return true;
    }

    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        playSound(SoundEvents.SHULKER_BULLET_HURT);
        level.sendParticles(ParticleTypes.CRIT, getX(), getY(), getZ(), 15, 0.2d, 0.2d, 0.2d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        destroy();
        return true;
    }

    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        setDeltaMovement(packet.getMovement());
    }
}
