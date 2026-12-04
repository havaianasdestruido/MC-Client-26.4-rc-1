package net.minecraft.world.level.redstone;

import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/redstone/RedstoneWireEvaluator.class */
public abstract class RedstoneWireEvaluator {
    protected final RedstoneWireBlock wireBlock;

    public abstract void updatePowerStrength(final Level level, final BlockPos pos, final BlockState state, final Orientation orientation, final boolean skipShapeUpdates);

    /* JADX INFO: Access modifiers changed from: protected */
    public RedstoneWireEvaluator(final RedstoneWireBlock wireBlock) {
        this.wireBlock = wireBlock;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getBlockSignal(final Level level, final BlockPos pos) {
        return this.wireBlock.getBlockSignal(level, pos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getWireSignal(final BlockPos pos, final BlockState state) {
        if (state.is((BlockState) this.wireBlock)) {
            return ((Integer) state.getValue(RedstoneWireBlock.POWER)).intValue();
        }
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getIncomingWireSignal(final Level level, final BlockPos pos) {
        int wireSignal = 0;
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction direction = it.next();
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighborState = level.getBlockState(neighborPos);
            wireSignal = Math.max(wireSignal, getWireSignal(neighborPos, neighborState));
            BlockPos abovePos = pos.above();
            if (neighborState.isRedstoneConductor(level, neighborPos) && !level.getBlockState(abovePos).isRedstoneConductor(level, abovePos)) {
                BlockPos aboveNeighborPos = neighborPos.above();
                wireSignal = Math.max(wireSignal, getWireSignal(aboveNeighborPos, level.getBlockState(aboveNeighborPos)));
            } else if (!neighborState.isRedstoneConductor(level, neighborPos)) {
                BlockPos belowNeighborPos = neighborPos.below();
                wireSignal = Math.max(wireSignal, getWireSignal(belowNeighborPos, level.getBlockState(belowNeighborPos)));
            }
        }
        return Math.max(0, wireSignal - 1);
    }
}
