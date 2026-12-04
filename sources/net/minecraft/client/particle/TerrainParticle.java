package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/client/particle/TerrainParticle.class */
public class TerrainParticle extends SingleQuadParticle {
    private final SingleQuadParticle.Layer layer;
    private final BlockPos pos;
    private final float uo;
    private final float vo;

    public TerrainParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za, final BlockState blockState) {
        this(level, x, y, z, xa, ya, za, blockState, BlockPos.containing(x, y, z));
    }

    public TerrainParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za, final BlockState blockState, final BlockPos pos) {
        super(level, x, y, z, xa, ya, za, Minecraft.getInstance().getModelManager().getBlockStateModelSet().getParticleMaterial(blockState).sprite());
        this.pos = pos;
        this.gravity = 1.0f;
        this.rCol = 0.6f;
        this.gCol = 0.6f;
        this.bCol = 0.6f;
        BlockTintSource tintSource = Minecraft.getInstance().getBlockColors().getTintSource(blockState, 0);
        if (tintSource != null) {
            int col = tintSource.colorAsTerrainParticle(blockState, level, pos);
            this.rCol *= ((col >> 16) & 255) / 255.0f;
            this.gCol *= ((col >> 8) & 255) / 255.0f;
            this.bCol *= (col & 255) / 255.0f;
        }
        this.quadSize /= 2.0f;
        this.uo = this.random.nextFloat() * 3.0f;
        this.vo = this.random.nextFloat() * 3.0f;
        this.layer = SingleQuadParticle.Layer.bySprite(this.sprite);
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return this.layer;
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    protected float getU0() {
        return this.sprite.getU((this.uo + 1.0f) / 4.0f);
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    protected float getU1() {
        return this.sprite.getU(this.uo / 4.0f);
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    protected float getV0() {
        return this.sprite.getV(this.vo / 4.0f);
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    protected float getV1() {
        return this.sprite.getV((this.vo + 1.0f) / 4.0f);
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/TerrainParticle$Provider.class */
    public static class Provider implements ParticleProvider<BlockParticleOption> {
        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final BlockParticleOption options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return TerrainParticle.createTerrainParticle(options, level, x, y, z, xAux, yAux, zAux);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/TerrainParticle$DustPillarProvider.class */
    public static class DustPillarProvider implements ParticleProvider<BlockParticleOption> {
        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final BlockParticleOption options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            Particle particle = TerrainParticle.createTerrainParticle(options, level, x, y, z, xAux, yAux, zAux);
            if (particle != null) {
                particle.setParticleSpeed(random.nextGaussian() / 30.0d, yAux + (random.nextGaussian() / 2.0d), random.nextGaussian() / 30.0d);
                particle.setLifetime(random.nextInt(20) + 20);
            }
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/TerrainParticle$CrumblingProvider.class */
    public static class CrumblingProvider implements ParticleProvider<BlockParticleOption> {
        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final BlockParticleOption options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            Particle particle = TerrainParticle.createTerrainParticle(options, level, x, y, z, xAux, yAux, zAux);
            if (particle != null) {
                particle.setParticleSpeed(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                particle.setLifetime(random.nextInt(10) + 1);
            }
            return particle;
        }
    }

    private static TerrainParticle createTerrainParticle(final BlockParticleOption options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux) {
        BlockState state = options.getState();
        if (state.isAir() || state.is((BlockState) Blocks.MOVING_PISTON) || !state.shouldSpawnTerrainParticles()) {
            return null;
        }
        return new TerrainParticle(level, x, y, z, xAux, yAux, zAux, state);
    }
}
