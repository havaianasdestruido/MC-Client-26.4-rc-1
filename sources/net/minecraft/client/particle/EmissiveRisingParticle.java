package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/EmissiveRisingParticle.class */
public class EmissiveRisingParticle extends RisingParticle {
    private final SpriteSet sprites;
    protected boolean isGlowing;

    private EmissiveRisingParticle(final ClientLevel level, final double x, final double y, final double z, final double xd, final double yd, final double zd, final SpriteSet sprites) {
        super(level, x, y, z, xd, yd, zd, sprites.first());
        this.sprites = sprites;
        scale(1.5f);
        setSpriteFromAge(sprites);
    }

    @Override // net.minecraft.client.particle.Particle
    public int getLightCoords(final float a) {
        if (this.isGlowing) {
            return LightCoordsUtil.withBlock(super.getLightCoords(a), 15);
        }
        return super.getLightCoords(a);
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }

    @Override // net.minecraft.client.particle.Particle
    public void tick() {
        super.tick();
        setSpriteFromAge(this.sprites);
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/EmissiveRisingParticle$Provider.class */
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public Provider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            EmissiveRisingParticle particle = new EmissiveRisingParticle(level, x, y, z, xAux, yAux, zAux, this.sprite);
            particle.setAlpha(1.0f);
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/EmissiveRisingParticle$EmissiveProvider.class */
    public static class EmissiveProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public EmissiveProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            EmissiveRisingParticle particle = new EmissiveRisingParticle(level, x, y, z, xAux, yAux, zAux, this.sprite);
            particle.setAlpha(1.0f);
            particle.isGlowing = true;
            return particle;
        }
    }
}
