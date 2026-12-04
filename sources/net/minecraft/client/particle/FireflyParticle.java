package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/FireflyParticle.class */
public class FireflyParticle extends SingleQuadParticle {
    private static final float PARTICLE_FADE_OUT_LIGHT_TIME = 0.3f;
    private static final float PARTICLE_FADE_IN_LIGHT_TIME = 0.1f;
    private static final float PARTICLE_FADE_OUT_ALPHA_TIME = 0.5f;
    private static final float PARTICLE_FADE_IN_ALPHA_TIME = 0.3f;
    private static final int PARTICLE_MIN_LIFETIME = 200;
    private static final int PARTICLE_MAX_LIFETIME = 300;

    private FireflyParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za, final TextureAtlasSprite sprite) {
        super(level, x, y, z, xa, ya, za, sprite);
        this.speedUpWhenYMotionIsBlocked = true;
        this.friction = 0.96f;
        this.quadSize *= 0.75f;
        this.yd *= 0.800000011920929d;
        this.xd *= 0.800000011920929d;
        this.zd *= 0.800000011920929d;
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }

    @Override // net.minecraft.client.particle.Particle
    public int getLightCoords(final float a) {
        return (int) (255.0f * getFadeAmount(getLifetimeProgress(this.age + a), 0.1f, 0.3f));
    }

    @Override // net.minecraft.client.particle.Particle
    public void tick() {
        super.tick();
        if (!this.level.getBlockState(BlockPos.containing(this.x, this.y, this.z)).isAir()) {
            remove();
            return;
        }
        setAlpha(getFadeAmount(getLifetimeProgress(this.age), 0.3f, 0.5f));
        if (this.random.nextFloat() > 0.95f || this.age == 1) {
            setParticleSpeed((-0.05f) + (0.1f * this.random.nextFloat()), (-0.05f) + (0.1f * this.random.nextFloat()), (-0.05f) + (0.1f * this.random.nextFloat()));
        }
    }

    private float getLifetimeProgress(final float currentAge) {
        return Math.clamp(currentAge / this.lifetime, 0.0f, 1.0f);
    }

    private static float getFadeAmount(final float lifetimeProgress, final float fadeInTime, final float fadeOutTime) {
        if (lifetimeProgress >= 1.0f - fadeInTime) {
            return (1.0f - lifetimeProgress) / fadeInTime;
        }
        if (lifetimeProgress <= fadeOutTime) {
            return lifetimeProgress / fadeOutTime;
        }
        return 1.0f;
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/FireflyParticle$FireflyProvider.class */
    public static class FireflyProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public FireflyProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            FireflyParticle particle = new FireflyParticle(level, x, y, z, 0.5d - random.nextDouble(), random.nextBoolean() ? yAux : -yAux, 0.5d - random.nextDouble(), this.sprite.get(random));
            particle.setLifetime(random.nextIntBetweenInclusive(200, 300));
            particle.scale(1.5f);
            particle.setAlpha(0.0f);
            return particle;
        }
    }
}
