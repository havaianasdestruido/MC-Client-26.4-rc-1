package net.minecraft.network;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import io.netty.util.ByteProcessor;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.nio.channels.GatheringByteChannel;
import java.nio.channels.ScatteringByteChannel;
import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.BitSet;
import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.EndTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.codec.StreamEncoder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.LenientJsonParser;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:net/minecraft/network/FriendlyByteBuf.class */
public class FriendlyByteBuf extends ByteBuf {
    private final ByteBuf source;
    public static final short MAX_STRING_LENGTH = Short.MAX_VALUE;
    public static final int MAX_COMPONENT_STRING_LENGTH = 262144;
    private static final Gson GSON = new Gson();

    public FriendlyByteBuf(final ByteBuf source) {
        this.source = source;
    }

    @Deprecated
    public <T> T readWithCodecTrusted(final DynamicOps<Tag> ops, final Codec<T> codec) {
        return (T) readWithCodec(ops, codec, NbtAccounter.unlimitedHeap());
    }

    @Deprecated
    public <T> T readWithCodec(final DynamicOps<Tag> ops, final Codec<T> codec, final NbtAccounter accounter) {
        Tag tag = readNbt(accounter);
        return (T) codec.parse(ops, tag).getOrThrow(msg -> {
            return new DecoderException("Failed to decode: " + msg + " " + String.valueOf(tag));
        });
    }

    @Deprecated
    public <T> FriendlyByteBuf writeWithCodec(final DynamicOps<Tag> ops, final Codec<T> codec, final T value) {
        Tag tag = (Tag) codec.encodeStart(ops, value).getOrThrow(msg -> {
            return new EncoderException("Failed to encode: " + msg + " " + String.valueOf(value));
        });
        writeNbt(tag);
        return this;
    }

    public <T> T readLenientJsonWithCodec(final Codec<T> codec) {
        JsonElement json = LenientJsonParser.parse(readUtf());
        DataResult<T> result = codec.parse(JsonOps.INSTANCE, json);
        return (T) result.getOrThrow(error -> {
            return new DecoderException("Failed to decode JSON: " + error);
        });
    }

    public <T> void writeJsonWithCodec(final Codec<T> codec, final T value) {
        DataResult<JsonElement> result = codec.encodeStart(JsonOps.INSTANCE, value);
        writeUtf(GSON.toJson((JsonElement) result.getOrThrow(error -> {
            return new EncoderException("Failed to encode: " + error + " " + String.valueOf(value));
        })));
    }

    public void readWithCount(final Consumer<FriendlyByteBuf> reader) {
        int count = readVarInt();
        for (int i = 0; i < count; i++) {
            reader.accept(this);
        }
    }

    public <E extends Enum<E>> void writeEnumSet(final EnumSet<E> set, final Class<E> clazz) {
        E[] values = clazz.getEnumConstants();
        BitSet mask = new BitSet(values.length);
        for (int i = 0; i < values.length; i++) {
            mask.set(i, set.contains(values[i]));
        }
        writeFixedBitSet(mask, values.length);
    }

    public <E extends Enum<E>> EnumSet<E> readEnumSet(final Class<E> clazz) {
        E[] values = clazz.getEnumConstants();
        BitSet mask = readFixedBitSet(values.length);
        EnumSet<E> result = EnumSet.noneOf(clazz);
        for (int i = 0; i < values.length; i++) {
            if (mask.get(i)) {
                result.add(values[i]);
            }
        }
        return result;
    }

    public <T> void writeOptional(final Optional<T> value, final StreamEncoder<? super FriendlyByteBuf, T> valueWriter) {
        if (value.isPresent()) {
            m1854writeBoolean(true);
            valueWriter.encode(this, value.get());
            return;
        }
        m1854writeBoolean(false);
    }

    public <T> Optional<T> readOptional(final StreamDecoder<? super FriendlyByteBuf, T> valueReader) {
        if (readBoolean()) {
            return Optional.of(valueReader.decode(this));
        }
        return Optional.empty();
    }

    public <L, R> void writeEither(final Either<L, R> value, final StreamEncoder<? super FriendlyByteBuf, L> leftWriter, final StreamEncoder<? super FriendlyByteBuf, R> rightWriter) {
        value.ifLeft(left -> {
            m1854writeBoolean(true);
            leftWriter.encode(this, left);
        }).ifRight(right -> {
            m1854writeBoolean(false);
            rightWriter.encode(this, right);
        });
    }

    public <L, R> Either<L, R> readEither(final StreamDecoder<? super FriendlyByteBuf, L> leftReader, final StreamDecoder<? super FriendlyByteBuf, R> rightReader) {
        if (readBoolean()) {
            return Either.left(leftReader.decode(this));
        }
        return Either.right(rightReader.decode(this));
    }

    public <T> T readNullable(final StreamDecoder<? super FriendlyByteBuf, T> valueDecoder) {
        return (T) readNullable(this, valueDecoder);
    }

