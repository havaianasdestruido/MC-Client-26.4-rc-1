package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ShriekParticleOption;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import org.joml.Quaternionf;

/* loaded from: client (1).jar:net/minecraft/client/particle/ShriekParticle.class */
public class ShriekParticle extends SingleQuadParticle {
    private static final float MAGICAL_X_ROT = 1.0472f;
    private int delay;

    private ShriekParticle(final ClientLevel level, final double x, final double y, final double z, final int delay, final TextureAtlasSprite sprite) {
        super(level, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, sprite);
        this.quadSize = 0.85f;
        this.delay = delay;
        this.lifetime = 30;
        this.gravity = 0.0f;
        this.xd = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        this.yd = 0.1d;
        this.zd = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public float getQuadSize(final float a) {
        return this.quadSize * Math.clamp(((this.age + a) / this.lifetime) * 0.75f, 0.0f, 1.0f);
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public void extract(final QuadParticleRenderState particleTypeRenderState, final Camera camera, final float partialTickTime) {
        if (this.delay > 0) {
            return;
        }
        this.alpha = 1.0f - Math.clamp((this.age + partialTickTime) / this.lifetime, 0.0f, 1.0f);
        Quaternionf rotation = new Quaternionf();
        rotation.rotationX(-1.0472f);
        extractRotatedQuad(particleTypeRenderState, camera, rotation, partialTickTime);
        rotation.rotationYXZ(-3.1415927f, (float) MAGICAL_X_ROT, 0.0f);
        extractRotatedQuad(particleTypeRenderState, camera, rotation, partialTickTime);
    }

    @Override // net.minecraft.client.particle.Particle
    public int getLightCoords(final float a) {
        return LightCoordsUtil.withBlock(super.getLightCoords(a), 15);
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }

    @Override // net.minecraft.client.particle.Particle
    public void tick() {
        if (this.delay > 0) {
            this.delay--;
        } else {
            super.tick();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/ShriekParticle$Provider.class */
    public static class Provider implements ParticleProvider<ShriekParticleOption> {
        private final SpriteSet sprite;

        public Provider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final ShriekParticleOption options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            ShriekParticle particle = new ShriekParticle(level, x, y, z, options.getDelay(), this.sprite.get(random));
            particle.setAlpha(1.0f);
            return particle;
        }
    }
}
