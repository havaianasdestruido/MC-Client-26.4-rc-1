package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEventListener;

/* loaded from: client (1).jar:net/minecraft/world/level/block/EntityBlock.class */
public interface EntityBlock {
    BlockEntity newBlockEntity(BlockPos worldPosition, BlockState blockState);

    default <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState blockState, final BlockEntityType<T> type) {
        return null;
    }

    default <T extends BlockEntity> GameEventListener getListener(final ServerLevel level, final T blockEntity) {
        if (blockEntity instanceof GameEventListener.Provider) {
            GameEventListener.Provider<?> provider = (GameEventListener.Provider) blockEntity;
            return provider.getListener();
        }
        return null;
    }
}
