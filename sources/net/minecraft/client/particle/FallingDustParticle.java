package net.minecraft.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/client/particle/FallingDustParticle.class */
public class FallingDustParticle extends SingleQuadParticle {
    private final float rotSpeed;
    private final SpriteSet sprites;

    private FallingDustParticle(final ClientLevel level, final double x, final double y, final double z, final float r, final float g, final float b, final SpriteSet sprites) {
        super(level, x, y, z, sprites.first());
        this.sprites = sprites;
        this.rCol = r;
        this.gCol = g;
        this.bCol = b;
        this.quadSize *= 0.67499995f;
        int baseLifetime = (int) (32.0d / ((this.random.nextFloat() * 0.8d) + 0.2d));
        this.lifetime = (int) Math.max(baseLifetime * 0.9f, 1.0f);
        setSpriteFromAge(sprites);
        this.rotSpeed = (this.random.nextFloat() - 0.5f) * 0.1f;
        this.roll = this.random.nextFloat() * 6.2831855f;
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
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        int i = this.age;
        this.age = i + 1;
        if (i >= this.lifetime) {
            remove();
            return;
        }
        setSpriteFromAge(this.sprites);
        this.oRoll = this.roll;
        this.roll += 3.1415927f * this.rotSpeed * 2.0f;
        if (this.onGround) {
            this.roll = 0.0f;
            this.oRoll = 0.0f;
        }
        move(this.xd, this.yd, this.zd);
        this.yd -= 0.003000000026077032d;
        this.yd = Math.max(this.yd, -0.14000000059604645d);
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/FallingDustParticle$Provider.class */
    public static class Provider implements ParticleProvider<BlockParticleOption> {
        private final SpriteSet sprite;

        public Provider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final BlockParticleOption options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            int tintColor;
            BlockState blockState = options.getState();
            if (!blockState.isAir() && blockState.getRenderShape() == RenderShape.INVISIBLE) {
                return null;
            }
            BlockPos pos = BlockPos.containing(x, y, z);
            Block block = blockState.getBlock();
            if (block instanceof FallingBlock) {
                FallingBlock fallingBlock = (FallingBlock) block;
                tintColor = fallingBlock.getDustColor(blockState, level, pos);
            } else {
                BlockTintSource tintSource = Minecraft.getInstance().getBlockColors().getTintSource(blockState, 0);
                if (tintSource != null) {
                    tintColor = tintSource.colorAsTerrainParticle(blockState, level, pos);
                } else {
                    tintColor = blockState.getMapColor(level, pos).col;
                }
            }
            float r = ((tintColor >> 16) & 255) / 255.0f;
            float g = ((tintColor >> 8) & 255) / 255.0f;
            float b = (tintColor & 255) / 255.0f;
            return new FallingDustParticle(level, x, y, z, r, g, b, this.sprite);
        }
    }
}
