package net.minecraft.network.syncher;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/* loaded from: client (1).jar:net/minecraft/network/syncher/EntityDataSerializer.class */
public interface EntityDataSerializer<T> {
    StreamCodec<? super RegistryFriendlyByteBuf, T> codec();

    T copy(T value);

    default EntityDataAccessor<T> createAccessor(final int id) {
        return new EntityDataAccessor<>(id, this);
    }

    /* loaded from: client (1).jar:net/minecraft/network/syncher/EntityDataSerializer$ForValueType.class */
    public interface ForValueType<T> extends EntityDataSerializer<T> {
        @Override // net.minecraft.network.syncher.EntityDataSerializer
        default T copy(final T value) {
            return value;
        }
    }

    static <T> EntityDataSerializer<T> forValueType(final StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        return () -> {
            return codec;
        };
    }
}
