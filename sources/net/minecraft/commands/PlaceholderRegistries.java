package net.minecraft.commands;

import com.google.common.collect.MapMaker;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

/* loaded from: client (1).jar:net/minecraft/commands/PlaceholderRegistries.class */
public class PlaceholderRegistries implements HolderGetter.Provider {
    private final Map<ResourceKey<? extends Registry<?>>, HolderGetter<?>> registries;

    /* loaded from: client (1).jar:net/minecraft/commands/PlaceholderRegistries$PlaceholderBehavior.class */
    public enum PlaceholderBehavior {
        REJECT_ALL,
        ACCEPT_ALL
    }

    private PlaceholderRegistries(final Map<ResourceKey<? extends Registry<?>>, HolderGetter<?>> registries) {
        this.registries = registries;
    }

    public static HolderGetter.Provider create(final Stream<ResourceKey<? extends Registry<?>>> keys, final PlaceholderBehavior behavior) {
        return new PlaceholderRegistries((Map) keys.collect(Collectors.toUnmodifiableMap(k -> {
            return k;
        }, resourceKey -> {
            return createPlaceholder(behavior);
        })));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static <T> HolderGetter<T> createPlaceholder(final PlaceholderBehavior behavior) {
        switch (behavior.ordinal()) {
            case 0:
                return new EmptyRegistry();
            case 1:
                return new PlaceholderRegistry();
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    @Override // net.minecraft.core.HolderGetter.Provider
    public <T> Optional<? extends HolderGetter<T>> lookup(final ResourceKey<? extends Registry<? extends T>> key) {
        return Optional.ofNullable(this.registries.get(key));
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/commands/PlaceholderRegistries$EmptyRegistry.class */
    public static class EmptyRegistry<T> implements HolderGetter<T> {
        private EmptyRegistry() {
        }

        @Override // net.minecraft.core.HolderGetter
        public Optional<Holder.Reference<T>> get(final ResourceKey<T> id) {
            return Optional.empty();
        }

        @Override // net.minecraft.core.HolderGetter
        public Optional<HolderSet.Named<T>> get(final TagKey<T> id) {
            return Optional.empty();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/commands/PlaceholderRegistries$PlaceholderRegistry.class */
    public static class PlaceholderRegistry<T> implements HolderGetter<T> {
        private final Map<ResourceKey<T>, Holder.Reference<T>> holders = new MapMaker().weakValues().makeMap();
        private final Map<TagKey<T>, HolderSet.Named<T>> holderSets = new MapMaker().weakValues().makeMap();

        private PlaceholderRegistry() {
        }

        @Override // net.minecraft.core.HolderGetter
        public Holder.Reference<T> getOrThrow(final ResourceKey<T> id) {
            return this.holders.computeIfAbsent(id, k -> {
                return new PlaceholderElement(this, k);
            });
        }

        @Override // net.minecraft.core.HolderGetter
        public Optional<Holder.Reference<T>> get(final ResourceKey<T> id) {
            return Optional.of(getOrThrow(id));
        }

        @Override // net.minecraft.core.HolderGetter
        public HolderSet.Named<T> getOrThrow(final TagKey<T> id) {
            return this.holderSets.computeIfAbsent(id, k -> {
                return new PlaceholderTag(this, k);
            });
        }

        @Override // net.minecraft.core.HolderGetter
        public Optional<HolderSet.Named<T>> get(final TagKey<T> id) {
            return Optional.of(getOrThrow(id));
        }
    }

    /* loaded from: client (1).jar:net/minecraft/commands/PlaceholderRegistries$PlaceholderElement.class */
    private static class PlaceholderElement<T> extends Holder.Reference<T> {
        protected PlaceholderElement(final HolderOwner<T> owner, final ResourceKey<T> key) {
            super(Holder.Reference.Type.STAND_ALONE, owner, key, null);
        }

        @Override // net.minecraft.core.Holder.Reference, net.minecraft.core.Holder
        public T value() {
            throw new UnsupportedOperationException("Trying to deference placeholder element " + String.valueOf(key()));
        }
    }

    /* loaded from: client (1).jar:net/minecraft/commands/PlaceholderRegistries$PlaceholderTag.class */
    private static class PlaceholderTag<T> extends HolderSet.Named<T> {
        public PlaceholderTag(final HolderOwner<T> owner, final TagKey<T> key) {
            super(owner, key);
        }

        @Override // net.minecraft.core.HolderSet.Named, net.minecraft.core.HolderSet.ListBacked
        protected List<Holder<T>> contents() {
            throw new UnsupportedOperationException("Trying to deference placeholder tag " + String.valueOf(key()));
        }
    }
}
