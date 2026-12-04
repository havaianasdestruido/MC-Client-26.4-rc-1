package net.minecraft.core.registries;

import com.mojang.serialization.Lifecycle;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.Cloner;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import org.apache.commons.lang3.mutable.MutableObject;

/* loaded from: client (1).jar:net/minecraft/core/registries/PatchedRegistry.class */
public class PatchedRegistry<T> implements HolderLookup.RegistryLookup<T> {
    private final ResourceKey<? extends Registry<? extends T>> key;
    private final Lifecycle lifecycle;
    private final Map<ResourceKey<T>, Holder.Reference<T>> entries = new HashMap();

    private PatchedRegistry(final ResourceKey<? extends Registry<? extends T>> key, final Lifecycle lifecycle) {
        this.key = key;
        this.lifecycle = lifecycle;
    }

    @Override // net.minecraft.core.HolderLookup.RegistryLookup
    public ResourceKey<? extends Registry<? extends T>> key() {
        return this.key;
    }

    @Override // net.minecraft.core.HolderLookup.RegistryLookup
    public Lifecycle registryLifecycle() {
        return this.lifecycle;
    }

    @Override // net.minecraft.core.HolderLookup
    public Stream<Holder.Reference<T>> listElements() {
        return this.entries.values().stream();
    }

    @Override // net.minecraft.core.HolderGetter
    public Optional<Holder.Reference<T>> get(final ResourceKey<T> id) {
        return Optional.ofNullable(this.entries.get(id));
    }

    @Override // net.minecraft.core.HolderLookup
    public Stream<HolderSet.Named<T>> listTags() {
        throw new UnsupportedOperationException("Tags cloning is not supported");
    }

    @Override // net.minecraft.core.HolderGetter
    public Optional<HolderSet.Named<T>> get(final TagKey<T> id) {
        return Optional.of(HolderSet.emptyNamed(this, id));
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/core/registries/PatchedRegistry$LazyHolder.class */
    public static class LazyHolder<T> extends Holder.Reference<T> {
        private Supplier<T> supplier;

        protected LazyHolder(final HolderOwner<T> owner, final ResourceKey<T> key) {
            super(Holder.Reference.Type.STAND_ALONE, owner, key, null);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.core.Holder.Reference
        public void bindValue(final T value) {
            super.bindValue(value);
            this.supplier = null;
        }

        @Override // net.minecraft.core.Holder.Reference, net.minecraft.core.Holder
        public T value() {
            if (this.supplier != null) {
                bindValue(this.supplier.get());
            }
            return (T) super.value();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static <T> HolderLookup.RegistryLookup<T> createLazyFullPatchedRegistries(final Cloner.Factory clonerFactory, final ResourceKey<? extends Registry<? extends T>> registryKey, final HolderLookup.Provider baseProvider, final HolderLookup.Provider patchProvider, final MutableObject<HolderLookup.Provider> clonedRegistriesProvider) {
        Cloner<T> cloner = clonerFactory.cloner(registryKey);
        if (cloner == null) {
            throw new NullPointerException("No cloner for " + String.valueOf(registryKey.identifier()));
        }
        HolderLookup.RegistryLookup<T> patchContents = patchProvider.lookupOrThrow((ResourceKey) registryKey);
        HolderLookup.RegistryLookup<T> baseContents = baseProvider.lookupOrThrow((ResourceKey) registryKey);
        Lifecycle lifecycle = patchContents.registryLifecycle().add(baseContents.registryLifecycle());
        PatchedRegistry<T> result = new PatchedRegistry<>(registryKey, lifecycle);
        patchContents.listElements().forEach(elementHolder -> {
            ResourceKey<T> elementKey = elementHolder.key();
            LazyHolder<T> holder = new LazyHolder<>(result, elementKey);
            ((LazyHolder) holder).supplier = () -> {
                return cloner.clone(elementHolder.value(), patchProvider, (HolderGetter.Provider) clonedRegistriesProvider.get());
            };
            result.entries.put(elementKey, holder);
        });
        baseContents.listElements().forEach(elementHolder2 -> {
            ResourceKey<T> elementKey = elementHolder2.key();
            result.entries.computeIfAbsent(elementKey, key -> {
                LazyHolder<T> holder = new LazyHolder<>(result, elementKey);
                ((LazyHolder) holder).supplier = () -> {
                    return cloner.clone(elementHolder2.value(), baseProvider, (HolderGetter.Provider) clonedRegistriesProvider.get());
                };
                return holder;
            });
        });
        return result;
    }

    public static HolderLookup.Provider applyPatches(final HolderLookup.Provider context, final HolderLookup.Provider baseRegistries, final HolderLookup.Provider patchRegistries, final Cloner.Factory clonerFactory, final Set<ResourceKey<? extends Registry<?>>> registriesToClone) {
        MutableObject<HolderLookup.Provider> resultHolder = new MutableObject<>();
        List<HolderLookup.RegistryLookup<?>> lazyFullRegistries = (List) registriesToClone.stream().map(registryKey -> {
            return createLazyFullPatchedRegistries(clonerFactory, registryKey, baseRegistries, patchRegistries, resultHolder);
        }).collect(Collectors.toUnmodifiableList());
        HolderLookup.Provider result = HolderLookup.Provider.create(Stream.concat(context.listRegistries(), lazyFullRegistries.stream()));
        resultHolder.setValue(result);
        return result;
    }
}
