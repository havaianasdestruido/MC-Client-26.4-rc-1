package net.minecraft.util;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/util/BlockUtil.class */
public class BlockUtil {
    public static final int MAX_POSITION_DIFFERENCE_PACKING_RADIUS = 127;

    /* loaded from: client (1).jar:net/minecraft/util/BlockUtil$IntBounds.class */
    public static class IntBounds {
        public final int min;
        public final int max;

        public IntBounds(final int min, final int max) {
            this.min = min;
            this.max = max;
        }

        public String toString() {
            return "IntBounds{min=" + this.min + ", max=" + this.max + "}";
        }
    }

    /* loaded from: client (1).jar:net/minecraft/util/BlockUtil$FoundRectangle.class */
    public static class FoundRectangle {
        public final BlockPos minCorner;
        public final int axis1Size;
        public final int axis2Size;

        public FoundRectangle(final BlockPos minCorner, final int axis1Size, final int axis2Size) {
            this.minCorner = minCorner;
            this.axis1Size = axis1Size;
            this.axis2Size = axis2Size;
        }
    }

    public static FoundRectangle getLargestRectangleAround(final BlockPos center, final Direction.Axis axis1, final int limit1, final Direction.Axis axis2, final int limit2, final Predicate<BlockPos> test) {
        BlockPos.MutableBlockPos pos = center.mutable();
        Direction negativeDirection1 = Direction.get(Direction.AxisDirection.NEGATIVE, axis1);
        Direction positiveDirection1 = negativeDirection1.getOpposite();
        Direction negativeDirection2 = Direction.get(Direction.AxisDirection.NEGATIVE, axis2);
        Direction positiveDirection2 = negativeDirection2.getOpposite();
        int negativeDelta1 = getLimit(test, pos.set(center), negativeDirection1, limit1);
        int positiveDelta1 = getLimit(test, pos.set(center), positiveDirection1, limit1);
        IntBounds[] boundsByAxis1 = new IntBounds[negativeDelta1 + 1 + positiveDelta1];
        boundsByAxis1[negativeDelta1] = new IntBounds(getLimit(test, pos.set(center), negativeDirection2, limit2), getLimit(test, pos.set(center), positiveDirection2, limit2));
        int centerIndex2 = boundsByAxis1[negativeDelta1].min;
        for (int i = 1; i <= negativeDelta1; i++) {
            IntBounds lastBounds = boundsByAxis1[negativeDelta1 - (i - 1)];
            boundsByAxis1[negativeDelta1 - i] = new IntBounds(getLimit(test, pos.set(center).move(negativeDirection1, i), negativeDirection2, lastBounds.min), getLimit(test, pos.set(center).move(negativeDirection1, i), positiveDirection2, lastBounds.max));
        }
        for (int i2 = 1; i2 <= positiveDelta1; i2++) {
            IntBounds lastBounds2 = boundsByAxis1[(negativeDelta1 + i2) - 1];
            boundsByAxis1[negativeDelta1 + i2] = new IntBounds(getLimit(test, pos.set(center).move(positiveDirection1, i2), negativeDirection2, lastBounds2.min), getLimit(test, pos.set(center).move(positiveDirection1, i2), positiveDirection2, lastBounds2.max));
        }
        int minAxis1 = 0;
        int minAxis2 = 0;
        int sizeAxis1 = 0;
        int sizeAxis2 = 0;
        int[] columns = new int[boundsByAxis1.length];
        int i22 = centerIndex2;
        while (i22 >= 0) {
            for (int i1 = 0; i1 < boundsByAxis1.length; i1++) {
                IntBounds bounds2 = boundsByAxis1[i1];
                int min2 = centerIndex2 - bounds2.min;
                int max2 = centerIndex2 + bounds2.max;
                columns[i1] = (i22 < min2 || i22 > max2) ? 0 : (max2 + 1) - i22;
            }
            Pair<IntBounds, Integer> rectangle = getMaxRectangleLocation(columns);
            IntBounds boundsAxis1 = (IntBounds) rectangle.getFirst();
            int newSizeAxis1 = (1 + boundsAxis1.max) - boundsAxis1.min;
            int newSizeAxis2 = ((Integer) rectangle.getSecond()).intValue();
            if (newSizeAxis1 * newSizeAxis2 > sizeAxis1 * sizeAxis2) {
                minAxis1 = boundsAxis1.min;
                minAxis2 = i22;
                sizeAxis1 = newSizeAxis1;
                sizeAxis2 = newSizeAxis2;
            }
            i22--;
        }
        return new FoundRectangle(center.relative(axis1, minAxis1 - negativeDelta1).relative(axis2, minAxis2 - centerIndex2), sizeAxis1, sizeAxis2);
    }

