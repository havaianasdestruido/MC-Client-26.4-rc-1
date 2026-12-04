package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.particles.ScalableParticleOptionsBase;

/* loaded from: client (1).jar:net/minecraft/client/particle/DustParticleBase.class */
public class DustParticleBase<T extends ScalableParticleOptionsBase> extends SingleQuadParticle {
    private final SpriteSet sprites;

    /* JADX INFO: Access modifiers changed from: protected */
    public DustParticleBase(final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final T options, final SpriteSet sprites) {
        super(level, x, y, z, xAux, yAux, zAux, sprites.first());
        this.friction = 0.96f;
        this.speedUpWhenYMotionIsBlocked = true;
        this.sprites = sprites;
        this.xd *= 0.10000000149011612d;
        this.yd *= 0.10000000149011612d;
        this.zd *= 0.10000000149011612d;
        this.quadSize *= 0.75f * options.getScale();
        int baseLifetime = (int) (8.0d / ((this.random.nextDouble() * 0.8d) + 0.2d));
        this.lifetime = (int) Math.max(baseLifetime * options.getScale(), 1.0f);
        setSpriteFromAge(sprites);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public float randomizeColor(final float color, final float baseFactor) {
        return ((this.random.nextFloat() * 0.2f) + 0.8f) * color * baseFactor;
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.OPAQUE;
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public float getQuadSize(final float a) {
        return this.quadSize * Math.clamp(((this.age + a) / this.lifetime) * 32.0f, 0.0f, 1.0f);
    }

    @Override // net.minecraft.client.particle.Particle
    public void tick() {
        super.tick();
        setSpriteFromAge(this.sprites);
    }
}
