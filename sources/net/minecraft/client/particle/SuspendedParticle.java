package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ParticleLimit;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/SuspendedParticle.class */
public class SuspendedParticle extends SingleQuadParticle {
    private SuspendedParticle(final ClientLevel level, final double x, final double y, final double z, final TextureAtlasSprite sprite) {
        super(level, x, y - 0.125d, z, sprite);
        setSize(0.01f, 0.01f);
        this.quadSize *= (this.random.nextFloat() * 0.6f) + 0.2f;
        this.lifetime = (int) (16.0d / ((this.random.nextFloat() * 0.8d) + 0.2d));
        this.hasPhysics = false;
        this.friction = 1.0f;
        this.gravity = 0.0f;
    }

    private SuspendedParticle(final ClientLevel level, final double x, final double y, final double z, final double xd, final double yd, final double zd, final TextureAtlasSprite sprite) {
        super(level, x, y - 0.125d, z, xd, yd, zd, sprite);
        setSize(0.01f, 0.01f);
        this.quadSize *= (this.random.nextFloat() * 0.6f) + 0.6f;
        this.lifetime = (int) (16.0d / ((this.random.nextFloat() * 0.8d) + 0.2d));
        this.hasPhysics = false;
        this.friction = 1.0f;
        this.gravity = 0.0f;
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.OPAQUE;
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/SuspendedParticle$UnderwaterProvider.class */
    public static class UnderwaterProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public UnderwaterProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            SuspendedParticle particle = new SuspendedParticle(level, x, y, z, this.sprite.get(random));
            particle.setColor(0.4f, 0.4f, 0.7f);
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/SuspendedParticle$SporeBlossomAirProvider.class */
    public static class SporeBlossomAirProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public SporeBlossomAirProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            SuspendedParticle particle = new SuspendedParticle(this, level, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -0.800000011920929d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, this.sprite.get(random)) { // from class: net.minecraft.client.particle.SuspendedParticle.SporeBlossomAirProvider.1
                {
                    Objects.requireNonNull(this);
                }

                @Override // net.minecraft.client.particle.Particle
                public Optional<ParticleLimit> getParticleLimit() {
                    return Optional.of(ParticleLimit.SPORE_BLOSSOM);
                }
            };
            particle.lifetime = Mth.randomBetweenInclusive(random, 500, 1000);
            particle.gravity = 0.01f;
            particle.setColor(0.32f, 0.5f, 0.22f);
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/SuspendedParticle$CrimsonSporeProvider.class */
    public static class CrimsonSporeProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public CrimsonSporeProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            double xa = random.nextGaussian() * 9.999999974752427E-7d;
            double ya = random.nextGaussian() * 9.999999747378752E-5d;
            double za = random.nextGaussian() * 9.999999974752427E-7d;
            SuspendedParticle particle = new SuspendedParticle(level, x, y, z, xa, ya, za, this.sprite.get(random));
            particle.setColor(0.9f, 0.4f, 0.5f);
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/SuspendedParticle$WarpedSporeProvider.class */
    public static class WarpedSporeProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public WarpedSporeProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            double ya = random.nextFloat() * (-1.9d) * random.nextFloat() * 0.1d;
            SuspendedParticle particle = new SuspendedParticle(level, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, ya, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, this.sprite.get(random));
            particle.setColor(0.1f, 0.1f, 0.3f);
            particle.setSize(0.001f, 0.001f);
            return particle;
        }
    }
}
