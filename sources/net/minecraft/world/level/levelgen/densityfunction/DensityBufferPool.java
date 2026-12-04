package net.minecraft.world.level.levelgen.densityfunction;

import com.google.common.annotations.VisibleForTesting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/densityfunction/DensityBufferPool.class */
public class DensityBufferPool implements DensityBufferArena {
    private static final int BUFFER_SIZE_INCREMENT = 16;
    private static final int MAX_REUSE_SIZE_FACTOR = 2;
    private final int maxAge;
    private final List<ScopedDensityBuffer> buffers = new ArrayList();

    public DensityBufferPool(final int maxAge) {
        this.maxAge = maxAge;
    }

    @Override // net.minecraft.world.level.levelgen.densityfunction.DensityBufferArena
    public ScopedDensityBuffer acquire(final int size) {
        int roundedMinSize = Mth.roundToward(size, 16);
        ScopedDensityBuffer buffer = tryTakeBest(roundedMinSize, roundedMinSize * 2);
        if (buffer == null) {
            return new ScopedDensityBuffer(this, roundedMinSize, size);
        }
        buffer.restore(size);
        return buffer;
    }

    private ScopedDensityBuffer tryTakeBest(final int minCapacity, final int maxCapacity) {
        int bestIndex = -1;
        int bestCapacity = maxCapacity + 1;
        for (int i = this.buffers.size() - 1; i >= 0; i--) {
            int capacity = this.buffers.get(i).capacity();
            if (capacity == minCapacity) {
                return this.buffers.remove(i);
            }
            if (capacity > minCapacity && capacity < bestCapacity) {
                bestIndex = i;
                bestCapacity = capacity;
            }
        }
        if (bestIndex == -1) {
            return null;
        }
        return this.buffers.remove(bestIndex);
    }

    @Override // net.minecraft.world.level.levelgen.densityfunction.DensityBufferArena
    public void release(final ScopedDensityBuffer buffer) {
        this.buffers.add(buffer);
    }

    public void garbageCollect() {
        this.buffers.removeIf(buffer -> {
            return buffer.incrementAge() > this.maxAge;
        });
    }

    public void clear() {
        this.buffers.clear();
    }

    @VisibleForTesting
    int size() {
        return this.buffers.size();
    }

    public boolean isEmpty() {
        return this.buffers.isEmpty();
    }
}
