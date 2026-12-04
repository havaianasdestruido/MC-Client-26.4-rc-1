package net.minecraft.core;

import com.google.common.collect.AbstractIterator;
import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.Queue;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.Validate;

/* loaded from: client (1).jar:net/minecraft/core/BlockPos.class */
public class BlockPos extends Vec3i {
    private static final int Y_OFFSET = 0;
    public static final Codec<BlockPos> CODEC = Codec.INT_STREAM.comapFlatMap(input -> {
        return Util.fixedSize(input, 3).map(ints -> {
            return new BlockPos(ints[0], ints[1], ints[2]);
        });
    }, pos -> {
        return IntStream.of(pos.getX(), pos.getY(), pos.getZ());
    }).stable();
    public static final StreamCodec<ByteBuf, BlockPos> STREAM_CODEC = new StreamCodec<ByteBuf, BlockPos>() { // from class: net.minecraft.core.BlockPos.1
        @Override // net.minecraft.network.codec.StreamDecoder
        public BlockPos decode(final ByteBuf input) {
            return FriendlyByteBuf.readBlockPos(input);
        }

        @Override // net.minecraft.network.codec.StreamEncoder
        public void encode(final ByteBuf output, final BlockPos value) {
            FriendlyByteBuf.writeBlockPos(output, value);
        }
    };
    public static final BlockPos ZERO = new BlockPos(0, 0, 0);
    public static final int PACKED_HORIZONTAL_LENGTH = 1 + Mth.log2(Mth.smallestEncompassingPowerOfTwo(Level.MAX_LEVEL_SIZE));
    public static final int PACKED_Y_LENGTH = 64 - (2 * PACKED_HORIZONTAL_LENGTH);
    private static final long PACKED_X_MASK = (1 << PACKED_HORIZONTAL_LENGTH) - 1;
    private static final long PACKED_Y_MASK = (1 << PACKED_Y_LENGTH) - 1;
    private static final long PACKED_Z_MASK = (1 << PACKED_HORIZONTAL_LENGTH) - 1;
    private static final int Z_OFFSET = PACKED_Y_LENGTH;
    private static final int X_OFFSET = PACKED_Y_LENGTH + PACKED_HORIZONTAL_LENGTH;
    public static final int MAX_HORIZONTAL_COORDINATE = ((1 << PACKED_HORIZONTAL_LENGTH) / 2) - 1;

    /* loaded from: client (1).jar:net/minecraft/core/BlockPos$TraversalNodeStatus.class */
    public enum TraversalNodeStatus {
        ACCEPT,
        SKIP,
        STOP
    }

    public BlockPos(final int x, final int y, final int z) {
        super(x, y, z);
    }

    public static long offset(final long blockNode, final Direction offset) {
        return offset(blockNode, offset.getStepX(), offset.getStepY(), offset.getStepZ());
    }

    public static long offset(final long blockNode, final int stepX, final int stepY, final int stepZ) {
        return asLong(getX(blockNode) + stepX, getY(blockNode) + stepY, getZ(blockNode) + stepZ);
    }

    public static int getX(final long blockNode) {
        return (int) ((blockNode << ((64 - X_OFFSET) - PACKED_HORIZONTAL_LENGTH)) >> (64 - PACKED_HORIZONTAL_LENGTH));
    }

    public static int getY(final long blockNode) {
        return (int) ((blockNode << (64 - PACKED_Y_LENGTH)) >> (64 - PACKED_Y_LENGTH));
    }

    public static int getZ(final long blockNode) {
        return (int) ((blockNode << ((64 - Z_OFFSET) - PACKED_HORIZONTAL_LENGTH)) >> (64 - PACKED_HORIZONTAL_LENGTH));
    }

    public static BlockPos of(final long blockNode) {
        return new BlockPos(getX(blockNode), getY(blockNode), getZ(blockNode));
    }

