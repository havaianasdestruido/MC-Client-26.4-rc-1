package net.minecraft.core.component;

import com.google.common.collect.Iterators;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Spliterators;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/* loaded from: client (1).jar:net/minecraft/core/component/DataComponentMap.class */
public interface DataComponentMap extends Iterable<TypedDataComponent<?>>, DataComponentGetter {
    public static final DataComponentMap EMPTY = new DataComponentMap() { // from class: net.minecraft.core.component.DataComponentMap.1
        @Override // net.minecraft.core.component.DataComponentGetter
        public <T> T get(final DataComponentType<? extends T> type) {
            return null;
        }

        @Override // net.minecraft.core.component.DataComponentMap
        public Set<DataComponentType<?>> keySet() {
            return Set.of();
        }

        @Override // net.minecraft.core.component.DataComponentMap, java.lang.Iterable
        public Iterator<TypedDataComponent<?>> iterator() {
            return Collections.emptyIterator();
        }
    };
    public static final Codec<DataComponentMap> CODEC = makeCodecFromMap(DataComponentType.VALUE_MAP_CODEC);

    Set<DataComponentType<?>> keySet();

    static Codec<DataComponentMap> makeCodec(final Codec<DataComponentType<?>> componentTypeCodec) {
        return makeCodecFromMap(Codec.dispatchedMap(componentTypeCodec, (v0) -> {
            return v0.codecOrThrow();
        }));
    }

    static Codec<DataComponentMap> makeCodecFromMap(final Codec<Map<DataComponentType<?>, Object>> mapCodec) {
        return mapCodec.flatComapMap(Builder::buildFromMapTrusted, components -> {
            int size = components.size();
            if (size == 0) {
                return DataResult.success(Reference2ObjectMaps.emptyMap());
            }
            Reference2ObjectArrayMap reference2ObjectArrayMap = new Reference2ObjectArrayMap(size);
            for (TypedDataComponent<?> entry : components) {
                if (!entry.type().isTransient()) {
                    reference2ObjectArrayMap.put(entry.type(), entry.value());
                }
            }
            return DataResult.success(reference2ObjectArrayMap);
        });
    }

    static DataComponentMap composite(final DataComponentMap prototype, final DataComponentMap overrides) {
        return new DataComponentMap() { // from class: net.minecraft.core.component.DataComponentMap.2
            @Override // net.minecraft.core.component.DataComponentGetter
            public <T> T get(final DataComponentType<? extends T> type) {
                T value = (T) DataComponentMap.this.get(type);
                if (value != null) {
                    return value;
                }
                return (T) prototype.get(type);
            }

            @Override // net.minecraft.core.component.DataComponentMap
            public Set<DataComponentType<?>> keySet() {
                return Sets.union(prototype.keySet(), DataComponentMap.this.keySet());
            }
        };
    }

    static Builder builder() {
        return new Builder();
    }

    default boolean has(final DataComponentType<?> type) {
        return get(type) != null;
    }

    @Override // java.lang.Iterable
    default Iterator<TypedDataComponent<?>> iterator() {
        return Iterators.transform(keySet().iterator(), type -> {
            return (TypedDataComponent) Objects.requireNonNull(getTyped(type));
        });
    }

    default Stream<TypedDataComponent<?>> stream() {
        return StreamSupport.stream(Spliterators.spliterator(iterator(), size(), 1345), false);
    }

    default int size() {
        return keySet().size();
    }

    default boolean isEmpty() {
        return size() == 0;
    }

    default DataComponentMap filter(final Predicate<DataComponentType<?>> predicate) {
        return new DataComponentMap(this) { // from class: net.minecraft.core.component.DataComponentMap.3
            final /* synthetic */ DataComponentMap this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.core.component.DataComponentGetter
            public <T> T get(final DataComponentType<? extends T> type) {
                if (predicate.test(type)) {
                    return (T) this.this$0.get(type);
                }
                return null;
            }

            @Override // net.minecraft.core.component.DataComponentMap
            public Set<DataComponentType<?>> keySet() {
                Set<DataComponentType<?>> keySet = this.this$0.keySet();
                Predicate predicate2 = predicate;
                Objects.requireNonNull(predicate2);
                return Sets.filter(keySet, (v1) -> {
                    return r1.test(v1);
                });
            }
        };
    }

