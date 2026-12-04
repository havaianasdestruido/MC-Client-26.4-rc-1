package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/GlowParticle.class */
public class GlowParticle extends SingleQuadParticle {
    private final SpriteSet sprites;

    private GlowParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za, final SpriteSet sprites) {
        super(level, x, y, z, xa, ya, za, sprites.first());
        this.friction = 0.96f;
        this.speedUpWhenYMotionIsBlocked = true;
        this.sprites = sprites;
        this.quadSize *= 0.75f;
        this.hasPhysics = false;
        setSpriteFromAge(sprites);
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.OPAQUE;
    }

    @Override // net.minecraft.client.particle.Particle
    public int getLightCoords(final float a) {
        return LightCoordsUtil.addSmoothBlockEmission(super.getLightCoords(a), (this.age + a) / this.lifetime);
    }

    @Override // net.minecraft.client.particle.Particle
    public void tick() {
        super.tick();
        setSpriteFromAge(this.sprites);
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/GlowParticle$GlowSquidProvider.class */
    public static class GlowSquidProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public GlowSquidProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            GlowParticle glowParticle = new GlowParticle(level, x, y, z, 0.5d - random.nextDouble(), yAux, 0.5d - random.nextDouble(), this.sprite);
            if (random.nextBoolean()) {
                glowParticle.setColor(0.6f, 1.0f, 0.8f);
            } else {
                glowParticle.setColor(0.08f, 0.4f, 0.4f);
            }
            glowParticle.yd *= 0.20000000298023224d;
            if (xAux == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && zAux == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                glowParticle.xd *= 0.10000000149011612d;
                glowParticle.zd *= 0.10000000149011612d;
            }
            glowParticle.setLifetime((int) (8.0d / ((random.nextDouble() * 0.8d) + 0.2d)));
            return glowParticle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/GlowParticle$WaxOnProvider.class */
    public static class WaxOnProvider implements ParticleProvider<SimpleParticleType> {
        private static final double SPEED_FACTOR = 0.01d;
        private final SpriteSet sprite;

        public WaxOnProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            GlowParticle glowParticle = new GlowParticle(level, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, this.sprite);
            glowParticle.setColor(0.91f, 0.55f, 0.08f);
            glowParticle.setParticleSpeed((xAux * SPEED_FACTOR) / 2.0d, yAux * SPEED_FACTOR, (zAux * SPEED_FACTOR) / 2.0d);
            glowParticle.setLifetime(random.nextInt(30) + 10);
            return glowParticle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/GlowParticle$WaxOffProvider.class */
    public static class WaxOffProvider implements ParticleProvider<SimpleParticleType> {
        private static final double SPEED_FACTOR = 0.01d;
        private final SpriteSet sprite;

        public WaxOffProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            GlowParticle glowParticle = new GlowParticle(level, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, this.sprite);
            glowParticle.setColor(1.0f, 0.9f, 1.0f);
            glowParticle.setParticleSpeed((xAux * SPEED_FACTOR) / 2.0d, yAux * SPEED_FACTOR, (zAux * SPEED_FACTOR) / 2.0d);
            glowParticle.setLifetime(random.nextInt(30) + 10);
            return glowParticle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/GlowParticle$ElectricSparkProvider.class */
    public static class ElectricSparkProvider implements ParticleProvider<SimpleParticleType> {
        private static final double SPEED_FACTOR = 0.25d;
        private final SpriteSet sprite;

        public ElectricSparkProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            GlowParticle glowParticle = new GlowParticle(level, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, this.sprite);
            glowParticle.setColor(1.0f, 0.9f, 1.0f);
            glowParticle.setParticleSpeed(xAux * 0.25d, yAux * 0.25d, zAux * 0.25d);
            glowParticle.setLifetime(random.nextInt(2) + 2);
            return glowParticle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/GlowParticle$ScrapeProvider.class */
    public static class ScrapeProvider implements ParticleProvider<SimpleParticleType> {
        private static final double SPEED_FACTOR = 0.01d;
        private final SpriteSet sprite;

        public ScrapeProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            GlowParticle glowParticle = new GlowParticle(level, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, this.sprite);
            if (random.nextBoolean()) {
                glowParticle.setColor(0.29f, 0.58f, 0.51f);
            } else {
                glowParticle.setColor(0.43f, 0.77f, 0.62f);
            }
            glowParticle.setParticleSpeed(xAux * SPEED_FACTOR, yAux * SPEED_FACTOR, zAux * SPEED_FACTOR);
            glowParticle.setLifetime(random.nextInt(30) + 10);
            return glowParticle;
        }
    }
}