    public static <T, B extends ByteBuf> T readNullable(final B input, final StreamDecoder<? super B, T> valueDecoder) {
        if (input.readBoolean()) {
            return valueDecoder.decode(input);
        }
        return null;
    }

    public <T> void writeNullable(final T value, final StreamEncoder<? super FriendlyByteBuf, T> valueEncoder) {
        writeNullable(this, value, valueEncoder);
    }

    public static <T, B extends ByteBuf> void writeNullable(final B output, final T value, final StreamEncoder<? super B, T> valueEncoder) {
        if (value != null) {
            output.writeBoolean(true);
            valueEncoder.encode(output, value);
            return;
        }
        output.writeBoolean(false);
    }

    public byte[] readByteArray() {
        return readByteArray(this);
    }

    public static byte[] readByteArray(final ByteBuf input) {
        return readByteArray(input, input.readableBytes());
    }

    public FriendlyByteBuf writeByteArray(final byte[] bytes) {
        writeByteArray(this, bytes);
        return this;
    }

    public static void writeByteArray(final ByteBuf output, final byte[] bytes) {
        VarInt.write(output, bytes.length);
        output.writeBytes(bytes);
    }

    public byte[] readByteArray(final int maxSize) {
        return readByteArray(this, maxSize);
    }

    public static byte[] readByteArray(final ByteBuf input, final int maxSize) {
        int size = VarInt.read(input);
        if (size > maxSize) {
            throw new DecoderException("ByteArray with size " + size + " is bigger than allowed " + maxSize);
        }
        return readFixedSizeByteArray(input, size);
    }

    public static byte[] readFixedSizeByteArray(final ByteBuf input, final int size) {
        byte[] bytes = new byte[size];
        input.readBytes(bytes);
        return bytes;
    }

    public FriendlyByteBuf writeVarIntArray(final int[] ints) {
        writeVarInt(ints.length);
        for (int i : ints) {
            writeVarInt(i);
        }
        return this;
    }

    public int[] readVarIntArray() {
        return readVarIntArray(readableBytes());
    }

    public int[] readVarIntArray(final int maxSize) {
        int size = readVarInt();
        if (size > maxSize) {
            throw new DecoderException("VarIntArray with size " + size + " is bigger than allowed " + maxSize);
        }
        int[] ints = new int[size];
        for (int i = 0; i < ints.length; i++) {
            ints[i] = readVarInt();
        }
        return ints;
    }

    public FriendlyByteBuf writeLongArray(final long[] longs) {
        writeLongArray(this, longs);
        return this;
    }

    public static void writeLongArray(final ByteBuf output, final long[] longs) {
        VarInt.write(output, longs.length);
        writeFixedSizeLongArray(output, longs);
    }

    public FriendlyByteBuf writeFixedSizeLongArray(final long[] longs) {
        writeFixedSizeLongArray(this, longs);
        return this;
    }

    public static void writeFixedSizeLongArray(final ByteBuf output, final long[] longs) {
        for (long l : longs) {
            output.writeLong(l);
        }
    }

    public long[] readLongArray() {
        return readLongArray(this);
    }

    public long[] readFixedSizeLongArray(final long[] output) {
        return readFixedSizeLongArray(this, output);
    }

    public static long[] readLongArray(final ByteBuf input) {
        int size = VarInt.read(input);
        int maxSize = input.readableBytes() / 8;
        if (size > maxSize) {
            throw new DecoderException("LongArray with size " + size + " is bigger than allowed " + maxSize);
        }
        return readFixedSizeLongArray(input, new long[size]);
    }

    public static long[] readFixedSizeLongArray(final ByteBuf input, final long[] output) {
        for (int i = 0; i < output.length; i++) {
            output[i] = input.readLong();
        }
        return output;
    }

    public BlockPos readBlockPos() {
        return readBlockPos(this);
    }

    public static BlockPos readBlockPos(final ByteBuf input) {
        return BlockPos.of(input.readLong());
    }

    public FriendlyByteBuf writeBlockPos(final BlockPos pos) {
        writeBlockPos(this, pos);
        return this;
    }

    public static void writeBlockPos(final ByteBuf output, final BlockPos pos) {
        output.writeLong(pos.asLong());
    }

    public ChunkPos readChunkPos() {
        return ChunkPos.unpack(readLong());
    }

    public FriendlyByteBuf writeChunkPos(final ChunkPos pos) {
        m1846writeLong(pos.pack());
        return this;
    }

    public static ChunkPos readChunkPos(final ByteBuf input) {
        return ChunkPos.unpack(input.readLong());
    }

    public static void writeChunkPos(final ByteBuf output, final ChunkPos chunkPos) {
        output.writeLong(chunkPos.pack());
    }

    public GlobalPos readGlobalPos() {
        ResourceKey<Level> dimension = readResourceKey(Registries.DIMENSION);
        BlockPos pos = readBlockPos();
        return GlobalPos.of(dimension, pos);
    }

