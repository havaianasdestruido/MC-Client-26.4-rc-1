package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/block/CryingObsidianBlock.class */
public class CryingObsidianBlock extends Block {
    public CryingObsidianBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override // net.minecraft.world.level.block.Block
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        Direction dir;
        if (random.nextInt(5) != 0 || (dir = Direction.getRandom(random)) == Direction.UP) {
            return;
        }
        BlockPos relativePos = pos.relative(dir);
        BlockState blockState = level.getBlockState(relativePos);
        if (state.canOcclude() && blockState.isFaceSturdy(level, relativePos, dir.getOpposite())) {
            return;
        }
        double xOffset = dir.getStepX() == 0 ? random.nextDouble() : 0.5d + (dir.getStepX() * 0.6d);
        double yOffset = dir.getStepY() == 0 ? random.nextDouble() : 0.5d + (dir.getStepY() * 0.6d);
        double zOffset = dir.getStepZ() == 0 ? random.nextDouble() : 0.5d + (dir.getStepZ() * 0.6d);
        level.addParticle(ParticleTypes.DRIPPING_OBSIDIAN_TEAR, pos.getX() + xOffset, pos.getY() + yOffset, pos.getZ() + zOffset, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }
}
