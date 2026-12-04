package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/WakeParticle.class */
public class WakeParticle extends SingleQuadParticle {
    private final SpriteSet sprites;

    private WakeParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za, final SpriteSet sprites) {
        super(level, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, sprites.first());
        this.sprites = sprites;
        this.xd *= 0.30000001192092896d;
        this.yd = (this.random.nextFloat() * 0.2f) + 0.1f;
        this.zd *= 0.30000001192092896d;
        setSize(0.01f, 0.01f);
        this.lifetime = (int) (8.0d / ((this.random.nextFloat() * 0.8d) + 0.2d));
        setSpriteFromAge(sprites);
        this.gravity = 0.0f;
        this.xd = xa;
        this.yd = ya;
        this.zd = za;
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
        int life = 60 - this.lifetime;
        int i = this.lifetime;
        this.lifetime = i - 1;
        if (i <= 0) {
            remove();
            return;
        }
        this.yd -= this.gravity;
        move(this.xd, this.yd, this.zd);
        this.xd *= 0.9800000190734863d;
        this.yd *= 0.9800000190734863d;
        this.zd *= 0.9800000190734863d;
        float size = life * 0.001f;
        setSize(size, size);
        setSprite(this.sprites.get(life % 4, 4));
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/WakeParticle$Provider.class */
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(final SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new WakeParticle(level, x, y, z, xAux, yAux, zAux, this.sprites);
        }
    }
}
