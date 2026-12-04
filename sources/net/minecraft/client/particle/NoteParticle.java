package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/NoteParticle.class */
public class NoteParticle extends SingleQuadParticle {
    private NoteParticle(final ClientLevel level, final double x, final double y, final double z, final double color, final TextureAtlasSprite sprite) {
        super(level, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, sprite);
        this.friction = 0.66f;
        this.speedUpWhenYMotionIsBlocked = true;
        this.xd *= 0.009999999776482582d;
        this.yd *= 0.009999999776482582d;
        this.zd *= 0.009999999776482582d;
        this.yd += 0.2d;
        this.rCol = Math.max(0.0f, (Mth.sin((((float) color) + 0.0f) * 6.2831855f) * 0.65f) + 0.35f);
        this.gCol = Math.max(0.0f, (Mth.sin((((float) color) + 0.33333334f) * 6.2831855f) * 0.65f) + 0.35f);
        this.bCol = Math.max(0.0f, (Mth.sin((((float) color) + 0.6666667f) * 6.2831855f) * 0.65f) + 0.35f);
        this.quadSize *= 1.5f;
        this.lifetime = 6;
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.OPAQUE;
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public float getQuadSize(final float a) {
        return this.quadSize * Math.clamp(((this.age + a) / this.lifetime) * 32.0f, 0.0f, 1.0f);
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/NoteParticle$Provider.class */
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public Provider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            NoteParticle particle = new NoteParticle(level, x, y, z, xAux, this.sprite.get(random));
            return particle;
        }
    }
}
