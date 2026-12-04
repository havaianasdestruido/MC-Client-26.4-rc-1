package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/particle/TrailParticle.class */
public class TrailParticle extends SingleQuadParticle {
    private final Vec3 target;

    private TrailParticle(final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final Vec3 target, int color, final TextureAtlasSprite sprite) {
        super(level, x, y, z, xAux, yAux, zAux, sprite);
        int color2 = ARGB.scaleRGB(color, 0.875f + (this.random.nextFloat() * 0.25f), 0.875f + (this.random.nextFloat() * 0.25f), 0.875f + (this.random.nextFloat() * 0.25f));
        this.rCol = ARGB.red(color2) / 255.0f;
        this.gCol = ARGB.green(color2) / 255.0f;
        this.bCol = ARGB.blue(color2) / 255.0f;
        this.quadSize = 0.26f;
        this.target = target;
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.OPAQUE;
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
        int ticksRemaining = this.lifetime - this.age;
        double alpha = 1.0d / ticksRemaining;
        this.x = Mth.lerp(alpha, this.x, this.target.x());
        this.y = Mth.lerp(alpha, this.y, this.target.y());
        this.z = Mth.lerp(alpha, this.z, this.target.z());
    }

    @Override // net.minecraft.client.particle.Particle
    public int getLightCoords(final float a) {
        return LightCoordsUtil.FULL_BRIGHT;
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/TrailParticle$Provider.class */
    public static class Provider implements ParticleProvider<TrailParticleOption> {
        private final SpriteSet sprite;

        public Provider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final TrailParticleOption options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            TrailParticle particle = new TrailParticle(level, x, y, z, xAux, yAux, zAux, options.target(), options.color(), this.sprite.get(random));
            particle.setLifetime(options.duration());
            return particle;
        }
    }
}
