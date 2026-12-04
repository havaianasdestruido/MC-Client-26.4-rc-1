package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/SplashParticle.class */
public class SplashParticle extends WaterDropParticle {
    private SplashParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za, final TextureAtlasSprite sprite) {
        super(level, x, y, z, sprite);
        this.gravity = 0.04f;
        if (ya == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            if (xa != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE || za != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                this.xd = xa;
                this.yd = 0.1d;
                this.zd = za;
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/SplashParticle$Provider.class */
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public Provider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new SplashParticle(level, x, y, z, xAux, yAux, zAux, this.sprite.get(random));
        }
    }
}
