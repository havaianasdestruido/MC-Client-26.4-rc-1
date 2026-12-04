package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/ReversePortalParticle.class */
public class ReversePortalParticle extends PortalParticle {
    private ReversePortalParticle(final ClientLevel level, final double x, final double y, final double z, final double xd, final double yd, final double zd, final TextureAtlasSprite sprite) {
        super(level, x, y, z, xd, yd, zd, sprite);
        this.quadSize *= 1.5f;
        this.lifetime = ((int) (this.random.nextFloat() * 2.0f)) + 60;
    }

    @Override // net.minecraft.client.particle.PortalParticle, net.minecraft.client.particle.SingleQuadParticle
    public float getQuadSize(final float a) {
        float s = 1.0f - ((this.age + a) / (this.lifetime * 1.5f));
        return this.quadSize * s;
    }

    @Override // net.minecraft.client.particle.PortalParticle, net.minecraft.client.particle.Particle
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
        float speedMultiplier = this.age / this.lifetime;
        this.x += this.xd * speedMultiplier;
        this.y += this.yd * speedMultiplier;
        this.z += this.zd * speedMultiplier;
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/ReversePortalParticle$ReversePortalProvider.class */
    public static class ReversePortalProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public ReversePortalProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            ReversePortalParticle particle = new ReversePortalParticle(level, x, y, z, xAux, yAux, zAux, this.sprite.get(random));
            return particle;
        }
    }
}
