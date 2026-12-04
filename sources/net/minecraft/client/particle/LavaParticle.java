package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/LavaParticle.class */
public class LavaParticle extends SingleQuadParticle {
    private LavaParticle(final ClientLevel level, final double x, final double y, final double z, final TextureAtlasSprite sprite) {
        super(level, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, sprite);
        this.gravity = 0.75f;
        this.friction = 0.999f;
        this.xd *= 0.800000011920929d;
        this.yd *= 0.800000011920929d;
        this.zd *= 0.800000011920929d;
        this.yd = (this.random.nextFloat() * 0.4f) + 0.05f;
        this.quadSize *= (this.random.nextFloat() * 2.0f) + 0.2f;
        this.lifetime = (int) (16.0d / ((this.random.nextFloat() * 0.8d) + 0.2d));
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.OPAQUE;
    }

    @Override // net.minecraft.client.particle.Particle
    public int getLightCoords(final float a) {
        return LightCoordsUtil.withBlock(super.getLightCoords(a), 15);
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public float getQuadSize(final float a) {
        float s = (this.age + a) / this.lifetime;
        return this.quadSize * (1.0f - (s * s));
    }

    @Override // net.minecraft.client.particle.Particle
    public void tick() {
        super.tick();
        if (!this.removed) {
            float odds = this.age / this.lifetime;
            if (this.random.nextFloat() > odds) {
                this.level.addParticle(ParticleTypes.SMOKE, this.x, this.y, this.z, this.xd, this.yd, this.zd);
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/LavaParticle$Provider.class */
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public Provider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            LavaParticle particle = new LavaParticle(level, x, y, z, this.sprite.get(random));
            return particle;
        }
    }
}
