package net.minecraft.world.entity.projectile.hurtingprojectile.windcharge;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SimpleExplosionDamageCalculator;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/projectile/hurtingprojectile/windcharge/WindCharge.class */
public class WindCharge extends AbstractWindCharge {
    private static final float RADIUS = 1.2f;
    private int noDeflectTicks;
    private static final ExplosionDamageCalculator EXPLOSION_DAMAGE_CALCULATOR = new SimpleExplosionDamageCalculator(true, false, Optional.of(Float.valueOf(1.22f)), BuiltInRegistries.BLOCK.get(BlockTags.BLOCKS_WIND_CHARGE_EXPLOSIONS).map(Function.identity()));
    private static final float MIN_CAMERA_DISTANCE_SQUARED = Mth.square(3.5f);

    public WindCharge(final EntityType<? extends AbstractWindCharge> type, final Level level) {
        super(type, level);
        this.noDeflectTicks = 5;
    }

    public WindCharge(final Player player, final Level level, final double x, final double y, final double z) {
        super(EntityTypes.WIND_CHARGE, level, player, x, y, z);
        this.noDeflectTicks = 5;
    }

    public WindCharge(final Level level, final double x, final double y, final double z, final Vec3 direction) {
        super(EntityTypes.WIND_CHARGE, x, y, z, direction, level);
        this.noDeflectTicks = 5;
    }

    @Override // net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile, net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (this.noDeflectTicks > 0) {
            this.noDeflectTicks--;
        }
    }

    @Override // net.minecraft.world.entity.projectile.Projectile
    public boolean deflect(final ProjectileDeflection deflection, final Entity deflectingEntity, final EntityReference<Entity> newOwner, final boolean byAttack, final Vec3 power) {
        if (this.noDeflectTicks > 0) {
            return false;
        }
        return super.deflect(deflection, deflectingEntity, newOwner, byAttack, power);
    }

    @Override // net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge
    protected void explode(final Vec3 position) {
        level().explode(this, null, EXPLOSION_DAMAGE_CALCULATOR, position.x(), position.y(), position.z(), 1.2f, false, Level.ExplosionInteraction.TRIGGER, ParticleTypes.GUST_EMITTER_SMALL, ParticleTypes.GUST_EMITTER_LARGE, WeightedList.of(), SoundEvents.WIND_CHARGE_BURST);
    }

    @Override // net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile, net.minecraft.world.entity.Entity
    public boolean shouldRenderAtSqrDistance(final double distance) {
        if (this.tickCount < 2 && distance < MIN_CAMERA_DISTANCE_SQUARED) {
            return false;
        }
        return super.shouldRenderAtSqrDistance(distance);
    }
}
