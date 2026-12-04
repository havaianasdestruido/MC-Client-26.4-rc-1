package net.minecraft.world.level.block;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/block/FallingParticlesLeavesBlock.class */
public abstract class FallingParticlesLeavesBlock extends LeavesBlock {
    protected final float leafParticleChance;

    protected abstract void spawnFallingLeavesParticle(Level level, BlockPos pos, RandomSource random);

    public FallingParticlesLeavesBlock(final float leafParticleChance, final Optional<AmbientLeavesBlockSoundPlayer> ambientLeavesBlockSoundPlayer, final BlockBehaviour.Properties properties) {
        super(ambientLeavesBlockSoundPlayer, properties);
        this.leafParticleChance = leafParticleChance;
    }

    @Override // net.minecraft.world.level.block.LeavesBlock, net.minecraft.world.level.block.Block
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        super.animateTick(state, level, pos, random);
        makeFallingLeavesParticles(level, pos, random);
    }

    private void makeFallingLeavesParticles(final Level level, final BlockPos pos, final RandomSource random) {
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        if (random.nextFloat() >= this.leafParticleChance || isFaceFull(belowState.getCollisionShape(level, below), Direction.UP)) {
            return;
        }
        spawnFallingLeavesParticle(level, pos, random);
    }
}
