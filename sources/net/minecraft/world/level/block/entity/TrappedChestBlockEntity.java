package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TrappedChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/TrappedChestBlockEntity.class */
public class TrappedChestBlockEntity extends ChestBlockEntity {
    public TrappedChestBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.TRAPPED_CHEST, worldPosition, blockState);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.ChestBlockEntity
    public void signalOpenCount(final Level level, final BlockPos pos, final BlockState blockState, final int previous, final int current) {
        super.signalOpenCount(level, pos, blockState, previous, current);
        if (previous != current) {
            Orientation orientation = ExperimentalRedstoneUtils.initialOrientation(level, ((Direction) blockState.getValue(TrappedChestBlock.FACING)).getOpposite(), Direction.UP);
            Block block = blockState.getBlock();
            level.updateNeighborsAt(pos, block, orientation);
            level.updateNeighborsAt(pos.below(), block, orientation);
        }
    }
}
