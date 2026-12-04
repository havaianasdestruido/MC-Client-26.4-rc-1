package net.minecraft.core;

import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.longs.LongConsumer;
import java.util.Spliterators;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.entity.EntityAccess;

/* loaded from: client (1).jar:net/minecraft/core/SectionPos.class */
public class SectionPos extends Vec3i {
    public static final int SECTION_BITS = 4;
    public static final int SECTION_SIZE = 16;
    public static final int SECTION_BLOCK_COUNT = 4096;
    public static final int SECTION_MASK = 15;
    public static final int SECTION_HALF_SIZE = 8;
    public static final int SECTION_MAX_INDEX = 15;
    private static final int PACKED_X_LENGTH = 22;
    private static final int PACKED_Y_LENGTH = 20;
    private static final int PACKED_Z_LENGTH = 22;
    private static final long PACKED_X_MASK = 4194303;
    private static final long PACKED_Y_MASK = 1048575;
    private static final long PACKED_Z_MASK = 4194303;
    private static final int Y_OFFSET = 0;
    private static final int Z_OFFSET = 20;
    private static final int X_OFFSET = 42;
    private static final int RELATIVE_X_SHIFT = 8;
    private static final int RELATIVE_Y_SHIFT = 0;
    private static final int RELATIVE_Z_SHIFT = 4;
    public static final StreamCodec<ByteBuf, SectionPos> STREAM_CODEC = ByteBufCodecs.LONG.map((v0) -> {
        return of(v0);
    }, (v0) -> {
        return v0.asLong();
    });

    private SectionPos(final int x, final int y, final int z) {
        super(x, y, z);
    }

    public static SectionPos of(final int x, final int y, final int z) {
        return new SectionPos(x, y, z);
    }

    public static SectionPos of(final BlockPos pos) {
        return new SectionPos(blockToSectionCoord(pos.getX()), blockToSectionCoord(pos.getY()), blockToSectionCoord(pos.getZ()));
    }

    public static SectionPos of(final ChunkPos pos, final int sectionY) {
        return new SectionPos(pos.x(), sectionY, pos.z());
    }

    public static SectionPos of(final EntityAccess entity) {
        return of(entity.blockPosition());
    }

    public static SectionPos of(final Position pos) {
        return new SectionPos(blockToSectionCoord(pos.x()), blockToSectionCoord(pos.y()), blockToSectionCoord(pos.z()));
    }

    public static SectionPos of(final long sectionNode) {
        return new SectionPos(x(sectionNode), y(sectionNode), z(sectionNode));
    }

    public static SectionPos bottomOf(final ChunkAccess chunk) {
        return of(chunk.getPos(), chunk.getMinSectionY());
    }

    public static long offset(final long sectionNode, final Direction offset) {
        return offset(sectionNode, offset.getStepX(), offset.getStepY(), offset.getStepZ());
    }

    public static long offset(final long sectionNode, final int stepX, final int stepY, final int stepZ) {
        return asLong(x(sectionNode) + stepX, y(sectionNode) + stepY, z(sectionNode) + stepZ);
    }

    public static int posToSectionCoord(final double pos) {
        return blockToSectionCoord(Mth.floor(pos));
    }

    public static int blockToSectionCoord(final int blockCoord) {
        return blockCoord >> 4;
    }

    public static int blockToSectionCoord(final double coord) {
        return Mth.floor(coord) >> 4;
    }

    public static int sectionRelative(final int blockCoord) {
        return blockCoord & 15;
    }

    public static short sectionRelativePos(final BlockPos pos) {
        int x = sectionRelative(pos.getX());
        int y = sectionRelative(pos.getY());
        int z = sectionRelative(pos.getZ());
        return (short) ((x << 8) | (z << 4) | (y << 0));
    }

    public static int sectionRelativeX(final short relative) {
        return (relative >>> 8) & 15;
    }

    public static int sectionRelativeY(final short relative) {
        return (relative >>> 0) & 15;
    }

    public static int sectionRelativeZ(final short relative) {
        return (relative >>> 4) & 15;
    }

    public int relativeToBlockX(final short relative) {
        return minBlockX() + sectionRelativeX(relative);
    }

    public int relativeToBlockY(final short relative) {
        return minBlockY() + sectionRelativeY(relative);
    }

    public int relativeToBlockZ(final short relative) {
        return minBlockZ() + sectionRelativeZ(relative);
    }

    public BlockPos relativeToBlockPos(final short relative) {
        return new BlockPos(relativeToBlockX(relative), relativeToBlockY(relative), relativeToBlockZ(relative));
    }

    public static int sectionToBlockCoord(final int sectionCoord) {
        return sectionCoord << 4;
    }

    public static int sectionToBlockCoord(final int sectionCoord, final int offset) {
        return sectionToBlockCoord(sectionCoord) + offset;
    }

    public static int x(final long sectionNode) {
        return (int) ((sectionNode << 0) >> 42);
    }

    public static int y(final long sectionNode) {
        return (int) ((sectionNode << 44) >> 44);
    }

    public static int z(final long sectionNode) {
        return (int) ((sectionNode << 22) >> 42);
    }

    public int x() {
        return getX();
    }

    public int y() {
        return getY();
    }

    public int z() {
        return getZ();
    }

    public int minBlockX() {
        return sectionToBlockCoord(x());
    }

