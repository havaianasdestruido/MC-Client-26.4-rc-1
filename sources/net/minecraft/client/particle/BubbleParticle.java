package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/BubbleParticle.class */
public class BubbleParticle extends SingleQuadParticle {
    private BubbleParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za, final TextureAtlasSprite sprite) {
        super(level, x, y, z, sprite);
        setSize(0.02f, 0.02f);
        this.quadSize *= (this.random.nextFloat() * 0.6f) + 0.2f;
        this.xd = (xa * 0.20000000298023224d) + (((this.random.nextFloat() * 2.0f) - 1.0f) * 0.02f);
        this.yd = (ya * 0.20000000298023224d) + (((this.random.nextFloat() * 2.0f) - 1.0f) * 0.02f);
        this.zd = (za * 0.20000000298023224d) + (((this.random.nextFloat() * 2.0f) - 1.0f) * 0.02f);
        this.lifetime = (int) (8.0d / ((this.random.nextFloat() * 0.8d) + 0.2d));
    }

    @Override // net.minecraft.client.particle.Particle
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        int i = this.lifetime;
        this.lifetime = i - 1;
        if (i <= 0) {
            remove();
            return;
        }
        this.yd += 0.002d;
        move(this.xd, this.yd, this.zd);
        this.xd *= 0.8500000238418579d;
        this.yd *= 0.8500000238418579d;
        this.zd *= 0.8500000238418579d;
        if (!this.level.getFluidState(BlockPos.containing(this.x, this.y, this.z)).is((TagKey) FluidTags.WATER)) {
            remove();
        }
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.OPAQUE;
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/BubbleParticle$Provider.class */
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public Provider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            BubbleParticle particle = new BubbleParticle(level, x, y, z, xAux, yAux, zAux, this.sprite.get(random));
            return particle;
        }
    }
}