    public void writeGlobalPos(final GlobalPos globalPos) {
        writeResourceKey(globalPos.dimension());
        writeBlockPos(globalPos.pos());
    }

    public Vector3f readVector3f() {
        return readVector3f(this);
    }

    public static Vector3f readVector3f(final ByteBuf input) {
        return new Vector3f(input.readFloat(), input.readFloat(), input.readFloat());
    }

    public void writeVector3f(final Vector3f v) {
        writeVector3f(this, v);
    }

    public static void writeVector3f(final ByteBuf output, final Vector3fc v) {
        output.writeFloat(v.x());
        output.writeFloat(v.y());
        output.writeFloat(v.z());
    }

    public Quaternionf readQuaternion() {
        return readQuaternion(this);
    }

    public static Quaternionf readQuaternion(final ByteBuf input) {
        return new Quaternionf(input.readFloat(), input.readFloat(), input.readFloat(), input.readFloat());
    }

    public void writeQuaternion(final Quaternionf q) {
        writeQuaternion(this, q);
    }

    public static void writeQuaternion(final ByteBuf output, final Quaternionfc value) {
        output.writeFloat(value.x());
        output.writeFloat(value.y());
        output.writeFloat(value.z());
        output.writeFloat(value.w());
    }

    @Deprecated
    public <T extends Enum<T>> T readEnum(final Class<T> clazz) {
        return clazz.getEnumConstants()[readVarInt()];
    }

    @Deprecated
    public FriendlyByteBuf writeEnum(final Enum<?> value) {
        return writeVarInt(value.ordinal());
    }

    public <T> T readById(final IntFunction<T> converter) {
        int id = readVarInt();
        return converter.apply(id);
    }

    public <T> FriendlyByteBuf writeById(final ToIntFunction<T> converter, final T value) {
        int id = converter.applyAsInt(value);
        return writeVarInt(id);
    }

    public int readVarInt() {
        return VarInt.read(this.source);
    }

    public long readVarLong() {
        return VarLong.read(this.source);
    }

    public FriendlyByteBuf writeUUID(final UUID uuid) {
        writeUUID(this, uuid);
        return this;
    }

    public static void writeUUID(final ByteBuf output, final UUID uuid) {
        output.writeLong(uuid.getMostSignificantBits());
        output.writeLong(uuid.getLeastSignificantBits());
    }

    public UUID readUUID() {
        return readUUID(this);
    }

    public static UUID readUUID(final ByteBuf input) {
        return new UUID(input.readLong(), input.readLong());
    }

    public FriendlyByteBuf writeVarInt(final int value) {
        VarInt.write(this.source, value);
        return this;
    }

    public FriendlyByteBuf writeVarLong(final long value) {
        VarLong.write(this.source, value);
        return this;
    }

    public FriendlyByteBuf writeNbt(final Tag tag) {
        writeNbt(this, tag);
        return this;
    }

    public static void writeNbt(final ByteBuf output, Tag tag) {
        if (tag == null) {
            tag = EndTag.INSTANCE;
        }
        try {
            NbtIo.writeAnyTag(tag, new ByteBufOutputStream(output));
        } catch (IOException e) {
            throw new EncoderException(e);
        }
    }

    public CompoundTag readNbt() {
        return readNbt(this);
    }

    public static CompoundTag readNbt(final ByteBuf input) {
        Tag result = readNbt(input, NbtAccounter.defaultQuota());
        if (result == null || (result instanceof CompoundTag)) {
            return (CompoundTag) result;
        }
        throw new DecoderException("Not a compound tag: " + String.valueOf(result));
    }

    public static Tag readNbt(final ByteBuf input, final NbtAccounter accounter) {
        try {
            Tag tag = NbtIo.readAnyTag(new ByteBufInputStream(input), accounter);
            if (tag.getId() == 0) {
                return null;
            }
            return tag;
        } catch (IOException e) {
            throw new EncoderException(e);
        }
    }

    public Tag readNbt(final NbtAccounter accounter) {
        return readNbt(this, accounter);
    }

    public String readUtf() {
        return readUtf(32767);
    }

    public String readUtf(final int maxLength) {
        return Utf8String.read(this.source, maxLength);
    }

    public FriendlyByteBuf writeUtf(final String value) {
        return writeUtf(value, 32767);
    }

    public FriendlyByteBuf writeUtf(final String value, final int maxLength) {
        Utf8String.write(this.source, value, maxLength);
        return this;
    }

    public Identifier readIdentifier() {
        return Identifier.parse(readUtf(32767));
    }

    public FriendlyByteBuf writeIdentifier(final Identifier identifier) {
        writeUtf(identifier.toString());
        return this;
    }

    public <T> ResourceKey<T> readResourceKey(final ResourceKey<? extends Registry<T>> registry) {
        Identifier id = readIdentifier();
        return ResourceKey.create(registry, id);
    }

