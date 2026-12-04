package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.LightCoordsUtil;

/* loaded from: client (1).jar:net/minecraft/client/particle/SimpleAnimatedParticle.class */
public abstract class SimpleAnimatedParticle extends SingleQuadParticle {
    protected final SpriteSet sprites;
    private float fadeR;
    private float fadeG;
    private float fadeB;
    private boolean hasFade;

    /* JADX INFO: Access modifiers changed from: protected */
    public SimpleAnimatedParticle(final ClientLevel level, final double x, final double y, final double z, final SpriteSet sprites, final float gravity) {
        super(level, x, y, z, sprites.first());
        this.friction = 0.91f;
        this.gravity = gravity;
        this.sprites = sprites;
    }

    public void setColor(final int rgb) {
        float r = ((rgb & DustParticleOptions.REDSTONE_PARTICLE_COLOR) >> 16) / 255.0f;
        float g = ((rgb & 65280) >> 8) / 255.0f;
        float b = ((rgb & 255) >> 0) / 255.0f;
        setColor(r * 1.0f, g * 1.0f, b * 1.0f);
    }

    public void setFadeColor(final int rgb) {
        this.fadeR = ((rgb & DustParticleOptions.REDSTONE_PARTICLE_COLOR) >> 16) / 255.0f;
        this.fadeG = ((rgb & 65280) >> 8) / 255.0f;
        this.fadeB = ((rgb & 255) >> 0) / 255.0f;
        this.hasFade = true;
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }

    @Override // net.minecraft.client.particle.Particle
    public void tick() {
        super.tick();
        setSpriteFromAge(this.sprites);
        if (this.age > this.lifetime / 2) {
            setAlpha(1.0f - ((this.age - (this.lifetime / 2)) / this.lifetime));
            if (this.hasFade) {
                this.rCol += (this.fadeR - this.rCol) * 0.2f;
                this.gCol += (this.fadeG - this.gCol) * 0.2f;
                this.bCol += (this.fadeB - this.bCol) * 0.2f;
            }
        }
    }

    @Override // net.minecraft.client.particle.Particle
    public int getLightCoords(final float a) {
        return LightCoordsUtil.FULL_BRIGHT;
    }
}
