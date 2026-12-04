package net.minecraft.core.registries.codec;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;

/* loaded from: client (1).jar:net/minecraft/core/registries/codec/RegistryFileCodec.class */
public final class RegistryFileCodec<E> implements Codec<Holder<E>> {
    private final ResourceKey<? extends Registry<E>> registryKey;
    private final Codec<E> elementCodec;
    private final boolean allowInline;

    public /* bridge */ /* synthetic */ DataResult encode(final Object input, final DynamicOps ops, final Object prefix) {
        return encode((Holder) ((Holder) input), (DynamicOps<DynamicOps>) ops, (DynamicOps) prefix);
    }

    public static <E> Codec<Holder<E>> create(final ResourceKey<? extends Registry<E>> registryKey, final Codec<E> elementCodec, final boolean allowInline) {
        return new RegistryFileCodec(registryKey, elementCodec, allowInline);
    }

    private RegistryFileCodec(final ResourceKey<? extends Registry<E>> registryKey, final Codec<E> elementCodec, final boolean allowInline) {
        this.registryKey = registryKey;
        this.elementCodec = elementCodec;
        this.allowInline = allowInline;
    }

    public <T> DataResult<T> encode(final Holder<E> input, final DynamicOps<T> ops, final T prefix) {
        if (ops instanceof RegistryOps) {
            RegistryOps<?> registryOps = (RegistryOps) ops;
            Optional<? extends HolderOwner<E>> maybeOwner = registryOps.getter(this.registryKey);
            if (maybeOwner.isPresent()) {
                if (!input.canSerializeIn((HolderOwner) maybeOwner.get())) {
                    return DataResult.error(() -> {
                        return "Element " + String.valueOf(input) + " is not valid in current registry set";
                    });
                }
                return (DataResult) input.unwrap().map(id -> {
                    return Identifier.CODEC.encode(id.identifier(), ops, prefix);
                }, value -> {
                    return this.elementCodec.encode(value, ops, prefix);
                });
            }
        }
        return this.elementCodec.encode(input.value(), ops, prefix);
    }

    public <T> DataResult<Pair<Holder<E>, T>> decode(final DynamicOps<T> ops, final T input) {
        if (ops instanceof RegistryOps) {
            RegistryOps<?> registryOps = (RegistryOps) ops;
            DataResult<Pair<Identifier, T>> decoded = Identifier.CODEC.decode(ops, input);
            if (decoded.result().isEmpty()) {
                if (!this.allowInline) {
                    return DataResult.error(() -> {
                        return "Inline definitions not allowed here";
                    });
                }
                return this.elementCodec.decode(ops, input).map(p -> {
                    return p.mapFirst(Holder::direct);
                });
            }
            Optional<? extends HolderGetter<E>> maybeLookup = registryOps.getter(this.registryKey);
            if (maybeLookup.isEmpty()) {
                return DataResult.error(() -> {
                    return "Registry does not exist: " + String.valueOf(this.registryKey.identifier());
                });
            }
            HolderGetter<E> lookup = maybeLookup.get();
            Pair<Identifier, T> pair = (Pair) decoded.result().get();
            ResourceKey<E> elementKey = ResourceKey.create(this.registryKey, (Identifier) pair.getFirst());
            return ((DataResult) lookup.get(elementKey).map((v0) -> {
                return DataResult.success(v0);
            }).orElseGet(() -> {
                return DataResult.error(() -> {
                    return "Failed to get element " + String.valueOf(elementKey.identifier()) + " from registry " + String.valueOf(elementKey.registry());
                });
            })).map(h -> {
                return Pair.of(h, pair.getSecond());
            }).setLifecycle(Lifecycle.stable());
        }
        return this.elementCodec.decode(ops, input).map(p2 -> {
            return p2.mapFirst(Holder::direct);
        });
    }

    public String toString() {
        return "RegistryFileCodec[" + String.valueOf(this.registryKey) + " " + String.valueOf(this.elementCodec) + "]";
    }
}
