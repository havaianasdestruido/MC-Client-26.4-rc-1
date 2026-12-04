package net.minecraft.world.level.redstone;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/redstone/DefaultRedstoneWireEvaluator.class */
public class DefaultRedstoneWireEvaluator extends RedstoneWireEvaluator {
    public DefaultRedstoneWireEvaluator(final RedstoneWireBlock wireBlock) {
        super(wireBlock);
    }

    @Override // net.minecraft.world.level.redstone.RedstoneWireEvaluator
    public void updatePowerStrength(final Level level, final BlockPos pos, final BlockState state, final Orientation orientation, final boolean skipShapeUpdates) {
        Direction[] values;
        int targetStrength = calculateTargetStrength(level, pos);
        if (((Integer) state.getValue(RedstoneWireBlock.POWER)).intValue() != targetStrength) {
            if (level.getBlockState(pos) == state) {
                level.setBlock(pos, state.setValue(RedstoneWireBlock.POWER, Integer.valueOf(targetStrength)), 2);
            }
            Set<BlockPos> toUpdate = new HashSet<>();
            toUpdate.add(pos);
            for (Direction direction : Direction.values()) {
                toUpdate.add(pos.relative(direction));
            }
            for (BlockPos blockPos : toUpdate) {
                level.updateNeighborsAt(blockPos, this.wireBlock);
            }
        }
    }

    private int calculateTargetStrength(final Level level, final BlockPos pos) {
        int blockSignal = getBlockSignal(level, pos);
        if (blockSignal == 15) {
            return blockSignal;
        }
        return Math.max(blockSignal, getIncomingWireSignal(level, pos));
    }
}
