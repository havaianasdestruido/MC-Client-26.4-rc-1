package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/SnowflakeParticle.class */
public class SnowflakeParticle extends SingleQuadParticle {
    private final SpriteSet sprites;

    protected SnowflakeParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za, final SpriteSet sprites) {
        super(level, x, y, z, sprites.first());
        this.gravity = 0.225f;
        this.friction = 1.0f;
        this.sprites = sprites;
        this.xd = xa + (((this.random.nextFloat() * 2.0f) - 1.0f) * 0.05f);
        this.yd = ya + (((this.random.nextFloat() * 2.0f) - 1.0f) * 0.05f);
        this.zd = za + (((this.random.nextFloat() * 2.0f) - 1.0f) * 0.05f);
        this.quadSize = 0.1f * ((this.random.nextFloat() * this.random.nextFloat() * 1.0f) + 1.0f);
        this.lifetime = ((int) (16.0d / ((this.random.nextFloat() * 0.8d) + 0.2d))) + 2;
        setSpriteFromAge(sprites);
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.OPAQUE;
    }

    @Override // net.minecraft.client.particle.Particle
    public void tick() {
        super.tick();
        setSpriteFromAge(this.sprites);
        this.xd *= 0.949999988079071d;
        this.yd *= 0.8999999761581421d;
        this.zd *= 0.949999988079071d;
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/SnowflakeParticle$Provider.class */
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(final SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            SnowflakeParticle snowflakeParticle = new SnowflakeParticle(level, x, y, z, xAux, yAux, zAux, this.sprites);
            snowflakeParticle.setColor(0.923f, 0.964f, 0.999f);
            return snowflakeParticle;
        }
    }
}
