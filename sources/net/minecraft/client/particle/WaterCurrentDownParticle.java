package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.WaterCurrentDownParticleOptions;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/WaterCurrentDownParticle.class */
public class WaterCurrentDownParticle extends SingleQuadParticle {
    private final float radius;
    private float angle;

    private WaterCurrentDownParticle(final ClientLevel level, final double x, final double y, final double z, final TextureAtlasSprite sprite, final float radius) {
        super(level, x, y, z, sprite);
        this.lifetime = ((int) (this.random.nextFloat() * 60.0f)) + 30;
        this.hasPhysics = false;
        this.xd = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        this.yd = -0.05d;
        this.zd = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        setSize(0.02f, 0.02f);
        this.quadSize *= (this.random.nextFloat() * 0.6f) + 0.2f;
        this.gravity = 0.002f;
        this.radius = radius;
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.OPAQUE;
    }

    @Override // net.minecraft.client.particle.Particle
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        int i = this.age;
        this.age = i + 1;
        if (i >= this.lifetime) {
            remove();
            return;
        }
        this.xd += this.radius * Mth.cos(this.angle);
        this.zd += this.radius * Mth.sin(this.angle);
        this.xd *= 0.07d;
        this.zd *= 0.07d;
        move(this.xd, this.yd, this.zd);
        if (!this.level.getFluidState(BlockPos.containing(this.x, this.y, this.z)).is((TagKey) FluidTags.WATER) || this.onGround) {
            remove();
        }
        this.angle += 0.08f;
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/WaterCurrentDownParticle$Provider.class */
    public static class Provider implements ParticleProvider<WaterCurrentDownParticleOptions> {
        private final SpriteSet sprite;

        public Provider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final WaterCurrentDownParticleOptions options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new WaterCurrentDownParticle(level, x, y, z, this.sprite.get(random), options.radius());
        }
    }
}
