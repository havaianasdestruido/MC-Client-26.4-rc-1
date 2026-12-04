package net.minecraft.util;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Keyable;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/* loaded from: client (1).jar:net/minecraft/util/StringRepresentable.class */
public interface StringRepresentable {
    public static final int PRE_BUILT_MAP_THRESHOLD = 16;

    String getSerializedName();

    /* loaded from: client (1).jar:net/minecraft/util/StringRepresentable$StringRepresentableCodec.class */
    public static class StringRepresentableCodec<S extends StringRepresentable> implements Codec<S> {
        private final Codec<S> codec;

        /* JADX WARN: Multi-variable type inference failed */
        public /* bridge */ /* synthetic */ DataResult encode(final Object input, final DynamicOps ops, final Object prefix) {
            return encode((StringRepresentableCodec<S>) ((StringRepresentable) input), (DynamicOps<DynamicOps>) ops, (DynamicOps) prefix);
        }

        public StringRepresentableCodec(final S[] valueArray, final Function<String, S> nameResolver, final ToIntFunction<S> idResolver) {
            this.codec = ExtraCodecs.orCompressed(Codec.stringResolver((v0) -> {
                return v0.getSerializedName();
            }, nameResolver), ExtraCodecs.idResolverCodec(idResolver, i -> {
                if (i < 0 || i >= valueArray.length) {
                    return null;
                }
                return valueArray[i];
            }, -1));
        }

        public <T> DataResult<Pair<S, T>> decode(final DynamicOps<T> ops, final T input) {
            return this.codec.decode(ops, input);
        }

        public <T> DataResult<T> encode(final S input, final DynamicOps<T> ops, final T prefix) {
            return this.codec.encode(input, ops, prefix);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/util/StringRepresentable$EnumCodec.class */
    public static class EnumCodec<E extends Enum<E> & StringRepresentable> extends StringRepresentableCodec<E> {
        private final Function<String, E> resolver;

        /* JADX WARN: Incorrect types in method signature: ([TE;Ljava/util/function/Function<Ljava/lang/String;TE;>;)V */
        /* JADX WARN: Multi-variable type inference failed */
        public EnumCodec(final Enum[] valueArray, final Function nameResolver) {
            super(valueArray, nameResolver, rec$ -> {
                return rec$.ordinal();
            });
            this.resolver = nameResolver;
        }

        /* JADX WARN: Incorrect return type in method signature: (Ljava/lang/String;)TE; */
        public Enum byName(final String name) {
            return (Enum) this.resolver.apply(name);
        }

        /* JADX WARN: Incorrect return type in method signature: (Ljava/lang/String;TE;)TE; */
        public Enum byName(final String name, final Enum _default) {
            return (Enum) Objects.requireNonNullElse(byName(name), _default);
        }

        /* JADX WARN: Incorrect return type in method signature: (Ljava/lang/String;Ljava/util/function/Supplier<+TE;>;)TE; */
        public Enum byName(final String name, final Supplier defaultSupplier) {
            return (Enum) Objects.requireNonNullElseGet(byName(name), defaultSupplier);
        }
    }

    static <E extends Enum<E> & StringRepresentable> EnumCodec<E> fromEnum(final Supplier<E[]> values) {
        return fromEnumWithMapping(values, s -> {
            return s;
        });
    }

    static <E extends Enum<E> & StringRepresentable> EnumCodec<E> fromEnumWithMapping(final Supplier<E[]> values, final Function<String, String> converter) {
        Enum[] enumArr = (Enum[]) values.get();
        Function<String, E> lookupFunction = createNameLookup(enumArr, e -> {
            return (String) converter.apply(((StringRepresentable) e).getSerializedName());
        });
        return new EnumCodec<>(enumArr, lookupFunction);
    }

    static <T extends StringRepresentable> Codec<T> fromValues(final Supplier<T[]> values) {
        T[] valueArray = values.get();
        Function<String, T> lookupFunction = createNameLookup(valueArray);
        ToIntFunction<T> indexLookup = Util.createIndexLookup(Arrays.asList(valueArray));
        return new StringRepresentableCodec(valueArray, lookupFunction, indexLookup);
    }

    static <T extends StringRepresentable> Function<String, T> createNameLookup(final T[] valueArray) {
        return createNameLookup(valueArray, (v0) -> {
            return v0.getSerializedName();
        });
    }

    static <T> Function<String, T> createNameLookup(final T[] valueArray, final Function<T, String> converter) {
        if (valueArray.length > 16) {
            Map<String, T> byName = (Map) Arrays.stream(valueArray).collect(Collectors.toMap(converter, d -> {
                return d;
            }));
            Objects.requireNonNull(byName);
            return (v1) -> {
                return r0.get(v1);
            };
        }
        return id -> {
            for (Object obj : valueArray) {
                if (((String) converter.apply(obj)).equals(id)) {
                    return obj;
                }
            }
            return null;
        };
    }

    static Keyable keys(final StringRepresentable[] values) {
        return new Keyable() { // from class: net.minecraft.util.StringRepresentable.1
            public <T> Stream<T> keys(final DynamicOps<T> ops) {
                Stream map = Arrays.stream(values).map((v0) -> {
                    return v0.getSerializedName();
                });
                Objects.requireNonNull(ops);
                return map.map(this::createString);
            }
        };
    }
}
