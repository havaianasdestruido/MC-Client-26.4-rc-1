package net.minecraft.util;

import com.mojang.logging.LogUtils;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import org.slf4j.Logger;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/util/TaskChainer.class */
public interface TaskChainer {
    public static final Logger LOGGER = LogUtils.getLogger();

    <T> void append(CompletableFuture<T> preparation, Consumer<T> chainedTask);

    static TaskChainer immediate(final Executor executor) {
        return new TaskChainer() { // from class: net.minecraft.util.TaskChainer.1
            /* JADX WARN: Multi-variable type inference failed */
            @Override // net.minecraft.util.TaskChainer
            public <T> void append(final CompletableFuture<T> preparation, final Consumer<T> chainedTask) {
                preparation.thenAcceptAsync((Consumer) chainedTask, executor).exceptionally(e -> {
                    LOGGER.error("Task failed", e);
                    return null;
                });
            }
        };
    }

    default void append(final Runnable task) {
        append(CompletableFuture.completedFuture(null), ignored -> {
            task.run();
        });
    }
}
