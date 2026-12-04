package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

/* loaded from: client (1).jar:net/minecraft/client/particle/RisingParticle.class */
public abstract class RisingParticle extends SingleQuadParticle {
    /* JADX INFO: Access modifiers changed from: protected */
    public RisingParticle(final ClientLevel level, final double x, final double y, final double z, final double xd, final double yd, final double zd, final TextureAtlasSprite sprite) {
        super(level, x, y, z, xd, yd, zd, sprite);
        this.friction = 0.96f;
        this.xd = (this.xd * 0.009999999776482582d) + xd;
        this.yd = (this.yd * 0.009999999776482582d) + yd;
        this.zd = (this.zd * 0.009999999776482582d) + zd;
        this.x += (this.random.nextFloat() - this.random.nextFloat()) * 0.05f;
        this.y += (this.random.nextFloat() - this.random.nextFloat()) * 0.05f;
        this.z += (this.random.nextFloat() - this.random.nextFloat()) * 0.05f;
        this.lifetime = ((int) (8.0d / ((this.random.nextFloat() * 0.8d) + 0.2d))) + 4;
    }
}
