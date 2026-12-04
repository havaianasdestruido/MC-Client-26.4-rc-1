package net.minecraft.server.level;

import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.IntSupplier;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.DevUtil;
import net.minecraft.util.Util;
import net.minecraft.util.thread.ConsecutiveExecutor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.lighting.LevelLightEngine;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/level/ThreadedLevelLightEngine.class */
public class ThreadedLevelLightEngine extends LevelLightEngine implements AutoCloseable {
    public static final int DEFAULT_BATCH_SIZE = 1000;
    private static final Logger LOGGER = LogUtils.getLogger();
    private final ConsecutiveExecutor consecutiveExecutor;
    private final ObjectList<Pair<TaskType, Runnable>> lightTasks;
    private final ChunkMap chunkMap;
    private final ChunkTaskDispatcher taskDispatcher;
    private final int taskPerBatch = 1000;
    private final AtomicBoolean scheduled;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/level/ThreadedLevelLightEngine$TaskType.class */
    public enum TaskType {
        PRE_UPDATE,
        POST_UPDATE
    }

    public ThreadedLevelLightEngine(final LightChunkGetter lightChunkGetter, final ChunkMap chunkMap, final boolean hasSkyLight, final ConsecutiveExecutor consecutiveExecutor, final ChunkTaskDispatcher taskDispatcher) {
        super(lightChunkGetter, true, hasSkyLight);
        this.lightTasks = new ObjectArrayList();
        this.taskPerBatch = 1000;
        this.scheduled = new AtomicBoolean();
        this.chunkMap = chunkMap;
        this.taskDispatcher = taskDispatcher;
        this.consecutiveExecutor = consecutiveExecutor;
    }

    @Override // java.lang.AutoCloseable
    public void close() {
    }

    @Override // net.minecraft.world.level.lighting.LevelLightEngine, net.minecraft.world.level.lighting.LightEventListener
    public int runLightUpdates() {
        throw ((UnsupportedOperationException) DevUtil.pauseInIde(new UnsupportedOperationException("Ran automatically on a different thread!")));
    }

    @Override // net.minecraft.world.level.lighting.LevelLightEngine, net.minecraft.world.level.lighting.LightEventListener
    public void checkBlock(final BlockPos pos) {
        BlockPos immutable = pos.immutable();
        addTask(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()), TaskType.PRE_UPDATE, Util.name(() -> {
            super.checkBlock(immutable);
        }, () -> {
            return "checkBlock " + String.valueOf(immutable);
        }));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void updateChunkStatus(final ChunkPos pos) {
        addTask(pos.x(), pos.z(), () -> {
            return 0;
        }, TaskType.PRE_UPDATE, Util.name(() -> {
            super.retainData(pos, false);
            super.setLightEnabled(pos, false);
            for (int sectionY = getMinLightSection(); sectionY < getMaxLightSection(); sectionY++) {
                super.queueSectionData(LightLayer.BLOCK, SectionPos.of(pos, sectionY), null);
                super.queueSectionData(LightLayer.SKY, SectionPos.of(pos, sectionY), null);
            }
            for (int sectionY2 = this.levelHeightAccessor.getMinSectionY(); sectionY2 <= this.levelHeightAccessor.getMaxSectionY(); sectionY2++) {
                super.updateSectionStatus(SectionPos.of(pos, sectionY2), true);
            }
        }, () -> {
            return "updateChunkStatus " + String.valueOf(pos) + " true";
        }));
    }

    @Override // net.minecraft.world.level.lighting.LevelLightEngine, net.minecraft.world.level.lighting.LightEventListener
    public void updateSectionStatus(final SectionPos pos, final boolean sectionEmpty) {
        addTask(pos.x(), pos.z(), () -> {
            return 0;
        }, TaskType.PRE_UPDATE, Util.name(() -> {
            super.updateSectionStatus(pos, sectionEmpty);
        }, () -> {
            return "updateSectionStatus " + String.valueOf(pos) + " " + sectionEmpty;
        }));
    }

    @Override // net.minecraft.world.level.lighting.LevelLightEngine, net.minecraft.world.level.lighting.LightEventListener
    public void propagateLightSources(final ChunkPos pos) {
        addTask(pos.x(), pos.z(), TaskType.PRE_UPDATE, Util.name(() -> {
            super.propagateLightSources(pos);
        }, () -> {
            return "propagateLight " + String.valueOf(pos);
        }));
    }

    @Override // net.minecraft.world.level.lighting.LevelLightEngine, net.minecraft.world.level.lighting.LightEventListener
    public void setLightEnabled(final ChunkPos pos, final boolean enable) {
        addTask(pos.x(), pos.z(), TaskType.PRE_UPDATE, Util.name(() -> {
            super.setLightEnabled(pos, enable);
        }, () -> {
            return "enableLight " + String.valueOf(pos) + " " + enable;
        }));
    }

