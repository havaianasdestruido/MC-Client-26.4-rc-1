package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.sounds.AmbientIceCrystalBlockSoundsPlayer;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/block/IceCrystalBlock.class */
public class IceCrystalBlock extends AbstractCrystalClusterBlock {
    public IceCrystalBlock(final BlockBehaviour.Properties props) {
        super(7.0f, 10.0f, props);
    }

    @Override // net.minecraft.world.level.block.Block
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        AmbientIceCrystalBlockSoundsPlayer.playAmbientIceCrystalSounds(level, pos, random);
    }
}
