package net.minecraft.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/client/particle/BlockMarker.class */
public class BlockMarker extends SingleQuadParticle {
    private final SingleQuadParticle.Layer layer;

    private BlockMarker(final ClientLevel level, final double x, final double y, final double z, final BlockState state) {
        super(level, x, y, z, Minecraft.getInstance().getModelManager().getBlockStateModelSet().getParticleMaterial(state).sprite());
        this.gravity = 0.0f;
        this.lifetime = 80;
        this.hasPhysics = false;
        this.layer = SingleQuadParticle.Layer.bySprite(this.sprite);
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return this.layer;
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public float getQuadSize(final float a) {
        return 0.5f;
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/BlockMarker$Provider.class */
    public static class Provider implements ParticleProvider<BlockParticleOption> {
        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final BlockParticleOption option, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new BlockMarker(level, x, y, z, option.getState());
        }
    }
}
