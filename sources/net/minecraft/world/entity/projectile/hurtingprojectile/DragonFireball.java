package net.minecraft.world.entity.projectile.hurtingprojectile;

import java.util.Iterator;
import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/projectile/hurtingprojectile/DragonFireball.class */
public class DragonFireball extends AbstractHurtingProjectile {
    public static final float SPLASH_RANGE = 4.0f;

    public DragonFireball(final EntityType<? extends DragonFireball> type, final Level level) {
        super(type, level);
    }

    public DragonFireball(final Level level, final LivingEntity mob, final Vec3 direction) {
        super(EntityTypes.DRAGON_FIREBALL, mob, direction, level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHit(final HitResult hitResult) {
        super.onHit(hitResult);
        if (!level().isClientSide()) {
            List<LivingEntity> entitiesOfClass = level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(4.0d, 2.0d, 4.0d));
            AreaEffectCloud cloud = new AreaEffectCloud(level(), getX(), getY(), getZ());
            Entity owner = getOwner();
            if (owner instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) owner;
                cloud.setOwner(livingEntity);
            }
            cloud.setCustomParticle(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0f));
            cloud.setRadius(3.0f);
            cloud.setDuration(600);
            cloud.setRadiusPerTick((7.0f - cloud.getRadius()) / cloud.getDuration());
            cloud.setPotionDurationScale(0.25f);
            cloud.addEffect(new MobEffectInstance(MobEffects.INSTANT_DAMAGE, 1, 1));
            if (!entitiesOfClass.isEmpty()) {
                Iterator<LivingEntity> it = entitiesOfClass.iterator();
                while (true) {
                    if (!it.hasNext()) {
                        break;
                    }
                    LivingEntity entity = it.next();
                    double dist = distanceToSqr(entity);
                    if (dist < 16.0d) {
                        cloud.setPos(entity.getX(), entity.getY(), entity.getZ());
                        break;
                    }
                }
            }
            level().levelEvent(LevelEvent.PARTICLES_DRAGON_FIREBALL_SPLASH, blockPosition(), isSilent() ? -1 : 1);
            level().addFreshEntity(cloud);
            discard();
        }
    }

    @Override // net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile
    protected ParticleOptions getTrailParticle() {
        return PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0f);
    }

    @Override // net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile
    protected boolean shouldBurn() {
        return false;
    }
}
