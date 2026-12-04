package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/TotemParticle.class */
public class TotemParticle extends SimpleAnimatedParticle {
    private TotemParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za, final SpriteSet sprites) {
        super(level, x, y, z, sprites, 1.25f);
        this.friction = 0.6f;
        this.xd = xa;
        this.yd = ya;
        this.zd = za;
        this.quadSize *= 0.75f;
        this.lifetime = 60 + this.random.nextInt(12);
        setSpriteFromAge(sprites);
        if (this.random.nextInt(4) == 0) {
            setColor(0.6f + (this.random.nextFloat() * 0.2f), 0.6f + (this.random.nextFloat() * 0.3f), this.random.nextFloat() * 0.2f);
        } else {
            setColor(0.1f + (this.random.nextFloat() * 0.2f), 0.4f + (this.random.nextFloat() * 0.3f), this.random.nextFloat() * 0.2f);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/TotemParticle$Provider.class */
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(final SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new TotemParticle(level, x, y, z, xAux, yAux, zAux, this.sprites);
        }
    }
}
