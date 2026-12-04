package net.minecraft.core;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Keyable;
import com.mojang.serialization.Lifecycle;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentLookup;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagLoader;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/core/Registry.class */
public interface Registry<T> extends IdMap<T>, Keyable, HolderLookup.RegistryLookup<T> {

    /* loaded from: client (1).jar:net/minecraft/core/Registry$PendingTags.class */
    public interface PendingTags<T> {
        ResourceKey<? extends Registry<? extends T>> key();

        HolderLookup.RegistryLookup<T> lookup();

        void apply();

        int size();
    }

    ResourceKey<? extends Registry<T>> key();

    Identifier getKey(T thing);

    Optional<ResourceKey<T>> getResourceKey(T thing);

    @Override // net.minecraft.core.IdMap
    int getId(T thing);

    T getValue(ResourceKey<T> key);

    T getValue(Identifier key);

    Optional<RegistrationInfo> registrationInfo(ResourceKey<T> element);

    Optional<Holder.Reference<T>> getAny();

    Set<Identifier> keySet();

    Set<Map.Entry<ResourceKey<T>, T>> entrySet();

    Set<ResourceKey<T>> registryKeySet();

    Optional<Holder.Reference<T>> getRandom(RandomSource random);

    boolean containsKey(Identifier key);

    boolean containsKey(ResourceKey<T> key);

    Registry<T> freeze();

    Holder.Reference<T> createIntrusiveHolder(T value);

    Optional<Holder.Reference<T>> get(int id);

    Optional<Holder.Reference<T>> get(Identifier id);

    Holder<T> wrapAsHolder(T value);

    Stream<HolderSet.Named<T>> getTags();

    PendingTags<T> prepareTagReload(TagLoader.LoadResult<T> tags);

    DataComponentLookup<T> componentLookup();

    default Codec<T> byNameCodec() {
        return referenceHolderWithLifecycle().flatComapMap((v0) -> {
            return v0.value();
        }, value -> {
            return safeCastToReference(wrapAsHolder(value));
        });
    }

    default Codec<Holder<T>> holderByNameCodec() {
        return referenceHolderWithLifecycle().flatComapMap(holder -> {
            return holder;
        }, this::safeCastToReference);
    }

    private default Codec<Holder.Reference<T>> referenceHolderWithLifecycle() {
        Codec<Holder.Reference<T>> referenceCodec = Identifier.CODEC.comapFlatMap(name -> {
            return (DataResult) get(name).map((v0) -> {
                return DataResult.success(v0);
            }).orElseGet(() -> {
                return DataResult.error(() -> {
                    return "Unknown registry key in " + String.valueOf(key()) + ": " + String.valueOf(name);
                });
            });
        }, holder -> {
            return holder.key().identifier();
        });
        return ExtraCodecs.overrideLifecycle(referenceCodec, e -> {
            return (Lifecycle) registrationInfo(e.key()).map((v0) -> {
                return v0.lifecycle();
            }).orElse(Lifecycle.experimental());
        });
    }

    private default DataResult<Holder.Reference<T>> safeCastToReference(final Holder<T> holder) {
        if (holder instanceof Holder.Reference) {
            Holder.Reference<T> reference = (Holder.Reference) holder;
            return DataResult.success(reference);
        }
        return DataResult.error(() -> {
            return "Unregistered holder in " + String.valueOf(key()) + ": " + String.valueOf(holder);
        });
    }

    default <U> Stream<U> keys(final DynamicOps<U> ops) {
        return (Stream<U>) keySet().stream().map(k -> {
            return ops.createString(k.toString());
        });
    }

    default Optional<T> getOptional(final Identifier key) {
        return Optional.ofNullable(getValue(key));
    }

    default Optional<T> getOptional(final ResourceKey<T> key) {
        return Optional.ofNullable(getValue(key));
    }

    default T getValueOrThrow(final ResourceKey<T> key) {
        T value = getValue(key);
        if (value == null) {
            throw new IllegalStateException("Missing key in " + String.valueOf(key()) + ": " + String.valueOf(key));
        }
        return value;
    }

    default Stream<T> stream() {
        return StreamSupport.stream(spliterator(), false);
    }

    static <T> T register(final Registry<? super T> registry, final String name, final T value) {
        return (T) register((WritableRegistry) registry, name, (Object) value);
    }

    static <T> T register(final WritableRegistry<? super T> registry, final String name, final T value) {
        return (T) register((WritableRegistry) registry, Identifier.parse(name), (Object) value);
    }

    static <V, T extends V> T register(final Registry<V> registry, final Identifier location, final T value) {
        return (T) register((WritableRegistry) registry, location, (Object) value);
    }

    static <V, T extends V> T register(final WritableRegistry<V> registry, final Identifier location, final T value) {
        return (T) register((WritableRegistry) registry, ResourceKey.create(registry.key(), location), (Object) value);
    }

    static <V, T extends V> T register(final Registry<V> registry, final ResourceKey<V> key, final T value) {
        return (T) register((WritableRegistry) registry, (ResourceKey) key, (Object) value);
    }

    /* JADX WARN: Multi-variable type inference failed */
    static <V, T extends V> T register(final WritableRegistry<V> registry, final ResourceKey<V> key, final T value) {
        registry.register((ResourceKey<ResourceKey<V>>) key, (ResourceKey<V>) value, RegistrationInfo.BUILT_IN);
        return value;
    }

    static <R, T extends R> Holder.Reference<T> registerForHolder(final Registry<R> registry, final ResourceKey<R> key, final T value) {
        return ((WritableRegistry) registry).register((ResourceKey<ResourceKey<R>>) key, (ResourceKey<R>) value, RegistrationInfo.BUILT_IN);
    }

    static <R, T extends R> Holder.Reference<T> registerForHolder(final Registry<R> registry, final Identifier location, final T value) {
        return registerForHolder(registry, ResourceKey.create(registry.key(), location), value);
    }

    default IdMap<Holder<T>> asHolderIdMap() {
        return new IdMap<Holder<T>>(this) { // from class: net.minecraft.core.Registry.1
            final /* synthetic */ Registry this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.core.IdMap
            public /* bridge */ /* synthetic */ int getId(final Object thing) {
                return getId((Holder) ((Holder) thing));
            }

            public int getId(final Holder<T> thing) {
                return this.this$0.getId(thing.value());
            }

            @Override // net.minecraft.core.IdMap, net.minecraft.core.DefaultedRegistry
            public Holder<T> byId(final int id) {
                return this.this$0.get(id).orElse(null);
            }

            @Override // net.minecraft.core.IdMap
            public int size() {
                return this.this$0.size();
            }

            @Override // java.lang.Iterable
            public Iterator<Holder<T>> iterator() {
                return this.this$0.listElements().map(e -> {
                    return e;
                }).iterator();
            }
        };
    }

    default Iterable<Holder.Reference<T>> holders() {
        return () -> {
            return listElements().iterator();
        };
    }
}
