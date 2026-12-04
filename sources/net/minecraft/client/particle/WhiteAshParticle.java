package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/WhiteAshParticle.class */
public class WhiteAshParticle extends BaseAshSmokeParticle {
    private static final int COLOR_RGB24 = 12235202;

    protected WhiteAshParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za, final float scale, final SpriteSet sprites) {
        super(level, x, y, z, 0.1f, -0.1f, 0.1f, xa, ya, za, scale, sprites, 0.0f, 20, 0.0125f, false);
        this.rCol = ARGB.red(COLOR_RGB24) / 255.0f;
        this.gCol = ARGB.green(COLOR_RGB24) / 255.0f;
        this.bCol = ARGB.blue(COLOR_RGB24) / 255.0f;
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/WhiteAshParticle$Provider.class */
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(final SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            double xa = randomDirection(random) * (-1.9d) * randomDirection(random) * 0.1d;
            double ya = random.nextFloat() * (-0.5d) * random.nextFloat() * 0.1d * 5.0d;
            double za = randomDirection(random) * (-1.9d) * randomDirection(random) * 0.1d;
            return new WhiteAshParticle(level, x, y, z, xa, ya, za, 1.0f, this.sprites);
        }

        private float randomDirection(final RandomSource random) {
            return (2.0f * random.nextFloat()) - 1.0f;
        }
    }
}
