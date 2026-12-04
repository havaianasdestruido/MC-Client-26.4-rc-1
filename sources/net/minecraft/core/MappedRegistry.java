package net.minecraft.core;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Iterators;
import com.mojang.serialization.Lifecycle;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentLookup;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagLoader;
import net.minecraft.util.DevUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/core/MappedRegistry.class */
public class MappedRegistry<T> implements WritableRegistry<T> {
    private final ResourceKey<? extends Registry<T>> key;
    private final ObjectList<Holder.Reference<T>> byId;
    private final Reference2IntMap<T> toId;
    private final Map<Identifier, Holder.Reference<T>> byLocation;
    private final Map<ResourceKey<T>, Holder.Reference<T>> byKey;
    private final Map<T, Holder.Reference<T>> byValue;
    private final Map<ResourceKey<T>, RegistrationInfo> registrationInfos;
    private Lifecycle registryLifecycle;
    private final Map<TagKey<T>, HolderSet.Named<T>> frozenTags;
    private TagSet<T> allTags;
    private DataComponentLookup<T> componentLookup;
    private boolean frozen;
    private Map<T, Holder.Reference<T>> unregisteredIntrusiveHolders;

    @Override // net.minecraft.core.HolderLookup
    public Stream<HolderSet.Named<T>> listTags() {
        return getTags();
    }

    public MappedRegistry(final ResourceKey<? extends Registry<T>> key, final Lifecycle lifecycle) {
        this(key, lifecycle, false);
    }

    public MappedRegistry(final ResourceKey<? extends Registry<T>> key, final Lifecycle initialLifecycle, final boolean intrusiveHolders) {
        this.byId = new ObjectArrayList(256);
        this.toId = (Reference2IntMap) Util.make(new Reference2IntOpenHashMap(), t -> {
            t.defaultReturnValue(-1);
        });
        this.byLocation = new HashMap();
        this.byKey = new HashMap();
        this.byValue = new IdentityHashMap();
        this.registrationInfos = new IdentityHashMap();
        this.frozenTags = new IdentityHashMap();
        this.allTags = TagSet.unbound();
        this.key = key;
        this.registryLifecycle = initialLifecycle;
        if (intrusiveHolders) {
            this.unregisteredIntrusiveHolders = new IdentityHashMap();
        }
    }

    @Override // net.minecraft.core.Registry, net.minecraft.core.HolderLookup.RegistryLookup
    public ResourceKey<? extends Registry<T>> key() {
        return this.key;
    }

    public String toString() {
        return "Registry[" + String.valueOf(this.key) + " (" + String.valueOf(this.registryLifecycle) + ")]";
    }

    private void validateWrite() {
        if (this.frozen) {
            throw new IllegalStateException("Registry is already frozen");
        }
    }

    private void validateWrite(final ResourceKey<T> key) {
        if (this.frozen) {
            throw new IllegalStateException("Registry is already frozen (trying to add key " + String.valueOf(key) + ")");
        }
    }

    @Override // net.minecraft.core.WritableRegistry
    public Holder.Reference<T> register(final ResourceKey<T> key, final T value, final RegistrationInfo registrationInfo) {
        Holder.Reference<T> holder;
        validateWrite(key);
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        if (this.byLocation.containsKey(key.identifier())) {
            throw ((IllegalStateException) DevUtil.pauseInIde(new IllegalStateException("Adding duplicate key '" + String.valueOf(key) + "' to registry")));
        }
        if (this.byValue.containsKey(value)) {
            throw ((IllegalStateException) DevUtil.pauseInIde(new IllegalStateException("Adding duplicate value '" + String.valueOf(value) + "' to registry")));
        }
        if (this.unregisteredIntrusiveHolders != null) {
            holder = this.unregisteredIntrusiveHolders.remove(value);
            if (holder == null) {
                throw new AssertionError("Missing intrusive holder for " + String.valueOf(key) + ":" + String.valueOf(value));
            }
            holder.bindKey(key);
        } else {
            holder = this.byKey.computeIfAbsent(key, k -> {
                return Holder.Reference.createStandAlone(this, k);
            });
        }
        this.byKey.put(key, holder);
        this.byLocation.put(key.identifier(), holder);
        this.byValue.put(value, holder);
        int newId = this.byId.size();
        this.byId.add(holder);
        this.toId.put(value, newId);
        this.registrationInfos.put(key, registrationInfo);
        this.registryLifecycle = this.registryLifecycle.add(registrationInfo.lifecycle());
        return holder;
    }

