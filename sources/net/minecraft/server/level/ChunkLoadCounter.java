package net.minecraft.server.level;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/* loaded from: client (1).jar:net/minecraft/server/level/ChunkLoadCounter.class */
public class ChunkLoadCounter {
    private final List<ChunkHolder> pendingChunks = new ArrayList();
    private int totalChunks;

    public void track(final ServerLevel level, final Runnable scheduler) {
        ServerChunkCache chunkSource = level.getChunkSource();
        LongOpenHashSet longOpenHashSet = new LongOpenHashSet();
        chunkSource.runDistanceManagerUpdates();
        chunkSource.chunkMap.allChunksWithAtLeastStatus(ChunkStatus.FULL).forEach(chunkHolder -> {
            longOpenHashSet.add(chunkHolder.getPos().pack());
        });
        scheduler.run();
        chunkSource.runDistanceManagerUpdates();
        chunkSource.chunkMap.allChunksWithAtLeastStatus(ChunkStatus.FULL).forEach(chunkHolder2 -> {
            if (!longOpenHashSet.contains(chunkHolder2.getPos().pack())) {
                this.pendingChunks.add(chunkHolder2);
                this.totalChunks++;
            }
        });
    }

    public int readyChunks() {
        return this.totalChunks - pendingChunks();
    }

    public int pendingChunks() {
        this.pendingChunks.removeIf(chunkHolder -> {
            return chunkHolder.getLatestStatus() == ChunkStatus.FULL;
        });
        return this.pendingChunks.size();
    }

    public int totalChunks() {
        return this.totalChunks;
    }
}
