package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.Fluids;

/* loaded from: client (1).jar:net/minecraft/client/particle/SulfurBubbleParticle.class */
public class SulfurBubbleParticle extends SingleQuadParticle {
    private static final float SIZE_START = 0.02f;
    private static final float SIZE_END = 0.15f;
    private static final float UPWARDS_SPEED = 0.04f;
    private static final float HORIZONTAL_WIGGLING = 0.003f;
    private final double yStart;
    private final double yEnd;
    private final float sizeStart;
    private double yPrev;

    private SulfurBubbleParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double za, final TextureAtlasSprite sprite) {
        super(level, x, y, z, sprite);
        this.gravity = -0.04f;
        this.friction = 0.85f;
        setSize(0.02f, 0.02f);
        this.xd = (xa * 0.20000000298023224d) + (((this.random.nextFloat() * 2.0f) - 1.0f) * 0.02f);
        this.zd = (za * 0.20000000298023224d) + (((this.random.nextFloat() * 2.0f) - 1.0f) * 0.02f);
        this.sizeStart = 0.02f + (0.02f * this.random.nextFloat());
        this.quadSize = this.sizeStart;
        this.lifetime = Integer.MAX_VALUE;
        this.yStart = this.yo;
        this.yEnd = (this.yo + 4.0d) - 1.0d;
        this.yPrev = y;
    }

    @Override // net.minecraft.client.particle.Particle
    public void tick() {
        super.tick();
        if (!this.removed && !this.level.getFluidState(BlockPos.containing(this.x, this.y, this.z)).isSourceOfType(Fluids.WATER)) {
            remove();
        }
        if (!this.removed && this.y >= this.yEnd) {
            remove();
        }
        if (!this.removed && this.y <= this.yPrev) {
            remove();
        }
        this.xd += randomHorizontalWiggling();
        this.zd += randomHorizontalWiggling();
        move(this.xd, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, this.zd);
        float travelProgress = (float) ((this.y - this.yStart) / (this.yEnd - this.yStart));
        this.quadSize = this.sizeStart + (travelProgress * (0.15f - this.sizeStart));
        this.yPrev = this.y;
    }

    private double randomHorizontalWiggling() {
        return this.random.nextFloat() * HORIZONTAL_WIGGLING * (this.random.nextBoolean() ? 1 : -1) * 0.5d;
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.OPAQUE;
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/SulfurBubbleParticle$Provider.class */
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public Provider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new SulfurBubbleParticle(level, x, y, z, xAux, yAux, this.sprite.get(random));
        }
    }
}
