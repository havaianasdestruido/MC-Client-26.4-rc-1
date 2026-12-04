package net.minecraft.server.level;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import net.minecraft.util.StaticCache2D;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.Zone;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkDependencies;
import net.minecraft.world.level.chunk.status.ChunkPyramid;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/* loaded from: client (1).jar:net/minecraft/server/level/ChunkGenerationTask.class */
public class ChunkGenerationTask {
    private final GeneratingChunkMap chunkMap;
    private final ChunkPos pos;
    public final ChunkStatus targetStatus;
    private volatile boolean markedForCancellation;
    private final StaticCache2D<GenerationChunkHolder> cache;
    private boolean needsGeneration;
    private ChunkStatus scheduledStatus = null;
    private final List<CompletableFuture<ChunkResult<ChunkAccess>>> scheduledLayer = new ArrayList();

    private ChunkGenerationTask(final GeneratingChunkMap chunkMap, final ChunkStatus targetStatus, final ChunkPos pos, final StaticCache2D<GenerationChunkHolder> cache) {
        this.chunkMap = chunkMap;
        this.targetStatus = targetStatus;
        this.pos = pos;
        this.cache = cache;
    }

    public static ChunkGenerationTask create(final GeneratingChunkMap chunkMap, final ChunkStatus targetStatus, final ChunkPos pos) {
        int worstCaseRadius = ChunkPyramid.GENERATION_PYRAMID.getStepTo(targetStatus).getAccumulatedRadiusOf(ChunkStatus.EMPTY);
        StaticCache2D<GenerationChunkHolder> cache = StaticCache2D.create(pos.x(), pos.z(), worstCaseRadius, x, z -> {
            return chunkMap.acquireGeneration(ChunkPos.pack(x, z));
        });
        return new ChunkGenerationTask(chunkMap, targetStatus, pos, cache);
    }

    public CompletableFuture<?> runUntilWait() {
        while (true) {
            CompletableFuture<?> waitingFor = waitForScheduledLayer();
            if (waitingFor != null) {
                return waitingFor;
            }
            if (this.markedForCancellation || this.scheduledStatus == this.targetStatus) {
                break;
            }
            scheduleNextLayer();
        }
        releaseClaim();
        return null;
    }

    private void scheduleNextLayer() {
        ChunkStatus statusToSchedule;
        if (this.scheduledStatus == null) {
            statusToSchedule = ChunkStatus.EMPTY;
        } else if (!this.needsGeneration && this.scheduledStatus == ChunkStatus.EMPTY && !canLoadWithoutGeneration()) {
            this.needsGeneration = true;
            statusToSchedule = ChunkStatus.EMPTY;
        } else {
            statusToSchedule = ChunkStatus.getStatusList().get(this.scheduledStatus.getIndex() + 1);
        }
        scheduleLayer(statusToSchedule, this.needsGeneration);
        this.scheduledStatus = statusToSchedule;
    }

    public void markForCancellation() {
        this.markedForCancellation = true;
    }

    private void releaseClaim() {
        GenerationChunkHolder chunkHolder = this.cache.get(this.pos);
        chunkHolder.removeTask(this);
        StaticCache2D<GenerationChunkHolder> staticCache2D = this.cache;
        GeneratingChunkMap generatingChunkMap = this.chunkMap;
        Objects.requireNonNull(generatingChunkMap);
        staticCache2D.forEach(this::releaseGeneration);
    }

    private boolean canLoadWithoutGeneration() {
        if (this.targetStatus == ChunkStatus.EMPTY) {
            return true;
        }
        ChunkStatus highestGeneratedStatus = this.cache.get(this.pos).getPersistedStatus();
        if (highestGeneratedStatus == null || highestGeneratedStatus.isBefore(this.targetStatus)) {
            return false;
        }
        ChunkDependencies dependencies = ChunkPyramid.LOADING_PYRAMID.getStepTo(this.targetStatus).accumulatedDependencies();
        int range = dependencies.getRadius();
        for (int x = this.pos.x() - range; x <= this.pos.x() + range; x++) {
            for (int z = this.pos.z() - range; z <= this.pos.z() + range; z++) {
                int distance = this.pos.getChessboardDistance(x, z);
                ChunkStatus requiredStatus = dependencies.get(distance);
                ChunkStatus persistedStatus = this.cache.get(x, z).getPersistedStatus();
                if (persistedStatus == null || persistedStatus.isBefore(requiredStatus)) {
                    return false;
                }
            }
        }
        return true;
    }

    public GenerationChunkHolder getCenter() {
        return this.cache.get(this.pos);
    }

    private void scheduleLayer(final ChunkStatus status, final boolean needsGeneration) {
        Zone zone = Profiler.get().zone("scheduleLayer");
        try {
            Objects.requireNonNull(status);
            zone.addText(this::getName);
            int radius = getRadiusForLayer(status, needsGeneration);
            for (int x = this.pos.x() - radius; x <= this.pos.x() + radius; x++) {
                for (int z = this.pos.z() - radius; z <= this.pos.z() + radius; z++) {
                    GenerationChunkHolder chunkHolder = this.cache.get(x, z);
                    if (this.markedForCancellation || !scheduleChunkInLayer(status, needsGeneration, chunkHolder)) {
                        if (zone != null) {
                            zone.close();
                            return;
                        } else {
                            return;
                        }
                    }
                }
            }
            if (zone != null) {
                zone.close();
            }
        } catch (Throwable th) {
            if (zone != null) {
                try {
                    zone.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    private int getRadiusForLayer(final ChunkStatus status, final boolean needsGeneration) {
        ChunkPyramid pyramid = needsGeneration ? ChunkPyramid.GENERATION_PYRAMID : ChunkPyramid.LOADING_PYRAMID;
        return pyramid.getStepTo(this.targetStatus).getAccumulatedRadiusOf(status);
    }

    private boolean scheduleChunkInLayer(final ChunkStatus status, final boolean needsGeneration, final GenerationChunkHolder chunkHolder) {
        ChunkStatus persistedStatus = chunkHolder.getPersistedStatus();
        boolean generate = persistedStatus != null && status.isAfter(persistedStatus);
        ChunkPyramid pyramid = generate ? ChunkPyramid.GENERATION_PYRAMID : ChunkPyramid.LOADING_PYRAMID;
        if (generate && !needsGeneration) {
            throw new IllegalStateException("Can't load chunk, but didn't expect to need to generate");
        }
        CompletableFuture<ChunkResult<ChunkAccess>> future = chunkHolder.applyStep(pyramid.getStepTo(status), this.chunkMap, this.cache);
        ChunkResult<ChunkAccess> now = future.getNow(null);
        if (now == null) {
            this.scheduledLayer.add(future);
            return true;
        } else if (now.isSuccess()) {
            return true;
        } else {
            markForCancellation();
            return false;
        }
    }

    private CompletableFuture<?> waitForScheduledLayer() {
        while (!this.scheduledLayer.isEmpty()) {
            CompletableFuture<ChunkResult<ChunkAccess>> lastFuture = (CompletableFuture) this.scheduledLayer.getLast();
            ChunkResult<ChunkAccess> resultNow = lastFuture.getNow(null);
            if (resultNow == null) {
                return lastFuture;
            }
            this.scheduledLayer.removeLast();
            if (!resultNow.isSuccess()) {
                markForCancellation();
            }
        }
        return null;
    }
}
