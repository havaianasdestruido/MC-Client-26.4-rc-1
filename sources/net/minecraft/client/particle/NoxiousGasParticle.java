package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/NoxiousGasParticle.class */
public class NoxiousGasParticle extends BaseAshSmokeParticle {
    private final float fadeOutStartingPoint;

    protected NoxiousGasParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za, final float scale, final SpriteSet sprites) {
        super(level, x, y, z, 0.1f, 0.1f, 0.1f, xa, ya, za, scale, sprites, 0.3f, 5, -0.02f, true);
        this.rCol = 1.0f;
        this.gCol = 1.0f;
        this.bCol = 1.0f;
        this.lifetime = (int) ((6.0d / ((this.random.nextFloat() * 0.5d) + 0.5d)) * scale);
        this.fadeOutStartingPoint = this.lifetime / 2.0f;
    }

    @Override // net.minecraft.client.particle.BaseAshSmokeParticle, net.minecraft.client.particle.Particle
    public void tick() {
        super.tick();
        if (this.age > this.fadeOutStartingPoint) {
            float framesSinceFadeOutStart = this.age - this.fadeOutStartingPoint;
            setAlpha((this.lifetime - framesSinceFadeOutStart) / this.lifetime);
        }
    }

    @Override // net.minecraft.client.particle.BaseAshSmokeParticle, net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/NoxiousGasParticle$Provider.class */
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(final SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new NoxiousGasParticle(level, x, y, z, xAux, yAux, zAux, 3.0f, this.sprites);
        }
    }
}