    /* loaded from: client (1).jar:net/minecraft/core/component/DataComponentMap$Builder.class */
    public static class Builder {
        private final Reference2ObjectMap<DataComponentType<?>, Object> map = new Reference2ObjectArrayMap();
        private Consumer<DataComponentMap> validator = components -> {
        };

        private Builder() {
        }

        public <T> Builder set(final DataComponentType<T> type, final T value) {
            setUnchecked(type, value);
            return this;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public <T> void setUnchecked(final DataComponentType<T> type, final Object value) {
            if (value != null) {
                this.map.put(type, value);
            } else {
                this.map.remove(type);
            }
        }

        public Builder addAll(final DataComponentMap map) {
            for (TypedDataComponent<?> entry : map) {
                this.map.put(entry.type(), entry.value());
            }
            return this;
        }

        public Builder addValidator(final Consumer<DataComponentMap> newValidator) {
            this.validator = this.validator.andThen(newValidator);
            return this;
        }

        public DataComponentMap build() {
            DataComponentMap result = buildFromMapTrusted(this.map);
            this.validator.accept(result);
            return result;
        }

        private static DataComponentMap buildFromMapTrusted(final Map<DataComponentType<?>, Object> map) {
            if (map.isEmpty()) {
                return DataComponentMap.EMPTY;
            }
            if (map.size() < 8) {
                return new SimpleMap(new Reference2ObjectArrayMap(map));
            }
            return new SimpleMap(new Reference2ObjectOpenHashMap(map));
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:net/minecraft/core/component/DataComponentMap$Builder$SimpleMap.class */
        public static final class SimpleMap extends Record implements DataComponentMap {
            private final Reference2ObjectMap<DataComponentType<?>, Object> map;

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
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.core.component.DataComponentMap.Builder.SimpleMap.hashCode():int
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
                */
            public final int hashCode() {
                /*
                    r2 = this;
                    r0 = r2
                    // decode failed: Can't encode constant CLASS as encoded value
                    r1 = -1
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.core.component.DataComponentMap.Builder.SimpleMap.hashCode():int");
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
            /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.core.component.DataComponentMap.Builder.SimpleMap.equals(java.lang.Object):boolean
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
                */
            public final boolean equals(java.lang.Object r4) {
                /*
                    r3 = this;
                    r0 = r3
                    r1 = r4
                    // decode failed: Can't encode constant CLASS as encoded value
                    r2 = -1
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.core.component.DataComponentMap.Builder.SimpleMap.equals(java.lang.Object):boolean");
            }

            private SimpleMap(Reference2ObjectMap<DataComponentType<?>, Object> map) {
                this.map = map;
            }

            public Reference2ObjectMap<DataComponentType<?>, Object> map() {
                return this.map;
            }

            @Override // net.minecraft.core.component.DataComponentGetter
            public <T> T get(final DataComponentType<? extends T> type) {
                return (T) this.map.get(type);
            }

            @Override // net.minecraft.core.component.DataComponentMap
            public boolean has(final DataComponentType<?> type) {
                return this.map.containsKey(type);
            }

            @Override // net.minecraft.core.component.DataComponentMap
            public Set<DataComponentType<?>> keySet() {
                return this.map.keySet();
            }

            @Override // net.minecraft.core.component.DataComponentMap, java.lang.Iterable
            public Iterator<TypedDataComponent<?>> iterator() {
                return Iterators.transform(Reference2ObjectMaps.fastIterator(this.map), (v0) -> {
                    return TypedDataComponent.fromEntryUnchecked(v0);
                });
            }

            @Override // net.minecraft.core.component.DataComponentMap
            public int size() {
                return this.map.size();
            }

            public String toString() {
                return this.map.toString();
            }
        }
    }
}