    public void writeResourceKey(final ResourceKey<?> key) {
        writeIdentifier(key.identifier());
    }

    public <T> ResourceKey<? extends Registry<T>> readRegistryKey() {
        Identifier id = readIdentifier();
        return ResourceKey.createRegistryKey(id);
    }

    public BitSet readBitSet() {
        return BitSet.valueOf(readLongArray());
    }

    public void writeBitSet(final BitSet bitSet) {
        writeLongArray(bitSet.toLongArray());
    }

    public BitSet readFixedBitSet(final int size) {
        return readFixedBitSet(this, size);
    }

    public void writeFixedBitSet(final BitSet bitSet, final int size) {
        writeFixedBitSet(this, bitSet, size);
    }

    public static BitSet readFixedBitSet(final ByteBuf input, final int size) {
        byte[] bytes = new byte[Mth.positiveCeilDiv(size, 8)];
        input.readBytes(bytes);
        return BitSet.valueOf(bytes);
    }

    public static void writeFixedBitSet(final ByteBuf output, final BitSet bitSet, final int size) {
        if (bitSet.length() > size) {
            throw new EncoderException("BitSet is larger than expected size (" + bitSet.length() + ">" + size + ")");
        }
        byte[] bytes = bitSet.toByteArray();
        output.writeBytes(Arrays.copyOf(bytes, Mth.positiveCeilDiv(size, 8)));
    }

    public static int readContainerId(final ByteBuf input) {
        return VarInt.read(input);
    }

    public int readContainerId() {
        return readContainerId(this.source);
    }

    public static void writeContainerId(final ByteBuf output, final int id) {
        VarInt.write(output, id);
    }

    public void writeContainerId(final int id) {
        writeContainerId(this.source, id);
    }

    public boolean isContiguous() {
        return this.source.isContiguous();
    }

    public int maxFastWritableBytes() {
        return this.source.maxFastWritableBytes();
    }

    public int capacity() {
        return this.source.capacity();
    }

    /* renamed from: capacity */
    public FriendlyByteBuf m1901capacity(final int newCapacity) {
        this.source.capacity(newCapacity);
        return this;
    }

    public int maxCapacity() {
        return this.source.maxCapacity();
    }

    public ByteBufAllocator alloc() {
        return this.source.alloc();
    }

    public ByteOrder order() {
        return this.source.order();
    }

    public ByteBuf order(final ByteOrder endianness) {
        return this.source.order(endianness);
    }

    public ByteBuf unwrap() {
        return this.source;
    }

    public boolean isDirect() {
        return this.source.isDirect();
    }

    public boolean isReadOnly() {
        return this.source.isReadOnly();
    }

    public ByteBuf asReadOnly() {
        return this.source.asReadOnly();
    }

    public int readerIndex() {
        return this.source.readerIndex();
    }

    /* renamed from: readerIndex */
    public FriendlyByteBuf m1900readerIndex(final int readerIndex) {
        this.source.readerIndex(readerIndex);
        return this;
    }

    public int writerIndex() {
        return this.source.writerIndex();
    }

    /* renamed from: writerIndex */
    public FriendlyByteBuf m1899writerIndex(final int writerIndex) {
        this.source.writerIndex(writerIndex);
        return this;
    }

    /* renamed from: setIndex */
    public FriendlyByteBuf m1898setIndex(final int readerIndex, final int writerIndex) {
        this.source.setIndex(readerIndex, writerIndex);
        return this;
    }

    public int readableBytes() {
        return this.source.readableBytes();
    }

    public int writableBytes() {
        return this.source.writableBytes();
    }

    public int maxWritableBytes() {
        return this.source.maxWritableBytes();
    }

    public boolean isReadable() {
        return this.source.isReadable();
    }

    public boolean isReadable(final int size) {
        return this.source.isReadable(size);
    }

    public boolean isWritable() {
        return this.source.isWritable();
    }

    public boolean isWritable(final int size) {
        return this.source.isWritable(size);
    }

    /* renamed from: clear */
    public FriendlyByteBuf m1897clear() {
        this.source.clear();
        return this;
    }

    /* renamed from: markReaderIndex */
    public FriendlyByteBuf m1896markReaderIndex() {
        this.source.markReaderIndex();
        return this;
    }

    /* renamed from: resetReaderIndex */
    public FriendlyByteBuf m1895resetReaderIndex() {
        this.source.resetReaderIndex();
        return this;
    }

    /* renamed from: markWriterIndex */
    public FriendlyByteBuf m1894markWriterIndex() {
        this.source.markWriterIndex();
        return this;
    }

    /* renamed from: resetWriterIndex */
    public FriendlyByteBuf m1893resetWriterIndex() {
        this.source.resetWriterIndex();
        return this;
    }

    /* renamed from: discardReadBytes */
    public FriendlyByteBuf m1892discardReadBytes() {
        this.source.discardReadBytes();
        return this;
    }

