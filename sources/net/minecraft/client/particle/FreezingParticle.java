package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/FreezingParticle.class */
public class FreezingParticle extends SingleQuadParticle {
    private final float rotSpeed;
    private boolean landed;

    public FreezingParticle(final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final TextureAtlasSprite sprite) {
        super(level, x, y, z, xAux, yAux, zAux, sprite);
        this.xd = ((this.random.nextFloat() * 2.0f) - 1.0f) * 0.01f;
        this.yd = ((this.random.nextFloat() * 2.0f) - 1.0f) * 0.01f * 0.25f;
        this.zd = ((this.random.nextFloat() * 2.0f) - 1.0f) * 0.01f;
        this.gravity = 0.125f;
        this.friction = 1.0f;
        this.quadSize *= 0.80999994f;
        int baseLifetime = (int) (32.0d / ((this.random.nextFloat() * 0.8d) + 0.2d));
        this.lifetime = (int) Math.max(baseLifetime * 0.9f, 10.0f);
        this.rotSpeed = (this.random.nextFloat() - 0.5f) * 0.1f;
        this.roll = this.rotSpeed * 5.0f;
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
        this.oRoll = this.roll;
        this.roll += 3.1415927f * this.rotSpeed * 2.0f * ((float) Math.exp(this.age / (-8.0f)));
        if (this.onGround && !this.landed) {
            this.lifetime = this.age + 20;
            this.landed = true;
        }
        move(this.xd, this.yd, this.zd);
        this.yd -= 0.003000000026077032d;
        this.yd = Math.max(this.yd, -0.14000000059604645d);
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/FreezingParticle$Provider.class */
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(final SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new FreezingParticle(level, x, y, z, xAux, yAux, zAux, this.sprites.get(random));
        }
    }
}
