package net.minecraft.world.level.redstone;

import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.level.redstone.Orientation;

/* loaded from: client (1).jar:net/minecraft/world/level/redstone/ExperimentalRedstoneWireEvaluator.class */
public class ExperimentalRedstoneWireEvaluator extends RedstoneWireEvaluator {
    private final Deque<BlockPos> wiresToTurnOff;
    private final Deque<BlockPos> wiresToTurnOn;
    private final Object2IntMap<BlockPos> updatedWires;

    public ExperimentalRedstoneWireEvaluator(final RedstoneWireBlock wireBlock) {
        super(wireBlock);
        this.wiresToTurnOff = new ArrayDeque();
        this.wiresToTurnOn = new ArrayDeque();
        this.updatedWires = new Object2IntLinkedOpenHashMap();
    }

    @Override // net.minecraft.world.level.redstone.RedstoneWireEvaluator
    public void updatePowerStrength(final Level level, final BlockPos initialPos, final BlockState ignored, final Orientation orientation, final boolean shapeUpdateWiresAroundInitialPosition) {
        Orientation initialOrientation = getInitialOrientation(level, orientation);
        calculateCurrentChanges(level, initialPos, initialOrientation);
        ObjectIterator<Object2IntMap.Entry<BlockPos>> iterator = this.updatedWires.object2IntEntrySet().iterator();
        boolean z = true;
        while (true) {
            boolean initialWire = z;
            if (iterator.hasNext()) {
                Object2IntMap.Entry<BlockPos> next = (Object2IntMap.Entry) iterator.next();
                BlockPos pos = (BlockPos) next.getKey();
                int packed = next.getIntValue();
                int newLevel = unpackPower(packed);
                BlockState state = level.getBlockState(pos);
                if (state.is((BlockState) this.wireBlock) && !((Integer) state.getValue(RedstoneWireBlock.POWER)).equals(Integer.valueOf(newLevel))) {
                    int updateFlags = 2;
                    if (!shapeUpdateWiresAroundInitialPosition || !initialWire) {
                        updateFlags = 2 | 128;
                    }
                    level.setBlock(pos, state.setValue(RedstoneWireBlock.POWER, Integer.valueOf(newLevel)), updateFlags);
                } else {
                    iterator.remove();
                }
                z = false;
            } else {
                causeNeighborUpdates(level);
                return;
            }
        }
    }

