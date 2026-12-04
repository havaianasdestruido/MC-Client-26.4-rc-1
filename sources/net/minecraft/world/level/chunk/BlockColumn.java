package net.minecraft.world.level.chunk;

import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/chunk/BlockColumn.class */
public interface BlockColumn {
    BlockState getBlock(final int blockY);

    void setBlock(final int blockY, final BlockState state);
}
