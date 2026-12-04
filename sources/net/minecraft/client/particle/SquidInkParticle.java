package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/SquidInkParticle.class */
public class SquidInkParticle extends SimpleAnimatedParticle {
    private SquidInkParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za, final int color, final SpriteSet sprites) {
        super(level, x, y, z, sprites, 0.0f);
        this.friction = 0.92f;
        this.quadSize = 0.5f;
        setAlpha(1.0f);
        setColor(ARGB.redFloat(color), ARGB.greenFloat(color), ARGB.blueFloat(color));
        this.lifetime = (int) ((this.quadSize * 12.0f) / ((this.random.nextFloat() * 0.8f) + 0.2f));
        setSpriteFromAge(sprites);
        this.hasPhysics = false;
        this.xd = xa;
        this.yd = ya;
        this.zd = za;
    }

    @Override // net.minecraft.client.particle.SimpleAnimatedParticle, net.minecraft.client.particle.Particle
    public void tick() {
        super.tick();
        if (!this.removed) {
            setSpriteFromAge(this.sprites);
            if (this.age > this.lifetime / 2) {
                setAlpha(1.0f - ((this.age - (this.lifetime / 2)) / this.lifetime));
            }
            if (this.level.getBlockState(BlockPos.containing(this.x, this.y, this.z)).isAir()) {
                this.yd -= 0.007400000002235174d;
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/SquidInkParticle$Provider.class */
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(final SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new SquidInkParticle(level, x, y, z, xAux, yAux, zAux, -16777216, this.sprites);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/SquidInkParticle$GlowInkProvider.class */
    public static class GlowInkProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public GlowInkProvider(final SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new SquidInkParticle(level, x, y, z, xAux, yAux, zAux, ARGB.colorFromFloat(1.0f, 0.2f, 0.8f, 0.6f), this.sprites);
        }
    }
}