    private void causeNeighborUpdates(final Level level) {
        this.updatedWires.forEach(wirePos, packed -> {
            Orientation orientation = unpackOrientation(packed);
            BlockState state = level.getBlockState(wirePos);
            for (Direction neighborDirection : orientation.getDirections()) {
                if (isConnected(state, neighborDirection)) {
                    BlockPos neighborPos = wirePos.relative(neighborDirection);
                    BlockState neighborState = level.getBlockState(neighborPos);
                    Orientation neighborOrientation = orientation.withFrontPreserveUp(neighborDirection);
                    level.neighborChanged(neighborState, neighborPos, this.wireBlock, neighborOrientation, false);
                    if (neighborState.isRedstoneConductor(level, neighborPos)) {
                        for (Direction direction : neighborOrientation.getDirections()) {
                            if (direction != neighborDirection.getOpposite()) {
                                level.neighborChanged(neighborPos.relative(direction), this.wireBlock, neighborOrientation.withFrontPreserveUp(direction));
                            }
                        }
                    }
                }
            }
        });
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (serverLevel.debugSynchronizers().hasAnySubscriberFor(DebugSubscriptions.REDSTONE_WIRE_ORIENTATIONS)) {
                this.updatedWires.forEach(wirePos2, packed2 -> {
                    serverLevel.debugSynchronizers().sendBlockValue(wirePos2, DebugSubscriptions.REDSTONE_WIRE_ORIENTATIONS, unpackOrientation(packed2));
                });
            }
        }
    }

    private static boolean isConnected(final BlockState state, final Direction direction) {
        EnumProperty<RedstoneSide> property = RedstoneWireBlock.PROPERTY_BY_DIRECTION.get(direction);
        if (property == null) {
            return direction == Direction.DOWN;
        }
        return ((RedstoneSide) state.getValue(property)).isConnected();
    }

    private static Orientation getInitialOrientation(final Level level, final Orientation incomingOrigination) {
        Orientation orientation;
        if (incomingOrigination != null) {
            orientation = incomingOrigination;
        } else {
            orientation = Orientation.random(level.getRandom());
        }
        return orientation.withUp(Direction.UP).withSideBias(Orientation.SideBias.LEFT);
    }

    private void calculateCurrentChanges(final Level level, final BlockPos initialPosition, final Orientation initialOrientation) {
        int powerToSet;
        BlockState initialState = level.getBlockState(initialPosition);
        if (initialState.is((BlockState) this.wireBlock)) {
            setPower(initialPosition, ((Integer) initialState.getValue(RedstoneWireBlock.POWER)).intValue(), initialOrientation);
            this.wiresToTurnOff.add(initialPosition);
        } else {
            propagateChangeToNeighbors(level, initialPosition, 0, initialOrientation, true);
        }
        while (!this.wiresToTurnOff.isEmpty()) {
            BlockPos pos = this.wiresToTurnOff.removeFirst();
            int packed = this.updatedWires.getInt(pos);
            Orientation orientation = unpackOrientation(packed);
            int oldPower = unpackPower(packed);
            int blockPower = getBlockSignal(level, pos);
            int wirePower = getIncomingWireSignal(level, pos);
            int newPower = Math.max(blockPower, wirePower);
            if (newPower < oldPower) {
                if (blockPower > 0 && !this.wiresToTurnOn.contains(pos)) {
                    this.wiresToTurnOn.add(pos);
                }
                powerToSet = 0;
            } else {
                powerToSet = newPower;
            }
            if (powerToSet != oldPower) {
                setPower(pos, powerToSet, orientation);
            }
            propagateChangeToNeighbors(level, pos, powerToSet, orientation, oldPower > newPower);
        }
        while (!this.wiresToTurnOn.isEmpty()) {
            BlockPos pos2 = this.wiresToTurnOn.removeFirst();
            int packed2 = this.updatedWires.getInt(pos2);
            int oldPower2 = unpackPower(packed2);
            int blockPower2 = getBlockSignal(level, pos2);
            int wirePower2 = getIncomingWireSignal(level, pos2);
            int newPower2 = Math.max(blockPower2, wirePower2);
            Orientation orientation2 = unpackOrientation(packed2);
            if (newPower2 > oldPower2) {
                setPower(pos2, newPower2, orientation2);
            } else if (newPower2 < oldPower2) {
                throw new IllegalStateException("Turning off wire while trying to turn it on. Should not happen.");
            }
            propagateChangeToNeighbors(level, pos2, newPower2, orientation2, false);
        }
    }

    private static int packOrientationAndPower(final Orientation orientation, final int power) {
        return (orientation.getIndex() << 4) | power;
    }

    private static Orientation unpackOrientation(final int packed) {
        return Orientation.fromIndex(packed >> 4);
    }

    private static int unpackPower(final int packed) {
        return packed & 15;
    }

    private void setPower(final BlockPos pos, final int newPower, final Orientation orientation) {
        this.updatedWires.compute(pos, key, packed -> {
            if (packed == null) {
                return Integer.valueOf(packOrientationAndPower(orientation, newPower));
            }
            return Integer.valueOf(packOrientationAndPower(unpackOrientation(packed.intValue()), newPower));
        });
    }

    private void propagateChangeToNeighbors(final Level level, final BlockPos pos, final int newPower, final Orientation orientation, final boolean allowTurningOff) {
        for (Direction directionHorizontal : orientation.getHorizontalDirections()) {
            enqueueNeighborWire(level, pos.relative(directionHorizontal), newPower, orientation.withFront(directionHorizontal), allowTurningOff);
        }
        for (Direction directionVertical : orientation.getVerticalDirections()) {
            BlockPos offsetPos = pos.relative(directionVertical);
            boolean solidBlock = level.getBlockState(offsetPos).isRedstoneConductor(level, offsetPos);
            for (Direction directionHorizontal2 : orientation.getHorizontalDirections()) {
                BlockPos neighbor = pos.relative(directionHorizontal2);
                if (directionVertical == Direction.UP && !solidBlock) {
                    BlockPos neighborWire = offsetPos.relative(directionHorizontal2);
                    enqueueNeighborWire(level, neighborWire, newPower, orientation.withFront(directionHorizontal2), allowTurningOff);
                } else if (directionVertical == Direction.DOWN && !level.getBlockState(neighbor).isRedstoneConductor(level, neighbor)) {
                    BlockPos neighborWire2 = offsetPos.relative(directionHorizontal2);
                    enqueueNeighborWire(level, neighborWire2, newPower, orientation.withFront(directionHorizontal2), allowTurningOff);
                }
            }
        }
    }

    private void enqueueNeighborWire(final Level level, final BlockPos pos, final int newFromPower, final Orientation orientation, final boolean allowTurningOff) {
        BlockState state = level.getBlockState(pos);
        if (state.is((BlockState) this.wireBlock)) {
            int toPower = getWireSignal(pos, state);
            if (toPower < newFromPower - 1 && !this.wiresToTurnOn.contains(pos)) {
                this.wiresToTurnOn.add(pos);
                setPower(pos, toPower, orientation);
            }
            if (allowTurningOff && toPower > newFromPower && !this.wiresToTurnOff.contains(pos)) {
                this.wiresToTurnOff.add(pos);
                setPower(pos, toPower, orientation);
            }
        }
    }

    @Override // net.minecraft.world.level.redstone.RedstoneWireEvaluator
    protected int getWireSignal(final BlockPos pos, final BlockState state) {
        int packed = this.updatedWires.getOrDefault(pos, -1);
        if (packed != -1) {
            return unpackPower(packed);
        }
        return super.getWireSignal(pos, state);
    }
}
