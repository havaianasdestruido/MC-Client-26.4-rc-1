package net.minecraft.client.particle;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/FlyTowardsPositionParticle.class */
public class FlyTowardsPositionParticle extends SingleQuadParticle {
    private final double xStart;
    private final double yStart;
    private final double zStart;
    private final boolean isGlowing;
    private final Particle.LifetimeAlpha lifetimeAlpha;

    private FlyTowardsPositionParticle(final ClientLevel level, final double x, final double y, final double z, final double xd, final double yd, final double zd, final TextureAtlasSprite sprite) {
        this(level, x, y, z, xd, yd, zd, false, Particle.LifetimeAlpha.ALWAYS_OPAQUE, sprite);
    }

    private FlyTowardsPositionParticle(final ClientLevel level, final double x, final double y, final double z, final double xd, final double yd, final double zd, final boolean isGlowing, final Particle.LifetimeAlpha lifetimeAlpha, final TextureAtlasSprite sprite) {
        super(level, x, y, z, sprite);
        this.isGlowing = isGlowing;
        this.lifetimeAlpha = lifetimeAlpha;
        setAlpha(lifetimeAlpha.startAlpha());
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.xStart = x;
        this.yStart = y;
        this.zStart = z;
        this.xo = x + xd;
        this.yo = y + yd;
        this.zo = z + zd;
        this.x = this.xo;
        this.y = this.yo;
        this.z = this.zo;
        this.quadSize = 0.1f * ((this.random.nextFloat() * 0.5f) + 0.2f);
        float br = (this.random.nextFloat() * 0.6f) + 0.4f;
        this.rCol = 0.9f * br;
        this.gCol = 0.9f * br;
        this.bCol = br;
        this.hasPhysics = false;
        this.lifetime = ((int) (this.random.nextFloat() * 10.0f)) + 30;
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        if (this.lifetimeAlpha.isOpaque()) {
            return SingleQuadParticle.Layer.OPAQUE;
        }
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }

    @Override // net.minecraft.client.particle.Particle
    public void move(final double xa, final double ya, final double za) {
        setBoundingBox(getBoundingBox().move(xa, ya, za));
        setLocationFromBoundingbox();
    }

    @Override // net.minecraft.client.particle.Particle
    public int getLightCoords(final float a) {
        if (this.isGlowing) {
            return LightCoordsUtil.withBlock(super.getLightCoords(a), 15);
        }
        float brightness = this.age / this.lifetime;
        float brightness2 = brightness * brightness;
        return LightCoordsUtil.addSmoothBlockEmission(super.getLightCoords(a), brightness2 * brightness2);
    }

    @Override // net.minecraft.client.particle.Particle
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        int i = this.age;
        this.age = i + 1;
        if (i >= this.lifetime) {
            remove();
            return;
        }
        float pos = 1.0f - (this.age / this.lifetime);
        float pp = 1.0f - pos;
        float pp2 = pp * pp;
        this.x = this.xStart + (this.xd * pos);
        this.y = (this.yStart + (this.yd * pos)) - ((pp2 * pp2) * 1.2f);
        this.z = this.zStart + (this.zd * pos);
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public void extract(final QuadParticleRenderState particleTypeRenderState, final Camera camera, final float partialTickTime) {
        setAlpha(this.lifetimeAlpha.currentAlphaForAge(this.age, this.lifetime, partialTickTime));
        super.extract(particleTypeRenderState, camera, partialTickTime);
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/FlyTowardsPositionParticle$EnchantProvider.class */
    public static class EnchantProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public EnchantProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            FlyTowardsPositionParticle particle = new FlyTowardsPositionParticle(level, x, y, z, xAux, yAux, zAux, this.sprite.get(random));
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/FlyTowardsPositionParticle$NautilusProvider.class */
    public static class NautilusProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public NautilusProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            FlyTowardsPositionParticle particle = new FlyTowardsPositionParticle(level, x, y, z, xAux, yAux, zAux, this.sprite.get(random));
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/FlyTowardsPositionParticle$VaultConnectionProvider.class */
    public static class VaultConnectionProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public VaultConnectionProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            FlyTowardsPositionParticle particle = new FlyTowardsPositionParticle(level, x, y, z, xAux, yAux, zAux, true, new Particle.LifetimeAlpha(0.0f, 0.6f, 0.25f, 1.0f), this.sprite.get(random));
            particle.scale(1.5f);
            return particle;
        }
    }
}
