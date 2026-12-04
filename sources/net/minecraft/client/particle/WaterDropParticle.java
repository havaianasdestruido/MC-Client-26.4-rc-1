package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/WaterDropParticle.class */
public class WaterDropParticle extends SingleQuadParticle {
    /* JADX INFO: Access modifiers changed from: protected */
    public WaterDropParticle(final ClientLevel level, final double x, final double y, final double z, final TextureAtlasSprite sprite) {
        super(level, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, sprite);
        this.xd *= 0.30000001192092896d;
        this.yd = (this.random.nextFloat() * 0.2f) + 0.1f;
        this.zd *= 0.30000001192092896d;
        setSize(0.01f, 0.01f);
        this.gravity = 0.06f;
        this.lifetime = (int) (8.0d / ((this.random.nextFloat() * 0.8d) + 0.2d));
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
        int i = this.lifetime;
        this.lifetime = i - 1;
        if (i <= 0) {
            remove();
            return;
        }
        this.yd -= this.gravity;
        move(this.xd, this.yd, this.zd);
        this.xd *= 0.9800000190734863d;
        this.yd *= 0.9800000190734863d;
        this.zd *= 0.9800000190734863d;
        if (this.onGround) {
            if (this.random.nextFloat() < 0.5f) {
                remove();
            }
            this.xd *= 0.699999988079071d;
            this.zd *= 0.699999988079071d;
        }
        BlockPos pos = BlockPos.containing(this.x, this.y, this.z);
        double offset = Math.max(this.level.getBlockState(pos).getCollisionShape(this.level, pos).max(Direction.Axis.Y, this.x - pos.getX(), this.z - pos.getZ()), this.level.getFluidState(pos).getHeight(this.level, pos));
        if (offset > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && this.y < pos.getY() + offset) {
            remove();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/WaterDropParticle$Provider.class */
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public Provider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new WaterDropParticle(level, x, y, z, this.sprite.get(random));
        }
    }
}
