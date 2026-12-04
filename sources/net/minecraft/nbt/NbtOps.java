package net.minecraft.nbt;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

/* loaded from: client (1).jar:net/minecraft/nbt/NbtOps.class */
public class NbtOps implements DynamicOps<Tag> {
    public static final NbtOps INSTANCE = new NbtOps();

    /*  JADX ERROR: Method load error
        jadx.core.utils.exceptions.DecodeException: Load method exception: ArrayIndexOutOfBoundsException: Index 226 out of bounds for length 202 in method: net.minecraft.nbt.NbtOps.convertTo(com.mojang.serialization.DynamicOps<U>, net.minecraft.nbt.Tag):U, file: client (1).jar:net/minecraft/nbt/NbtOps.class
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:158)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        Caused by: java.lang.ArrayIndexOutOfBoundsException: Index 226 out of bounds for length 202
        	at jadx.plugins.input.java.data.code.JavaInsnsRegister.get(JavaInsnsRegister.java:385)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:69)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	... 5 more
        */
    public <U> U convertTo(com.mojang.serialization.DynamicOps<U> r1, net.minecraft.nbt.Tag r2) {
        /*
        // Can't load method instructions: Load method exception: ArrayIndexOutOfBoundsException: null in method: net.minecraft.nbt.NbtOps.convertTo(com.mojang.serialization.DynamicOps<U>, net.minecraft.nbt.Tag):U, file: client (1).jar:net/minecraft/nbt/NbtOps.class
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.nbt.NbtOps.convertTo(com.mojang.serialization.DynamicOps, net.minecraft.nbt.Tag):java.lang.Object");
    }

    /*  JADX ERROR: Dependency scan failed at insn: 0x003D: INVOKE_CUSTOM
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
    /*  JADX ERROR: Failed to decode insn: 0x003D: INVOKE_CUSTOM, method: net.minecraft.nbt.NbtOps.createCollector(net.minecraft.nbt.Tag):java.util.Optional<net.minecraft.nbt.NbtOps$ListCollector>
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
    private static java.util.Optional<net.minecraft.nbt.NbtOps.ListCollector> createCollector(net.minecraft.nbt.Tag r5) {
        /*
            r0 = r5
            boolean r0 = r0 instanceof net.minecraft.nbt.EndTag
            if (r0 == 0) goto L12
            net.minecraft.nbt.NbtOps$GenericListCollector r0 = new net.minecraft.nbt.NbtOps$GenericListCollector
            r1 = r0
            r1.<init>()
            java.util.Optional r0 = java.util.Optional.of(r0)
            return r0
            r0 = r5
            boolean r0 = r0 instanceof net.minecraft.nbt.CollectionTag
            if (r0 == 0) goto Lc5
            r0 = r5
            net.minecraft.nbt.CollectionTag r0 = (net.minecraft.nbt.CollectionTag) r0
            r6 = r0
            r0 = r6
            boolean r0 = r0.isEmpty()
            if (r0 == 0) goto L32
            net.minecraft.nbt.NbtOps$GenericListCollector r0 = new net.minecraft.nbt.NbtOps$GenericListCollector
            r1 = r0
            r1.<init>()
            java.util.Optional r0 = java.util.Optional.of(r0)
            return r0
            r0 = r6
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r7 = r0
            r0 = 0
            r8 = r0
            r0 = r7
            r1 = r8
            // decode failed: Can't encode constant CLASS as encoded value
            r2 = r5
            r3 = 0
            r4 = r7
            r7 = r4
            r1[r2] = r3
            long r-1 = r-1 / r0
            java.lang.MatchException r0 = new java.lang.MatchException
            r1 = r0
            r2 = 0
            r3 = 0
            r1.<init>(r2, r3)
            throw r0
            r0 = r7
            net.minecraft.nbt.ListTag r0 = (net.minecraft.nbt.ListTag) r0
            r9 = r0
            net.minecraft.nbt.NbtOps$GenericListCollector r0 = new net.minecraft.nbt.NbtOps$GenericListCollector
            r1 = r0
            r2 = r9
            r1.<init>(r2)
            java.util.Optional r0 = java.util.Optional.of(r0)
            goto Lc0
            r1 = r7
            net.minecraft.nbt.ByteArrayTag r1 = (net.minecraft.nbt.ByteArrayTag) r1
            r10 = r1
            net.minecraft.nbt.NbtOps$ByteListCollector r1 = new net.minecraft.nbt.NbtOps$ByteListCollector
            r2 = r1
            r3 = r10
            byte[] r3 = r3.getAsByteArray()
            r2.<init>(r3)
            java.util.Optional r1 = java.util.Optional.of(r1)
            goto Lc0
            r2 = r7
            net.minecraft.nbt.IntArrayTag r2 = (net.minecraft.nbt.IntArrayTag) r2
            r11 = r2
            net.minecraft.nbt.NbtOps$IntListCollector r2 = new net.minecraft.nbt.NbtOps$IntListCollector
            r3 = r2
            r4 = r11
            int[] r4 = r4.getAsIntArray()
            r3.<init>(r4)
            java.util.Optional r2 = java.util.Optional.of(r2)
            goto Lc0
            r3 = r7
            net.minecraft.nbt.LongArrayTag r3 = (net.minecraft.nbt.LongArrayTag) r3
            r12 = r3
            net.minecraft.nbt.NbtOps$LongListCollector r3 = new net.minecraft.nbt.NbtOps$LongListCollector
            r4 = r3
            r5 = r12
            long[] r5 = r5.getAsLongArray()
            r4.<init>(r5)
            java.util.Optional r3 = java.util.Optional.of(r3)
            return r0
            java.util.Optional r0 = java.util.Optional.empty()
            return r0
            r0 = 0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.nbt.NbtOps.createCollector(net.minecraft.nbt.Tag):java.util.Optional");
    }

    /* renamed from: createList  reason: collision with other method in class */
    public /* bridge */ /* synthetic */ Object m1785createList(final Stream input) {
        return createList((Stream<Tag>) input);
    }

    /* renamed from: createMap  reason: collision with other method in class */
    public /* bridge */ /* synthetic */ Object m1786createMap(final Stream map) {
        return createMap((Stream<Pair<Tag, Tag>>) map);
    }

    public /* bridge */ /* synthetic */ DataResult mergeToMap(final Object map, final MapLike values) {
        return mergeToMap((Tag) map, (MapLike<Tag>) values);
    }

    public /* bridge */ /* synthetic */ DataResult mergeToMap(final Object map, final Map values) {
        return mergeToMap((Tag) map, (Map<Tag, Tag>) values);
    }

    public /* bridge */ /* synthetic */ DataResult mergeToList(final Object list, final List values) {
        return mergeToList((Tag) list, (List<Tag>) values);
    }

    public /* bridge */ /* synthetic */ Object convertTo(final DynamicOps outOps, final Object input) {
        return convertTo((DynamicOps<Object>) outOps, (Tag) input);
    }

    private NbtOps() {
    }

    /* renamed from: empty */
    public Tag m1798empty() {
        return EndTag.INSTANCE;
    }

    /* renamed from: emptyList */
    public Tag m1796emptyList() {
        return new ListTag();
    }

    /* renamed from: emptyMap */
    public Tag m1797emptyMap() {
        return new CompoundTag();
    }

    public DataResult<Number> getNumberValue(final Tag input) {
        return (DataResult) input.asNumber().map((v0) -> {
            return DataResult.success(v0);
        }).orElseGet(() -> {
            return DataResult.error(() -> {
                return "Not a number";
            });
        });
    }

    /* renamed from: createNumeric */
    public Tag m1795createNumeric(final Number i) {
        return DoubleTag.valueOf(i.doubleValue());
    }

    /* renamed from: createByte */
    public Tag m1794createByte(final byte value) {
        return ByteTag.valueOf(value);
    }

    /* renamed from: createShort */
    public Tag m1793createShort(final short value) {
        return ShortTag.valueOf(value);
    }

    /* renamed from: createInt */
    public Tag m1792createInt(final int value) {
        return IntTag.valueOf(value);
    }

    /* renamed from: createLong */
    public Tag m1791createLong(final long value) {
        return LongTag.valueOf(value);
    }

    /* renamed from: createFloat */
    public Tag m1790createFloat(final float value) {
        return FloatTag.valueOf(value);
    }

    /* renamed from: createDouble */
    public Tag m1789createDouble(final double value) {
        return DoubleTag.valueOf(value);
    }

    public DataResult<Boolean> getBooleanValue(final Tag input) {
        return getNumberValue(input).map(value -> {
            return Boolean.valueOf(value.doubleValue() != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        });
    }

    /* renamed from: createBoolean */
    public Tag m1788createBoolean(final boolean value) {
        return ByteTag.valueOf(value);
    }

    public DataResult<String> getStringValue(final Tag input) {
        if (input instanceof StringTag) {
            try {
                String value = ((StringTag) input).value();
                return DataResult.success(value);
            } catch (Throwable th) {
                throw new MatchException(th.toString(), th);
            }
        }
        return DataResult.error(() -> {
            return "Not a string";
        });
    }

    /* renamed from: createString */
    public Tag m1787createString(final String value) {
        return StringTag.valueOf(value);
    }

    public DataResult<Tag> mergeToList(final Tag list, final Tag value) {
        return (DataResult) createCollector(list).map(collector -> {
            return DataResult.success(collector.accept(value).result());
        }).orElseGet(() -> {
            return DataResult.error(() -> {
                return "mergeToList called with not a list: " + String.valueOf(list);
            }, list);
        });
    }

    public DataResult<Tag> mergeToList(final Tag list, final List<Tag> values) {
        return (DataResult) createCollector(list).map(collector -> {
            return DataResult.success(collector.acceptAll(values).result());
        }).orElseGet(() -> {
            return DataResult.error(() -> {
                return "mergeToList called with not a list: " + String.valueOf(list);
            }, list);
        });
    }

    public DataResult<Tag> mergeToMap(final Tag map, final Tag key, final Tag value) {
        CompoundTag compoundTag;
        if (!(map instanceof CompoundTag) && !(map instanceof EndTag)) {
            return DataResult.error(() -> {
                return "mergeToMap called with not a map: " + String.valueOf(map);
            }, map);
        }
        if (!(key instanceof StringTag)) {
            return DataResult.error(() -> {
                return "key is not a string: " + String.valueOf(key);
            }, map);
        }
        try {
            String stringKey = ((StringTag) key).value();
            if (map instanceof CompoundTag) {
                CompoundTag tag = (CompoundTag) map;
                compoundTag = tag.shallowCopy();
            } else {
                compoundTag = new CompoundTag();
            }
            CompoundTag output = compoundTag;
            output.put(stringKey, value);
            return DataResult.success(output);
        } catch (Throwable th) {
            throw new MatchException(th.toString(), th);
        }
    }

    public DataResult<Tag> mergeToMap(final Tag map, final MapLike<Tag> values) {
        CompoundTag compoundTag;
        if (!(map instanceof CompoundTag) && !(map instanceof EndTag)) {
            return DataResult.error(() -> {
                return "mergeToMap called with not a map: " + String.valueOf(map);
            }, map);
        }
        Iterator<Pair<Tag, Tag>> valuesIterator = values.entries().iterator();
        if (!valuesIterator.hasNext()) {
            if (map == m1798empty()) {
                return DataResult.success(m1797emptyMap());
            }
            return DataResult.success(map);
        }
        if (map instanceof CompoundTag) {
            CompoundTag tag = (CompoundTag) map;
            compoundTag = tag.shallowCopy();
        } else {
            compoundTag = new CompoundTag();
        }
        CompoundTag output = compoundTag;
        List<Tag> missed = new ArrayList<>();
        valuesIterator.forEachRemaining(entry -> {
            Tag key = (Tag) entry.getFirst();
            if (!(key instanceof StringTag)) {
                missed.add(key);
                return;
            }
            StringTag $b$0 = (StringTag) key;
            try {
                String patt1$temp = $b$0.value();
                output.put(patt1$temp, (Tag) entry.getSecond());
            } catch (Throwable th) {
                throw new MatchException(th.toString(), th);
            }
        });
        if (!missed.isEmpty()) {
            return DataResult.error(() -> {
                return "some keys are not strings: " + String.valueOf(missed);
            }, output);
        }
        return DataResult.success(output);
    }

    public DataResult<Tag> mergeToMap(final Tag map, final Map<Tag, Tag> values) {
        CompoundTag compoundTag;
        if (!(map instanceof CompoundTag) && !(map instanceof EndTag)) {
            return DataResult.error(() -> {
                return "mergeToMap called with not a map: " + String.valueOf(map);
            }, map);
        }
        if (values.isEmpty()) {
            if (map == m1798empty()) {
                return DataResult.success(m1797emptyMap());
            }
            return DataResult.success(map);
        }
        if (map instanceof CompoundTag) {
            CompoundTag tag = (CompoundTag) map;
            compoundTag = tag.shallowCopy();
        } else {
            compoundTag = new CompoundTag();
        }
        CompoundTag output = compoundTag;
        List<Tag> missed = new ArrayList<>();
        for (Map.Entry<Tag, Tag> entry : values.entrySet()) {
            Tag key = entry.getKey();
            if (key instanceof StringTag) {
                try {
                    String stringKey = ((StringTag) key).value();
                    output.put(stringKey, entry.getValue());
                } catch (Throwable th) {
                    throw new MatchException(th.toString(), th);
                }
            } else {
                missed.add(key);
            }
        }
        if (!missed.isEmpty()) {
            return DataResult.error(() -> {
                return "some keys are not strings: " + String.valueOf(missed);
            }, output);
        }
        return DataResult.success(output);
    }

    public DataResult<Stream<Pair<Tag, Tag>>> getMapValues(final Tag input) {
        if (input instanceof CompoundTag) {
            CompoundTag tag = (CompoundTag) input;
            return DataResult.success(tag.entrySet().stream().map(entry -> {
                return Pair.of(m1787createString((String) entry.getKey()), (Tag) entry.getValue());
            }));
        }
        return DataResult.error(() -> {
            return "Not a map: " + String.valueOf(input);
        });
    }

    public DataResult<Consumer<BiConsumer<Tag, Tag>>> getMapEntries(final Tag input) {
        if (input instanceof CompoundTag) {
            CompoundTag tag = (CompoundTag) input;
            return DataResult.success(c -> {
                for (Map.Entry<String, Tag> entry : tag.entrySet()) {
                    c.accept(m1787createString(entry.getKey()), entry.getValue());
                }
            });
        }
        return DataResult.error(() -> {
            return "Not a map: " + String.valueOf(input);
        });
    }

    public DataResult<MapLike<Tag>> getMap(final Tag input) {
        if (input instanceof CompoundTag) {
            final CompoundTag tag = (CompoundTag) input;
            return DataResult.success(new MapLike<Tag>(this) { // from class: net.minecraft.nbt.NbtOps.1
                final /* synthetic */ NbtOps this$0;

                {
                    Objects.requireNonNull(this);
                    this.this$0 = this;
                }

                public Tag get(final Tag key) {
                    if (key instanceof StringTag) {
                        try {
                            String stringKey = ((StringTag) key).value();
                            return tag.get(stringKey);
                        } catch (Throwable th) {
                            throw new MatchException(th.toString(), th);
                        }
                    }
                    throw new UnsupportedOperationException("Cannot get map entry with non-string key: " + String.valueOf(key));
                }

                /* renamed from: get */
                public Tag m1799get(final String key) {
                    return tag.get(key);
                }

                public Stream<Pair<Tag, Tag>> entries() {
                    return tag.entrySet().stream().map(entry -> {
                        return Pair.of(this.this$0.m1787createString((String) entry.getKey()), (Tag) entry.getValue());
                    });
                }

                public String toString() {
                    return "MapLike[" + String.valueOf(tag) + "]";
                }
            });
        }
        return DataResult.error(() -> {
            return "Not a map: " + String.valueOf(input);
        });
    }

    public Tag createMap(final Stream<Pair<Tag, Tag>> map) {
        CompoundTag tag = new CompoundTag();
        map.forEach(entry -> {
            Tag key = (Tag) entry.getFirst();
            Tag value = (Tag) entry.getSecond();
            if (key instanceof StringTag) {
                StringTag $b$0 = (StringTag) key;
                try {
                    String patt1$temp = $b$0.value();
                    tag.put(patt1$temp, value);
                    return;
                } catch (Throwable th) {
                    throw new MatchException(th.toString(), th);
                }
            }
            throw new UnsupportedOperationException("Cannot create map with non-string key: " + String.valueOf(key));
        });
        return tag;
    }

    public DataResult<Stream<Tag>> getStream(final Tag input) {
        if (input instanceof CollectionTag) {
            CollectionTag collection = (CollectionTag) input;
            return DataResult.success(collection.stream());
        }
        return DataResult.error(() -> {
            return "Not a list";
        });
    }

    public DataResult<Consumer<Consumer<Tag>>> getList(final Tag input) {
        if (input instanceof CollectionTag) {
            CollectionTag collection = (CollectionTag) input;
            Objects.requireNonNull(collection);
            return DataResult.success(this::forEach);
        }
        return DataResult.error(() -> {
            return "Not a list: " + String.valueOf(input);
        });
    }

    public DataResult<ByteBuffer> getByteBuffer(final Tag input) {
        if (input instanceof ByteArrayTag) {
            ByteArrayTag array = (ByteArrayTag) input;
            return DataResult.success(ByteBuffer.wrap(array.getAsByteArray()));
        }
        return super.getByteBuffer(input);
    }

    /* renamed from: createByteList */
    public Tag m1784createByteList(final ByteBuffer input) {
        ByteBuffer wholeBuffer = input.duplicate().clear();
        byte[] bytes = new byte[input.capacity()];
        wholeBuffer.get(0, bytes, 0, bytes.length);
        return new ByteArrayTag(bytes);
    }

    public DataResult<IntStream> getIntStream(final Tag input) {
        if (input instanceof IntArrayTag) {
            IntArrayTag array = (IntArrayTag) input;
            return DataResult.success(Arrays.stream(array.getAsIntArray()));
        }
        return super.getIntStream(input);
    }

    /* renamed from: createIntList */
    public Tag m1783createIntList(final IntStream input) {
        return new IntArrayTag(input.toArray());
    }

    public DataResult<LongStream> getLongStream(final Tag input) {
        if (input instanceof LongArrayTag) {
            LongArrayTag array = (LongArrayTag) input;
            return DataResult.success(Arrays.stream(array.getAsLongArray()));
        }
        return super.getLongStream(input);
    }

    /* renamed from: createLongList */
    public Tag m1782createLongList(final LongStream input) {
        return new LongArrayTag(input.toArray());
    }

    public Tag createList(final Stream<Tag> input) {
        return new ListTag((List) input.collect(Collectors.toCollection(ArrayList::new)));
    }

    public Tag remove(final Tag input, final String key) {
        if (input instanceof CompoundTag) {
            CompoundTag tag = (CompoundTag) input;
            CompoundTag result = tag.shallowCopy();
            result.remove(key);
            return result;
        }
        return input;
    }

    public String toString() {
        return "NBT";
    }

    public RecordBuilder<Tag> mapBuilder() {
        return new NbtRecordBuilder(this);
    }

    /* loaded from: client (1).jar:net/minecraft/nbt/NbtOps$NbtRecordBuilder.class */
    private class NbtRecordBuilder extends RecordBuilder.AbstractStringBuilder<Tag, CompoundTag> {
        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        protected NbtRecordBuilder(final NbtOps this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* renamed from: initBuilder */
        public CompoundTag m1800initBuilder() {
            return new CompoundTag();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        public CompoundTag append(final String key, final Tag value, final CompoundTag builder) {
            builder.put(key, value);
            return builder;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        public DataResult<Tag> build(final CompoundTag builder, final Tag prefix) {
            if (prefix == null || prefix == EndTag.INSTANCE) {
                return DataResult.success(builder);
            }
            if (prefix instanceof CompoundTag) {
                CompoundTag compound = (CompoundTag) prefix;
                CompoundTag result = compound.shallowCopy();
                for (Map.Entry<String, Tag> entry : builder.entrySet()) {
                    result.put(entry.getKey(), entry.getValue());
                }
                return DataResult.success(result);
            }
            return DataResult.error(() -> {
                return "mergeToMap called with not a map: " + String.valueOf(prefix);
            }, prefix);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/nbt/NbtOps$ListCollector.class */
    public interface ListCollector {
        ListCollector accept(Tag t);

        Tag result();

        default ListCollector acceptAll(final Iterable<Tag> tags) {
            ListCollector collector = this;
            for (Tag tag : tags) {
                collector = collector.accept(tag);
            }
            return collector;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/nbt/NbtOps$GenericListCollector.class */
    public static class GenericListCollector implements ListCollector {
        private final ListTag result = new ListTag();

        private GenericListCollector() {
        }

        private GenericListCollector(final ListTag initial) {
            this.result.addAll(initial);
        }

        public GenericListCollector(final IntArrayList initials) {
            initials.forEach(v -> {
                this.result.add(IntTag.valueOf(v));
            });
        }

        public GenericListCollector(final ByteArrayList initials) {
            initials.forEach(v -> {
                this.result.add(ByteTag.valueOf(v));
            });
        }

        public GenericListCollector(final LongArrayList initials) {
            initials.forEach(v -> {
                this.result.add(LongTag.valueOf(v));
            });
        }

        @Override // net.minecraft.nbt.NbtOps.ListCollector
        public ListCollector accept(final Tag tag) {
            this.result.add(tag);
            return this;
        }

        @Override // net.minecraft.nbt.NbtOps.ListCollector
        public Tag result() {
            return this.result;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/nbt/NbtOps$IntListCollector.class */
    public static class IntListCollector implements ListCollector {
        private final IntArrayList values = new IntArrayList();

        public IntListCollector(final int[] initialValues) {
            this.values.addElements(0, initialValues);
        }

        @Override // net.minecraft.nbt.NbtOps.ListCollector
        public ListCollector accept(final Tag tag) {
            if (tag instanceof IntTag) {
                IntTag intTag = (IntTag) tag;
                this.values.add(intTag.intValue());
                return this;
            }
            return new GenericListCollector(this.values).accept(tag);
        }

        @Override // net.minecraft.nbt.NbtOps.ListCollector
        public Tag result() {
            return new IntArrayTag(this.values.toIntArray());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/nbt/NbtOps$ByteListCollector.class */
    public static class ByteListCollector implements ListCollector {
        private final ByteArrayList values = new ByteArrayList();

        public ByteListCollector(final byte[] initialValues) {
            this.values.addElements(0, initialValues);
        }

        @Override // net.minecraft.nbt.NbtOps.ListCollector
        public ListCollector accept(final Tag tag) {
            if (tag instanceof ByteTag) {
                ByteTag byteTag = (ByteTag) tag;
                this.values.add(byteTag.byteValue());
                return this;
            }
            return new GenericListCollector(this.values).accept(tag);
        }

        @Override // net.minecraft.nbt.NbtOps.ListCollector
        public Tag result() {
            return new ByteArrayTag(this.values.toByteArray());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/nbt/NbtOps$LongListCollector.class */
    public static class LongListCollector implements ListCollector {
        private final LongArrayList values = new LongArrayList();

        public LongListCollector(final long[] initialValues) {
            this.values.addElements(0, initialValues);
        }

        @Override // net.minecraft.nbt.NbtOps.ListCollector
        public ListCollector accept(final Tag tag) {
            if (tag instanceof LongTag) {
                LongTag longTag = (LongTag) tag;
                this.values.add(longTag.longValue());
                return this;
            }
            return new GenericListCollector(this.values).accept(tag);
        }

        @Override // net.minecraft.nbt.NbtOps.ListCollector
        public Tag result() {
            return new LongArrayTag(this.values.toLongArray());
        }
    }
}
