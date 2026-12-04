package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/DustPlumeParticle.class */
public class DustPlumeParticle extends BaseAshSmokeParticle {
    private static final int COLOR_RGB24 = 12235202;

    protected DustPlumeParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za, final float scale, final SpriteSet sprites) {
        super(level, x, y, z, 0.7f, 0.6f, 0.7f, xa, ya + 0.15000000596046448d, za, scale, sprites, 0.5f, 7, 0.5f, false);
        float colorShift = this.random.nextFloat() * 0.2f;
        this.rCol = (ARGB.red(COLOR_RGB24) / 255.0f) - colorShift;
        this.gCol = (ARGB.green(COLOR_RGB24) / 255.0f) - colorShift;
        this.bCol = (ARGB.blue(COLOR_RGB24) / 255.0f) - colorShift;
    }

    @Override // net.minecraft.client.particle.BaseAshSmokeParticle, net.minecraft.client.particle.Particle
    public void tick() {
        this.gravity = 0.88f * this.gravity;
        this.friction = 0.92f * this.friction;
        super.tick();
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/DustPlumeParticle$Provider.class */
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(final SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new DustPlumeParticle(level, x, y, z, xAux, yAux, zAux, 1.0f, this.sprites);
        }
    }
}
