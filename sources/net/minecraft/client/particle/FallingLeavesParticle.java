package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/FallingLeavesParticle.class */
public class FallingLeavesParticle extends FallingParticle {
    protected FallingLeavesParticle(final ClientLevel level, final double x, final double y, final double z, final TextureAtlasSprite sprite, final float fallAcceleration, final float sideAcceleration, final boolean swirl, final boolean flowAway, final float scale, final float startVelocity) {
        super(level, x, y, z, sprite, fallAcceleration, sideAcceleration, swirl, flowAway, scale, startVelocity);
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/FallingLeavesParticle$CherryProvider.class */
    public static class CherryProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public CherryProvider(final SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new FallingLeavesParticle(level, x, y, z, this.sprites.get(random), 0.25f, 2.0f, false, true, 1.0f, 0.0f);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/FallingLeavesParticle$PaleOakProvider.class */
    public static class PaleOakProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public PaleOakProvider(final SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new FallingLeavesParticle(level, x, y, z, this.sprites.get(random), 0.07f, 10.0f, true, false, 2.0f, 0.021f);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/FallingLeavesParticle$PoplarProvider.class */
    public static class PoplarProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public PoplarProvider(final SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new FallingLeavesParticle(level, x, y, z, this.sprites.get(random), 0.07f, 10.0f, true, false, 2.0f, 0.021f);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/FallingLeavesParticle$TintedLeavesProvider.class */
    public static class TintedLeavesProvider implements ParticleProvider<ColorParticleOption> {
        private final SpriteSet sprites;

        public TintedLeavesProvider(final SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final ColorParticleOption options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            FallingLeavesParticle particle = new FallingLeavesParticle(level, x, y, z, this.sprites.get(random), 0.07f, 10.0f, true, false, 2.0f, 0.021f);
            particle.setColor(options.getRed(), options.getGreen(), options.getBlue());
            return particle;
        }
    }
}
