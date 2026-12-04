package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;

/* loaded from: client (1).jar:net/minecraft/client/particle/BaseAshSmokeParticle.class */
public abstract class BaseAshSmokeParticle extends SingleQuadParticle {
    private final SpriteSet sprites;

    /* JADX INFO: Access modifiers changed from: protected */
    public BaseAshSmokeParticle(final ClientLevel level, final double x, final double y, final double z, final float dirX, final float dirY, final float dirZ, final double xa, final double ya, final double za, final float scale, final SpriteSet sprites, final float colorRandom, final int maxLifetime, final float gravity, final boolean hasPhysics) {
        super(level, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, sprites.first());
        this.friction = 0.96f;
        this.gravity = gravity;
        this.speedUpWhenYMotionIsBlocked = true;
        this.sprites = sprites;
        this.xd *= dirX;
        this.yd *= dirY;
        this.zd *= dirZ;
        this.xd += xa;
        this.yd += ya;
        this.zd += za;
        float col = this.random.nextFloat() * colorRandom;
        this.rCol = col;
        this.gCol = col;
        this.bCol = col;
        this.quadSize *= 0.75f * scale;
        this.lifetime = (int) ((maxLifetime / ((this.random.nextFloat() * 0.8d) + 0.2d)) * scale);
        this.lifetime = Math.max(this.lifetime, 1);
        setSpriteFromAge(sprites);
        this.hasPhysics = hasPhysics;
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