    /* renamed from: discardSomeReadBytes */
    public FriendlyByteBuf m1891discardSomeReadBytes() {
        this.source.discardSomeReadBytes();
        return this;
    }

    /* renamed from: ensureWritable */
    public FriendlyByteBuf m1890ensureWritable(final int minWritableBytes) {
        this.source.ensureWritable(minWritableBytes);
        return this;
    }

    public int ensureWritable(final int minWritableBytes, final boolean force) {
        return this.source.ensureWritable(minWritableBytes, force);
    }

    public boolean getBoolean(final int index) {
        return this.source.getBoolean(index);
    }

    public byte getByte(final int index) {
        return this.source.getByte(index);
    }

    public short getUnsignedByte(final int index) {
        return this.source.getUnsignedByte(index);
    }

    public short getShort(final int index) {
        return this.source.getShort(index);
    }

    public short getShortLE(final int index) {
        return this.source.getShortLE(index);
    }

    public int getUnsignedShort(final int index) {
        return this.source.getUnsignedShort(index);
    }

    public int getUnsignedShortLE(final int index) {
        return this.source.getUnsignedShortLE(index);
    }

    public int getMedium(final int index) {
        return this.source.getMedium(index);
    }

    public int getMediumLE(final int index) {
        return this.source.getMediumLE(index);
    }

    public int getUnsignedMedium(final int index) {
        return this.source.getUnsignedMedium(index);
    }

    public int getUnsignedMediumLE(final int index) {
        return this.source.getUnsignedMediumLE(index);
    }

    public int getInt(final int index) {
        return this.source.getInt(index);
    }

    public int getIntLE(final int index) {
        return this.source.getIntLE(index);
    }

    public long getUnsignedInt(final int index) {
        return this.source.getUnsignedInt(index);
    }

    public long getUnsignedIntLE(final int index) {
        return this.source.getUnsignedIntLE(index);
    }

    public long getLong(final int index) {
        return this.source.getLong(index);
    }

    public long getLongLE(final int index) {
        return this.source.getLongLE(index);
    }

    public char getChar(final int index) {
        return this.source.getChar(index);
    }

    public float getFloat(final int index) {
        return this.source.getFloat(index);
    }

    public double getDouble(final int index) {
        return this.source.getDouble(index);
    }

    /* renamed from: getBytes */
    public FriendlyByteBuf m1889getBytes(final int index, final ByteBuf dst) {
        this.source.getBytes(index, dst);
        return this;
    }

    /* renamed from: getBytes */
    public FriendlyByteBuf m1888getBytes(final int index, final ByteBuf dst, final int length) {
        this.source.getBytes(index, dst, length);
        return this;
    }

    /* renamed from: getBytes */
    public FriendlyByteBuf m1887getBytes(final int index, final ByteBuf dst, final int dstIndex, final int length) {
        this.source.getBytes(index, dst, dstIndex, length);
        return this;
    }

    /* renamed from: getBytes */
    public FriendlyByteBuf m1886getBytes(final int index, final byte[] dst) {
        this.source.getBytes(index, dst);
        return this;
    }

    /* renamed from: getBytes */
    public FriendlyByteBuf m1885getBytes(final int index, final byte[] dst, final int dstIndex, final int length) {
        this.source.getBytes(index, dst, dstIndex, length);
        return this;
    }

    /* renamed from: getBytes */
    public FriendlyByteBuf m1884getBytes(final int index, final ByteBuffer dst) {
        this.source.getBytes(index, dst);
        return this;
    }

    /* renamed from: getBytes */
    public FriendlyByteBuf m1883getBytes(final int index, final OutputStream out, final int length) throws IOException {
        this.source.getBytes(index, out, length);
        return this;
    }

    public int getBytes(final int index, final GatheringByteChannel out, final int length) throws IOException {
        return this.source.getBytes(index, out, length);
    }

    public int getBytes(final int index, final FileChannel out, final long position, final int length) throws IOException {
        return this.source.getBytes(index, out, position, length);
    }

    public CharSequence getCharSequence(final int index, final int length, final Charset charset) {
        return this.source.getCharSequence(index, length, charset);
    }

    /* renamed from: setBoolean */
    public FriendlyByteBuf m1882setBoolean(final int index, final boolean value) {
        this.source.setBoolean(index, value);
        return this;
    }

    /* renamed from: setByte */
    public FriendlyByteBuf m1881setByte(final int index, final int value) {
        this.source.setByte(index, value);
        return this;
    }

    /* renamed from: setShort */
    public FriendlyByteBuf m1880setShort(final int index, final int value) {
        this.source.setShort(index, value);
        return this;
    }

    /* renamed from: setShortLE */
    public FriendlyByteBuf m1879setShortLE(final int index, final int value) {
        this.source.setShortLE(index, value);
        return this;
    }

    /* renamed from: setMedium */
    public FriendlyByteBuf m1878setMedium(final int index, final int value) {
        this.source.setMedium(index, value);
        return this;
    }

