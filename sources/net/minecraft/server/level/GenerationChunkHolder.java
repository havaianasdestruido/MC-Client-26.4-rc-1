package net.minecraft.server.level;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicReferenceArray;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.util.StaticCache2D;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkStep;

/* loaded from: client (1).jar:net/minecraft/server/level/GenerationChunkHolder.class */
public abstract class GenerationChunkHolder {
    private static final List<ChunkStatus> CHUNK_STATUSES = ChunkStatus.getStatusList();
    private static final ChunkResult<ChunkAccess> NOT_DONE_YET = ChunkResult.error("Not done yet");
    public static final ChunkResult<ChunkAccess> UNLOADED_CHUNK = ChunkResult.error("Unloaded chunk");
    public static final CompletableFuture<ChunkResult<ChunkAccess>> UNLOADED_CHUNK_FUTURE = CompletableFuture.completedFuture(UNLOADED_CHUNK);
    protected final ChunkPos pos;
    private volatile ChunkStatus highestAllowedStatus;
    private final AtomicReference<ChunkStatus> startedWork = new AtomicReference<>();
    private final AtomicReferenceArray<CompletableFuture<ChunkResult<ChunkAccess>>> futures = new AtomicReferenceArray<>(CHUNK_STATUSES.size());
    private final AtomicReference<ChunkGenerationTask> task = new AtomicReference<>();
    private final AtomicInteger generationRefCount = new AtomicInteger();
    private volatile CompletableFuture<Void> generationSaveSyncFuture = CompletableFuture.completedFuture(null);

    protected abstract void addSaveDependency(final CompletableFuture<?> sync);

    public abstract int getTicketLevel();

    public abstract int getQueueLevel();

    public GenerationChunkHolder(final ChunkPos pos) {
        this.pos = pos;
        if (!pos.isValid()) {
            throw new IllegalStateException("Trying to create chunk out of reasonable bounds: " + String.valueOf(pos));
        }
    }

