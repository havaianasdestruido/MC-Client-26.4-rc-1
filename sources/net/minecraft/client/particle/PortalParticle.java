package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/PortalParticle.class */
public class PortalParticle extends SingleQuadParticle {
    private final double xStart;
    private final double yStart;
    private final double zStart;

    /* JADX INFO: Access modifiers changed from: protected */
    public PortalParticle(final ClientLevel level, final double x, final double y, final double z, final double xd, final double yd, final double zd, final TextureAtlasSprite sprite) {
        super(level, x, y, z, sprite);
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.x = x;
        this.y = y;
        this.z = z;
        this.xStart = this.x;
        this.yStart = this.y;
        this.zStart = this.z;
        this.quadSize = 0.1f * ((this.random.nextFloat() * 0.2f) + 0.5f);
        float br = (this.random.nextFloat() * 0.6f) + 0.4f;
        this.rCol = br * 0.9f;
        this.gCol = br * 0.3f;
        this.bCol = br;
        this.lifetime = ((int) (this.random.nextFloat() * 10.0f)) + 40;
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.OPAQUE;
    }

    @Override // net.minecraft.client.particle.Particle
    public void move(final double xa, final double ya, final double za) {
        setBoundingBox(getBoundingBox().move(xa, ya, za));
        setLocationFromBoundingbox();
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public float getQuadSize(final float a) {
        float s = 1.0f - ((this.age + a) / this.lifetime);
        return this.quadSize * (1.0f - (s * s));
    }

    @Override // net.minecraft.client.particle.Particle
    public int getLightCoords(final float a) {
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
        float pos = this.age / this.lifetime;
        float pos2 = 1.0f - ((-pos) + ((pos * pos) * 2.0f));
        this.x = this.xStart + (this.xd * pos2);
        this.y = this.yStart + (this.yd * pos2) + (1.0f - pos);
        this.z = this.zStart + (this.zd * pos2);
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/PortalParticle$Provider.class */
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public Provider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            PortalParticle particle = new PortalParticle(level, x, y, z, xAux, yAux, zAux, this.sprite.get(random));
            return particle;
        }
    }
}
