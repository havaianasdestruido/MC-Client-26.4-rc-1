package net.minecraft.core.registries;

import com.mojang.serialization.Lifecycle;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

/* loaded from: client (1).jar:net/minecraft/core/registries/BootstrapRegistry.class */
public class BootstrapRegistry<T> implements HolderLookup.RegistryLookup<T> {
    private final ResourceKey<? extends Registry<T>> key;
    private final Lifecycle lifecycle;
    private Storage<T> storage = new RegistrationStorage(this);

    /* loaded from: client (1).jar:net/minecraft/core/registries/BootstrapRegistry$Storage.class */
    private interface Storage<T> {
        Storage<T> freeze();

        void removeIf(Predicate<Holder.Reference<T>> predicate);

        Holder.Reference<T> get(ResourceKey<T> id);

        Collection<Holder.Reference<T>> listElements();

        HolderSet.Named<T> get(TagKey<T> id);

        Collection<HolderSet.Named<T>> listTags();
    }

    public BootstrapRegistry(final ResourceKey<? extends Registry<T>> key, final Lifecycle lifecycle) {
        this.key = key;
        this.lifecycle = lifecycle;
    }

    @Override // net.minecraft.core.HolderLookup.RegistryLookup
    public ResourceKey<? extends Registry<? extends T>> key() {
        return (ResourceKey<? extends Registry<T>>) this.key;
    }

    @Override // net.minecraft.core.HolderLookup.RegistryLookup
    public Lifecycle registryLifecycle() {
        return this.lifecycle;
    }

    public void freeze() {
        this.storage = this.storage.freeze();
    }

    public void removeIf(final Predicate<Holder.Reference<T>> predicate) {
        this.storage.removeIf(predicate);
    }

    @Override // net.minecraft.core.HolderGetter
    public Optional<Holder.Reference<T>> get(final ResourceKey<T> id) {
        return Optional.ofNullable(this.storage.get(id));
    }

    @Override // net.minecraft.core.HolderLookup
    public Stream<Holder.Reference<T>> listElements() {
        return this.storage.listElements().stream();
    }

    @Override // net.minecraft.core.HolderGetter
    public Optional<HolderSet.Named<T>> get(final TagKey<T> id) {
        return Optional.ofNullable(this.storage.get(id));
    }

    @Override // net.minecraft.core.HolderLookup
    public Stream<HolderSet.Named<T>> listTags() {
        return this.storage.listTags().stream();
    }

    /* loaded from: client (1).jar:net/minecraft/core/registries/BootstrapRegistry$RegistrationStorage.class */
    private class RegistrationStorage implements Storage<T> {
        private final Map<ResourceKey<T>, Holder.Reference<T>> holders;
        private final Map<TagKey<T>, HolderSet.Named<T>> holderSets;
        final /* synthetic */ BootstrapRegistry this$0;

        private RegistrationStorage(final BootstrapRegistry this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.holders = new HashMap();
            this.holderSets = new HashMap();
        }

        @Override // net.minecraft.core.registries.BootstrapRegistry.Storage
        public Storage<T> freeze() {
            return new FrozenStorage(this.holders, this.holderSets);
        }

        @Override // net.minecraft.core.registries.BootstrapRegistry.Storage
        public void removeIf(final Predicate<Holder.Reference<T>> predicate) {
            this.holders.values().removeIf(predicate);
        }

        @Override // net.minecraft.core.registries.BootstrapRegistry.Storage
        public Holder.Reference<T> get(final ResourceKey<T> id) {
            return this.holders.computeIfAbsent(id, key -> {
                return Holder.Reference.createStandAlone(this.this$0, key);
            });
        }

        @Override // net.minecraft.core.registries.BootstrapRegistry.Storage
        public Collection<Holder.Reference<T>> listElements() {
            throw new UnsupportedOperationException("List is not available during bootstrap");
        }

        @Override // net.minecraft.core.registries.BootstrapRegistry.Storage
        public HolderSet.Named<T> get(final TagKey<T> id) {
            return this.holderSets.computeIfAbsent(id, key -> {
                return HolderSet.emptyNamed(this.this$0, key);
            });
        }

        @Override // net.minecraft.core.registries.BootstrapRegistry.Storage
        public Collection<HolderSet.Named<T>> listTags() {
            throw new UnsupportedOperationException("List is not available during bootstrap");
        }
    }

    /* loaded from: client (1).jar:net/minecraft/core/registries/BootstrapRegistry$FrozenStorage.class */
    private static class FrozenStorage<T> implements Storage<T> {
        private final Map<ResourceKey<T>, Holder.Reference<T>> holders;
        private final Map<TagKey<T>, HolderSet.Named<T>> holderSets;

        private FrozenStorage(final Map<ResourceKey<T>, Holder.Reference<T>> holders, final Map<TagKey<T>, HolderSet.Named<T>> holderSets) {
            this.holders = Map.copyOf(holders);
            this.holderSets = Map.copyOf(holderSets);
        }

        @Override // net.minecraft.core.registries.BootstrapRegistry.Storage
        public Storage<T> freeze() {
            return this;
        }

        @Override // net.minecraft.core.registries.BootstrapRegistry.Storage
        public void removeIf(final Predicate<Holder.Reference<T>> predicate) {
            throw new UnsupportedOperationException("Registry is already frozen");
        }

        @Override // net.minecraft.core.registries.BootstrapRegistry.Storage
        public Holder.Reference<T> get(final ResourceKey<T> id) {
            return this.holders.get(id);
        }

        @Override // net.minecraft.core.registries.BootstrapRegistry.Storage
        public Collection<Holder.Reference<T>> listElements() {
            return this.holders.values();
        }

        @Override // net.minecraft.core.registries.BootstrapRegistry.Storage
        public HolderSet.Named<T> get(final TagKey<T> id) {
            return this.holderSets.get(id);
        }

        @Override // net.minecraft.core.registries.BootstrapRegistry.Storage
        public Collection<HolderSet.Named<T>> listTags() {
            return this.holderSets.values();
        }
    }
}
