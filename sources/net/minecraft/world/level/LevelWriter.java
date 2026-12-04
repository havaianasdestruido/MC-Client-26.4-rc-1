package net.minecraft.world.level;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/LevelWriter.class */
public interface LevelWriter {
    boolean setBlock(BlockPos pos, BlockState blockState, int updateFlags, int updateLimit);

    boolean removeBlock(BlockPos pos, boolean movedByPiston);

    boolean destroyBlock(BlockPos pos, boolean dropResources, Entity breaker, int updateLimit);

    default boolean setBlockAndUpdate(final BlockPos pos, final BlockState blockState) {
        return setBlock(pos, blockState, 3);
    }

    default boolean setBlock(final BlockPos pos, final BlockState blockState, final int updateFlags) {
        return setBlock(pos, blockState, updateFlags, 512);
    }

    default boolean destroyBlock(final BlockPos pos, final boolean dropResources) {
        return destroyBlock(pos, dropResources, null);
    }

    default boolean destroyBlock(final BlockPos pos, final boolean dropResources, final Entity breaker) {
        return destroyBlock(pos, dropResources, breaker, 512);
    }

    default boolean addFreshEntity(final Entity entity) {
        return false;
    }
}
