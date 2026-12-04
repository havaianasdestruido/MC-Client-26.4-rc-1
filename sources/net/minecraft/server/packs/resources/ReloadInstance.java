package net.minecraft.server.packs.resources;

import java.util.concurrent.CompletableFuture;

/* loaded from: client (1).jar:net/minecraft/server/packs/resources/ReloadInstance.class */
public interface ReloadInstance {
    CompletableFuture<?> done();

    float getActualProgress();

    default boolean isDone() {
        return done().isDone();
    }

    default void checkExceptions() {
        CompletableFuture<?> done = done();
        if (done.isCompletedExceptionally()) {
            done.join();
        }
    }
}
