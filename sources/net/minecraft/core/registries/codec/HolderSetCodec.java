package net.minecraft.core.registries.codec;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;

/* loaded from: client (1).jar:net/minecraft/core/registries/codec/HolderSetCodec.class */
public class HolderSetCodec<E> implements Codec<HolderSet<E>> {
    private final ResourceKey<? extends Registry<E>> registryKey;
    private final Codec<Either<TagKey<E>, List<Holder<E>>>> tagKeyOrValuesCodec;

    public /* bridge */ /* synthetic */ DataResult encode(final Object input, final DynamicOps ops, final Object prefix) {
        return encode((HolderSet) ((HolderSet) input), (DynamicOps<DynamicOps>) ops, (DynamicOps) prefix);
    }

    private static <E> Codec<List<Holder<E>>> directCodec(final Codec<Holder<E>> elementCodec, final boolean alwaysUseList) {
        Codec<List<Holder<E>>> listCodec = elementCodec.listOf();
        if (alwaysUseList) {
            return listCodec;
        }
        return ExtraCodecs.compactListCodec(elementCodec, listCodec);
    }

    public static <E> Codec<HolderSet<E>> create(final ResourceKey<? extends Registry<E>> registryKey, final Codec<Holder<E>> elementCodec, final boolean alwaysUseList) {
        return new HolderSetCodec(registryKey, elementCodec, alwaysUseList);
    }

    private HolderSetCodec(final ResourceKey<? extends Registry<E>> registryKey, final Codec<Holder<E>> elementCodec, final boolean alwaysUseList) {
        this.registryKey = registryKey;
        this.tagKeyOrValuesCodec = Codec.either(TagKey.hashedCodec(registryKey), directCodec(elementCodec, alwaysUseList));
    }

    public <T> DataResult<Pair<HolderSet<E>, T>> decode(final DynamicOps<T> ops, final T input) {
        return this.tagKeyOrValuesCodec.decode(ops, input).flatMap(tagKeyOrValues -> {
            DataResult<HolderSet<E>> result = (DataResult) ((Either) tagKeyOrValues.getFirst()).map(tagKey -> {
                if (ops instanceof RegistryOps) {
                    Optional<? extends HolderGetter<E>> maybeRegistry = ((RegistryOps) ops).getter(this.registryKey);
                    if (maybeRegistry.isPresent()) {
                        return lookupTag((HolderGetter) maybeRegistry.get(), tagKey);
                    }
                    return DataResult.error(() -> {
                        return "Registry " + String.valueOf(this.registryKey.identifier()) + " is not available in this context";
                    });
                }
                return DataResult.error(() -> {
                    return "Registries are not available in this context";
                });
            }, values -> {
                return DataResult.success(HolderSet.direct(values));
            });
            return result.map(holders -> {
                return Pair.of(holders, tagKeyOrValues.getSecond());
            });
        });
    }

    private static <E> DataResult<HolderSet<E>> lookupTag(final HolderGetter<E> registry, final TagKey<E> key) {
        return (DataResult) registry.get(key).map((v0) -> {
            return DataResult.success(v0);
        }).orElseGet(() -> {
            return DataResult.error(() -> {
                return "Missing tag: '" + String.valueOf(key.location()) + "' in '" + String.valueOf(key.registry().identifier()) + "'";
            });
        });
    }

    public <T> DataResult<T> encode(final HolderSet<E> input, final DynamicOps<T> ops, final T prefix) {
        if (input instanceof HolderSet.Named) {
            HolderSet.Named<E> named = (HolderSet.Named) input;
            if (ops instanceof RegistryOps) {
                RegistryOps<T> registryOps = (RegistryOps) ops;
                Optional<? extends HolderOwner<E>> maybeOwner = registryOps.getter(this.registryKey);
                if (maybeOwner.isPresent()) {
                    if (!named.canSerializeIn(maybeOwner.get())) {
                        return DataResult.error(() -> {
                            return "HolderSet " + String.valueOf(named) + " is not valid in current registry set";
                        });
                    }
                    return this.tagKeyOrValuesCodec.encode(Either.left(named.key()), ops, prefix);
                }
                return DataResult.error(() -> {
                    return "Registry " + String.valueOf(this.registryKey.identifier()) + " is not available in this context";
                });
            }
        }
        return this.tagKeyOrValuesCodec.encode(Either.right(input.stream().toList()), ops, prefix);
    }
}
