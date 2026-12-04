package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/EndRodParticle.class */
public class EndRodParticle extends SimpleAnimatedParticle {
    private EndRodParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za, final SpriteSet sprites) {
        super(level, x, y, z, sprites, 0.0125f);
        this.xd = xa;
        this.yd = ya;
        this.zd = za;
        this.quadSize *= 0.75f;
        this.lifetime = 60 + this.random.nextInt(12);
        setFadeColor(15916745);
        setSpriteFromAge(sprites);
    }

    @Override // net.minecraft.client.particle.Particle
    public void move(final double xa, final double ya, final double za) {
        setBoundingBox(getBoundingBox().move(xa, ya, za));
        setLocationFromBoundingbox();
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/EndRodParticle$Provider.class */
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(final SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new EndRodParticle(level, x, y, z, xAux, yAux, zAux, this.sprites);
        }
    }
}
