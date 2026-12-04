package net.minecraft.util;

import com.mojang.logging.LogUtils;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/util/FutureChain.class */
public class FutureChain implements TaskChainer, AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private CompletableFuture<?> head = CompletableFuture.completedFuture(null);
    private final Executor executor;
    private volatile boolean closed;

    public FutureChain(final Executor executor) {
        this.executor = executor;
    }

    @Override // net.minecraft.util.TaskChainer
    public <T> void append(final CompletableFuture<T> preparation, final Consumer<T> chainedTask) {
        this.head = this.head.thenCombine((CompletionStage) preparation, ignored, value -> {
            return value;
        }).thenAcceptAsync((Consumer<? super V>) value2 -> {
            if (!this.closed) {
                chainedTask.accept(value2);
            }
        }, this.executor).exceptionally(t -> {
            if (t instanceof CompletionException) {
                CompletionException c = (CompletionException) t;
                t = c.getCause();
            }
            if (t instanceof CancellationException) {
                CancellationException c2 = (CancellationException) t;
                throw c2;
            }
            LOGGER.error("Chain link failed, continuing to next one", t);
            return null;
        });
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.closed = true;
    }
}
