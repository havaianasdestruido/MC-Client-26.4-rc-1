package net.minecraft.core.component;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/* loaded from: client (1).jar:net/minecraft/core/component/DataComponentExactPredicate.class */
public final class DataComponentExactPredicate implements Predicate<DataComponentGetter> {
    public static final Codec<DataComponentExactPredicate> CODEC = DataComponentType.VALUE_MAP_CODEC.xmap(map -> {
        return new DataComponentExactPredicate((List) map.entrySet().stream().map(TypedDataComponent::fromEntryUnchecked).collect(Collectors.toList()));
    }, predicate -> {
        return (Map) predicate.expectedComponents.stream().filter(e -> {
            return !e.type().isTransient();
        }).collect(Collectors.toMap((v0) -> {
            return v0.type();
        }, (v0) -> {
            return v0.value();
        }));
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, DataComponentExactPredicate> STREAM_CODEC = TypedDataComponent.STREAM_CODEC.apply(ByteBufCodecs.list()).map(DataComponentExactPredicate::new, predicate -> {
        return predicate.expectedComponents;
    });
    public static final DataComponentExactPredicate EMPTY = new DataComponentExactPredicate(List.of());
    private final List<TypedDataComponent<?>> expectedComponents;

    private DataComponentExactPredicate(final List<TypedDataComponent<?>> expectedComponents) {
        this.expectedComponents = expectedComponents;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static <T> DataComponentExactPredicate expect(final DataComponentType<T> type, final T value) {
        return new DataComponentExactPredicate(List.of(new TypedDataComponent(type, value)));
    }

    public static DataComponentExactPredicate allOf(final DataComponentMap components) {
        return new DataComponentExactPredicate(ImmutableList.copyOf(components));
    }

    public static DataComponentExactPredicate someOf(final DataComponentMap components, final DataComponentType<?>... types) {
        Builder result = new Builder();
        for (DataComponentType<?> type : types) {
            TypedDataComponent<?> value = components.getTyped(type);
            if (value != null) {
                result.expect(value);
            }
        }
        return result.build();
    }

    public boolean isEmpty() {
        return this.expectedComponents.isEmpty();
    }

    public boolean equals(final Object obj) {
        if (obj instanceof DataComponentExactPredicate) {
            DataComponentExactPredicate predicate = (DataComponentExactPredicate) obj;
            if (this.expectedComponents.equals(predicate.expectedComponents)) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        return this.expectedComponents.hashCode();
    }

    public String toString() {
        return this.expectedComponents.toString();
    }

    @Override // java.util.function.Predicate
    public boolean test(final DataComponentGetter actualComponents) {
        for (TypedDataComponent<?> expected : this.expectedComponents) {
            Object actual = actualComponents.get(expected.type());
            if (!Objects.equals(expected.value(), actual)) {
                return false;
            }
        }
        return true;
    }

    public boolean alwaysMatches() {
        return this.expectedComponents.isEmpty();
    }

    public DataComponentPatch asPatch() {
        return DataComponentPatch.builder().set(this.expectedComponents).build();
    }

    /* loaded from: client (1).jar:net/minecraft/core/component/DataComponentExactPredicate$Builder.class */
    public static class Builder {
        private final List<TypedDataComponent<?>> expectedComponents = new ArrayList();

        private Builder() {
        }

        public <T> Builder expect(final TypedDataComponent<T> value) {
            return expect(value.type(), value.value());
        }

        public <T> Builder expect(final DataComponentType<? super T> type, final T value) {
            for (TypedDataComponent<?> component : this.expectedComponents) {
                if (component.type() == type) {
                    throw new IllegalArgumentException("Predicate already has component of type: '" + String.valueOf(type) + "'");
                }
            }
            this.expectedComponents.add(new TypedDataComponent<>(type, value));
            return this;
        }

        public DataComponentExactPredicate build() {
            return new DataComponentExactPredicate(List.copyOf(this.expectedComponents));
        }
    }
}
