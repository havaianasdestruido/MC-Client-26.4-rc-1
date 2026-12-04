package net.minecraft.server.packs.resources;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.util.Unit;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/server/packs/resources/SimpleReloadInstance.class */
public class SimpleReloadInstance<S> implements ReloadInstance {
    private static final int PREPARATION_PROGRESS_WEIGHT = 2;
    private static final int EXTRA_RELOAD_PROGRESS_WEIGHT = 2;
    private static final int LISTENER_PROGRESS_WEIGHT = 1;
    private CompletableFuture<List<S>> allDone;
    private final Set<PreparableReloadListener> preparingListeners;
    private final int listenerCount;
    private final CompletableFuture<Unit> allPreparations = new CompletableFuture<>();
    private final AtomicInteger startedTasks = new AtomicInteger();
    private final AtomicInteger finishedTasks = new AtomicInteger();
    private final AtomicInteger startedReloads = new AtomicInteger();
    private final AtomicInteger finishedReloads = new AtomicInteger();

    /* JADX INFO: Access modifiers changed from: protected */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/packs/resources/SimpleReloadInstance$StateFactory.class */
    public interface StateFactory<S> {
        public static final StateFactory<Void> SIMPLE = currentReload, previousStep, listener, taskExecutor, reloadExecutor -> {
            return listener.reload(currentReload, taskExecutor, previousStep, reloadExecutor);
        };

        CompletableFuture<S> create(PreparableReloadListener.SharedState sharedState, PreparableReloadListener.PreparationBarrier previousStep, PreparableReloadListener listener, Executor taskExecutor, Executor reloadExecutor);
    }

    public static ReloadInstance of(final ResourceManager resourceManager, final List<PreparableReloadListener> listeners, final Executor taskExecutor, final Executor mainThreadExecutor, final CompletableFuture<Unit> initialTask) {
        SimpleReloadInstance<Void> result = new SimpleReloadInstance<>(listeners);
        result.startTasks(taskExecutor, mainThreadExecutor, resourceManager, listeners, StateFactory.SIMPLE, initialTask);
        return result;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public SimpleReloadInstance(final List<PreparableReloadListener> listeners) {
        this.listenerCount = listeners.size();
        this.preparingListeners = new HashSet(listeners);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void startTasks(final Executor taskExecutor, final Executor mainThreadExecutor, final ResourceManager resourceManager, final List<PreparableReloadListener> listeners, final StateFactory<S> stateFactory, final CompletableFuture<?> initialTask) {
        this.allDone = prepareTasks(taskExecutor, mainThreadExecutor, resourceManager, listeners, stateFactory, initialTask);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public CompletableFuture<List<S>> prepareTasks(final Executor taskExecutor, final Executor mainThreadExecutor, final ResourceManager resourceManager, final List<PreparableReloadListener> listeners, final StateFactory<S> stateFactory, final CompletableFuture<?> initialTask) {
        Executor countingTaskExecutor = r -> {
            this.startedTasks.incrementAndGet();
            taskExecutor.execute(() -> {
                r.run();
                this.finishedTasks.incrementAndGet();
            });
        };
        Executor countingReloadExecutor = r2 -> {
            this.startedReloads.incrementAndGet();
            mainThreadExecutor.execute(() -> {
                r2.run();
                this.finishedReloads.incrementAndGet();
            });
        };
        this.startedTasks.incrementAndGet();
        AtomicInteger atomicInteger = this.finishedTasks;
        Objects.requireNonNull(atomicInteger);
        initialTask.thenRun(this::incrementAndGet);
        PreparableReloadListener.SharedState sharedState = new PreparableReloadListener.SharedState(resourceManager);
        listeners.forEach(listener -> {
            listener.prepareSharedState(sharedState);
        });
        CompletableFuture<S> barrier = initialTask;
        List<CompletableFuture<S>> allSteps = new ArrayList<>();
        for (PreparableReloadListener listener2 : listeners) {
            PreparableReloadListener.PreparationBarrier barrierForCurrentTask = createBarrierForListener(listener2, barrier, mainThreadExecutor);
            CompletableFuture<S> state = stateFactory.create(sharedState, barrierForCurrentTask, listener2, countingTaskExecutor, countingReloadExecutor);
            allSteps.add(state);
            barrier = state;
        }
        return Util.sequenceFailFast(allSteps);
    }

    private PreparableReloadListener.PreparationBarrier createBarrierForListener(final PreparableReloadListener listener, final CompletableFuture<?> previousBarrier, final Executor mainThreadExecutor) {
        return new PreparableReloadListener.PreparationBarrier(this) { // from class: net.minecraft.server.packs.resources.SimpleReloadInstance.1
            final /* synthetic */ SimpleReloadInstance this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.server.packs.resources.PreparableReloadListener.PreparationBarrier
            public <T> CompletableFuture<T> wait(final T t) {
                Executor executor = mainThreadExecutor;
                PreparableReloadListener preparableReloadListener = listener;
                executor.execute(() -> {
                    this.this$0.preparingListeners.remove(preparableReloadListener);
                    if (this.this$0.preparingListeners.isEmpty()) {
                        this.this$0.allPreparations.complete(Unit.INSTANCE);
                    }
                });
                return (CompletableFuture<T>) this.this$0.allPreparations.thenCombine((CompletionStage) previousBarrier, v1, v2 -> {
                    return t;
                });
            }
        };
    }

    @Override // net.minecraft.server.packs.resources.ReloadInstance
    public CompletableFuture<?> done() {
        return (CompletableFuture) Objects.requireNonNull(this.allDone, "not started");
    }

    @Override // net.minecraft.server.packs.resources.ReloadInstance
    public float getActualProgress() {
        int preparationsDone = this.listenerCount - this.preparingListeners.size();
        float doneCount = weightProgress(this.finishedTasks.get(), this.finishedReloads.get(), preparationsDone);
        float totalCount = weightProgress(this.startedTasks.get(), this.startedReloads.get(), this.listenerCount);
        return doneCount / totalCount;
    }

    private static int weightProgress(final int preparationTasks, final int reloadTasks, final int listeners) {
        return (preparationTasks * 2) + (reloadTasks * 2) + (listeners * 1);
    }

    public static ReloadInstance create(final ResourceManager resourceManager, final List<PreparableReloadListener> listeners, final Executor backgroundExecutor, final Executor mainThreadExecutor, final CompletableFuture<Unit> initialTask, final boolean enableProfiling) {
        if (enableProfiling) {
            return ProfiledReloadInstance.of(resourceManager, listeners, backgroundExecutor, mainThreadExecutor, initialTask);
        }
        return of(resourceManager, listeners, backgroundExecutor, mainThreadExecutor, initialTask);
    }
}
