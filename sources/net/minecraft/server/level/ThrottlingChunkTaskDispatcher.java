package net.minecraft.server.level;

import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import net.minecraft.server.level.ChunkTaskPriorityQueue;
import net.minecraft.util.thread.TaskScheduler;
import net.minecraft.world.level.ChunkPos;

/* loaded from: client (1).jar:net/minecraft/server/level/ThrottlingChunkTaskDispatcher.class */
public class ThrottlingChunkTaskDispatcher extends ChunkTaskDispatcher {
    private final LongSet chunkPositionsInExecution;
    private final int maxChunksInExecution;
    private final String executorSchedulerName;

    public ThrottlingChunkTaskDispatcher(final TaskScheduler<Runnable> executor, final Executor dispatcherExecutor, final int maxChunksInExecution) {
        super(executor, dispatcherExecutor);
        this.chunkPositionsInExecution = new LongOpenHashSet();
        this.maxChunksInExecution = maxChunksInExecution;
        this.executorSchedulerName = executor.name();
    }

    @Override // net.minecraft.server.level.ChunkTaskDispatcher
    protected void onRelease(final long key) {
        this.chunkPositionsInExecution.remove(key);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.level.ChunkTaskDispatcher
    public ChunkTaskPriorityQueue.TasksForChunk popTasks() {
        if (this.chunkPositionsInExecution.size() < this.maxChunksInExecution) {
            return super.popTasks();
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.level.ChunkTaskDispatcher
    public void scheduleForExecution(final ChunkTaskPriorityQueue.TasksForChunk tasksForChunk) {
        this.chunkPositionsInExecution.add(tasksForChunk.chunkPos());
        super.scheduleForExecution(tasksForChunk);
    }

    @VisibleForTesting
    public String getDebugStatus() {
        return this.executorSchedulerName + "=[" + ((String) this.chunkPositionsInExecution.longStream().mapToObj(key -> {
            String.valueOf(ChunkPos.unpack(key));
            return key + ":" + key;
        }).collect(Collectors.joining(","))) + "], s=" + this.sleeping;
    }
}
