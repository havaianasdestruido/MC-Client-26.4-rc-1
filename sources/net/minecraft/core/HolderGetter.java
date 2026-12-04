package net.minecraft.core;

import com.mojang.datafixers.DataFixUtils;
import com.mojang.serialization.DynamicOps;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/core/HolderGetter.class */
public interface HolderGetter<T> extends HolderOwner<T> {
    Optional<Holder.Reference<T>> get(final ResourceKey<T> id);

    Optional<HolderSet.Named<T>> get(final TagKey<T> id);

    default Holder.Reference<T> getOrThrow(final ResourceKey<T> id) {
        return get(id).orElseThrow(() -> {
            return new IllegalStateException("Missing element " + String.valueOf(id));
        });
    }

    default HolderSet.Named<T> getOrThrow(final TagKey<T> id) {
        return get(id).orElseThrow(() -> {
            return new IllegalStateException("Missing tag " + String.valueOf(id));
        });
    }

    default Optional<Holder<T>> getRandomElementOf(final TagKey<T> tag, final RandomSource random) {
        return (Optional<Holder<T>>) get(tag).flatMap(holderSet -> {
            return holderSet.getRandomElement(random);
        });
    }

    default Iterable<Holder<T>> getTagOrEmpty(final TagKey<T> id) {
        return (Iterable) DataFixUtils.orElse(get(id), List.of());
    }

    /* loaded from: client (1).jar:net/minecraft/core/HolderGetter$Provider.class */
    public interface Provider {
        <T> Optional<? extends HolderGetter<T>> lookup(final ResourceKey<? extends Registry<? extends T>> key);

        default <T> HolderGetter<T> lookupOrThrow(final ResourceKey<? extends Registry<? extends T>> key) {
            return lookup(key).orElseThrow(() -> {
                return new IllegalStateException("Registry " + String.valueOf(key.identifier()) + " not found");
            });
        }

        default <T> Optional<Holder.Reference<T>> get(final ResourceKey<T> id) {
            return (Optional<Holder.Reference<T>>) lookup(id.registryKey()).flatMap(l -> {
                return l.get(id);
            });
        }

        default <T> Holder.Reference<T> getOrThrow(final ResourceKey<T> id) {
            return (Holder.Reference) lookup(id.registryKey()).flatMap(l -> {
                return l.get(id);
            }).orElseThrow(() -> {
                return new IllegalStateException("Missing element " + String.valueOf(id));
            });
        }

        default <T> Optional<HolderSet.Named<T>> get(final TagKey<T> id) {
            return lookup(id.registry()).flatMap(l -> {
                return l.get(id);
            });
        }

        default <T> HolderSet.Named<T> getOrThrow(final TagKey<T> id) {
            return (HolderSet.Named) lookup(id.registry()).flatMap(l -> {
                return l.get(id);
            }).orElseThrow(() -> {
                return new IllegalStateException("Missing tag " + String.valueOf(id));
            });
        }

        default <V> RegistryOps<V> createSerializationContext(final DynamicOps<V> parent) {
            return RegistryOps.create(parent, this);
        }

        default Provider withFallback(final Provider fallback) {
            return new Provider(this) { // from class: net.minecraft.core.HolderGetter.Provider.1
                final /* synthetic */ Provider this$0;

                {
                    Objects.requireNonNull(this);
                    this.this$0 = this;
                }

                @Override // net.minecraft.core.HolderGetter.Provider
                public <T> Optional<? extends HolderGetter<T>> lookup(final ResourceKey<? extends Registry<? extends T>> key) {
                    Optional<? extends HolderGetter<T>> primary = this.this$0.lookup(key);
                    if (primary.isPresent()) {
                        return primary;
                    }
                    return fallback.lookup(key);
                }
            };
        }
    }
}