    /* renamed from: setMediumLE */
    public FriendlyByteBuf m1877setMediumLE(final int index, final int value) {
        this.source.setMediumLE(index, value);
        return this;
    }

    /* renamed from: setInt */
    public FriendlyByteBuf m1876setInt(final int index, final int value) {
        this.source.setInt(index, value);
        return this;
    }

    /* renamed from: setIntLE */
    public FriendlyByteBuf m1875setIntLE(final int index, final int value) {
        this.source.setIntLE(index, value);
        return this;
    }

    /* renamed from: setLong */
    public FriendlyByteBuf m1874setLong(final int index, final long value) {
        this.source.setLong(index, value);
        return this;
    }

    /* renamed from: setLongLE */
    public FriendlyByteBuf m1873setLongLE(final int index, final long value) {
        this.source.setLongLE(index, value);
        return this;
    }

    /* renamed from: setChar */
    public FriendlyByteBuf m1872setChar(final int index, final int value) {
        this.source.setChar(index, value);
        return this;
    }

    /* renamed from: setFloat */
    public FriendlyByteBuf m1871setFloat(final int index, final float value) {
        this.source.setFloat(index, value);
        return this;
    }

    /* renamed from: setDouble */
    public FriendlyByteBuf m1870setDouble(final int index, final double value) {
        this.source.setDouble(index, value);
        return this;
    }

    /* renamed from: setBytes */
    public FriendlyByteBuf m1869setBytes(final int index, final ByteBuf src) {
        this.source.setBytes(index, src);
        return this;
    }

    /* renamed from: setBytes */
    public FriendlyByteBuf m1868setBytes(final int index, final ByteBuf src, final int length) {
        this.source.setBytes(index, src, length);
        return this;
    }

    /* renamed from: setBytes */
    public FriendlyByteBuf m1867setBytes(final int index, final ByteBuf src, final int srcIndex, final int length) {
        this.source.setBytes(index, src, srcIndex, length);
        return this;
    }

    /* renamed from: setBytes */
    public FriendlyByteBuf m1866setBytes(final int index, final byte[] src) {
        this.source.setBytes(index, src);
        return this;
    }

    /* renamed from: setBytes */
    public FriendlyByteBuf m1865setBytes(final int index, final byte[] src, final int srcIndex, final int length) {
        this.source.setBytes(index, src, srcIndex, length);
        return this;
    }

    /* renamed from: setBytes */
    public FriendlyByteBuf m1864setBytes(final int index, final ByteBuffer src) {
        this.source.setBytes(index, src);
        return this;
    }

    public int setBytes(final int index, final InputStream in, final int length) throws IOException {
        return this.source.setBytes(index, in, length);
    }

    public int setBytes(final int index, final ScatteringByteChannel in, final int length) throws IOException {
        return this.source.setBytes(index, in, length);
    }

    public int setBytes(final int index, final FileChannel in, final long position, final int length) throws IOException {
        return this.source.setBytes(index, in, position, length);
    }

    /* renamed from: setZero */
    public FriendlyByteBuf m1863setZero(final int index, final int length) {
        this.source.setZero(index, length);
        return this;
    }

    public int setCharSequence(final int index, final CharSequence sequence, final Charset charset) {
        return this.source.setCharSequence(index, sequence, charset);
    }

    public boolean readBoolean() {
        return this.source.readBoolean();
    }

    public byte readByte() {
        return this.source.readByte();
    }

    public short readUnsignedByte() {
        return this.source.readUnsignedByte();
    }

    public short readShort() {
        return this.source.readShort();
    }

    public short readShortLE() {
        return this.source.readShortLE();
    }

    public int readUnsignedShort() {
        return this.source.readUnsignedShort();
    }

    public int readUnsignedShortLE() {
        return this.source.readUnsignedShortLE();
    }

    public int readMedium() {
        return this.source.readMedium();
    }

    public int readMediumLE() {
        return this.source.readMediumLE();
    }

    public int readUnsignedMedium() {
        return this.source.readUnsignedMedium();
    }

    public int readUnsignedMediumLE() {
        return this.source.readUnsignedMediumLE();
    }

    public int readInt() {
        return this.source.readInt();
    }

    public int readIntLE() {
        return this.source.readIntLE();
    }

    public long readUnsignedInt() {
        return this.source.readUnsignedInt();
    }

    public long readUnsignedIntLE() {
        return this.source.readUnsignedIntLE();
    }

    public long readLong() {
        return this.source.readLong();
    }

    public long readLongLE() {
        return this.source.readLongLE();
    }

    public char readChar() {
        return this.source.readChar();
    }

    public float readFloat() {
        return this.source.readFloat();
    }

    public double readDouble() {
        return this.source.readDouble();
    }

    public ByteBuf readBytes(final int length) {
        return this.source.readBytes(length);
    }

    public ByteBuf readSlice(final int length) {
        return this.source.readSlice(length);
    }

