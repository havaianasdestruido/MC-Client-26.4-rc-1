package net.minecraft.util;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.ListBuilder;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import net.minecraft.client.renderer.item.properties.select.LocalTime;

/* loaded from: client (1).jar:net/minecraft/util/NullOps.class */
public class NullOps implements DynamicOps<Unit> {
    public static final NullOps INSTANCE = new NullOps();
    private static final MapLike<Unit> EMPTY_MAP = new MapLike<Unit>() { // from class: net.minecraft.util.NullOps.1
        public Unit get(final Unit key) {
            return null;
        }

        /* renamed from: get */
        public Unit m2710get(final String key) {
            return null;
        }

        public Stream<Pair<Unit, Unit>> entries() {
            return Stream.empty();
        }
    };

    /* renamed from: createList  reason: collision with other method in class */
    public /* bridge */ /* synthetic */ Object m2695createList(final Stream input) {
        return createList((Stream<Unit>) input);
    }

    /* renamed from: createMap  reason: collision with other method in class */
    public /* bridge */ /* synthetic */ Object m2696createMap(final Map map) {
        return createMap((Map<Unit, Unit>) map);
    }

    /* renamed from: createMap  reason: collision with other method in class */
    public /* bridge */ /* synthetic */ Object m2697createMap(final Stream map) {
        return createMap((Stream<Pair<Unit, Unit>>) map);
    }

    public /* bridge */ /* synthetic */ DataResult mergeToMap(final Object input, final MapLike values) {
        return mergeToMap((Unit) input, (MapLike<Unit>) values);
    }

    public /* bridge */ /* synthetic */ DataResult mergeToMap(final Object input, final Map values) {
        return mergeToMap((Unit) input, (Map<Unit, Unit>) values);
    }

    public /* bridge */ /* synthetic */ DataResult mergeToList(final Object input, final List values) {
        return mergeToList((Unit) input, (List<Unit>) values);
    }

    public /* bridge */ /* synthetic */ Object convertTo(final DynamicOps outOps, final Object input) {
        return convertTo((DynamicOps<Object>) outOps, (Unit) input);
    }

    private NullOps() {
    }

    public <U> U convertTo(final DynamicOps<U> outOps, final Unit input) {
        return (U) outOps.empty();
    }

    /* renamed from: empty */
    public Unit m2709empty() {
        return Unit.INSTANCE;
    }

    /* renamed from: emptyMap */
    public Unit m2708emptyMap() {
        return Unit.INSTANCE;
    }

    /* renamed from: emptyList */
    public Unit m2707emptyList() {
        return Unit.INSTANCE;
    }

    /* renamed from: createNumeric */
    public Unit m2706createNumeric(final Number value) {
        return Unit.INSTANCE;
    }

    /* renamed from: createByte */
    public Unit m2705createByte(final byte value) {
        return Unit.INSTANCE;
    }

    /* renamed from: createShort */
    public Unit m2704createShort(final short value) {
        return Unit.INSTANCE;
    }

    /* renamed from: createInt */
    public Unit m2703createInt(final int value) {
        return Unit.INSTANCE;
    }

    /* renamed from: createLong */
    public Unit m2702createLong(final long value) {
        return Unit.INSTANCE;
    }

    /* renamed from: createFloat */
    public Unit m2701createFloat(final float value) {
        return Unit.INSTANCE;
    }

    /* renamed from: createDouble */
    public Unit m2700createDouble(final double value) {
        return Unit.INSTANCE;
    }

    /* renamed from: createBoolean */
    public Unit m2699createBoolean(final boolean value) {
        return Unit.INSTANCE;
    }

    /* renamed from: createString */
    public Unit m2698createString(final String value) {
        return Unit.INSTANCE;
    }

    public DataResult<Number> getNumberValue(final Unit input) {
        return DataResult.success(0);
    }

    public DataResult<Boolean> getBooleanValue(final Unit input) {
        return DataResult.success(false);
    }

    public DataResult<String> getStringValue(final Unit input) {
        return DataResult.success(LocalTime.ROOT_LOCALE);
    }

