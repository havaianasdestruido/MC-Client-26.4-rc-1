package net.minecraft.util.thread;

import java.lang.Runnable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/* loaded from: client (1).jar:net/minecraft/util/thread/TaskScheduler.class */
public interface TaskScheduler<R extends Runnable> extends AutoCloseable {
    String name();

    void schedule(final R r);

    R wrapRunnable(final Runnable runnable);

    @Override // java.lang.AutoCloseable
    default void close() {
    }

    default <Source> CompletableFuture<Source> scheduleWithResult(final Consumer<CompletableFuture<Source>> futureConsumer) {
        CompletableFuture<Source> future = new CompletableFuture<>();
        schedule(wrapRunnable(() -> {
            futureConsumer.accept(future);
        }));
        return future;
    }

    static TaskScheduler<Runnable> wrapExecutor(final String name, final Executor executor) {
        return new TaskScheduler<Runnable>() { // from class: net.minecraft.util.thread.TaskScheduler.1
            @Override // net.minecraft.util.thread.TaskScheduler
            public String name() {
                return name;
            }

            @Override // net.minecraft.util.thread.TaskScheduler
            public void schedule(final Runnable runnable) {
                executor.execute(runnable);
            }

            @Override // net.minecraft.util.thread.TaskScheduler
            public Runnable wrapRunnable(final Runnable runnable) {
                return runnable;
            }

            public String toString() {
                return name;
            }
        };
    }
}