    public ByteBuf readRetainedSlice(final int length) {
        return this.source.readRetainedSlice(length);
    }

    /* renamed from: readBytes */
    public FriendlyByteBuf m1862readBytes(final ByteBuf dst) {
        this.source.readBytes(dst);
        return this;
    }

    /* renamed from: readBytes */
    public FriendlyByteBuf m1861readBytes(final ByteBuf dst, final int length) {
        this.source.readBytes(dst, length);
        return this;
    }

    /* renamed from: readBytes */
    public FriendlyByteBuf m1860readBytes(final ByteBuf dst, final int dstIndex, final int length) {
        this.source.readBytes(dst, dstIndex, length);
        return this;
    }

    /* renamed from: readBytes */
    public FriendlyByteBuf m1859readBytes(final byte[] dst) {
        this.source.readBytes(dst);
        return this;
    }

    /* renamed from: readBytes */
    public FriendlyByteBuf m1858readBytes(final byte[] dst, final int dstIndex, final int length) {
        this.source.readBytes(dst, dstIndex, length);
        return this;
    }

    /* renamed from: readBytes */
    public FriendlyByteBuf m1857readBytes(final ByteBuffer dst) {
        this.source.readBytes(dst);
        return this;
    }

    /* renamed from: readBytes */
    public FriendlyByteBuf m1856readBytes(final OutputStream out, final int length) throws IOException {
        this.source.readBytes(out, length);
        return this;
    }

    public int readBytes(final GatheringByteChannel out, final int length) throws IOException {
        return this.source.readBytes(out, length);
    }

    public CharSequence readCharSequence(final int length, final Charset charset) {
        return this.source.readCharSequence(length, charset);
    }

    public String readString(final int length, final Charset charset) {
        return this.source.readString(length, charset);
    }

    public int readBytes(final FileChannel out, final long position, final int length) throws IOException {
        return this.source.readBytes(out, position, length);
    }

    /* renamed from: skipBytes */
    public FriendlyByteBuf m1855skipBytes(final int length) {
        this.source.skipBytes(length);
        return this;
    }

    /* renamed from: writeBoolean */
    public FriendlyByteBuf m1854writeBoolean(final boolean value) {
        this.source.writeBoolean(value);
        return this;
    }

    /* renamed from: writeByte */
    public FriendlyByteBuf m1853writeByte(final int value) {
        this.source.writeByte(value);
        return this;
    }

    /* renamed from: writeShort */
    public FriendlyByteBuf m1852writeShort(final int value) {
        this.source.writeShort(value);
        return this;
    }

    /* renamed from: writeShortLE */
    public FriendlyByteBuf m1851writeShortLE(final int value) {
        this.source.writeShortLE(value);
        return this;
    }

    /* renamed from: writeMedium */
    public FriendlyByteBuf m1850writeMedium(final int value) {
        this.source.writeMedium(value);
        return this;
    }

    /* renamed from: writeMediumLE */
    public FriendlyByteBuf m1849writeMediumLE(final int value) {
        this.source.writeMediumLE(value);
        return this;
    }

    /* renamed from: writeInt */
    public FriendlyByteBuf m1848writeInt(final int value) {
        this.source.writeInt(value);
        return this;
    }

    /* renamed from: writeIntLE */
    public FriendlyByteBuf m1847writeIntLE(final int value) {
        this.source.writeIntLE(value);
        return this;
    }

    /* renamed from: writeLong */
    public FriendlyByteBuf m1846writeLong(final long value) {
        this.source.writeLong(value);
        return this;
    }

    /* renamed from: writeLongLE */
    public FriendlyByteBuf m1845writeLongLE(final long value) {
        this.source.writeLongLE(value);
        return this;
    }

    /* renamed from: writeChar */
    public FriendlyByteBuf m1844writeChar(final int value) {
        this.source.writeChar(value);
        return this;
    }

    /* renamed from: writeFloat */
    public FriendlyByteBuf m1843writeFloat(final float value) {
        this.source.writeFloat(value);
        return this;
    }

    /* renamed from: writeDouble */
    public FriendlyByteBuf m1842writeDouble(final double value) {
        this.source.writeDouble(value);
        return this;
    }

    /* renamed from: writeBytes */
    public FriendlyByteBuf m1841writeBytes(final ByteBuf src) {
        this.source.writeBytes(src);
        return this;
    }

    /* renamed from: writeBytes */
    public FriendlyByteBuf m1840writeBytes(final ByteBuf src, final int length) {
        this.source.writeBytes(src, length);
        return this;
    }

    /* renamed from: writeBytes */
    public FriendlyByteBuf m1839writeBytes(final ByteBuf src, final int srcIndex, final int length) {
        this.source.writeBytes(src, srcIndex, length);
        return this;
    }

    /* renamed from: writeBytes */
    public FriendlyByteBuf m1838writeBytes(final byte[] src) {
        this.source.writeBytes(src);
        return this;
    }

