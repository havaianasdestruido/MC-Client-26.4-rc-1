package net.minecraft.server.level;

import net.minecraft.core.SectionPos;
import net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint;

/* loaded from: client (1).jar:net/minecraft/server/level/SectionTracker.class */
public abstract class SectionTracker extends DynamicGraphMinFixedPoint {
    protected abstract int getLevelFromSource(long to);

    /* JADX INFO: Access modifiers changed from: protected */
    public SectionTracker(final int levelCount, final int minQueueSize, final int minMapSize) {
        super(levelCount, minQueueSize, minMapSize);
    }

    @Override // net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint
    protected void checkNeighborsAfterUpdate(final long node, final int level, final boolean onlyDecrease) {
        if (onlyDecrease && level >= this.levelCount - 2) {
            return;
        }
        for (int offsetX = -1; offsetX <= 1; offsetX++) {
            for (int offsetY = -1; offsetY <= 1; offsetY++) {
                for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                    long neighbor = SectionPos.offset(node, offsetX, offsetY, offsetZ);
                    if (neighbor != node) {
                        checkNeighbor(node, neighbor, level, onlyDecrease);
                    }
                }
            }
        }
    }

    @Override // net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint
    protected int getComputedLevel(final long node, final long knownParent, final int knownLevelFromParent) {
        int computedLevel = knownLevelFromParent;
        for (int offsetX = -1; offsetX <= 1; offsetX++) {
            for (int offsetY = -1; offsetY <= 1; offsetY++) {
                for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                    long neighbor = SectionPos.offset(node, offsetX, offsetY, offsetZ);
                    if (neighbor == node) {
                        neighbor = Long.MAX_VALUE;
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
        }
        return computedLevel;
    }

    @Override // net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint
    protected int computeLevelFromNeighbor(final long from, final long to, final int fromLevel) {
        if (isSource(from)) {
            return getLevelFromSource(to);
        }
        return fromLevel + 1;
    }

    public void update(final long node, final int newLevelFrom, final boolean onlyDecreased) {
        checkEdge(DynamicGraphMinFixedPoint.SOURCE, node, newLevelFrom, onlyDecreased);
    }
}
