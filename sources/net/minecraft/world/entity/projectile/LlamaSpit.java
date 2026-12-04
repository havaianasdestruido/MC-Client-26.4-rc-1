package net.minecraft.world.entity.projectile;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/projectile/LlamaSpit.class */
public class LlamaSpit extends Projectile {
    public LlamaSpit(final EntityType<? extends LlamaSpit> type, final Level level) {
        super(type, level);
    }

    public LlamaSpit(final Level level, final Llama owner) {
        this(EntityTypes.LLAMA_SPIT, level);
        setOwner(owner);
        setPos(owner.getX() - (((owner.getBbWidth() + 1.0f) * 0.5d) * Mth.sin(owner.yBodyRot * 0.017453292f)), owner.getEyeY() - 0.10000000149011612d, owner.getZ() + ((owner.getBbWidth() + 1.0f) * 0.5d * Mth.cos(owner.yBodyRot * 0.017453292f)));
    }

    @Override // net.minecraft.world.entity.Entity
    protected double getDefaultGravity() {
        return 0.06d;
    }

    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        Vec3 movement = getDeltaMovement();
        HitResult hitResult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        hitTargetOrDeflectSelf(hitResult);
        double x = getX() + movement.x;
        double y = getY() + movement.y;
        double z = getZ() + movement.z;
        updateRotation();
        boolean touchesNoAir = level().findBlocksIn(getBoundingBox()).filterState((v0) -> {
            return v0.isAir();
        }).noneMatched();
        if (touchesNoAir) {
            discard();
        } else if (isInWater()) {
            discard();
        } else {
            setDeltaMovement(movement.scale(getAirDrag()));
            applyGravity();
            setPos(x, y, z);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public float getAirDrag() {
        return 0.99f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHitEntity(final EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        Entity owner = getOwner();
        if (owner instanceof LivingEntity) {
            LivingEntity livingOwner = (LivingEntity) owner;
            Entity target = hitResult.getEntity();
            DamageSource damageSource = damageSources().spit(this, livingOwner);
            Level level = level();
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                if (target.hurtServer(serverLevel, damageSource, 1.0f)) {
                    EnchantmentHelper.doPostAttackEffects(serverLevel, target, damageSource);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHitBlock(final BlockHitResult hitResult) {
        super.onHitBlock(hitResult);
        if (!level().isClientSide()) {
            discard();
        }
    }

    @Override // net.minecraft.world.entity.Entity
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
    }

    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        Vec3 movement = packet.getMovement();
        for (int i = 0; i < 7; i++) {
            double k = 0.4d + (0.1d * i);
            level().addParticle(ParticleTypes.SPIT, getX(), getY(), getZ(), movement.x * k, movement.y, movement.z * k);
        }
        setDeltaMovement(movement);
    }
}
