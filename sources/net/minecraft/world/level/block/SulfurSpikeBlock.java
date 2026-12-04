package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/block/SulfurSpikeBlock.class */
public class SulfurSpikeBlock extends SpeleothemBlock {
    private static final int MAX_GROWING_LENGTH = 2;

    public SulfurSpikeBlock(final BlockState blockToGrowOn, final BlockBehaviour.Properties properties) {
        super(blockToGrowOn, properties);
    }

    @Override // net.minecraft.world.level.block.SpeleothemBlock
    protected int getStalactiteLandingSound() {
        return LevelEvent.SOUND_SULFUR_SPIKE_LAND;
    }

    @Override // net.minecraft.world.level.block.SpeleothemBlock
    protected int getMaxGrowthLength() {
        return 2;
    }
}
