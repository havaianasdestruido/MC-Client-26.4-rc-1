package net.minecraft.world.level.blockscan;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Continuation;
import net.minecraft.world.level.block.state.BlockState;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/world/level/blockscan/BlockStateConsumer.class */
public interface BlockStateConsumer {
    Continuation apply(BlockPos pos, BlockState state);
}
