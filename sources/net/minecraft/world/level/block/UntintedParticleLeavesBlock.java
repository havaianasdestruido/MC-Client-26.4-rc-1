package net.minecraft.world.level.block;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer;
import net.minecraft.world.level.block.state.BlockBehaviour;

/* loaded from: client (1).jar:net/minecraft/world/level/block/UntintedParticleLeavesBlock.class */
public class UntintedParticleLeavesBlock extends FallingParticlesLeavesBlock {
    protected final ParticleOptions leafParticle;

    public UntintedParticleLeavesBlock(final float leafParticleChance, final ParticleOptions leafParticle, final Optional<AmbientLeavesBlockSoundPlayer> ambientLeavesBlockSoundPlayer, final BlockBehaviour.Properties properties) {
        super(leafParticleChance, ambientLeavesBlockSoundPlayer, properties);
        this.leafParticle = leafParticle;
    }

    @Override // net.minecraft.world.level.block.FallingParticlesLeavesBlock
    protected void spawnFallingLeavesParticle(final Level level, final BlockPos pos, final RandomSource random) {
        ParticleUtils.spawnParticleBelow(level, pos, random, this.leafParticle);
    }
}
