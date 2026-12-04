package net.minecraft.world.level;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/SignalGetter.class */
public interface SignalGetter extends BlockGetter {
    public static final Direction[] DIRECTIONS = Direction.values();

    default int getDirectSignal(final BlockPos pos, final Direction direction) {
        return getBlockState(pos).getDirectSignal(this, pos, direction);
    }

    default int getDirectSignalTo(final BlockPos pos) {
        int result = Math.max(0, getDirectSignal(pos.below(), Direction.DOWN));
        if (result >= 15) {
            return result;
        }
        int result2 = Math.max(result, getDirectSignal(pos.above(), Direction.UP));
        if (result2 >= 15) {
            return result2;
        }
        int result3 = Math.max(result2, getDirectSignal(pos.north(), Direction.NORTH));
        if (result3 >= 15) {
            return result3;
        }
        int result4 = Math.max(result3, getDirectSignal(pos.south(), Direction.SOUTH));
        if (result4 >= 15) {
            return result4;
        }
        int result5 = Math.max(result4, getDirectSignal(pos.west(), Direction.WEST));
        if (result5 >= 15) {
            return result5;
        }
        int result6 = Math.max(result5, getDirectSignal(pos.east(), Direction.EAST));
        if (result6 >= 15) {
            return result6;
        }
        return result6;
    }

    default int getControlInputSignal(final BlockPos pos, final Direction direction, final boolean onlyDiodes) {
        BlockState blockState = getBlockState(pos);
        if (onlyDiodes) {
            if (DiodeBlock.isDiode(blockState)) {
                return getDirectSignal(pos, direction);
            }
            return 0;
        } else if (blockState.is((BlockState) Blocks.REDSTONE_BLOCK)) {
            return 15;
        } else {
            if (blockState.is((BlockState) Blocks.REDSTONE_WIRE)) {
                return ((Integer) blockState.getValue(RedstoneWireBlock.POWER)).intValue();
            }
            if (blockState.isSignalSource()) {
                return getDirectSignal(pos, direction);
            }
            return 0;
        }
    }

    default boolean hasSignal(final BlockPos pos, final Direction direction) {
        return getSignal(pos, direction) > 0;
    }

    default int getSignal(final BlockPos pos, final Direction direction) {
        BlockState state = getBlockState(pos);
        int signal = state.getSignal(this, pos, direction);
        if (state.isRedstoneConductor(this, pos)) {
            return Math.max(signal, getDirectSignalTo(pos));
        }
        return signal;
    }

    default int getBestOwnOrNeighbourSignal(final BlockPos pos) {
        BlockState blockState = getBlockState(pos);
        return Math.max(getBestNeighborSignal(pos), blockState.isSignalSource() ? blockState.getOwnSignal(this, pos) : 0);
    }

    default boolean hasNeighborSignal(final BlockPos blockPos) {
        return getSignal(blockPos.below(), Direction.DOWN) > 0 || getSignal(blockPos.above(), Direction.UP) > 0 || getSignal(blockPos.north(), Direction.NORTH) > 0 || getSignal(blockPos.south(), Direction.SOUTH) > 0 || getSignal(blockPos.west(), Direction.WEST) > 0 || getSignal(blockPos.east(), Direction.EAST) > 0;
    }

    default int getBestNeighborSignal(final BlockPos pos) {
        Direction[] directionArr;
        int best = 0;
        for (Direction direction : DIRECTIONS) {
            int signal = getSignal(pos.relative(direction), direction);
            if (signal >= 15) {
                return 15;
            }
            if (signal > best) {
                best = signal;
            }
        }
        return best;
    }
}