    @Override // net.minecraft.core.Registry, net.minecraft.core.DefaultedRegistry
    public Identifier getKey(final T thing) {
        Holder.Reference<T> holder = this.byValue.get(thing);
        if (holder != null) {
            return holder.key().identifier();
        }
        return null;
    }

    @Override // net.minecraft.core.Registry
    public Optional<ResourceKey<T>> getResourceKey(final T thing) {
        return Optional.ofNullable(this.byValue.get(thing)).map((v0) -> {
            return v0.key();
        });
    }

    @Override // net.minecraft.core.Registry, net.minecraft.core.IdMap
    public int getId(final T thing) {
        return this.toId.getInt(thing);
    }

    @Override // net.minecraft.core.Registry
    public T getValue(final ResourceKey<T> key) {
        return (T) getValueFromNullable(this.byKey.get(key));
    }

    @Override // net.minecraft.core.IdMap, net.minecraft.core.DefaultedRegistry
    public T byId(final int id) {
        if (id < 0 || id >= this.byId.size()) {
            return null;
        }
        return (T) ((Holder.Reference) this.byId.get(id)).value();
    }

    @Override // net.minecraft.core.Registry
    public Optional<Holder.Reference<T>> get(final int id) {
        if (id < 0 || id >= this.byId.size()) {
            return Optional.empty();
        }
        return Optional.ofNullable((Holder.Reference) this.byId.get(id));
    }

    @Override // net.minecraft.core.Registry
    public Optional<Holder.Reference<T>> get(final Identifier id) {
        return Optional.ofNullable(this.byLocation.get(id));
    }

    @Override // net.minecraft.core.HolderGetter
    public Optional<Holder.Reference<T>> get(final ResourceKey<T> id) {
        return Optional.ofNullable(this.byKey.get(id));
    }

    @Override // net.minecraft.core.Registry
    public Optional<Holder.Reference<T>> getAny() {
        return this.byId.isEmpty() ? Optional.empty() : Optional.of((Holder.Reference) this.byId.getFirst());
    }

    @Override // net.minecraft.core.Registry
    public Holder<T> wrapAsHolder(final T value) {
        Holder.Reference<T> existingHolder = this.byValue.get(value);
        return existingHolder != null ? existingHolder : Holder.direct(value);
    }

    private Holder.Reference<T> getOrCreateHolderOrThrow(final ResourceKey<T> key) {
        return this.byKey.computeIfAbsent(key, id -> {
            if (this.unregisteredIntrusiveHolders != null) {
                throw new IllegalStateException("This registry can't create new holders without value");
            }
            validateWrite(id);
            return Holder.Reference.createStandAlone(this, id);
        });
    }

    @Override // net.minecraft.core.IdMap
    public int size() {
        return this.byKey.size();
    }

    @Override // net.minecraft.core.Registry
    public Optional<RegistrationInfo> registrationInfo(final ResourceKey<T> element) {
        return Optional.ofNullable(this.registrationInfos.get(element));
    }

    @Override // net.minecraft.core.HolderLookup.RegistryLookup
    public Lifecycle registryLifecycle() {
        return this.registryLifecycle;
    }

    @Override // java.lang.Iterable
    public Iterator<T> iterator() {
        return Iterators.transform(this.byId.iterator(), (v0) -> {
            return v0.value();
        });
    }

    @Override // net.minecraft.core.Registry, net.minecraft.core.DefaultedRegistry
    public T getValue(final Identifier key) {
        Holder.Reference<T> result = this.byLocation.get(key);
        return (T) getValueFromNullable(result);
    }

    private static <T> T getValueFromNullable(final Holder.Reference<T> result) {
        if (result != null) {
            return result.value();
        }
        return null;
    }

    @Override // net.minecraft.core.Registry
    public Set<Identifier> keySet() {
        return Collections.unmodifiableSet(this.byLocation.keySet());
    }

