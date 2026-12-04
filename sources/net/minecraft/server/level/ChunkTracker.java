package net.minecraft.server.level;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint;

/* loaded from: client (1).jar:net/minecraft/server/level/ChunkTracker.class */
public abstract class ChunkTracker extends DynamicGraphMinFixedPoint {
    protected abstract int getLevelFromSource(long to);

    /* JADX INFO: Access modifiers changed from: protected */
    public ChunkTracker(final int levelCount, final int minQueueSize, final int minMapSize) {
        super(levelCount, minQueueSize, minMapSize);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint
    public boolean isSource(final long node) {
        return node == ChunkPos.INVALID_CHUNK_POS;
    }

    @Override // net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint
    protected void checkNeighborsAfterUpdate(final long node, final int level, final boolean onlyDecrease) {
        if (onlyDecrease && level >= this.levelCount - 2) {
            return;
        }
        ChunkPos pos = ChunkPos.unpack(node);
        int x = pos.x();
        int z = pos.z();
        for (int offsetX = -1; offsetX <= 1; offsetX++) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                long neighbor = ChunkPos.pack(x + offsetX, z + offsetZ);
                if (neighbor != node) {
                    checkNeighbor(node, neighbor, level, onlyDecrease);
                }
            }
        }
    }

    @Override // net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint
    protected int getComputedLevel(final long node, final long knownParent, final int knownLevelFromParent) {
        int computedLevel = knownLevelFromParent;
        ChunkPos pos = ChunkPos.unpack(node);
        int x = pos.x();
        int z = pos.z();
        for (int offsetX = -1; offsetX <= 1; offsetX++) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                long neighbor = ChunkPos.pack(x + offsetX, z + offsetZ);
                if (neighbor == node) {
                    neighbor = ChunkPos.INVALID_CHUNK_POS;
                }
                if (neighbor != knownParent) {
                    int costFromNeighbor = computeLevelFromNeighbor(neighbor, node, getLevel(neighbor));
                    if (computedLevel > costFromNeighbor) {
                        computedLevel = costFromNeighbor;
                    }
                    if (computedLevel == 0) {
                        return computedLevel;
                    }
                }
            }
        }
        return computedLevel;
    }

    @Override // net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint
    protected int computeLevelFromNeighbor(final long from, final long to, final int fromLevel) {
        if (from == ChunkPos.INVALID_CHUNK_POS) {
            return getLevelFromSource(to);
        }
        return fromLevel + 1;
    }

    public void update(final long node, final int newLevelFrom, final boolean onlyDecreased) {
        checkEdge(ChunkPos.INVALID_CHUNK_POS, node, newLevelFrom, onlyDecreased);
    }
}
