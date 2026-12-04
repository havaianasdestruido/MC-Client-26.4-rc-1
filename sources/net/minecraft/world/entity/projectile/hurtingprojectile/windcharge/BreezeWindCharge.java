package net.minecraft.world.entity.projectile.hurtingprojectile.windcharge;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/projectile/hurtingprojectile/windcharge/BreezeWindCharge.class */
public class BreezeWindCharge extends AbstractWindCharge {
    private static final float RADIUS = 3.0f;

    public BreezeWindCharge(final EntityType<? extends AbstractWindCharge> type, final Level level) {
        super(type, level);
    }

    public BreezeWindCharge(final Breeze breeze, final Level level) {
        super(EntityTypes.BREEZE_WIND_CHARGE, level, breeze, breeze.getX(), breeze.getFiringYPosition(), breeze.getZ());
    }

    @Override // net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge
    protected void explode(final Vec3 position) {
        level().explode(this, null, EXPLOSION_DAMAGE_CALCULATOR, position.x(), position.y(), position.z(), 3.0f, false, Level.ExplosionInteraction.TRIGGER, ParticleTypes.GUST_EMITTER_SMALL, ParticleTypes.GUST_EMITTER_LARGE, WeightedList.of(), SoundEvents.BREEZE_WIND_CHARGE_BURST);
    }
}