    @Override // net.minecraft.core.Registry
    public Set<ResourceKey<T>> registryKeySet() {
        return Collections.unmodifiableSet(this.byKey.keySet());
    }

    @Override // net.minecraft.core.Registry
    public Set<Map.Entry<ResourceKey<T>, T>> entrySet() {
        return Collections.unmodifiableSet(Util.mapValuesLazy(this.byKey, (v0) -> {
            return v0.value();
        }).entrySet());
    }

    @Override // net.minecraft.core.HolderLookup
    public Stream<Holder.Reference<T>> listElements() {
        return this.byId.stream();
    }

    @Override // net.minecraft.core.Registry
    public Stream<HolderSet.Named<T>> getTags() {
        return this.allTags.getTags();
    }

    private HolderSet.Named<T> getOrCreateTagForRegistration(final TagKey<T> tag) {
        return this.frozenTags.computeIfAbsent(tag, this::createTag);
    }

    private HolderSet.Named<T> createTag(final TagKey<T> tag) {
        return new HolderSet.Named<>(this, tag);
    }

    @Override // net.minecraft.core.WritableRegistry
    public boolean isEmpty() {
        return this.byKey.isEmpty();
    }

    @Override // net.minecraft.core.Registry
    public Optional<Holder.Reference<T>> getRandom(final RandomSource random) {
        return Util.getRandomSafe(this.byId, random);
    }

    @Override // net.minecraft.core.Registry
    public boolean containsKey(final Identifier key) {
        return this.byLocation.containsKey(key);
    }

    @Override // net.minecraft.core.Registry
    public boolean containsKey(final ResourceKey<T> key) {
        return this.byKey.containsKey(key);
    }

    @Override // net.minecraft.core.Registry
    public DataComponentLookup<T> componentLookup() {
        return (DataComponentLookup) Objects.requireNonNull(this.componentLookup, "Registry not frozen yet");
    }

    @Override // net.minecraft.core.Registry
    public Registry<T> freeze() {
        if (this.frozen) {
            return this;
        }
        this.frozen = true;
        this.byValue.forEach(value, holder -> {
            holder.bindValue(value);
        });
        List<Identifier> unboundEntries = this.byKey.entrySet().stream().filter(e -> {
            return !((Holder.Reference) e.getValue()).isBound();
        }).map(e2 -> {
            return ((ResourceKey) e2.getKey()).identifier();
        }).sorted().toList();
        if (!unboundEntries.isEmpty()) {
            throw new IllegalStateException("Unbound values in registry " + String.valueOf(key()) + ": " + String.valueOf(unboundEntries));
        }
        if (this.unregisteredIntrusiveHolders != null) {
            if (!this.unregisteredIntrusiveHolders.isEmpty()) {
                throw new IllegalStateException("Some intrusive holders were not registered: " + String.valueOf(this.unregisteredIntrusiveHolders.values()));
            }
            this.unregisteredIntrusiveHolders = null;
        }
        if (this.allTags.isBound()) {
            throw new IllegalStateException("Tags already present before freezing");
        }
        List<Identifier> unboundTags = this.frozenTags.entrySet().stream().filter(e3 -> {
            return !((HolderSet.Named) e3.getValue()).isBound();
        }).map(e4 -> {
            return ((TagKey) e4.getKey()).location();
        }).sorted().toList();
        if (!unboundTags.isEmpty()) {
            throw new IllegalStateException("Unbound tags in registry " + String.valueOf(key()) + ": " + String.valueOf(unboundTags));
        }
        this.componentLookup = new DataComponentLookup<>(this.byId);
        this.allTags = TagSet.fromMap(this.frozenTags);
        refreshTagsInHolders();
        return this;
    }

    @Override // net.minecraft.core.Registry
    public Holder.Reference<T> createIntrusiveHolder(final T value) {
        if (this.unregisteredIntrusiveHolders == null) {
            throw new IllegalStateException("This registry can't create intrusive holders");
        }
        validateWrite();
        return this.unregisteredIntrusiveHolders.computeIfAbsent(value, v -> {
            return Holder.Reference.createIntrusive(this, v);
        });
    }

