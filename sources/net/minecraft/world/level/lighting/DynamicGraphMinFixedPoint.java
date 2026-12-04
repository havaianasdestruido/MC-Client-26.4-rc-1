package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.Objects;
import java.util.function.LongPredicate;

/* loaded from: client (1).jar:net/minecraft/world/level/lighting/DynamicGraphMinFixedPoint.class */
public abstract class DynamicGraphMinFixedPoint {
    public static final long SOURCE = Long.MAX_VALUE;
    private static final int NO_COMPUTED_LEVEL = 255;
    protected final int levelCount;
    private final LeveledPriorityQueue priorityQueue;
    private final Long2ByteMap computedLevels;
    private volatile boolean hasWork;

    protected abstract int getComputedLevel(final long node, final long knownParent, final int knownLevelFromParent);

    protected abstract void checkNeighborsAfterUpdate(final long node, final int level, final boolean onlyDecrease);

    /* JADX INFO: Access modifiers changed from: protected */
    public abstract int getLevel(long node);

    protected abstract void setLevel(long node, int level);

    protected abstract int computeLevelFromNeighbor(long from, long to, final int fromLevel);

    /* JADX INFO: Access modifiers changed from: protected */
    public DynamicGraphMinFixedPoint(final int levelCount, final int minQueueSize, final int minMapSize) {
        if (levelCount >= 254) {
            throw new IllegalArgumentException("Level count must be < 254.");
        }
        this.levelCount = levelCount;
        this.priorityQueue = new LeveledPriorityQueue(levelCount, minQueueSize);
        this.computedLevels = new Long2ByteOpenHashMap(this, minMapSize, 0.5f) { // from class: net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint.1
            final /* synthetic */ DynamicGraphMinFixedPoint this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            protected void rehash(final int newN) {
                if (newN > minMapSize) {
                    super.rehash(newN);
                }
            }
        };
        this.computedLevels.defaultReturnValue((byte) -1);
    }

    protected void removeFromQueue(final long node) {
        int computedLevel = this.computedLevels.remove(node) & 255;
        if (computedLevel == 255) {
            return;
        }
        int level = getLevel(node);
        int priority = calculatePriority(level, computedLevel);
        this.priorityQueue.dequeue(node, priority, this.levelCount);
        this.hasWork = !this.priorityQueue.isEmpty();
    }

    public void removeIf(final LongPredicate pred) {
        LongArrayList longArrayList = new LongArrayList();
        this.computedLevels.keySet().forEach(node -> {
            if (pred.test(node)) {
                longArrayList.add(node);
            }
        });
        longArrayList.forEach(this::removeFromQueue);
    }

    private int calculatePriority(final int level, final int computedLevel) {
        return Math.min(Math.min(level, computedLevel), this.levelCount - 1);
    }

    protected void checkNode(final long node) {
        checkEdge(node, node, this.levelCount - 1, false);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void checkEdge(final long from, final long to, final int newLevelFrom, final boolean onlyDecreased) {
        checkEdge(from, to, newLevelFrom, getLevel(to), this.computedLevels.get(to) & 255, onlyDecreased);
        this.hasWork = !this.priorityQueue.isEmpty();
    }

    private void checkEdge(final long from, final long to, int newLevelFrom, int levelTo, int oldComputedLevel, final boolean onlyDecreased) {
        int newComputedLevel;
        if (isSource(to)) {
            return;
        }
        int newLevelFrom2 = Math.clamp(newLevelFrom, 0, this.levelCount - 1);
        int levelTo2 = Math.clamp(levelTo, 0, this.levelCount - 1);
        boolean wasConsistent = oldComputedLevel == 255;
        if (wasConsistent) {
            oldComputedLevel = levelTo2;
        }
        if (onlyDecreased) {
            newComputedLevel = Math.min(oldComputedLevel, newLevelFrom2);
        } else {
            newComputedLevel = Math.clamp(getComputedLevel(to, from, newLevelFrom2), 0, this.levelCount - 1);
        }
        int oldPriority = calculatePriority(levelTo2, oldComputedLevel);
        if (levelTo2 == newComputedLevel) {
            if (!wasConsistent) {
                this.priorityQueue.dequeue(to, oldPriority, this.levelCount);
                this.computedLevels.remove(to);
                return;
            }
            return;
        }
        int newPriority = calculatePriority(levelTo2, newComputedLevel);
        if (oldPriority != newPriority && !wasConsistent) {
            this.priorityQueue.dequeue(to, oldPriority, newPriority);
        }
        this.priorityQueue.enqueue(to, newPriority);
        this.computedLevels.put(to, (byte) newComputedLevel);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final void checkNeighbor(final long from, final long to, final int level, final boolean onlyDecreased) {
        int oldComputedLevel;
        int storedOldComputedLevel = this.computedLevels.get(to) & 255;
        int levelFrom = Math.clamp(computeLevelFromNeighbor(from, to, level), 0, this.levelCount - 1);
        if (onlyDecreased) {
            checkEdge(from, to, levelFrom, getLevel(to), storedOldComputedLevel, onlyDecreased);
            return;
        }
        boolean wasConsistent = storedOldComputedLevel == 255;
        if (wasConsistent) {
            oldComputedLevel = Math.clamp(getLevel(to), 0, this.levelCount - 1);
        } else {
            oldComputedLevel = storedOldComputedLevel;
        }
        if (levelFrom == oldComputedLevel) {
            checkEdge(from, to, this.levelCount - 1, wasConsistent ? oldComputedLevel : getLevel(to), storedOldComputedLevel, onlyDecreased);
        }
    }

    protected final boolean hasWork() {
        return this.hasWork;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final int runUpdates(int count) {
        if (this.priorityQueue.isEmpty()) {
            return count;
        }
        while (!this.priorityQueue.isEmpty() && count > 0) {
            count--;
            long node = this.priorityQueue.removeFirstLong();
            int level = Math.clamp(getLevel(node), 0, this.levelCount - 1);
            int computedLevel = this.computedLevels.remove(node) & 255;
            if (computedLevel < level) {
                setLevel(node, computedLevel);
                checkNeighborsAfterUpdate(node, computedLevel, true);
            } else if (computedLevel > level) {
                setLevel(node, this.levelCount - 1);
                if (computedLevel != this.levelCount - 1) {
                    this.priorityQueue.enqueue(node, calculatePriority(this.levelCount - 1, computedLevel));
                    this.computedLevels.put(node, (byte) computedLevel);
                }
                checkNeighborsAfterUpdate(node, level, false);
            }
        }
        this.hasWork = !this.priorityQueue.isEmpty();
        return count;
    }

    public int getQueueSize() {
        return this.computedLevels.size();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isSource(final long node) {
        return node == SOURCE;
    }
}
