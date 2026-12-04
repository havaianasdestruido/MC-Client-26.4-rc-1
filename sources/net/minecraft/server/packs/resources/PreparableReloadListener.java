package net.minecraft.server.packs.resources;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/server/packs/resources/PreparableReloadListener.class */
public interface PreparableReloadListener {

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/packs/resources/PreparableReloadListener$PreparationBarrier.class */
    public interface PreparationBarrier {
        <T> CompletableFuture<T> wait(T t);
    }

    /* loaded from: client (1).jar:net/minecraft/server/packs/resources/PreparableReloadListener$StateKey.class */
    public static final class StateKey<T> {
    }

    CompletableFuture<Void> reload(SharedState currentReload, Executor taskExecutor, PreparationBarrier preparationBarrier, Executor reloadExecutor);

    default void prepareSharedState(final SharedState currentReload) {
    }

    default String getName() {
        return getClass().getSimpleName();
    }

    /* loaded from: client (1).jar:net/minecraft/server/packs/resources/PreparableReloadListener$SharedState.class */
    public static final class SharedState {
        private final ResourceManager manager;
        private final Map<StateKey<?>, Object> state = new IdentityHashMap();

        public SharedState(final ResourceManager manager) {
            this.manager = manager;
        }

        public ResourceManager resourceManager() {
            return this.manager;
        }

        public <T> void set(final StateKey<T> key, final T value) {
            this.state.put(key, value);
        }

        public <T> T get(final StateKey<T> key) {
            return (T) Objects.requireNonNull(this.state.get(key));
        }
    }
}
