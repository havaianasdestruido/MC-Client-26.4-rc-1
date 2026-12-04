package net.minecraft.server.packs.resources;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;

/* loaded from: client (1).jar:net/minecraft/server/packs/resources/SimplePreparableReloadListener.class */
public abstract class SimplePreparableReloadListener<T> implements PreparableReloadListener {
    protected abstract T prepare(final ResourceManager manager, final ProfilerFiller profiler);

    protected abstract void apply(final T preparations, final ResourceManager manager, final ProfilerFiller profiler);

    @Override // net.minecraft.server.packs.resources.PreparableReloadListener
    public final CompletableFuture<Void> reload(final PreparableReloadListener.SharedState currentReload, final Executor taskExecutor, final PreparableReloadListener.PreparationBarrier preparationBarrier, final Executor reloadExecutor) {
        ResourceManager manager = currentReload.resourceManager();
        CompletableFuture supplyAsync = CompletableFuture.supplyAsync(() -> {
            return prepare(manager, Profiler.get());
        }, taskExecutor);
        Objects.requireNonNull(preparationBarrier);
        return supplyAsync.thenCompose(this::wait).thenAcceptAsync((Consumer) preparations -> {
            apply(preparations, manager, Profiler.get());
        }, reloadExecutor);
    }
}