    public static BlockPos containing(final double x, final double y, final double z) {
        return new BlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z));
    }

    public static BlockPos containing(final Position pos) {
        return containing(pos.x(), pos.y(), pos.z());
    }

    public static BlockPos min(final BlockPos a, final BlockPos b) {
        return new BlockPos(Math.min(a.getX(), b.getX()), Math.min(a.getY(), b.getY()), Math.min(a.getZ(), b.getZ()));
    }

    public static BlockPos max(final BlockPos a, final BlockPos b) {
        return new BlockPos(Math.max(a.getX(), b.getX()), Math.max(a.getY(), b.getY()), Math.max(a.getZ(), b.getZ()));
    }

    public long asLong() {
        return asLong(getX(), getY(), getZ());
    }

    public static long asLong(final int x, final int y, final int z) {
        long node = 0 | ((x & PACKED_X_MASK) << X_OFFSET);
        return node | ((y & PACKED_Y_MASK) << 0) | ((z & PACKED_Z_MASK) << Z_OFFSET);
    }

    public static long getFlatIndex(final long neighborBlockNode) {
        return neighborBlockNode & (-16);
    }

    @Override // net.minecraft.core.Vec3i
    public BlockPos offset(final int x, final int y, final int z) {
        if (x == 0 && y == 0 && z == 0) {
            return this;
        }
        return new BlockPos(getX() + x, getY() + y, getZ() + z);
    }

    @Override // net.minecraft.core.Vec3i
    public BlockPos offset(final Vec3i vec) {
        return offset(vec.getX(), vec.getY(), vec.getZ());
    }

    @Override // net.minecraft.core.Vec3i
    public BlockPos subtract(final Vec3i vec) {
        return offset(-vec.getX(), -vec.getY(), -vec.getZ());
    }

    @Override // net.minecraft.core.Vec3i
    public BlockPos multiply(final int scale) {
        if (scale == 1) {
            return this;
        }
        if (scale == 0) {
            return ZERO;
        }
        return new BlockPos(getX() * scale, getY() * scale, getZ() * scale);
    }

    @Override // net.minecraft.core.Vec3i
    public BlockPos above() {
        return relative(Direction.UP);
    }

    @Override // net.minecraft.core.Vec3i
    public BlockPos above(final int steps) {
        return relative(Direction.UP, steps);
    }

    @Override // net.minecraft.core.Vec3i
    public BlockPos below() {
        return relative(Direction.DOWN);
    }

    @Override // net.minecraft.core.Vec3i
    public BlockPos below(final int steps) {
        return relative(Direction.DOWN, steps);
    }

    @Override // net.minecraft.core.Vec3i
    public BlockPos north() {
        return relative(Direction.NORTH);
    }

    @Override // net.minecraft.core.Vec3i
    public BlockPos north(final int steps) {
        return relative(Direction.NORTH, steps);
    }

    @Override // net.minecraft.core.Vec3i
    public BlockPos south() {
        return relative(Direction.SOUTH);
    }

    @Override // net.minecraft.core.Vec3i
    public BlockPos south(final int steps) {
        return relative(Direction.SOUTH, steps);
    }

    @Override // net.minecraft.core.Vec3i
    public BlockPos west() {
        return relative(Direction.WEST);
    }

    @Override // net.minecraft.core.Vec3i
    public BlockPos west(final int steps) {
        return relative(Direction.WEST, steps);
    }

    @Override // net.minecraft.core.Vec3i
    public BlockPos east() {
        return relative(Direction.EAST);
    }

    @Override // net.minecraft.core.Vec3i
    public BlockPos east(final int steps) {
        return relative(Direction.EAST, steps);
    }

    @Override // net.minecraft.core.Vec3i
    public BlockPos relative(final Direction direction) {
        return new BlockPos(getX() + direction.getStepX(), getY() + direction.getStepY(), getZ() + direction.getStepZ());
    }

    @Override // net.minecraft.core.Vec3i
    public BlockPos relative(final Direction direction, final int steps) {
        if (steps == 0) {
            return this;
        }
        return new BlockPos(getX() + (direction.getStepX() * steps), getY() + (direction.getStepY() * steps), getZ() + (direction.getStepZ() * steps));
    }

    @Override // net.minecraft.core.Vec3i
    public BlockPos relative(final Direction.Axis axis, final int steps) {
        if (steps == 0) {
            return this;
        }
        int xStep = axis == Direction.Axis.X ? steps : 0;
        int yStep = axis == Direction.Axis.Y ? steps : 0;
        int zStep = axis == Direction.Axis.Z ? steps : 0;
        return new BlockPos(getX() + xStep, getY() + yStep, getZ() + zStep);
    }

    public BlockPos rotate(final Rotation rotation) {
        switch (rotation) {
            case CLOCKWISE_90:
                return new BlockPos(-getZ(), getY(), getX());
            case CLOCKWISE_180:
                return new BlockPos(-getX(), getY(), -getZ());
            case COUNTERCLOCKWISE_90:
                return new BlockPos(getZ(), getY(), -getX());
            case NONE:
                return this;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    @Override // net.minecraft.core.Vec3i
    public BlockPos cross(final Vec3i upVector) {
        return new BlockPos((getY() * upVector.getZ()) - (getZ() * upVector.getY()), (getZ() * upVector.getX()) - (getX() * upVector.getZ()), (getX() * upVector.getY()) - (getY() * upVector.getX()));
    }

    public BlockPos atY(final int y) {
        return new BlockPos(getX(), y, getZ());
    }

    public BlockPos immutable() {
        return this;
    }

    public MutableBlockPos mutable() {
        return new MutableBlockPos(getX(), getY(), getZ());
    }

    public Vec3 clampLocationWithin(final Vec3 location) {
        double x = getX();
        double y = getY();
        double z = getZ();
        return new Vec3(Math.clamp(location.x, x + 9.999999747378752E-6d, (x + 1.0d) - 9.999999747378752E-6d), Math.clamp(location.y, y + 9.999999747378752E-6d, (y + 1.0d) - 9.999999747378752E-6d), Math.clamp(location.z, z + 9.999999747378752E-6d, (z + 1.0d) - 9.999999747378752E-6d));
    }

    /* loaded from: client (1).jar:net/minecraft/core/BlockPos$MutableBlockPos.class */
    public static class MutableBlockPos extends BlockPos {
        @Override // net.minecraft.core.BlockPos, net.minecraft.core.Vec3i
        public /* bridge */ /* synthetic */ Vec3i cross(final Vec3i upVector) {
            return super.cross(upVector);
        }

        @Override // net.minecraft.core.BlockPos, net.minecraft.core.Vec3i
        public /* bridge */ /* synthetic */ Vec3i relative(final Direction direction) {
            return super.relative(direction);
        }

        @Override // net.minecraft.core.BlockPos, net.minecraft.core.Vec3i
        public /* bridge */ /* synthetic */ Vec3i east(final int steps) {
            return super.east(steps);
        }

        @Override // net.minecraft.core.BlockPos, net.minecraft.core.Vec3i
        public /* bridge */ /* synthetic */ Vec3i east() {
            return super.east();
        }

        @Override // net.minecraft.core.BlockPos, net.minecraft.core.Vec3i
        public /* bridge */ /* synthetic */ Vec3i west(final int steps) {
            return super.west(steps);
        }

        @Override // net.minecraft.core.BlockPos, net.minecraft.core.Vec3i
        public /* bridge */ /* synthetic */ Vec3i west() {
            return super.west();
        }

        @Override // net.minecraft.core.BlockPos, net.minecraft.core.Vec3i
        public /* bridge */ /* synthetic */ Vec3i south(final int steps) {
            return super.south(steps);
        }

        @Override // net.minecraft.core.BlockPos, net.minecraft.core.Vec3i
        public /* bridge */ /* synthetic */ Vec3i south() {
            return super.south();
        }

        @Override // net.minecraft.core.BlockPos, net.minecraft.core.Vec3i
        public /* bridge */ /* synthetic */ Vec3i north(final int steps) {
            return super.north(steps);
        }

        @Override // net.minecraft.core.BlockPos, net.minecraft.core.Vec3i
        public /* bridge */ /* synthetic */ Vec3i north() {
            return super.north();
        }

        @Override // net.minecraft.core.BlockPos, net.minecraft.core.Vec3i
        public /* bridge */ /* synthetic */ Vec3i below(final int steps) {
            return super.below(steps);
        }

        @Override // net.minecraft.core.BlockPos, net.minecraft.core.Vec3i
        public /* bridge */ /* synthetic */ Vec3i below() {
            return super.below();
        }

        @Override // net.minecraft.core.BlockPos, net.minecraft.core.Vec3i
        public /* bridge */ /* synthetic */ Vec3i above(final int steps) {
            return super.above(steps);
        }

        @Override // net.minecraft.core.BlockPos, net.minecraft.core.Vec3i
        public /* bridge */ /* synthetic */ Vec3i above() {
            return super.above();
        }

        @Override // net.minecraft.core.BlockPos, net.minecraft.core.Vec3i
        public /* bridge */ /* synthetic */ Vec3i subtract(final Vec3i vec) {
            return super.subtract(vec);
        }

        @Override // net.minecraft.core.BlockPos, net.minecraft.core.Vec3i
        public /* bridge */ /* synthetic */ Vec3i offset(final Vec3i vec) {
            return super.offset(vec);
        }

        public MutableBlockPos() {
            this(0, 0, 0);
        }

        public MutableBlockPos(final int x, final int y, final int z) {
            super(x, y, z);
        }

        public MutableBlockPos(final double x, final double y, final double z) {
            this(Mth.floor(x), Mth.floor(y), Mth.floor(z));
        }

        @Override // net.minecraft.core.BlockPos, net.minecraft.core.Vec3i
        public BlockPos offset(final int x, final int y, final int z) {
            return super.offset(x, y, z).immutable();
        }

        @Override // net.minecraft.core.BlockPos, net.minecraft.core.Vec3i
        public BlockPos multiply(final int scale) {
            return super.multiply(scale).immutable();
        }

        @Override // net.minecraft.core.BlockPos, net.minecraft.core.Vec3i
        public BlockPos relative(final Direction direction, final int steps) {
            return super.relative(direction, steps).immutable();
        }

        @Override // net.minecraft.core.BlockPos, net.minecraft.core.Vec3i
        public BlockPos relative(final Direction.Axis axis, final int steps) {
            return super.relative(axis, steps).immutable();
        }

        @Override // net.minecraft.core.BlockPos
        public BlockPos rotate(final Rotation rotation) {
            return super.rotate(rotation).immutable();
        }

        public MutableBlockPos set(final int x, final int y, final int z) {
            setX(x);
            setY(y);
            setZ(z);
            return this;
        }

        public MutableBlockPos set(final double x, final double y, final double z) {
            return set(Mth.floor(x), Mth.floor(y), Mth.floor(z));
        }

        public MutableBlockPos set(final Vec3i vec) {
            return set(vec.getX(), vec.getY(), vec.getZ());
        }

        public MutableBlockPos set(final long pos) {
            return set(getX(pos), getY(pos), getZ(pos));
        }

        public MutableBlockPos set(final AxisCycle transform, final int x, final int y, final int z) {
            return set(transform.cycle(x, y, z, Direction.Axis.X), transform.cycle(x, y, z, Direction.Axis.Y), transform.cycle(x, y, z, Direction.Axis.Z));
        }

        public MutableBlockPos setWithOffset(final Vec3i pos, final Direction direction) {
            return set(pos.getX() + direction.getStepX(), pos.getY() + direction.getStepY(), pos.getZ() + direction.getStepZ());
        }

        public MutableBlockPos setWithOffset(final Vec3i pos, final int x, final int y, final int z) {
            return set(pos.getX() + x, pos.getY() + y, pos.getZ() + z);
        }

        public MutableBlockPos setWithOffset(final Vec3i pos, final Vec3i offset) {
            return set(pos.getX() + offset.getX(), pos.getY() + offset.getY(), pos.getZ() + offset.getZ());
        }

        public MutableBlockPos move(final Direction direction) {
            return move(direction, 1);
        }

        public MutableBlockPos move(final Direction direction, final int steps) {
            return set(getX() + (direction.getStepX() * steps), getY() + (direction.getStepY() * steps), getZ() + (direction.getStepZ() * steps));
        }

        public MutableBlockPos move(final int x, final int y, final int z) {
            return set(getX() + x, getY() + y, getZ() + z);
        }

        public MutableBlockPos move(final Vec3i pos) {
            return set(getX() + pos.getX(), getY() + pos.getY(), getZ() + pos.getZ());
        }

        public MutableBlockPos clamp(final Direction.Axis axis, final int minimum, final int maximum) {
            switch (axis) {
                case X:
                    return set(Math.clamp(getX(), minimum, maximum), getY(), getZ());
                case Y:
                    return set(getX(), Math.clamp(getY(), minimum, maximum), getZ());
                case Z:
                    return set(getX(), getY(), Math.clamp(getZ(), minimum, maximum));
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        }

        @Override // net.minecraft.core.Vec3i
        public MutableBlockPos setX(final int x) {
            super.setX(x);
            return this;
        }

        @Override // net.minecraft.core.Vec3i
        public MutableBlockPos setY(final int y) {
            super.setY(y);
            return this;
        }

        @Override // net.minecraft.core.Vec3i
        public MutableBlockPos setZ(final int z) {
            super.setZ(z);
            return this;
        }

        @Override // net.minecraft.core.BlockPos
        public BlockPos immutable() {
            return new BlockPos(getX(), getY(), getZ());
        }
    }

    public static Iterable<BlockPos> randomInCube(final RandomSource random, final int limit, final BlockPos center, final int sizeToScanInAllDirections) {
        return randomBetweenClosed(random, limit, center.getX() - sizeToScanInAllDirections, center.getY() - sizeToScanInAllDirections, center.getZ() - sizeToScanInAllDirections, center.getX() + sizeToScanInAllDirections, center.getY() + sizeToScanInAllDirections, center.getZ() + sizeToScanInAllDirections);
    }

    public static Iterable<BlockPos> randomBetweenClosed(final RandomSource random, final int limit, final int minX, final int minY, final int minZ, final int maxX, final int maxY, final int maxZ) {
        int width = (maxX - minX) + 1;
        int height = (maxY - minY) + 1;
        int depth = (maxZ - minZ) + 1;
        return () -> {
            return new AbstractIterator<BlockPos>() { // from class: net.minecraft.core.BlockPos.2
                private final MutableBlockPos nextPos = new MutableBlockPos();
                private int counter;

                {
                    this.counter = limit;
                }

                /* JADX INFO: Access modifiers changed from: protected */
                /* renamed from: computeNext */
                public BlockPos m1540computeNext() {
                    if (this.counter <= 0) {
                        return (BlockPos) endOfData();
                    }
                    BlockPos next = this.nextPos.set(minX + random.nextInt(width), minY + random.nextInt(height), minZ + random.nextInt(depth));
                    this.counter--;
                    return next;
                }
            };
        };
    }

    public static Iterable<BlockPos> withinManhattan(final BlockPos origin, final int reach) {
        return manhattanOrdered(origin, reach, reach, reach, reach);
    }

    public static Iterable<BlockPos> withinClippedManhattan(final BlockPos origin, final int reachX, final int reachY, final int reachZ) {
        return manhattanOrdered(origin, reachX, reachY, reachZ, Math.max(Math.max(reachX, reachY), reachZ));
    }

    public static Iterable<BlockPos> withinBoxByManhattanDistance(final BlockPos origin, final int reachX, final int reachY, final int reachZ) {
        return manhattanOrdered(origin, reachX, reachY, reachZ, reachX + reachY + reachZ);
    }

    private static Iterable<BlockPos> manhattanOrdered(final BlockPos origin, final int reachX, final int reachY, final int reachZ, final int maxDepth) {
        int originX = origin.getX();
        int originY = origin.getY();
        int originZ = origin.getZ();
        return () -> {
            return new AbstractIterator<BlockPos>() { // from class: net.minecraft.core.BlockPos.3
                private final MutableBlockPos cursor = new MutableBlockPos();
                private int currentDepth;
                private int maxX;
                private int maxY;
                private int x;
                private int y;
                private boolean zMirror;

                /* JADX INFO: Access modifiers changed from: protected */
                /* renamed from: computeNext */
                public BlockPos m1541computeNext() {
                    if (this.zMirror) {
                        this.zMirror = false;
                        this.cursor.setZ(originZ - (this.cursor.getZ() - originZ));
                        return this.cursor;
                    }
                    BlockPos found = null;
                    while (found == null) {
                        if (this.y > this.maxY) {
                            this.x++;
                            if (this.x > this.maxX) {
                                this.currentDepth++;
                                if (this.currentDepth > maxDepth) {
                                    return (BlockPos) endOfData();
                                }
                                this.maxX = Math.min(reachX, this.currentDepth);
                                this.x = -this.maxX;
                            }
                            this.maxY = Math.min(reachY, this.currentDepth - Math.abs(this.x));
                            this.y = -this.maxY;
                        }
                        int xx = this.x;
                        int yy = this.y;
                        int zz = (this.currentDepth - Math.abs(xx)) - Math.abs(yy);
                        if (zz <= reachZ) {
                            this.zMirror = zz != 0;
                            found = this.cursor.set(originX + xx, originY + yy, originZ + zz);
                        }
                        this.y++;
                    }
                    return found;
                }
            };
        };
    }

    public static Iterable<BlockPos> betweenClosed(final AABB box) {
        BlockPos startPos = containing(box.minX, box.minY, box.minZ);
        BlockPos endPos = containing(box.maxX, box.maxY, box.maxZ);
        return betweenClosed(startPos, endPos);
    }

    public static Iterable<BlockPos> betweenClosed(final BlockPos a, final BlockPos b) {
        return betweenClosed(Math.min(a.getX(), b.getX()), Math.min(a.getY(), b.getY()), Math.min(a.getZ(), b.getZ()), Math.max(a.getX(), b.getX()), Math.max(a.getY(), b.getY()), Math.max(a.getZ(), b.getZ()));
    }

    public static Stream<BlockPos> betweenClosedStream(final BlockPos a, final BlockPos b) {
        return StreamSupport.stream(betweenClosed(a, b).spliterator(), false);
    }

    public static Stream<BlockPos> betweenClosedStream(final BoundingBox boundingBox) {
        return betweenClosedStream(Math.min(boundingBox.minX(), boundingBox.maxX()), Math.min(boundingBox.minY(), boundingBox.maxY()), Math.min(boundingBox.minZ(), boundingBox.maxZ()), Math.max(boundingBox.minX(), boundingBox.maxX()), Math.max(boundingBox.minY(), boundingBox.maxY()), Math.max(boundingBox.minZ(), boundingBox.maxZ()));
    }

    public static Stream<BlockPos> betweenClosedStream(final AABB box) {
        return betweenClosedStream(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ), Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ));
    }

    public static Stream<BlockPos> betweenClosedStream(final int minX, final int minY, final int minZ, final int maxX, final int maxY, final int maxZ) {
        return StreamSupport.stream(betweenClosed(minX, minY, minZ, maxX, maxY, maxZ).spliterator(), false);
    }

    public static Iterable<BlockPos> betweenClosed(final int minX, final int minY, final int minZ, final int maxX, final int maxY, final int maxZ) {
        int width = (maxX - minX) + 1;
        int height = (maxY - minY) + 1;
        int depth = (maxZ - minZ) + 1;
        int end = width * height * depth;
        return () -> {
            return new AbstractIterator<BlockPos>() { // from class: net.minecraft.core.BlockPos.4
                private final MutableBlockPos cursor = new MutableBlockPos();
                private int index;

                /* JADX INFO: Access modifiers changed from: protected */
                /* renamed from: computeNext */
                public BlockPos m1542computeNext() {
                    if (this.index == end) {
                        return (BlockPos) endOfData();
                    }
                    int x = this.index % width;
                    int slice = this.index / width;
                    int y = slice % height;
                    int z = slice / height;
                    this.index++;
                    return this.cursor.set(minX + x, minY + y, minZ + z);
                }
            };
        };
    }

    public static Iterable<BlockPos> neighborColumn(final int startX, final int startY, final int startZ, final int endY) {
        int yDirection = endY > startY ? 1 : -1;
        int height = Math.abs(endY - startY) + 1;
        Vec3i[] steps = {new Vec3i(0, 0, 0), Direction.NORTH.getUnitVec3i(), Direction.EAST.getUnitVec3i(), Direction.SOUTH.getUnitVec3i(), Direction.WEST.getUnitVec3i()};
        int stepCount = steps.length * height;
        return () -> {
            return new AbstractIterator<BlockPos>() { // from class: net.minecraft.core.BlockPos.5
                private final MutableBlockPos cursor = new MutableBlockPos();
                private int index;

                /* JADX INFO: Access modifiers changed from: protected */
                /* renamed from: computeNext */
                public BlockPos m1543computeNext() {
                    if (this.index == stepCount) {
                        return (BlockPos) endOfData();
                    }
                    int y = this.index % height;
                    int stepIndex = this.index / height;
                    Vec3i step = steps[stepIndex];
                    this.index++;
                    return this.cursor.set(startX + step.getX(), startY + (y * yDirection), startZ + step.getZ());
                }
            };
        };
    }

    public static Iterable<BlockPos> horizontalRays(final BlockPos origin, final int distance) {
        return horizontalRays(origin, 1, distance);
    }

    public static Iterable<BlockPos> horizontalAtDistance(final BlockPos origin, final int distance) {
        return horizontalRays(origin, distance, distance);
    }

    private static Iterable<BlockPos> horizontalRays(final BlockPos origin, final int minDistance, final int maxDistance) {
        Direction[] directions = (Direction[]) Direction.Plane.HORIZONTAL.stream().toArray(x$0 -> {
            return new Direction[x$0];
        });
        int rayLength = Math.max((maxDistance - minDistance) + 1, 0);
        int stepCount = directions.length * rayLength;
        return () -> {
            return new AbstractIterator<BlockPos>() { // from class: net.minecraft.core.BlockPos.6
                private final MutableBlockPos cursor = new MutableBlockPos();
                private int index;

                /* JADX INFO: Access modifiers changed from: protected */
                /* renamed from: computeNext */
                public BlockPos m1544computeNext() {
                    if (this.index == stepCount) {
                        return (BlockPos) endOfData();
                    }
                    Direction direction = directions[this.index / rayLength];
                    int distance = minDistance + (this.index % rayLength);
                    this.index++;
                    return this.cursor.setWithOffset(origin, direction.getStepX() * distance, 0, direction.getStepZ() * distance);
                }
            };
        };
    }

    public static Iterable<MutableBlockPos> spiralAround(final BlockPos center, final int radius, final Direction firstDirection, final Direction secondDirection) {
        Validate.validState(firstDirection.getAxis() != secondDirection.getAxis(), "The two directions cannot be on the same axis", new Object[0]);
        return () -> {
            return new AbstractIterator<MutableBlockPos>() { // from class: net.minecraft.core.BlockPos.7
                private final Direction[] directions;
                private final MutableBlockPos cursor;
                private final int legs;
                private int leg = -1;
                private int legSize;
                private int legIndex;
                private int lastX;
                private int lastY;
                private int lastZ;

                {
                    this.directions = new Direction[]{Direction.this, secondDirection, Direction.this.getOpposite(), secondDirection.getOpposite()};
                    this.cursor = center.mutable().move(secondDirection);
                    this.legs = 4 * radius;
                    this.lastX = this.cursor.getX();
                    this.lastY = this.cursor.getY();
                    this.lastZ = this.cursor.getZ();
                }

                /* JADX INFO: Access modifiers changed from: protected */
                /* renamed from: computeNext */
                public MutableBlockPos m1545computeNext() {
                    this.cursor.set(this.lastX, this.lastY, this.lastZ).move(this.directions[(this.leg + 4) % 4]);
                    this.lastX = this.cursor.getX();
                    this.lastY = this.cursor.getY();
                    this.lastZ = this.cursor.getZ();
                    if (this.legIndex >= this.legSize) {
                        if (this.leg >= this.legs) {
                            return (MutableBlockPos) endOfData();
                        }
                        this.leg++;
                        this.legIndex = 0;
                        this.legSize = (this.leg / 2) + 1;
                    }
                    this.legIndex++;
                    return this.cursor;
                }
            };
        };
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: net.minecraft.core.BlockPos$1Node  reason: invalid class name */
    /* loaded from: client (1).jar:net/minecraft/core/BlockPos$1Node.class */
    public static final class C1Node extends Record {
        private final BlockPos pos;
        private final int depth;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.core.BlockPos.1Node.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.core.BlockPos.C1Node.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.core.BlockPos.1Node.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.core.BlockPos.C1Node.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.core.BlockPos.1Node.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.core.BlockPos.C1Node.equals(java.lang.Object):boolean");
        }

        C1Node(BlockPos pos, int depth) {
            this.pos = pos;
            this.depth = depth;
        }

        public BlockPos pos() {
            return this.pos;
        }

        public int depth() {
            return this.depth;
        }
    }

    public static int breadthFirstTraversal(final BlockPos startPos, final int maxDepth, final int maxCount, final BiConsumer<BlockPos, Consumer<BlockPos>> neighbourProvider, final Function<BlockPos, TraversalNodeStatus> nodeProcessor) {
        TraversalNodeStatus next;
        Queue<C1Node> nodes = new ArrayDeque<>();
        LongOpenHashSet longOpenHashSet = new LongOpenHashSet();
        nodes.add(new C1Node(startPos, 0));
        int count = 0;
        while (!nodes.isEmpty()) {
            C1Node node = nodes.poll();
            BlockPos currentPos = node.pos;
            int depth = node.depth;
            long currentPosLong = currentPos.asLong();
            if (longOpenHashSet.add(currentPosLong) && (next = nodeProcessor.apply(currentPos)) != TraversalNodeStatus.SKIP) {
                if (next == TraversalNodeStatus.STOP) {
                    break;
                }
                count++;
                if (count >= maxCount) {
                    return count;
                }
                if (depth < maxDepth) {
                    neighbourProvider.accept(currentPos, pos -> {
                        nodes.add(new C1Node(pos, depth + 1));
                    });
                }
            }
        }
        return count;
    }

    public static Iterable<BlockPos> betweenCornersInDirection(final AABB aabb, final Vec3 direction) {
        Vec3 minCorner = aabb.getMinPosition();
        int firstCornerX = Mth.floor(minCorner.x());
        int firstCornerY = Mth.floor(minCorner.y());
        int firstCornerZ = Mth.floor(minCorner.z());
        Vec3 maxCorner = aabb.getMaxPosition();
        int secondCornerX = Mth.floor(maxCorner.x());
        int secondCornerY = Mth.floor(maxCorner.y());
        int secondCornerZ = Mth.floor(maxCorner.z());
        return betweenCornersInDirection(firstCornerX, firstCornerY, firstCornerZ, secondCornerX, secondCornerY, secondCornerZ, direction);
    }

    public static Iterable<BlockPos> betweenCornersInDirection(final BlockPos firstCorner, final BlockPos secondCorner, final Vec3 direction) {
        return betweenCornersInDirection(firstCorner.getX(), firstCorner.getY(), firstCorner.getZ(), secondCorner.getX(), secondCorner.getY(), secondCorner.getZ(), direction);
    }

    public static Iterable<BlockPos> betweenCornersInDirection(final int firstCornerX, final int firstCornerY, final int firstCornerZ, final int secondCornerX, final int secondCornerY, final int secondCornerZ, final Vec3 direction) {
        int minCornerX = Math.min(firstCornerX, secondCornerX);
        int minCornerY = Math.min(firstCornerY, secondCornerY);
        int minCornerZ = Math.min(firstCornerZ, secondCornerZ);
        int maxCornerX = Math.max(firstCornerX, secondCornerX);
        int maxCornerY = Math.max(firstCornerY, secondCornerY);
        int maxCornerZ = Math.max(firstCornerZ, secondCornerZ);
        int diffX = maxCornerX - minCornerX;
        int diffY = maxCornerY - minCornerY;
        int diffZ = maxCornerZ - minCornerZ;
        int startCornerX = direction.x >= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE ? minCornerX : maxCornerX;
        int startCornerY = direction.y >= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE ? minCornerY : maxCornerY;
        int startCornerZ = direction.z >= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE ? minCornerZ : maxCornerZ;
        ImmutableList<Direction.Axis> axisStepOrder = Direction.axisStepOrder(direction);
        Direction.Axis firstVisitAxis = (Direction.Axis) axisStepOrder.get(0);
        Direction.Axis secondVisitAxis = (Direction.Axis) axisStepOrder.get(1);
        Direction.Axis thirdVisitAxis = (Direction.Axis) axisStepOrder.get(2);
        Direction firstVisitDir = direction.get(firstVisitAxis) >= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE ? firstVisitAxis.getPositive() : firstVisitAxis.getNegative();
        Direction secondVisitDir = direction.get(secondVisitAxis) >= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE ? secondVisitAxis.getPositive() : secondVisitAxis.getNegative();
        Direction thirdVisitDir = direction.get(thirdVisitAxis) >= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE ? thirdVisitAxis.getPositive() : thirdVisitAxis.getNegative();
        int firstMax = firstVisitAxis.choose(diffX, diffY, diffZ);
        int secondMax = secondVisitAxis.choose(diffX, diffY, diffZ);
        int thirdMax = thirdVisitAxis.choose(diffX, diffY, diffZ);
        return () -> {
            return new AbstractIterator<BlockPos>() { // from class: net.minecraft.core.BlockPos.8
                private final MutableBlockPos cursor = new MutableBlockPos();
                private int firstIndex;
                private int secondIndex;
                private int thirdIndex;
                private boolean end;
                private final int firstDirX;
                private final int firstDirY;
                private final int firstDirZ;
                private final int secondDirX;
                private final int secondDirY;
                private final int secondDirZ;
                private final int thirdDirX;
                private final int thirdDirY;
                private final int thirdDirZ;

                {
                    this.firstDirX = Direction.this.getStepX();
                    this.firstDirY = Direction.this.getStepY();
                    this.firstDirZ = Direction.this.getStepZ();
                    this.secondDirX = secondVisitDir.getStepX();
                    this.secondDirY = secondVisitDir.getStepY();
                    this.secondDirZ = secondVisitDir.getStepZ();
                    this.thirdDirX = thirdVisitDir.getStepX();
                    this.thirdDirY = thirdVisitDir.getStepY();
                    this.thirdDirZ = thirdVisitDir.getStepZ();
                }

                /* JADX INFO: Access modifiers changed from: protected */
                /* renamed from: computeNext */
                public BlockPos m1546computeNext() {
                    if (this.end) {
                        return (BlockPos) endOfData();
                    }
                    this.cursor.set(startCornerX + (this.firstDirX * this.firstIndex) + (this.secondDirX * this.secondIndex) + (this.thirdDirX * this.thirdIndex), startCornerY + (this.firstDirY * this.firstIndex) + (this.secondDirY * this.secondIndex) + (this.thirdDirY * this.thirdIndex), startCornerZ + (this.firstDirZ * this.firstIndex) + (this.secondDirZ * this.secondIndex) + (this.thirdDirZ * this.thirdIndex));
                    if (this.thirdIndex < thirdMax) {
                        this.thirdIndex++;
                    } else if (this.secondIndex < secondMax) {
                        this.secondIndex++;
                        this.thirdIndex = 0;
                    } else if (this.firstIndex < firstMax) {
                        this.firstIndex++;
                        this.thirdIndex = 0;
                        this.secondIndex = 0;
                    } else {
                        this.end = true;
                    }
                    return this.cursor;
                }
            };
        };
    }
}