    public DataResult<Unit> mergeToList(final Unit input, final Unit value) {
        return DataResult.success(Unit.INSTANCE);
    }

    public DataResult<Unit> mergeToList(final Unit input, final List<Unit> values) {
        return DataResult.success(Unit.INSTANCE);
    }

    public DataResult<Unit> mergeToMap(final Unit input, final Unit key, final Unit value) {
        return DataResult.success(Unit.INSTANCE);
    }

    public DataResult<Unit> mergeToMap(final Unit input, final Map<Unit, Unit> values) {
        return DataResult.success(Unit.INSTANCE);
    }

    public DataResult<Unit> mergeToMap(final Unit input, final MapLike<Unit> values) {
        return DataResult.success(Unit.INSTANCE);
    }

    public DataResult<Stream<Pair<Unit, Unit>>> getMapValues(final Unit input) {
        return DataResult.success(Stream.empty());
    }

    public DataResult<Consumer<BiConsumer<Unit, Unit>>> getMapEntries(final Unit input) {
        return DataResult.success(consumer -> {
        });
    }

    public DataResult<MapLike<Unit>> getMap(final Unit input) {
        return DataResult.success(EMPTY_MAP);
    }

    public DataResult<Stream<Unit>> getStream(final Unit input) {
        return DataResult.success(Stream.empty());
    }

    public DataResult<Consumer<Consumer<Unit>>> getList(final Unit input) {
        return DataResult.success(consumer -> {
        });
    }

    public DataResult<ByteBuffer> getByteBuffer(final Unit input) {
        return DataResult.success(ByteBuffer.wrap(new byte[0]));
    }

    public DataResult<IntStream> getIntStream(final Unit input) {
        return DataResult.success(IntStream.empty());
    }

    public DataResult<LongStream> getLongStream(final Unit input) {
        return DataResult.success(LongStream.empty());
    }

    public Unit createMap(final Stream<Pair<Unit, Unit>> map) {
        return Unit.INSTANCE;
    }

    public Unit createMap(final Map<Unit, Unit> map) {
        return Unit.INSTANCE;
    }

    public Unit createList(final Stream<Unit> input) {
        return Unit.INSTANCE;
    }

    /* renamed from: createByteList */
    public Unit m2694createByteList(final ByteBuffer input) {
        return Unit.INSTANCE;
    }

    /* renamed from: createIntList */
    public Unit m2693createIntList(final IntStream input) {
        return Unit.INSTANCE;
    }

    /* renamed from: createLongList */
    public Unit m2692createLongList(final LongStream input) {
        return Unit.INSTANCE;
    }

    public Unit remove(final Unit input, final String key) {
        return input;
    }

    public RecordBuilder<Unit> mapBuilder() {
        return new NullMapBuilder(this);
    }

    public ListBuilder<Unit> listBuilder() {
        return new NullListBuilder(this);
    }

    public String toString() {
        return "Null";
    }

    /* loaded from: client (1).jar:net/minecraft/util/NullOps$NullMapBuilder.class */
    private static final class NullMapBuilder extends RecordBuilder.AbstractUniversalBuilder<Unit, Unit> {
        public NullMapBuilder(final DynamicOps<Unit> ops) {
            super(ops);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* renamed from: initBuilder */
        public Unit m2711initBuilder() {
            return Unit.INSTANCE;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        public Unit append(final Unit key, final Unit value, final Unit builder) {
            return builder;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        public DataResult<Unit> build(final Unit builder, final Unit prefix) {
            return DataResult.success(prefix);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/util/NullOps$NullListBuilder.class */
    private static final class NullListBuilder extends AbstractListBuilder<Unit, Unit> {
        public NullListBuilder(final DynamicOps<Unit> ops) {
            super(ops);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // net.minecraft.util.AbstractListBuilder
        public Unit initBuilder() {
            return Unit.INSTANCE;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.util.AbstractListBuilder
        public Unit append(final Unit builder, final Unit value) {
            return builder;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.util.AbstractListBuilder
        public DataResult<Unit> build(final Unit builder, final Unit prefix) {
            return DataResult.success(builder);
        }
    }
}
