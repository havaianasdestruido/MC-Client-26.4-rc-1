package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/particle/TrackingEmitter.class */
public class TrackingEmitter extends NoRenderParticle {
    private final Entity entity;
    private int life;
    private final int lifeTime;
    private final ParticleOptions particleType;

    public TrackingEmitter(final ClientLevel level, final Entity entity, final ParticleOptions particleType) {
        this(level, entity, particleType, 3);
    }

    public TrackingEmitter(final ClientLevel level, final Entity entity, final ParticleOptions particleType, final int lifeTime) {
        this(level, entity, particleType, lifeTime, entity.getDeltaMovement());
    }

    private TrackingEmitter(final ClientLevel level, final Entity entity, final ParticleOptions particleType, final int lifeTime, final Vec3 movement) {
        super(level, entity.getX(), entity.getY(0.5d), entity.getZ(), movement.x, movement.y, movement.z);
        this.entity = entity;
        this.lifeTime = lifeTime;
        this.particleType = particleType;
        tick();
    }

    @Override // net.minecraft.client.particle.Particle
    public void tick() {
        for (int i = 0; i < 16; i++) {
            double xa = (this.random.nextFloat() * 2.0f) - 1.0f;
            double ya = (this.random.nextFloat() * 2.0f) - 1.0f;
            double za = (this.random.nextFloat() * 2.0f) - 1.0f;
            if ((xa * xa) + (ya * ya) + (za * za) <= 1.0d) {
                double x = this.entity.getX(xa / 4.0d);
                double y = this.entity.getY(0.5d + (ya / 4.0d));
                double z = this.entity.getZ(za / 4.0d);
                this.level.addParticle(this.particleType, x, y, z, xa, ya + 0.2d, za);
            }
        }
        this.life++;
        if (this.life >= this.lifeTime) {
            remove();
        }
    }
}
