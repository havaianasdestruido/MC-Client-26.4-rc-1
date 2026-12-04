package net.minecraft.core.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Map;
import java.util.Objects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/core/component/DataComponentType.class */
public interface DataComponentType<T> {
    public static final Codec<DataComponentType<?>> CODEC = Codec.lazyInitialized(() -> {
        return BuiltInRegistries.DATA_COMPONENT_TYPE.byNameCodec();
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, DataComponentType<?>> STREAM_CODEC = StreamCodec.recursive(c -> {
        return ByteBufCodecs.registry(Registries.DATA_COMPONENT_TYPE);
    });
    public static final Codec<DataComponentType<?>> PERSISTENT_CODEC = CODEC.validate(type -> {
        return type.isTransient() ? DataResult.error(() -> {
            return "Encountered transient component " + String.valueOf(BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(type));
        }) : DataResult.success(type);
    });
    public static final Codec<Map<DataComponentType<?>, Object>> VALUE_MAP_CODEC = Codec.dispatchedMap(PERSISTENT_CODEC, (v0) -> {
        return v0.codecOrThrow();
    });

    Codec<T> codec();

    boolean ignoreSwapAnimation();

    StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec();

    static <T> Builder<T> builder() {
        return new Builder<>();
    }

    default Codec<T> codecOrThrow() {
        Codec<T> codec = codec();
        if (codec == null) {
            throw new IllegalStateException(String.valueOf(this) + " is not a persistent component");
        }
        return codec;
    }

    default boolean isTransient() {
        return codec() == null;
    }

    /* loaded from: client (1).jar:net/minecraft/core/component/DataComponentType$Builder.class */
    public static class Builder<T> {
        private Codec<T> codec;
        private StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;
        private boolean cacheEncoding;
        private boolean ignoreSwapAnimation;

        public Builder<T> persistent(final Codec<T> codec) {
            this.codec = codec;
            return this;
        }

        public Builder<T> networkSynchronized(final StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
            this.streamCodec = streamCodec;
            return this;
        }

        public Builder<T> cacheEncoding() {
            this.cacheEncoding = true;
            return this;
        }

        public DataComponentType<T> build() {
            StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec = (StreamCodec) Objects.requireNonNullElseGet(this.streamCodec, () -> {
                return ByteBufCodecs.fromCodecWithRegistries((Codec) Objects.requireNonNull(this.codec, "Missing Codec for component"));
            });
            Codec<T> cachingCodec = (!this.cacheEncoding || this.codec == null) ? this.codec : DataComponents.ENCODER_CACHE.wrap(this.codec);
            return new SimpleType(cachingCodec, streamCodec, this.ignoreSwapAnimation);
        }

        public Builder<T> ignoreSwapAnimation() {
            this.ignoreSwapAnimation = true;
            return this;
        }

        /* loaded from: client (1).jar:net/minecraft/core/component/DataComponentType$Builder$SimpleType.class */
        private static class SimpleType<T> implements DataComponentType<T> {
            private final Codec<T> codec;
            private final StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;
            private final boolean ignoreSwapAnimation;

            private SimpleType(final Codec<T> codec, final StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec, final boolean ignoreSwapAnimation) {
                this.codec = codec;
                this.streamCodec = streamCodec;
                this.ignoreSwapAnimation = ignoreSwapAnimation;
            }

            @Override // net.minecraft.core.component.DataComponentType
            public boolean ignoreSwapAnimation() {
                return this.ignoreSwapAnimation;
            }

            @Override // net.minecraft.core.component.DataComponentType
            public Codec<T> codec() {
                return this.codec;
            }

            @Override // net.minecraft.core.component.DataComponentType
            public StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
                return this.streamCodec;
            }

            public String toString() {
                return Util.getRegisteredName(BuiltInRegistries.DATA_COMPONENT_TYPE, this);
            }
        }
    }
}
