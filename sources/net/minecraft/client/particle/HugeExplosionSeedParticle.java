package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/HugeExplosionSeedParticle.class */
public class HugeExplosionSeedParticle extends NoRenderParticle {
    private HugeExplosionSeedParticle(final ClientLevel level, final double x, final double y, final double z) {
        super(level, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        this.lifetime = 8;
    }

    @Override // net.minecraft.client.particle.Particle
    public void tick() {
        for (int i = 0; i < 6; i++) {
            double xx = this.x + ((this.random.nextDouble() - this.random.nextDouble()) * 4.0d);
            double yy = this.y + ((this.random.nextDouble() - this.random.nextDouble()) * 4.0d);
            double zz = this.z + ((this.random.nextDouble() - this.random.nextDouble()) * 4.0d);
            this.level.addParticle(ParticleTypes.EXPLOSION, xx, yy, zz, this.age / this.lifetime, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
        this.age++;
        if (this.age == this.lifetime) {
            remove();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/HugeExplosionSeedParticle$Provider.class */
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new HugeExplosionSeedParticle(level, x, y, z);
        }
    }
}