    @Override // net.minecraft.world.level.lighting.LevelLightEngine
    public void queueSectionData(final LightLayer layer, final SectionPos pos, final DataLayer data) {
        addTask(pos.x(), pos.z(), () -> {
            return 0;
        }, TaskType.PRE_UPDATE, Util.name(() -> {
            super.queueSectionData(layer, pos, data);
        }, () -> {
            return "queueData " + String.valueOf(pos);
        }));
    }

    private void addTask(final int chunkX, final int chunkZ, final TaskType type, final Runnable runnable) {
        addTask(chunkX, chunkZ, this.chunkMap.getChunkQueueLevel(ChunkPos.pack(chunkX, chunkZ)), type, runnable);
    }

    private void addTask(final int chunkX, final int chunkZ, final IntSupplier level, final TaskType type, final Runnable runnable) {
        this.taskDispatcher.submit(() -> {
            this.lightTasks.add(Pair.of(type, runnable));
            if (this.lightTasks.size() >= 1000) {
                runUpdate();
            }
        }, ChunkPos.pack(chunkX, chunkZ), level);
    }

    @Override // net.minecraft.world.level.lighting.LevelLightEngine
    public void retainData(final ChunkPos pos, final boolean retain) {
        addTask(pos.x(), pos.z(), () -> {
            return 0;
        }, TaskType.PRE_UPDATE, Util.name(() -> {
            super.retainData(pos, retain);
        }, () -> {
            return "retainData " + String.valueOf(pos);
        }));
    }

    public CompletableFuture<ChunkAccess> initializeLight(final ChunkAccess chunk, final boolean lighted) {
        ChunkPos pos = chunk.getPos();
        addTask(pos.x(), pos.z(), TaskType.PRE_UPDATE, Util.name(() -> {
            LevelChunkSection[] sections = chunk.getSections();
            for (int sectionIndex = 0; sectionIndex < chunk.getSectionsCount(); sectionIndex++) {
                LevelChunkSection section = sections[sectionIndex];
                if (!section.hasOnlyAir()) {
                    int sectionY = this.levelHeightAccessor.getSectionYFromSectionIndex(sectionIndex);
                    super.updateSectionStatus(SectionPos.of(pos, sectionY), false);
                }
            }
        }, () -> {
            return "initializeLight: " + String.valueOf(pos);
        }));
        return CompletableFuture.supplyAsync(() -> {
            super.setLightEnabled(pos, lighted);
            super.retainData(pos, false);
            return chunk;
        }, r -> {
            addTask(pos.x(), pos.z(), TaskType.POST_UPDATE, r);
        });
    }

    public CompletableFuture<ChunkAccess> lightChunk(final ChunkAccess centerChunk, final boolean lighted) {
        ChunkPos pos = centerChunk.getPos();
        centerChunk.setLightCorrect(false);
        addTask(pos.x(), pos.z(), TaskType.PRE_UPDATE, Util.name(() -> {
            if (!lighted) {
                super.propagateLightSources(pos);
            }
            if (SharedConstants.DEBUG_VERBOSE_SERVER_EVENTS) {
                LOGGER.debug("LIT {}", pos);
            }
        }, () -> {
            return "lightChunk " + String.valueOf(pos) + " " + lighted;
        }));
        return CompletableFuture.supplyAsync(() -> {
            centerChunk.setLightCorrect(true);
            return centerChunk;
        }, r -> {
            addTask(pos.x(), pos.z(), TaskType.POST_UPDATE, r);
        });
    }

    public void tryScheduleUpdate() {
        if ((!this.lightTasks.isEmpty() || super.hasLightWork()) && this.scheduled.compareAndSet(false, true)) {
            this.consecutiveExecutor.schedule(() -> {
                runUpdate();
                this.scheduled.set(false);
            });
        }
    }

    private void runUpdate() {
        int totalSize = Math.min(this.lightTasks.size(), 1000);
        ObjectListIterator<Pair<TaskType, Runnable>> iterator = this.lightTasks.iterator();
        int count = 0;
        while (iterator.hasNext() && count < totalSize) {
            Pair<TaskType, Runnable> task = (Pair) iterator.next();
            if (task.getFirst() == TaskType.PRE_UPDATE) {
                ((Runnable) task.getSecond()).run();
            }
            count++;
        }
        iterator.back(count);
        super.runLightUpdates();
        for (int count2 = 0; iterator.hasNext() && count2 < totalSize; count2++) {
            Pair<TaskType, Runnable> task2 = (Pair) iterator.next();
            if (task2.getFirst() == TaskType.POST_UPDATE) {
                ((Runnable) task2.getSecond()).run();
            }
            iterator.remove();
        }
    }

    public CompletableFuture<?> waitForPendingTasks(final int chunkX, final int chunkZ) {
        return CompletableFuture.runAsync(() -> {
        }, r -> {
            addTask(chunkX, chunkZ, TaskType.POST_UPDATE, r);
        });
    }
}