    public int minBlockY() {
        return sectionToBlockCoord(y());
    }

    public int minBlockZ() {
        return sectionToBlockCoord(z());
    }

    public int maxBlockX() {
        return sectionToBlockCoord(x(), 15);
    }

    public int maxBlockY() {
        return sectionToBlockCoord(y(), 15);
    }

    public int maxBlockZ() {
        return sectionToBlockCoord(z(), 15);
    }

    public static long blockToSection(final long blockNode) {
        return asLong(blockToSectionCoord(BlockPos.getX(blockNode)), blockToSectionCoord(BlockPos.getY(blockNode)), blockToSectionCoord(BlockPos.getZ(blockNode)));
    }

    public static long getZeroNode(final int x, final int z) {
        return getZeroNode(asLong(x, 0, z));
    }

    public static long getZeroNode(final long sectionNode) {
        return sectionNode & (-1048576);
    }

    public static long sectionToChunk(final long sectionNode) {
        return ChunkPos.pack(x(sectionNode), z(sectionNode));
    }

    public BlockPos origin() {
        return new BlockPos(sectionToBlockCoord(x()), sectionToBlockCoord(y()), sectionToBlockCoord(z()));
    }

    public BlockPos center() {
        return origin().offset(8, 8, 8);
    }

    public ChunkPos chunk() {
        return new ChunkPos(x(), z());
    }

    public static long asLong(final BlockPos pos) {
        return asLong(blockToSectionCoord(pos.getX()), blockToSectionCoord(pos.getY()), blockToSectionCoord(pos.getZ()));
    }

    public static long asLong(final int x, final int y, final int z) {
        long node = 0 | ((x & 4194303) << 42);
        return node | ((y & PACKED_Y_MASK) << 0) | ((z & 4194303) << 20);
    }

    public long asLong() {
        return asLong(x(), y(), z());
    }

    @Override // net.minecraft.core.Vec3i
    public SectionPos offset(final int x, final int y, final int z) {
        if (x == 0 && y == 0 && z == 0) {
            return this;
        }
        return new SectionPos(x() + x, y() + y, z() + z);
    }

    public Stream<BlockPos> blocksInside() {
        return BlockPos.betweenClosedStream(minBlockX(), minBlockY(), minBlockZ(), maxBlockX(), maxBlockY(), maxBlockZ());
    }

    public static Stream<SectionPos> cube(final SectionPos center, final int radius) {
        int x = center.x();
        int y = center.y();
        int z = center.z();
        return betweenClosedStream(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius);
    }

    public static Stream<SectionPos> aroundChunk(final ChunkPos center, final int radius, final int minSection, final int maxSection) {
        int x = center.x();
        int z = center.z();
        return betweenClosedStream(x - radius, minSection, z - radius, x + radius, maxSection, z + radius);
    }

    public static Stream<SectionPos> betweenClosedStream(final int minX, final int minY, final int minZ, final int maxX, final int maxY, final int maxZ) {
        return StreamSupport.stream(new Spliterators.AbstractSpliterator<SectionPos>(((maxX - minX) + 1) * ((maxY - minY) + 1) * ((maxZ - minZ) + 1), 64) { // from class: net.minecraft.core.SectionPos.1
            private final Cursor3D cursor;

            {
                this.cursor = new Cursor3D(minX, minY, minZ, maxX, maxY, maxZ);
            }

            @Override // java.util.Spliterator
            public boolean tryAdvance(final Consumer<? super SectionPos> action) {
                if (this.cursor.advance()) {
                    action.accept(new SectionPos(this.cursor.nextX(), this.cursor.nextY(), this.cursor.nextZ()));
                    return true;
                }
                return false;
            }
        }, false);
    }

    public static void aroundAndAtBlockPos(final BlockPos blockPos, final LongConsumer sectionConsumer) {
        aroundAndAtBlockPos(blockPos.getX(), blockPos.getY(), blockPos.getZ(), sectionConsumer);
    }

    public static void aroundAndAtBlockPos(final long blockPos, final LongConsumer sectionConsumer) {
        aroundAndAtBlockPos(BlockPos.getX(blockPos), BlockPos.getY(blockPos), BlockPos.getZ(blockPos), sectionConsumer);
    }

    public static void aroundAndAtBlockPos(final int blockX, final int blockY, final int blockZ, final LongConsumer sectionConsumer) {
        int minSectionX = blockToSectionCoord(blockX - 1);
        int maxSectionX = blockToSectionCoord(blockX + 1);
        int minSectionY = blockToSectionCoord(blockY - 1);
        int maxSectionY = blockToSectionCoord(blockY + 1);
        int minSectionZ = blockToSectionCoord(blockZ - 1);
        int maxSectionZ = blockToSectionCoord(blockZ + 1);
        if (minSectionX == maxSectionX && minSectionY == maxSectionY && minSectionZ == maxSectionZ) {
            sectionConsumer.accept(asLong(minSectionX, minSectionY, minSectionZ));
            return;
        }
        for (int sectionX = minSectionX; sectionX <= maxSectionX; sectionX++) {
            for (int sectionY = minSectionY; sectionY <= maxSectionY; sectionY++) {
                for (int sectionZ = minSectionZ; sectionZ <= maxSectionZ; sectionZ++) {
                    sectionConsumer.accept(asLong(sectionX, sectionY, sectionZ));
                }
            }
        }
    }
}
