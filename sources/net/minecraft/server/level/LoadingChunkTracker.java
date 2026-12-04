package net.minecraft.server.level;

import net.minecraft.world.level.TicketStorage;

/* loaded from: client (1).jar:net/minecraft/server/level/LoadingChunkTracker.class */
public class LoadingChunkTracker extends ChunkTracker {
    private static final int MAX_LEVEL = ChunkLevel.MAX_LEVEL + 1;
    private final DistanceManager distanceManager;
    private final TicketStorage ticketStorage;

    public LoadingChunkTracker(final DistanceManager distanceManager, final TicketStorage ticketStorage) {
        super(MAX_LEVEL + 1, 16, 256);
        this.distanceManager = distanceManager;
        this.ticketStorage = ticketStorage;
        ticketStorage.setLoadingChunkUpdatedListener(this::update);
    }

    @Override // net.minecraft.server.level.ChunkTracker
    protected int getLevelFromSource(final long to) {
        return this.ticketStorage.getTicketLevelAt(to, false);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint
    public int getLevel(final long node) {
        ChunkHolder chunk;
        if (!this.distanceManager.isChunkToRemove(node) && (chunk = this.distanceManager.getChunk(node)) != null) {
            return chunk.getTicketLevel();
        }
        return MAX_LEVEL;
    }

    @Override // net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint
    protected void setLevel(final long node, final int level) {
        ChunkHolder chunk;
        ChunkHolder chunk2 = this.distanceManager.getChunk(node);
        int oldLevel = chunk2 == null ? MAX_LEVEL : chunk2.getTicketLevel();
        if (oldLevel != level && (chunk = this.distanceManager.updateChunkScheduling(node, level, chunk2, oldLevel)) != null) {
            this.distanceManager.chunksToUpdateFutures.add(chunk);
        }
    }

    public int runDistanceUpdates(final int count) {
        return runUpdates(count);
    }
}
