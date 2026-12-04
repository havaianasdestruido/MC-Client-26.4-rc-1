package net.minecraft.server.packs.resources;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.util.Unit;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;

/* loaded from: client (1).jar:net/minecraft/server/packs/resources/ResourceManagerReloadListener.class */
public interface ResourceManagerReloadListener extends PreparableReloadListener {
    void onResourceManagerReload(ResourceManager resourceManager);

    @Override // net.minecraft.server.packs.resources.PreparableReloadListener
    default CompletableFuture<Void> reload(final PreparableReloadListener.SharedState currentReload, final Executor taskExecutor, final PreparableReloadListener.PreparationBarrier preparationBarrier, final Executor reloadExecutor) {
        ResourceManager manager = currentReload.resourceManager();
        return preparationBarrier.wait((PreparableReloadListener.PreparationBarrier) Unit.INSTANCE).thenRunAsync(() -> {
            ProfilerFiller reloadProfiler = Profiler.get();
            reloadProfiler.push(VibrationSystem.Data.NBT_TAG_KEY);
            onResourceManagerReload(manager);
            reloadProfiler.pop();
        }, reloadExecutor);
    }
}