    @Override // net.minecraft.core.HolderGetter
    public Optional<HolderSet.Named<T>> get(final TagKey<T> id) {
        return this.allTags.get(id);
    }

    private Holder.Reference<T> validateAndUnwrapTagElement(final TagKey<T> id, final Holder<T> value) {
        if (!value.canSerializeIn(this)) {
            throw new IllegalStateException("Can't create named set " + String.valueOf(id) + " containing value " + String.valueOf(value) + " from outside registry " + String.valueOf(this));
        }
        if (value instanceof Holder.Reference) {
            Holder.Reference<T> reference = (Holder.Reference) value;
            return reference;
        }
        throw new IllegalStateException("Found direct holder " + String.valueOf(value) + " value in tag " + String.valueOf(id));
    }

    @Override // net.minecraft.core.WritableRegistry
    public void bindTags(final Map<TagKey<T>, List<Holder<T>>> pendingTags) {
        validateWrite();
        pendingTags.forEach(id, values -> {
            getOrCreateTagForRegistration(id).bind(values);
        });
    }

    private void refreshTagsInHolders() {
        Map<Holder.Reference<T>, List<TagKey<T>>> tagsForElement = new IdentityHashMap<>();
        this.byKey.values().forEach(h -> {
            tagsForElement.put(h, new ArrayList());
        });
        this.allTags.forEach(id, values -> {
            Iterator i$ = values.iterator();
            while (i$.hasNext()) {
                Holder<T> value = i$.next();
                Holder.Reference<T> reference = validateAndUnwrapTagElement(id, value);
                ((List) tagsForElement.get(reference)).add(id);
            }
        });
        tagsForElement.forEach((v0, v1) -> {
            v0.bindTags(v1);
        });
    }

    public void bindAllTagsToEmpty() {
        validateWrite();
        this.frozenTags.values().forEach(e -> {
            e.bind(List.of());
        });
    }

    @Override // net.minecraft.core.WritableRegistry
    public HolderGetter<T> createRegistrationLookup() {
        validateWrite();
        return new HolderGetter<T>(this) { // from class: net.minecraft.core.MappedRegistry.1
            final /* synthetic */ MappedRegistry this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.core.HolderGetter
            public Optional<Holder.Reference<T>> get(final ResourceKey<T> id) {
                return Optional.of(getOrThrow(id));
            }

            @Override // net.minecraft.core.HolderGetter
            public Holder.Reference<T> getOrThrow(final ResourceKey<T> id) {
                return this.this$0.getOrCreateHolderOrThrow(id);
            }

            @Override // net.minecraft.core.HolderGetter
            public Optional<HolderSet.Named<T>> get(final TagKey<T> id) {
                return Optional.of(getOrThrow(id));
            }

            @Override // net.minecraft.core.HolderGetter
            public HolderSet.Named<T> getOrThrow(final TagKey<T> id) {
                return this.this$0.getOrCreateTagForRegistration(id);
            }

            @Override // net.minecraft.core.HolderOwner
            public boolean canSerialize(final HolderOwner<T> owner) {
                return this.this$0.canSerialize(owner);
            }
        };
    }