    private static int getLimit(final Predicate<BlockPos> test, final BlockPos.MutableBlockPos pos, final Direction direction, final int limit) {
        int max = 0;
        while (max < limit && test.test(pos.move(direction))) {
            max++;
        }
        return max;
    }

    @VisibleForTesting
    static Pair<IntBounds, Integer> getMaxRectangleLocation(final int[] columns) {
        int maxStart = 0;
        int maxEnd = 0;
        int maxHeight = 0;
        IntArrayList intArrayList = new IntArrayList();
        intArrayList.push(0);
        int column = 1;
        while (column <= columns.length) {
            int height = column == columns.length ? 0 : columns[column];
            while (true) {
                if (intArrayList.isEmpty()) {
                    break;
                }
                int stackHeight = columns[intArrayList.topInt()];
                if (height >= stackHeight) {
                    intArrayList.push(column);
                    break;
                }
                intArrayList.popInt();
                int start = intArrayList.isEmpty() ? 0 : intArrayList.topInt() + 1;
                if (stackHeight * (column - start) > maxHeight * (maxEnd - maxStart)) {
                    maxEnd = column;
                    maxStart = start;
                    maxHeight = stackHeight;
                }
            }
            if (intArrayList.isEmpty()) {
                intArrayList.push(column);
            }
            column++;
        }
        return new Pair<>(new IntBounds(maxStart, maxEnd - 1), Integer.valueOf(maxHeight));
    }

    public static Optional<BlockPos> getTopConnectedBlock(final BlockGetter level, final BlockPos pos, final Block bodyBlock, final Direction growthDirection, final Block headBlock) {
        BlockState forwardState;
        BlockPos.MutableBlockPos forwardPos = pos.mutable();
        do {
            forwardPos.move(growthDirection);
            forwardState = level.getBlockState(forwardPos);
        } while (forwardState.is((BlockState) bodyBlock));
        if (forwardState.is((BlockState) headBlock)) {
            return Optional.of(forwardPos);
        }
        return Optional.empty();
    }

    public static int clampedPackDifferenceInPosition(final BlockPos pos, final BlockPos testPos, final int xRadius, final int yRadius, final int zRadius) {
        int clampedXRadius = Math.clamp(xRadius, 0, 127);
        int clampedYRadius = Math.clamp(yRadius, 0, 127);
        int clampedZRadius = Math.clamp(zRadius, 0, 127);
        int xDiff = Math.clamp(testPos.getX() - pos.getX(), -127, 127);
        int yDiff = Math.clamp(testPos.getY() - pos.getY(), -127, 127);
        int zDiff = Math.clamp(testPos.getZ() - pos.getZ(), -127, 127);
        return packDifferenceInPositionInternal(clampedXRadius, clampedYRadius, clampedZRadius, xDiff, yDiff, zDiff);
    }

    public static int packDifferenceInPosition(final BlockPos pos, final BlockPos testPos, final int xRadius, final int yRadius, final int zRadius) {
        if (xRadius > 127 || yRadius > 127 || zRadius > 127) {
            throw new IllegalArgumentException("The radius cannot be larger than 127 when packing the difference between two positions");
        }
        int xDiff = checkDifferenceInBounds(testPos.getX(), pos.getX());
        int yDiff = checkDifferenceInBounds(testPos.getY(), pos.getY());
        int zDiff = checkDifferenceInBounds(testPos.getZ(), pos.getZ());
        return packDifferenceInPositionInternal(xRadius, yRadius, zRadius, xDiff, yDiff, zDiff);
    }

    private static int packDifferenceInPositionInternal(final int xRadius, final int yRadius, final int zRadius, final int xDiff, final int yDiff, final int zDiff) {
        return (((xDiff + xRadius) & 255) << 16) | (((yDiff + yRadius) & 255) << 8) | ((zDiff + zRadius) & 255);
    }

    private static int checkDifferenceInBounds(final int from, final int to) {
        int difference = from - to;
        if (difference > 127 || difference < -127) {
            throw new IllegalArgumentException(String.format(Locale.ROOT, "The difference must be within [%s,%s]", 127, -127));
        }
        return difference;
    }

    public static BlockPos unpackDifferenceInPosition(final BlockPos pos, final int packedDiff, final int xRadius, final int yRadius, final int zRadius) {
        if (xRadius > 127 || yRadius > 127 || zRadius > 127) {
            throw new IllegalArgumentException("The radius cannot be larger than 127 when unpacking the difference between two positions.");
        }
        int xDiff = ((packedDiff >> 16) & 255) - xRadius;
        int yDiff = ((packedDiff >> 8) & 255) - yRadius;
        int zDiff = (packedDiff & 255) - zRadius;
        return pos.offset(xDiff, yDiff, zDiff);
    }
}
