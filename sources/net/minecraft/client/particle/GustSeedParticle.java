package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/GustSeedParticle.class */
public class GustSeedParticle extends NoRenderParticle {
    private final double scale;
    private final int tickDelayInBetween;

    private GustSeedParticle(final ClientLevel level, final double x, final double y, final double z, final double scale, final int lifetime, final int tickDelayInBetween) {
        super(level, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        this.scale = scale;
        this.lifetime = lifetime;
        this.tickDelayInBetween = tickDelayInBetween;
    }

    @Override // net.minecraft.client.particle.Particle
    public void tick() {
        if (this.age % (this.tickDelayInBetween + 1) == 0) {
            for (int i = 0; i < 3; i++) {
                double x = this.x + ((this.random.nextDouble() - this.random.nextDouble()) * this.scale);
                double y = this.y + ((this.random.nextDouble() - this.random.nextDouble()) * this.scale);
                double z = this.z + ((this.random.nextDouble() - this.random.nextDouble()) * this.scale);
                this.level.addParticle(ParticleTypes.GUST, x, y, z, this.age / this.lifetime, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
        }
        int i2 = this.age;
        this.age = i2 + 1;
        if (i2 == this.lifetime) {
            remove();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/GustSeedParticle$Provider.class */
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final double scale;
        private final int lifetime;
        private final int tickDelayInBetween;

        public Provider(final double scale, final int lifetime, final int tickDelayInBetween) {
            this.scale = scale;
            this.lifetime = lifetime;
            this.tickDelayInBetween = tickDelayInBetween;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new GustSeedParticle(level, x, y, z, this.scale, this.lifetime, this.tickDelayInBetween);
        }
    }
}
