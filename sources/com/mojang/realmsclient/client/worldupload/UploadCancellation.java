package com.mojang.realmsclient.client.worldupload;

import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;

/* loaded from: client (1).jar:com/mojang/realmsclient/client/worldupload/UploadCancellation.class */
public final class UploadCancellation {
    private final AtomicBoolean cancelled = new AtomicBoolean();
    private final Set<CompletableFuture<?>> activeRequests = ConcurrentHashMap.newKeySet();

    public void cancel() {
        if (!this.cancelled.compareAndSet(false, true)) {
            return;
        }
        this.activeRequests.forEach(request -> {
            request.cancel(true);
        });
    }

    public boolean isCancelled() {
        return this.cancelled.get();
    }

    public void throwIfCancelled() {
        if (isCancelled()) {
            throw new RealmsUploadCanceledException();
        }
    }

    public <T> T join(final CompletableFuture<T> request) {
        return (T) await(request, null);
    }

    public <T> T join(final CompletableFuture<T> request, final Duration timeout) {
        if (timeout.isZero() || timeout.isNegative()) {
            throw new IllegalArgumentException("Upload timeout must be positive");
        }
        return (T) await(request, timeout);
    }

    private <T> T await(final CompletableFuture<T> request, final Duration timeout) {
        this.activeRequests.add(request);
        if (isCancelled()) {
            request.cancel(true);
        }
        try {
            try {
                try {
                    try {
                        T join = timeout == null ? request.join() : request.get(TimeUnit.NANOSECONDS.convert(timeout), TimeUnit.NANOSECONDS);
                        this.activeRequests.remove(request);
                        return join;
                    } catch (CancellationException e) {
                        throw new RealmsUploadCanceledException();
                    } catch (TimeoutException e2) {
                        request.cancel(true);
                        throwIfCancelled();
                        HttpTimeoutException timeoutException = new HttpTimeoutException("Realms upload request timed out");
                        timeoutException.initCause(e2);
                        throw new CompletionException((Throwable) timeoutException);
                    }
                } catch (InterruptedException e3) {
                    Thread.currentThread().interrupt();
                    request.cancel(true);
                    throw new RealmsUploadCanceledException();
                }
            } catch (ExecutionException e4) {
                throw new CompletionException(e4.getCause());
            }
        } catch (Throwable th) {
            this.activeRequests.remove(request);
            throw th;
        }
    }
}
