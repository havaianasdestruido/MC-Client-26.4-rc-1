package net.minecraft.util;

import com.google.common.hash.HashCode;
import com.google.common.hash.HashFunction;
import com.google.common.hash.Hasher;
import com.google.common.hash.Hashing;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.ListBuilder;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

/* loaded from: client (1).jar:net/minecraft/util/HashOps.class */
public class HashOps implements DynamicOps<HashCode> {
    private static final byte TAG_EMPTY = 1;
    private static final byte TAG_MAP_START = 2;
    private static final byte TAG_MAP_END = 3;
    private static final byte TAG_LIST_START = 4;
    private static final byte TAG_LIST_END = 5;
    private static final byte TAG_BYTE = 6;
    private static final byte TAG_SHORT = 7;
    private static final byte TAG_INT = 8;
    private static final byte TAG_LONG = 9;
    private static final byte TAG_FLOAT = 10;
    private static final byte TAG_DOUBLE = 11;
    private static final byte TAG_STRING = 12;
    private static final byte TAG_BOOLEAN = 13;
    private static final byte TAG_BYTE_ARRAY_START = 14;
    private static final byte TAG_BYTE_ARRAY_END = 15;
    private static final byte TAG_INT_ARRAY_START = 16;
    private static final byte TAG_INT_ARRAY_END = 17;
    private static final byte TAG_LONG_ARRAY_START = 18;
    private static final byte TAG_LONG_ARRAY_END = 19;
    private static final byte[] EMPTY_PAYLOAD = {1};
    private static final byte[] FALSE_PAYLOAD = {13, 0};
    private static final byte[] TRUE_PAYLOAD = {13, 1};
    public static final byte[] EMPTY_MAP_PAYLOAD = {2, 3};
    public static final byte[] EMPTY_LIST_PAYLOAD = {4, 5};
    private static final DataResult<Object> UNSUPPORTED_OPERATION_ERROR = DataResult.error(() -> {
        return "Unsupported operation";
    });
    private static final Comparator<HashCode> HASH_COMPARATOR = Comparator.comparingLong((v0) -> {
        return v0.padToLong();
    });
    private static final Comparator<Map.Entry<HashCode, HashCode>> MAP_ENTRY_ORDER = Map.Entry.comparingByKey(HASH_COMPARATOR).thenComparing(Map.Entry.comparingByValue(HASH_COMPARATOR));
    private static final Comparator<Pair<HashCode, HashCode>> MAPLIKE_ENTRY_ORDER = Comparator.comparing((v0) -> {
        return v0.getFirst();
    }, HASH_COMPARATOR).thenComparing((v0) -> {
        return v0.getSecond();
    }, HASH_COMPARATOR);
    public static final HashOps CRC32C_INSTANCE = new HashOps(Hashing.crc32c());
    private final HashFunction hashFunction;
    private final HashCode empty;
    private final HashCode emptyMap;
    private final HashCode emptyList;
    private final HashCode trueHash;
    private final HashCode falseHash;

