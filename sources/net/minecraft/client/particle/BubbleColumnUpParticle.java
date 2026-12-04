package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BubbleColumnUpParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/BubbleColumnUpParticle.class */
public class BubbleColumnUpParticle extends SingleQuadParticle {
    private final float popChance;

    private BubbleColumnUpParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za, final TextureAtlasSprite sprite, final float popChance) {
        super(level, x, y, z, sprite);
        this.gravity = -0.125f;
        this.friction = 0.85f;
        setSize(0.02f, 0.02f);
        this.quadSize *= (this.random.nextFloat() * 0.6f) + 0.2f;
        this.xd = (xa * 0.20000000298023224d) + (((this.random.nextFloat() * 2.0f) - 1.0f) * 0.02f);
        this.yd = (ya * 0.20000000298023224d) + (((this.random.nextFloat() * 2.0f) - 1.0f) * 0.02f);
        this.zd = (za * 0.20000000298023224d) + (((this.random.nextFloat() * 2.0f) - 1.0f) * 0.02f);
        this.lifetime = (int) (40.0d / ((this.random.nextFloat() * 0.8d) + 0.2d));
        this.popChance = popChance;
    }

    @Override // net.minecraft.client.particle.Particle
    public void tick() {
        super.tick();
        if (!this.removed && !this.level.getFluidState(BlockPos.containing(this.x, this.y, this.z)).is((TagKey) FluidTags.WATER)) {
            remove();
            if (this.level.getRandom().nextFloat() < this.popChance) {
                this.level.addAlwaysVisibleParticle(ParticleTypes.BUBBLE_POP, this.x, this.y, this.z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                this.level.playLocalSound(this.x, this.y, this.z, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS, 1.0f, 1.0f, false);
            }
        }
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.OPAQUE;
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/BubbleColumnUpParticle$Provider.class */
    public static class Provider implements ParticleProvider<BubbleColumnUpParticleOptions> {
        private final SpriteSet sprite;

        public Provider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final BubbleColumnUpParticleOptions options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            BubbleColumnUpParticle particle = new BubbleColumnUpParticle(level, x, y, z, xAux, yAux, zAux, this.sprite.get(random), options.popChance());
            return particle;
        }
    }
}