    /* renamed from: writeBytes */
    public FriendlyByteBuf m1837writeBytes(final byte[] src, final int srcIndex, final int length) {
        this.source.writeBytes(src, srcIndex, length);
        return this;
    }

    /* renamed from: writeBytes */
    public FriendlyByteBuf m1836writeBytes(final ByteBuffer src) {
        this.source.writeBytes(src);
        return this;
    }

    public int writeBytes(final InputStream in, final int length) throws IOException {
        return this.source.writeBytes(in, length);
    }

    public int writeBytes(final ScatteringByteChannel in, final int length) throws IOException {
        return this.source.writeBytes(in, length);
    }

    public int writeBytes(final FileChannel in, final long position, final int length) throws IOException {
        return this.source.writeBytes(in, position, length);
    }

    /* renamed from: writeZero */
    public FriendlyByteBuf m1835writeZero(final int length) {
        this.source.writeZero(length);
        return this;
    }

    public int writeCharSequence(final CharSequence sequence, final Charset charset) {
        return this.source.writeCharSequence(sequence, charset);
    }

    public int indexOf(final int fromIndex, final int toIndex, final byte value) {
        return this.source.indexOf(fromIndex, toIndex, value);
    }

    public int bytesBefore(final byte value) {
        return this.source.bytesBefore(value);
    }

    public int bytesBefore(final int length, final byte value) {
        return this.source.bytesBefore(length, value);
    }

    public int bytesBefore(final int index, final int length, final byte value) {
        return this.source.bytesBefore(index, length, value);
    }

    public int forEachByte(final ByteProcessor processor) {
        return this.source.forEachByte(processor);
    }

    public int forEachByte(final int index, final int length, final ByteProcessor processor) {
        return this.source.forEachByte(index, length, processor);
    }

    public int forEachByteDesc(final ByteProcessor processor) {
        return this.source.forEachByteDesc(processor);
    }

    public int forEachByteDesc(final int index, final int length, final ByteProcessor processor) {
        return this.source.forEachByteDesc(index, length, processor);
    }

    public ByteBuf copy() {
        return this.source.copy();
    }

    public ByteBuf copy(final int index, final int length) {
        return this.source.copy(index, length);
    }

    public ByteBuf slice() {
        return this.source.slice();
    }

    public ByteBuf retainedSlice() {
        return this.source.retainedSlice();
    }

    public ByteBuf slice(final int index, final int length) {
        return this.source.slice(index, length);
    }

    public ByteBuf retainedSlice(final int index, final int length) {
        return this.source.retainedSlice(index, length);
    }

    public ByteBuf duplicate() {
        return this.source.duplicate();
    }

    public ByteBuf retainedDuplicate() {
        return this.source.retainedDuplicate();
    }

    public int nioBufferCount() {
        return this.source.nioBufferCount();
    }

    public ByteBuffer nioBuffer() {
        return this.source.nioBuffer();
    }

    public ByteBuffer nioBuffer(final int index, final int length) {
        return this.source.nioBuffer(index, length);
    }

    public ByteBuffer internalNioBuffer(final int index, final int length) {
        return this.source.internalNioBuffer(index, length);
    }

    public ByteBuffer[] nioBuffers() {
        return this.source.nioBuffers();
    }

    public ByteBuffer[] nioBuffers(final int index, final int length) {
        return this.source.nioBuffers(index, length);
    }

    public boolean hasArray() {
        return this.source.hasArray();
    }

    public byte[] array() {
        return this.source.array();
    }

    public int arrayOffset() {
        return this.source.arrayOffset();
    }

    public boolean hasMemoryAddress() {
        return this.source.hasMemoryAddress();
    }

    public long memoryAddress() {
        return this.source.memoryAddress();
    }

    public String toString(final Charset charset) {
        return this.source.toString(charset);
    }

    public String toString(final int index, final int length, final Charset charset) {
        return this.source.toString(index, length, charset);
    }

    public int hashCode() {
        return this.source.hashCode();
    }

    public boolean equals(final Object obj) {
        return this.source.equals(obj);
    }

    public int compareTo(final ByteBuf buffer) {
        return this.source.compareTo(buffer);
    }

    public String toString() {
        return this.source.toString();
    }

    /* renamed from: retain */
    public FriendlyByteBuf m1904retain(final int increment) {
        this.source.retain(increment);
        return this;
    }

    /* renamed from: retain */
    public FriendlyByteBuf m1905retain() {
        this.source.retain();
        return this;
    }

    /* renamed from: touch */
    public FriendlyByteBuf m1903touch() {
        this.source.touch();
        return this;
    }

    /* renamed from: touch */
    public FriendlyByteBuf m1902touch(final Object hint) {
        this.source.touch(hint);
        return this;
    }

    public int refCnt() {
        return this.source.refCnt();
    }

    public boolean release() {
        return this.source.release();
    }

    public boolean release(final int decrement) {
        return this.source.release(decrement);
    }
}