    @Override // net.minecraft.core.Registry
    public Registry.PendingTags<T> prepareTagReload(final TagLoader.LoadResult<T> tags) {
        if (!this.frozen) {
            throw new IllegalStateException("Invalid method used for tag loading");
        }
        ImmutableMap.Builder<TagKey<T>, HolderSet.Named<T>> pendingTagsBuilder = ImmutableMap.builder();
        final Map<TagKey<T>, List<Holder<T>>> pendingContents = new HashMap<>();
        tags.tags().forEach(id, contents -> {
            HolderSet.Named<T> tagToAdd = this.frozenTags.get(id);
            if (tagToAdd == null) {
                tagToAdd = createTag(id);
            }
            pendingTagsBuilder.put(id, tagToAdd);
            pendingContents.put(id, List.copyOf(contents));
        });
        final ImmutableMap<TagKey<T>, HolderSet.Named<T>> pendingTags = pendingTagsBuilder.build();
        final HolderLookup.RegistryLookup<T> patchedHolder = new HolderLookup.RegistryLookup.Delegate<T>(this) { // from class: net.minecraft.core.MappedRegistry.2
            final /* synthetic */ MappedRegistry this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.core.HolderLookup.RegistryLookup.Delegate
            public HolderLookup.RegistryLookup<T> parent() {
                return this.this$0;
            }

            @Override // net.minecraft.core.HolderLookup.RegistryLookup.Delegate, net.minecraft.core.HolderGetter
            public Optional<HolderSet.Named<T>> get(final TagKey<T> id2) {
                return Optional.ofNullable((HolderSet.Named) pendingTags.get(id2));
            }

            @Override // net.minecraft.core.HolderLookup.RegistryLookup.Delegate, net.minecraft.core.HolderLookup
            public Stream<HolderSet.Named<T>> listTags() {
                return pendingTags.values().stream();
            }
        };
        return new Registry.PendingTags<T>(this) { // from class: net.minecraft.core.MappedRegistry.3
            final /* synthetic */ MappedRegistry this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.core.Registry.PendingTags
            public ResourceKey<? extends Registry<? extends T>> key() {
                return this.this$0.key();
            }

            @Override // net.minecraft.core.Registry.PendingTags
            public int size() {
                return pendingContents.size();
            }

            @Override // net.minecraft.core.Registry.PendingTags
            public HolderLookup.RegistryLookup<T> lookup() {
                return patchedHolder;
            }

            @Override // net.minecraft.core.Registry.PendingTags
            public void apply() {
                ImmutableMap immutableMap = pendingTags;
                Map map = pendingContents;
                immutableMap.forEach(id2, tag -> {
                    List<Holder<T>> values = (List) map.getOrDefault(id2, List.of());
                    tag.bind(values);
                });
                this.this$0.allTags = TagSet.fromMap(pendingTags);
                this.this$0.refreshTagsInHolders();
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/core/MappedRegistry$TagSet.class */
    public interface TagSet<T> {
        boolean isBound();

        Optional<HolderSet.Named<T>> get(TagKey<T> id);

        void forEach(BiConsumer<? super TagKey<T>, ? super HolderSet.Named<T>> action);

        Stream<HolderSet.Named<T>> getTags();

        static <T> TagSet<T> unbound() {
            return new TagSet<T>() { // from class: net.minecraft.core.MappedRegistry.TagSet.1
                @Override // net.minecraft.core.MappedRegistry.TagSet
                public boolean isBound() {
                    return false;
                }

                @Override // net.minecraft.core.MappedRegistry.TagSet
                public Optional<HolderSet.Named<T>> get(final TagKey<T> id) {
                    throw new IllegalStateException("Tags not bound, trying to access " + String.valueOf(id));
                }

                @Override // net.minecraft.core.MappedRegistry.TagSet
                public void forEach(final BiConsumer<? super TagKey<T>, ? super HolderSet.Named<T>> action) {
                    throw new IllegalStateException("Tags not bound");
                }

                @Override // net.minecraft.core.MappedRegistry.TagSet
                public Stream<HolderSet.Named<T>> getTags() {
                    throw new IllegalStateException("Tags not bound");
                }
            };
        }

        static <T> TagSet<T> fromMap(final Map<TagKey<T>, HolderSet.Named<T>> tags) {
            return new TagSet<T>() { // from class: net.minecraft.core.MappedRegistry.TagSet.2
                @Override // net.minecraft.core.MappedRegistry.TagSet
                public boolean isBound() {
                    return true;
                }

                @Override // net.minecraft.core.MappedRegistry.TagSet
                public Optional<HolderSet.Named<T>> get(final TagKey<T> id) {
                    return Optional.ofNullable((HolderSet.Named) tags.get(id));
                }

                @Override // net.minecraft.core.MappedRegistry.TagSet
                public void forEach(final BiConsumer<? super TagKey<T>, ? super HolderSet.Named<T>> action) {
                    tags.forEach(action);
                }

                @Override // net.minecraft.core.MappedRegistry.TagSet
                public Stream<HolderSet.Named<T>> getTags() {
                    return tags.values().stream();
                }
            };
        }
    }
}
