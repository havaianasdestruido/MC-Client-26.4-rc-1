package net.minecraft.resources;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.RegistryLoadTask;
import net.minecraft.server.packs.repository.KnownPack;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagLoader;
import net.minecraft.util.Util;
import net.minecraft.util.thread.ParallelMapTransform;

/* loaded from: client (1).jar:net/minecraft/resources/ResourceManagerRegistryLoadTask.class */
public class ResourceManagerRegistryLoadTask<T> extends RegistryLoadTask<T> {
    private static final Function<Optional<KnownPack>, RegistrationInfo> REGISTRATION_INFO_CACHE = Util.memoize(knownPack -> {
        Lifecycle lifecycle = (Lifecycle) knownPack.map((v0) -> {
            return v0.isVanilla();
        }).map(bool -> {
            return Lifecycle.stable();
        }).orElse(Lifecycle.experimental());
        return new RegistrationInfo(knownPack, lifecycle);
    });
    private final ResourceManager resourceManager;

    public ResourceManagerRegistryLoadTask(final RegistryDataLoader.RegistryData<T> data, final Lifecycle lifecycle, final Map<ResourceKey<?>, Exception> loadingErrors, final ResourceManager resourceManager) {
        super(data, lifecycle, loadingErrors);
        this.resourceManager = resourceManager;
    }

    @Override // net.minecraft.resources.RegistryLoadTask
    public CompletableFuture<?> load(final HolderGetter.Provider context, final Executor executor) {
        FileToIdConverter lister = FileToIdConverter.registry(registryKey());
        return CompletableFuture.supplyAsync(() -> {
            return lister.listMatchingResources(this.resourceManager);
        }, executor).thenCompose(registryResources -> {
            RegistryOps<JsonElement> ops = context.createSerializationContext(JsonOps.INSTANCE);
            return ParallelMapTransform.schedule(registryResources, resourceId, thunk -> {
                ResourceKey<T> elementKey = ResourceKey.create(registryKey(), lister.fileToId(resourceId));
                RegistrationInfo registrationInfo = REGISTRATION_INFO_CACHE.apply(thunk.knownPackInfo());
                return new RegistryLoadTask.PendingRegistration(elementKey, RegistryLoadTask.PendingRegistration.loadFromResource(this.data.elementCodec(), ops, elementKey, thunk), registrationInfo);
            }, executor);
        }).thenAcceptAsync((Consumer) loadedEntries -> {
            registerElements(loadedEntries.entrySet().stream().sorted(Map.Entry.comparingByKey()).map((v0) -> {
                return v0.getValue();
            }));
            TagLoader.ElementLookup<Holder<T>> tagElementLookup = TagLoader.ElementLookup.fromGetters(registryKey(), this.concurrentRegistrationGetter, readOnlyRegistry());
            Map<TagKey<T>, List<Holder<T>>> pendingTags = TagLoader.loadTagsForRegistry(this.resourceManager, registryKey(), tagElementLookup);
            registerTags(pendingTags);
        }, executor);
    }
}