    /*  JADX ERROR: Method load error
        jadx.core.utils.exceptions.DecodeException: Load method exception: JavaClassParseException: Unknown opcode: 0x5e in method: net.minecraft.util.HashOps.createNumeric(java.lang.Number):com.google.common.hash.HashCode, file: client (1).jar:net/minecraft/util/HashOps.class
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:158)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        Caused by: jadx.plugins.input.java.utils.JavaClassParseException: Unknown opcode: 0x5e
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:71)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	... 5 more
        */
    /* renamed from: createNumeric */
    public com.google.common.hash.HashCode m2676createNumeric(java.lang.Number r1) {
        /*
        // Can't load method instructions: Load method exception: JavaClassParseException: Unknown opcode: 0x5e in method: net.minecraft.util.HashOps.createNumeric(java.lang.Number):com.google.common.hash.HashCode, file: client (1).jar:net/minecraft/util/HashOps.class
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.HashOps.m2676createNumeric(java.lang.Number):com.google.common.hash.HashCode");
    }

    public /* bridge */ /* synthetic */ Object updateGeneric(final Object input, final Object key, final Function function) {
        return updateGeneric((HashCode) input, (HashCode) key, (Function<HashCode, HashCode>) function);
    }

    public /* bridge */ /* synthetic */ Object update(final Object input, final String key, final Function function) {
        return update((HashCode) input, key, (Function<HashCode, HashCode>) function);
    }

    /* renamed from: createList  reason: collision with other method in class */
    public /* bridge */ /* synthetic */ Object m2665createList(final Stream input) {
        return createList((Stream<HashCode>) input);
    }

    /* renamed from: createMap  reason: collision with other method in class */
    public /* bridge */ /* synthetic */ Object m2666createMap(final Map map) {
        return createMap((Map<HashCode, HashCode>) map);
    }

    /* renamed from: createMap  reason: collision with other method in class */
    public /* bridge */ /* synthetic */ Object m2667createMap(final Stream map) {
        return createMap((Stream<Pair<HashCode, HashCode>>) map);
    }

    public /* bridge */ /* synthetic */ DataResult mergeToMap(final Object prefix, final MapLike values) {
        return mergeToMap((HashCode) prefix, (MapLike<HashCode>) values);
    }

    public /* bridge */ /* synthetic */ DataResult mergeToMap(final Object prefix, final Map values) {
        return mergeToMap((HashCode) prefix, (Map<HashCode, HashCode>) values);
    }

    public /* bridge */ /* synthetic */ DataResult mergeToList(final Object prefix, final List values) {
        return mergeToList((HashCode) prefix, (List<HashCode>) values);
    }

    public /* bridge */ /* synthetic */ Object convertTo(final DynamicOps outOps, final Object input) {
        return convertTo((DynamicOps<Object>) outOps, (HashCode) input);
    }

    public HashOps(final HashFunction hashFunction) {
        this.hashFunction = hashFunction;
        this.empty = hashFunction.hashBytes(EMPTY_PAYLOAD);
        this.emptyMap = hashFunction.hashBytes(EMPTY_MAP_PAYLOAD);
        this.emptyList = hashFunction.hashBytes(EMPTY_LIST_PAYLOAD);
        this.falseHash = hashFunction.hashBytes(FALSE_PAYLOAD);
        this.trueHash = hashFunction.hashBytes(TRUE_PAYLOAD);
    }

    /* renamed from: empty */
    public HashCode m2679empty() {
        return this.empty;
    }

    /* renamed from: emptyMap */
    public HashCode m2678emptyMap() {
        return this.emptyMap;
    }

    /* renamed from: emptyList */
    public HashCode m2677emptyList() {
        return this.emptyList;
    }

    /* renamed from: createByte */
    public HashCode m2675createByte(final byte value) {
        return this.hashFunction.newHasher(2).putByte((byte) 6).putByte(value).hash();
    }

    /* renamed from: createShort */
    public HashCode m2674createShort(final short value) {
        return this.hashFunction.newHasher(3).putByte((byte) 7).putShort(value).hash();
    }

    /* renamed from: createInt */
    public HashCode m2673createInt(final int value) {
        return this.hashFunction.newHasher(5).putByte((byte) 8).putInt(value).hash();
    }

    /* renamed from: createLong */
    public HashCode m2672createLong(final long value) {
        return this.hashFunction.newHasher(9).putByte((byte) 9).putLong(value).hash();
    }

    /* renamed from: createFloat */
    public HashCode m2671createFloat(final float value) {
        return this.hashFunction.newHasher(5).putByte((byte) 10).putFloat(value).hash();
    }

    /* renamed from: createDouble */
    public HashCode m2670createDouble(final double value) {
        return this.hashFunction.newHasher(9).putByte((byte) 11).putDouble(value).hash();
    }

    /* renamed from: createString */
    public HashCode m2668createString(final String value) {
        return this.hashFunction.newHasher().putByte((byte) 12).putInt(value.length()).putUnencodedChars(value).hash();
    }

    /* renamed from: createBoolean */
    public HashCode m2669createBoolean(final boolean value) {
        return value ? this.trueHash : this.falseHash;
    }

    private static Hasher hashMap(final Hasher hasher, final Map<HashCode, HashCode> map) {
        hasher.putByte((byte) 2);
        map.entrySet().stream().sorted(MAP_ENTRY_ORDER).forEach(e -> {
            hasher.putBytes(((HashCode) e.getKey()).asBytes()).putBytes(((HashCode) e.getValue()).asBytes());
        });
        hasher.putByte((byte) 3);
        return hasher;
    }

    private static Hasher hashMap(final Hasher hasher, final Stream<Pair<HashCode, HashCode>> map) {
        hasher.putByte((byte) 2);
        map.sorted(MAPLIKE_ENTRY_ORDER).forEach(e -> {
            hasher.putBytes(((HashCode) e.getFirst()).asBytes()).putBytes(((HashCode) e.getSecond()).asBytes());
        });
        hasher.putByte((byte) 3);
        return hasher;
    }

    public HashCode createMap(final Stream<Pair<HashCode, HashCode>> map) {
        return hashMap(this.hashFunction.newHasher(), map).hash();
    }

    public HashCode createMap(final Map<HashCode, HashCode> map) {
        return hashMap(this.hashFunction.newHasher(), map).hash();
    }

    public HashCode createList(final Stream<HashCode> input) {
        Hasher hasher = this.hashFunction.newHasher();
        hasher.putByte((byte) 4);
        input.forEach(value -> {
            hasher.putBytes(value.asBytes());
        });
        hasher.putByte((byte) 5);
        return hasher.hash();
    }

    /* renamed from: createByteList */
    public HashCode m2664createByteList(final ByteBuffer input) {
        Hasher hasher = this.hashFunction.newHasher();
        hasher.putByte((byte) 14);
        hasher.putBytes(input);
        hasher.putByte((byte) 15);
        return hasher.hash();
    }

    /* renamed from: createIntList */
    public HashCode m2663createIntList(final IntStream input) {
        Hasher hasher = this.hashFunction.newHasher();
        hasher.putByte((byte) 16);
        Objects.requireNonNull(hasher);
        input.forEach(this::putInt);
        hasher.putByte((byte) 17);
        return hasher.hash();
    }

    /* renamed from: createLongList */
    public HashCode m2662createLongList(final LongStream input) {
        Hasher hasher = this.hashFunction.newHasher();
        hasher.putByte((byte) 18);
        Objects.requireNonNull(hasher);
        input.forEach(this::putLong);
        hasher.putByte((byte) 19);
        return hasher.hash();
    }

    public HashCode remove(final HashCode input, final String key) {
        return input;
    }

    public RecordBuilder<HashCode> mapBuilder() {
        return new MapHashBuilder(this);
    }

    /* loaded from: client (1).jar:net/minecraft/util/HashOps$MapHashBuilder.class */
    private final class MapHashBuilder extends RecordBuilder.AbstractUniversalBuilder<HashCode, List<Pair<HashCode, HashCode>>> {
        static final /* synthetic */ boolean $assertionsDisabled;
        final /* synthetic */ HashOps this$0;

        static {
            $assertionsDisabled = !HashOps.class.desiredAssertionStatus();
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public MapHashBuilder(final HashOps this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* renamed from: initBuilder */
        public List<Pair<HashCode, HashCode>> m2682initBuilder() {
            return new ArrayList();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        public List<Pair<HashCode, HashCode>> append(final HashCode key, final HashCode value, final List<Pair<HashCode, HashCode>> builder) {
            builder.add(Pair.of(key, value));
            return builder;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        public DataResult<HashCode> build(final List<Pair<HashCode, HashCode>> builder, final HashCode prefix) {
            if ($assertionsDisabled || this.this$0.isEmpty(prefix)) {
                return DataResult.success(HashOps.hashMap(this.this$0.hashFunction.newHasher(), builder.stream()).hash());
            }
            throw new AssertionError();
        }
    }

    public ListBuilder<HashCode> listBuilder() {
        return new ListHashBuilder(this);
    }

    /* loaded from: client (1).jar:net/minecraft/util/HashOps$ListHashBuilder.class */
    private class ListHashBuilder extends AbstractListBuilder<HashCode, Hasher> {
        static final /* synthetic */ boolean $assertionsDisabled;
        final /* synthetic */ HashOps this$0;

        static {
            $assertionsDisabled = !HashOps.class.desiredAssertionStatus();
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ListHashBuilder(final HashOps this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // net.minecraft.util.AbstractListBuilder
        public Hasher initBuilder() {
            return this.this$0.hashFunction.newHasher().putByte((byte) 4);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.util.AbstractListBuilder
        public Hasher append(final Hasher hasher, final HashCode value) {
            return hasher.putBytes(value.asBytes());
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.util.AbstractListBuilder
        public DataResult<HashCode> build(final Hasher hasher, final HashCode prefix) {
            if ($assertionsDisabled || prefix.equals(this.this$0.empty)) {
                hasher.putByte((byte) 5);
                return DataResult.success(hasher.hash());
            }
            throw new AssertionError();
        }
    }

    public String toString() {
        return "Hash " + String.valueOf(this.hashFunction);
    }

    public <U> U convertTo(final DynamicOps<U> outOps, final HashCode input) {
        throw new UnsupportedOperationException("Can't convert from this type");
    }

    public Number getNumberValue(final HashCode input, final Number defaultValue) {
        return defaultValue;
    }

    public HashCode set(final HashCode input, final String key, final HashCode value) {
        return input;
    }

    public HashCode update(final HashCode input, final String key, final Function<HashCode, HashCode> function) {
        return input;
    }

    public HashCode updateGeneric(final HashCode input, final HashCode key, final Function<HashCode, HashCode> function) {
        return input;
    }

    private static <T> DataResult<T> unsupported() {
        return (DataResult<T>) UNSUPPORTED_OPERATION_ERROR;
    }

    public DataResult<HashCode> get(final HashCode input, final String key) {
        return unsupported();
    }

    public DataResult<HashCode> getGeneric(final HashCode input, final HashCode key) {
        return unsupported();
    }

    public DataResult<Number> getNumberValue(final HashCode input) {
        return unsupported();
    }

    public DataResult<Boolean> getBooleanValue(final HashCode input) {
        return unsupported();
    }

    public DataResult<String> getStringValue(final HashCode input) {
        return unsupported();
    }

    private boolean isEmpty(final HashCode value) {
        return value.equals(this.empty);
    }

    public DataResult<HashCode> mergeToList(final HashCode prefix, final HashCode value) {
        if (isEmpty(prefix)) {
            return DataResult.success(createList(Stream.of(value)));
        }
        return unsupported();
    }

    public DataResult<HashCode> mergeToList(final HashCode prefix, final List<HashCode> values) {
        if (isEmpty(prefix)) {
            return DataResult.success(createList(values.stream()));
        }
        return unsupported();
    }

    public DataResult<HashCode> mergeToMap(final HashCode prefix, final HashCode key, final HashCode value) {
        if (isEmpty(prefix)) {
            return DataResult.success(createMap(Map.of(key, value)));
        }
        return unsupported();
    }

    public DataResult<HashCode> mergeToMap(final HashCode prefix, final Map<HashCode, HashCode> values) {
        if (isEmpty(prefix)) {
            return DataResult.success(createMap(values));
        }
        return unsupported();
    }

    public DataResult<HashCode> mergeToMap(final HashCode prefix, final MapLike<HashCode> values) {
        if (isEmpty(prefix)) {
            return DataResult.success(createMap(values.entries()));
        }
        return unsupported();
    }

    public DataResult<Stream<Pair<HashCode, HashCode>>> getMapValues(final HashCode input) {
        return unsupported();
    }

    public DataResult<Consumer<BiConsumer<HashCode, HashCode>>> getMapEntries(final HashCode input) {
        return unsupported();
    }

    public DataResult<Stream<HashCode>> getStream(final HashCode input) {
        return unsupported();
    }

    public DataResult<Consumer<Consumer<HashCode>>> getList(final HashCode input) {
        return unsupported();
    }

    public DataResult<MapLike<HashCode>> getMap(final HashCode input) {
        return unsupported();
    }

    public DataResult<ByteBuffer> getByteBuffer(final HashCode input) {
        return unsupported();
    }

    public DataResult<IntStream> getIntStream(final HashCode input) {
        return unsupported();
    }

    public DataResult<LongStream> getLongStream(final HashCode input) {
        return unsupported();
    }
}