    public CompletableFuture<ChunkResult<ChunkAccess>> scheduleChunkGenerationTask(final ChunkStatus status, final ChunkMap scheduler) {
        if (isStatusDisallowed(status)) {
            return UNLOADED_CHUNK_FUTURE;
        }
        CompletableFuture<ChunkResult<ChunkAccess>> future = getOrCreateFuture(status);
        if (future.isDone()) {
            return future;
        }
        ChunkGenerationTask task = this.task.get();
        if (task == null || status.isAfter(task.targetStatus)) {
            rescheduleChunkTask(scheduler, status);
        }
        return future;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public CompletableFuture<ChunkResult<ChunkAccess>> applyStep(final ChunkStep step, final GeneratingChunkMap chunkMap, final StaticCache2D<GenerationChunkHolder> cache) {
        if (isStatusDisallowed(step.targetStatus())) {
            return UNLOADED_CHUNK_FUTURE;
        }
        if (acquireStatusBump(step.targetStatus())) {
            return chunkMap.applyStep(this, step, cache).handle(chunk, exception -> {
                if (exception != null) {
                    ChunkAccess latestChunk = getLatestChunk();
                    CrashReport report = CrashReport.forThrowable(exception, "Exception chunk generation/loading");
                    CrashReportCategory chunkBeingLoaded = report.addCategory("Chunk being loaded");
                    chunkBeingLoaded.setDetail(DefaultVertexFormat.POSITION_SEMANTIC_NAME, this.pos);
                    chunkBeingLoaded.setDetail("Target Status", step.targetStatus());
                    if (latestChunk != null) {
                        chunkBeingLoaded.setDetail("Persisted Status", latestChunk.getPersistedStatus());
                        chunkBeingLoaded.setDetail("Retrogen", latestChunk.getRetroGen());
                        chunkBeingLoaded.setDetail("Has BlendingData", Boolean.valueOf(latestChunk.isOldNoiseGeneration()));
                    }
                    BlockableEventLoop.relayDelayCrash(report);
                } else {
                    completeFuture(step.targetStatus(), chunk);
                }
                return ChunkResult.of(chunk);
            });
        }
        return getOrCreateFuture(step.targetStatus());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void updateHighestAllowedStatus(final ChunkMap scheduler) {
        ChunkStatus oldStatus = this.highestAllowedStatus;
        ChunkStatus newStatus = ChunkLevel.generationStatus(getTicketLevel());
        this.highestAllowedStatus = newStatus;
        boolean statusDropped = oldStatus != null && (newStatus == null || newStatus.isBefore(oldStatus));
        if (statusDropped) {
            failAndClearPendingFuturesBetween(newStatus, oldStatus);
            if (this.task.get() != null) {
                rescheduleChunkTask(scheduler, findHighestStatusWithPendingFuture(newStatus));
            }
        }
    }

    public void replaceProtoChunk(final ImposterProtoChunk chunk) {
        CompletableFuture<ChunkResult<ChunkAccess>> imposterFuture = CompletableFuture.completedFuture(ChunkResult.of(chunk));
        for (int i = 0; i < this.futures.length() - 1; i++) {
            CompletableFuture<ChunkResult<ChunkAccess>> future = this.futures.get(i);
            Objects.requireNonNull(future);
            ChunkAccess maybeProtoChunk = future.getNow(NOT_DONE_YET).orElse(null);
            if (maybeProtoChunk instanceof ProtoChunk) {
                if (!this.futures.compareAndSet(i, future, imposterFuture)) {
                    throw new IllegalStateException("Future changed by other thread while trying to replace it");
                }
            } else {
                throw new IllegalStateException("Trying to replace a ProtoChunk, but found " + String.valueOf(maybeProtoChunk));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void removeTask(final ChunkGenerationTask task) {
        this.task.compareAndSet(task, null);
    }

    private void rescheduleChunkTask(final ChunkMap scheduler, final ChunkStatus status) {
        ChunkGenerationTask newTask;
        if (status != null) {
            newTask = scheduler.scheduleGenerationTask(status, getPos());
        } else {
            newTask = null;
        }
        ChunkGenerationTask oldTask = this.task.getAndSet(newTask);
        if (oldTask != null) {
            oldTask.markForCancellation();
        }
    }

    private CompletableFuture<ChunkResult<ChunkAccess>> getOrCreateFuture(final ChunkStatus status) {
        if (isStatusDisallowed(status)) {
            return UNLOADED_CHUNK_FUTURE;
        }
        int index = status.getIndex();
        CompletableFuture<ChunkResult<ChunkAccess>> future = this.futures.get(index);
        while (future == null) {
            CompletableFuture<ChunkResult<ChunkAccess>> newValue = new CompletableFuture<>();
            future = (CompletableFuture) this.futures.compareAndExchange(index, null, newValue);
            if (future == null) {
                if (isStatusDisallowed(status)) {
                    failAndClearPendingFuture(index, newValue);
                    return UNLOADED_CHUNK_FUTURE;
                }
                return newValue;
            }
        }
        return future;
    }

    private void failAndClearPendingFuturesBetween(final ChunkStatus fromExclusive, final ChunkStatus toInclusive) {
        int start = fromExclusive == null ? 0 : fromExclusive.getIndex() + 1;
        int end = toInclusive.getIndex();
        for (int i = start; i <= end; i++) {
            CompletableFuture<ChunkResult<ChunkAccess>> previous = this.futures.get(i);
            if (previous != null) {
                failAndClearPendingFuture(i, previous);
            }
        }
    }

    private void failAndClearPendingFuture(final int index, final CompletableFuture<ChunkResult<ChunkAccess>> previous) {
        if (previous.complete(UNLOADED_CHUNK) && !this.futures.compareAndSet(index, previous, null)) {
            throw new IllegalStateException("Nothing else should replace the future here");
        }
    }

    private void completeFuture(final ChunkStatus status, final ChunkAccess chunk) {
        ChunkResult<ChunkAccess> result = ChunkResult.of(chunk);
        int index = status.getIndex();
        while (true) {
            CompletableFuture<ChunkResult<ChunkAccess>> future = this.futures.get(index);
            if (future == null) {
                if (this.futures.compareAndSet(index, null, CompletableFuture.completedFuture(result))) {
                    return;
                }
            } else if (future.complete(result)) {
                return;
            } else {
                if (future.getNow(NOT_DONE_YET).isSuccess()) {
                    throw new IllegalStateException("Trying to complete a future but found it to be completed successfully already");
                }
                Thread.yield();
            }
        }
    }

    private ChunkStatus findHighestStatusWithPendingFuture(final ChunkStatus newStatus) {
        if (newStatus == null) {
            return null;
        }
        ChunkStatus highestStatus = newStatus;
        ChunkStatus alreadyStarted = this.startedWork.get();
        while (true) {
            if (alreadyStarted == null || highestStatus.isAfter(alreadyStarted)) {
                if (this.futures.get(highestStatus.getIndex()) != null) {
                    return highestStatus;
                }
                if (highestStatus != ChunkStatus.EMPTY) {
                    highestStatus = highestStatus.getParent();
                } else {
                    return null;
                }
            } else {
                return null;
            }
        }
    }

    private boolean acquireStatusBump(final ChunkStatus status) {
        ChunkStatus parent = status == ChunkStatus.EMPTY ? null : status.getParent();
        ChunkStatus previousStarted = (ChunkStatus) this.startedWork.compareAndExchange(parent, status);
        if (previousStarted == parent) {
            return true;
        }
        if (previousStarted == null || status.isAfter(previousStarted)) {
            throw new IllegalStateException("Unexpected last startedWork status: " + String.valueOf(previousStarted) + " while trying to start: " + String.valueOf(status));
        }
        return false;
    }

    private boolean isStatusDisallowed(final ChunkStatus status) {
        ChunkStatus highestAllowedStatus = this.highestAllowedStatus;
        return highestAllowedStatus == null || status.isAfter(highestAllowedStatus);
    }

    public void increaseGenerationRefCount() {
        if (this.generationRefCount.getAndIncrement() == 0) {
            this.generationSaveSyncFuture = new CompletableFuture<>();
            addSaveDependency(this.generationSaveSyncFuture);
        }
    }

    public void decreaseGenerationRefCount() {
        CompletableFuture<Void> future = this.generationSaveSyncFuture;
        int newValue = this.generationRefCount.decrementAndGet();
        if (newValue == 0) {
            future.complete(null);
        }
        if (newValue < 0) {
            throw new IllegalStateException("More releases than claims. Count: " + newValue);
        }
    }

    public ChunkAccess getChunkIfPresentUnchecked(final ChunkStatus status) {
        CompletableFuture<ChunkResult<ChunkAccess>> future = this.futures.get(status.getIndex());
        if (future == null) {
            return null;
        }
        return future.getNow(NOT_DONE_YET).orElse(null);
    }

    public ChunkAccess getChunkIfPresent(final ChunkStatus status) {
        if (isStatusDisallowed(status)) {
            return null;
        }
        return getChunkIfPresentUnchecked(status);
    }

    public ChunkAccess getLatestChunk() {
        ChunkStatus status = this.startedWork.get();
        if (status == null) {
            return null;
        }
        ChunkAccess chunk = getChunkIfPresentUnchecked(status);
        if (chunk != null) {
            return chunk;
        }
        return getChunkIfPresentUnchecked(status.getParent());
    }

    public ChunkStatus getPersistedStatus() {
        CompletableFuture<ChunkResult<ChunkAccess>> future = this.futures.get(ChunkStatus.EMPTY.getIndex());
        ChunkAccess chunkAccess = future == null ? null : future.getNow(NOT_DONE_YET).orElse(null);
        if (chunkAccess == null) {
            return null;
        }
        return chunkAccess.getPersistedStatus();
    }

    public ChunkPos getPos() {
        return this.pos;
    }

    public FullChunkStatus getFullStatus() {
        return ChunkLevel.fullStatus(getTicketLevel());
    }

    @VisibleForDebug
    public List<Pair<ChunkStatus, CompletableFuture<ChunkResult<ChunkAccess>>>> getAllFutures() {
        List<Pair<ChunkStatus, CompletableFuture<ChunkResult<ChunkAccess>>>> result = new ArrayList<>();
        for (int i = 0; i < CHUNK_STATUSES.size(); i++) {
            result.add(Pair.of(CHUNK_STATUSES.get(i), this.futures.get(i)));
        }
        return result;
    }

    @VisibleForDebug
    public ChunkStatus getLatestStatus() {
        ChunkStatus status = this.startedWork.get();
        if (status == null) {
            return null;
        }
        ChunkAccess chunk = getChunkIfPresentUnchecked(status);
        if (chunk != null) {
            return status;
        }
        return status.getParent();
    }
}
