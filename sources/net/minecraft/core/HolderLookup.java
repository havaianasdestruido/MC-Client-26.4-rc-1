package net.minecraft.core;

import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.flag.FeatureElement;
import net.minecraft.world.flag.FeatureFlagSet;

/* loaded from: client (1).jar:net/minecraft/core/HolderLookup.class */
public interface HolderLookup<T> extends HolderGetter<T> {
    Stream<Holder.Reference<T>> listElements();

    Stream<HolderSet.Named<T>> listTags();

    default Stream<ResourceKey<T>> listElementIds() {
        return (Stream<ResourceKey<T>>) listElements().map((v0) -> {
            return v0.key();
        });
    }

    default Stream<TagKey<T>> listTagIds() {
        return (Stream<TagKey<T>>) listTags().map((v0) -> {
            return v0.key();
        });
    }

    /* loaded from: client (1).jar:net/minecraft/core/HolderLookup$RegistryLookup.class */
    public interface RegistryLookup<T> extends HolderLookup<T> {
        ResourceKey<? extends Registry<? extends T>> key();

        Lifecycle registryLifecycle();

        default RegistryLookup<T> filterFeatures(final FeatureFlagSet enabledFeatures) {
            if (FeatureElement.FILTERED_REGISTRIES.contains(key())) {
                return filterElements(t -> {
                    return ((FeatureElement) t).isEnabled(enabledFeatures);
                });
            }
            return this;
        }

        default RegistryLookup<T> filterElements(final Predicate<T> filter) {
            return new Delegate<T>(this) { // from class: net.minecraft.core.HolderLookup.RegistryLookup.1
                final /* synthetic */ RegistryLookup this$0;

                {
                    Objects.requireNonNull(this);
                    this.this$0 = this;
                }

                @Override // net.minecraft.core.HolderLookup.RegistryLookup.Delegate
                public RegistryLookup<T> parent() {
                    return this.this$0;
                }

                @Override // net.minecraft.core.HolderLookup.RegistryLookup.Delegate, net.minecraft.core.HolderGetter
                public Optional<Holder.Reference<T>> get(final ResourceKey<T> id) {
                    Optional<Holder.Reference<T>> optional = parent().get(id);
                    Predicate predicate = filter;
                    return optional.filter(holder -> {
                        return predicate.test(holder.value());
                    });
                }

                @Override // net.minecraft.core.HolderLookup.RegistryLookup.Delegate, net.minecraft.core.HolderLookup
                public Stream<Holder.Reference<T>> listElements() {
                    Stream<Holder.Reference<T>> listElements = parent().listElements();
                    Predicate predicate = filter;
                    return listElements.filter(e -> {
                        return predicate.test(e.value());
                    });
                }
            };
        }

        /* loaded from: client (1).jar:net/minecraft/core/HolderLookup$RegistryLookup$Delegate.class */
        public interface Delegate<T> extends RegistryLookup<T> {
            RegistryLookup<T> parent();

            @Override // net.minecraft.core.HolderLookup.RegistryLookup
            default ResourceKey<? extends Registry<? extends T>> key() {
                return parent().key();
            }

            @Override // net.minecraft.core.HolderLookup.RegistryLookup
            default Lifecycle registryLifecycle() {
                return parent().registryLifecycle();
            }

            @Override // net.minecraft.core.HolderGetter
            default Optional<Holder.Reference<T>> get(final ResourceKey<T> id) {
                return parent().get(id);
            }

            @Override // net.minecraft.core.HolderLookup
            default Stream<Holder.Reference<T>> listElements() {
                return parent().listElements();
            }

            @Override // net.minecraft.core.HolderGetter
            default Optional<HolderSet.Named<T>> get(final TagKey<T> id) {
                return parent().get(id);
            }

            @Override // net.minecraft.core.HolderLookup
            default Stream<HolderSet.Named<T>> listTags() {
                return parent().listTags();
            }

            @Override // net.minecraft.core.HolderOwner
            default boolean canSerialize(final HolderOwner<T> owner) {
                return parent().canSerialize(owner);
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/core/HolderLookup$Provider.class */
    public interface Provider extends HolderGetter.Provider {
        Stream<ResourceKey<? extends Registry<?>>> listRegistryKeys();

        @Override // net.minecraft.core.HolderGetter.Provider
        <T> Optional<? extends RegistryLookup<T>> lookup(final ResourceKey<? extends Registry<? extends T>> key);

        default Stream<RegistryLookup<?>> listRegistries() {
            return listRegistryKeys().map(this::lookupOrThrow);
        }

        @Override // net.minecraft.core.HolderGetter.Provider
        default <T> RegistryLookup<T> lookupOrThrow(final ResourceKey<? extends Registry<? extends T>> key) {
            return lookup(key).orElseThrow(() -> {
                return new IllegalStateException("Registry " + String.valueOf(key.identifier()) + " not found");
            });
        }

        default Provider filterFeatures(final FeatureFlagSet enabledFeatures) {
            return create(listRegistries().map(r -> {
                return r.filterFeatures(enabledFeatures);
            }));
        }

        static Provider create(final Stream<RegistryLookup<?>> lookups) {
            final Map<ResourceKey<? extends Registry<?>>, RegistryLookup<?>> map = (Map) lookups.collect(Collectors.toUnmodifiableMap((v0) -> {
                return v0.key();
            }, e -> {
                return e;
            }));
            return new Provider() { // from class: net.minecraft.core.HolderLookup.Provider.1
                @Override // net.minecraft.core.HolderLookup.Provider
                public Stream<ResourceKey<? extends Registry<?>>> listRegistryKeys() {
                    return map.keySet().stream();
                }

                @Override // net.minecraft.core.HolderLookup.Provider, net.minecraft.core.HolderGetter.Provider
                public <T> Optional<RegistryLookup<T>> lookup(final ResourceKey<? extends Registry<? extends T>> key) {
                    return Optional.ofNullable((RegistryLookup) map.get(key));
                }
            };
        }

        @Override // net.minecraft.core.HolderGetter.Provider
        default <V> RegistryOps<V> createSerializationContext(final DynamicOps<V> parent) {
            return super.createSerializationContext(parent);
        }

        default Lifecycle allRegistriesLifecycle() {
            return (Lifecycle) listRegistries().map((v0) -> {
                return v0.registryLifecycle();
            }).reduce(Lifecycle.stable(), (v0, v1) -> {
                return v0.add(v1);
            });
        }
    }
}
