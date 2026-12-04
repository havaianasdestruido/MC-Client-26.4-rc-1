package net.minecraft.world.level;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.Spliterators;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.level.chunk.status.ChunkPyramid;

/* loaded from: client (1).jar:net/minecraft/world/level/ChunkPos.class */
public final class ChunkPos extends Record {
    private final int x;
    private final int z;
    private static final int SAFETY_MARGIN = 1056;
    private static final long COORD_BITS = 32;
    private static final long COORD_MASK = 4294967295L;
    private static final int REGION_BITS = 5;
    public static final int REGION_SIZE = 32;
    private static final int REGION_MASK = 31;
    public static final int REGION_MAX_INDEX = 31;
    private static final int HASH_A = 1664525;
    private static final int HASH_C = 1013904223;
    private static final int HASH_Z_XOR = -559038737;
    public static final Codec<ChunkPos> CODEC = Codec.INT_STREAM.comapFlatMap(input -> {
        return Util.fixedSize(input, 2).map(ints -> {
            return new ChunkPos(ints[0], ints[1]);
        });
    }, pos -> {
        return IntStream.of(pos.x, pos.z);
    }).stable();
    public static final StreamCodec<ByteBuf, ChunkPos> STREAM_CODEC = new StreamCodec<ByteBuf, ChunkPos>() { // from class: net.minecraft.world.level.ChunkPos.1
        @Override // net.minecraft.network.codec.StreamDecoder
        public ChunkPos decode(final ByteBuf input) {
            return FriendlyByteBuf.readChunkPos(input);
        }

        @Override // net.minecraft.network.codec.StreamEncoder
        public void encode(final ByteBuf output, final ChunkPos value) {
            FriendlyByteBuf.writeChunkPos(output, value);
        }
    };
    public static final long INVALID_CHUNK_POS = pack(1875066, 1875066);
    public static final ChunkPos ZERO = new ChunkPos(0, 0);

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
    /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.ChunkPos.equals(java.lang.Object):boolean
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.ChunkPos.equals(java.lang.Object):boolean");
    }

    public ChunkPos(int x, int z) {
        this.x = x;
        this.z = z;
    }

    public int x() {
        return this.x;
    }

    public int z() {
        return this.z;
    }

    public static ChunkPos containing(final BlockPos pos) {
        return new ChunkPos(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
    }

    public static ChunkPos unpack(final long key) {
        return new ChunkPos((int) key, (int) (key >> COORD_BITS));
    }

    public static ChunkPos minFromRegion(final int regionX, final int regionZ) {
        return new ChunkPos(regionX << 5, regionZ << 5);
    }

    public static ChunkPos maxFromRegion(final int regionX, final int regionZ) {
        return new ChunkPos((regionX << 5) + 31, (regionZ << 5) + 31);
    }

    public boolean isValid() {
        return isValid(this.x, this.z);
    }

    public static boolean isValid(final int x, final int z) {
        return Mth.absMax(x, z) <= ChunkPyramid.MAX_CHUNK_COORDINATE_VALUE;
    }

    public long pack() {
        return pack(this.x, this.z);
    }

    public static long pack(final int x, final int z) {
        return (x & COORD_MASK) | ((z & COORD_MASK) << COORD_BITS);
    }

    public static long fromSectionNode(final long sectionNode) {
        return pack(SectionPos.x(sectionNode), SectionPos.z(sectionNode));
    }

    public static long pack(final BlockPos pos) {
        return pack(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
    }

    public static int getX(final long pos) {
        return (int) (pos & COORD_MASK);
    }

    public static int getZ(final long pos) {
        return (int) ((pos >>> COORD_BITS) & COORD_MASK);
    }

    public int hashCode() {
        return hash(this.x, this.z);
    }

    public static int hash(final int x, final int z) {
        int xTransform = (HASH_A * x) + HASH_C;
        int zTransform = (HASH_A * (z ^ HASH_Z_XOR)) + HASH_C;
        return xTransform ^ zTransform;
    }

    public int getMiddleBlockX() {
        return getBlockX(8);
    }

    public int getMiddleBlockZ() {
        return getBlockZ(8);
    }

    public int getMinBlockX() {
        return SectionPos.sectionToBlockCoord(this.x);
    }

    public int getMinBlockZ() {
        return SectionPos.sectionToBlockCoord(this.z);
    }

    public int getMaxBlockX() {
        return getBlockX(15);
    }

    public int getMaxBlockZ() {
        return getBlockZ(15);
    }

    public int getRegionX() {
        return this.x >> 5;
    }

    public int getRegionZ() {
        return this.z >> 5;
    }

    public static int getRegionX(final long pos) {
        return getX(pos) >> 5;
    }

    public static int getRegionZ(final long pos) {
        return getZ(pos) >> 5;
    }

    public int getRegionLocalX() {
        return this.x & 31;
    }

    public int getRegionLocalZ() {
        return this.z & 31;
    }

    public BlockPos getBlockAt(final int x, final int y, final int z) {
        return new BlockPos(getBlockX(x), y, getBlockZ(z));
    }

    public int getBlockX(final int offset) {
        return SectionPos.sectionToBlockCoord(this.x, offset);
    }

    public int getBlockZ(final int offset) {
        return SectionPos.sectionToBlockCoord(this.z, offset);
    }

    public BlockPos getMiddleBlockPosition(final int y) {
        return new BlockPos(getMiddleBlockX(), y, getMiddleBlockZ());
    }

    public boolean contains(final BlockPos pos) {
        return pos.getX() >= getMinBlockX() && pos.getZ() >= getMinBlockZ() && pos.getX() <= getMaxBlockX() && pos.getZ() <= getMaxBlockZ();
    }

    public String toString() {
        return "[" + this.x + ", " + this.z + "]";
    }

    public BlockPos getWorldPosition() {
        return new BlockPos(getMinBlockX(), 0, getMinBlockZ());
    }

    public int getChessboardDistance(final ChunkPos pos) {
        return getChessboardDistance(pos.x, pos.z);
    }

    public int getChessboardDistance(final int x, final int z) {
        return Mth.chessboardDistance(x, z, this.x, this.z);
    }

    public int distanceSquared(final ChunkPos pos) {
        return distanceSquared(pos.x, pos.z);
    }

    public int distanceSquared(final long pos) {
        return distanceSquared(getX(pos), getZ(pos));
    }

    private int distanceSquared(final int x, final int z) {
        int deltaX = x - this.x;
        int deltaZ = z - this.z;
        return (deltaX * deltaX) + (deltaZ * deltaZ);
    }

    public static Stream<ChunkPos> rangeClosed(final ChunkPos center, final int radius) {
        return rangeClosed(new ChunkPos(center.x - radius, center.z - radius), new ChunkPos(center.x + radius, center.z + radius));
    }

    public static Stream<ChunkPos> rangeClosed(final ChunkPos from, final ChunkPos to) {
        int xSize = Math.abs(from.x - to.x) + 1;
        int zSize = Math.abs(from.z - to.z) + 1;
        final int xDiff = from.x < to.x ? 1 : -1;
        final int zDiff = from.z < to.z ? 1 : -1;
        return StreamSupport.stream(new Spliterators.AbstractSpliterator<ChunkPos>(xSize * zSize, 64) { // from class: net.minecraft.world.level.ChunkPos.2
            private ChunkPos pos;

            @Override // java.util.Spliterator
            public boolean tryAdvance(final Consumer<? super ChunkPos> action) {
                if (this.pos == null) {
                    this.pos = from;
                } else {
                    int x = this.pos.x;
                    int z = this.pos.z;
                    if (x == to.x) {
                        if (z == to.z) {
                            return false;
                        }
                        this.pos = new ChunkPos(from.x, z + zDiff);
                    } else {
                        this.pos = new ChunkPos(x + xDiff, z);
                    }
                }
                action.accept(this.pos);
                return true;
            }
        }, false);
    }
}
