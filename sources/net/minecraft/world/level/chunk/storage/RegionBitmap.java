package net.minecraft.world.level.chunk.storage;

import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.BitSet;

/* loaded from: client (1).jar:net/minecraft/world/level/chunk/storage/RegionBitmap.class */
public class RegionBitmap {
    private final BitSet used = new BitSet();

    public void force(final int position, final int size) {
        this.used.set(position, position + size);
    }

    public void free(final int position, final int size) {
        this.used.clear(position, position + size);
    }

    public int allocate(final int size) {
        int freeStart;
        int i = 0;
        while (true) {
            int current = i;
            freeStart = this.used.nextClearBit(current);
            int freeEnd = this.used.nextSetBit(freeStart);
            if (freeEnd == -1 || freeEnd - freeStart >= size) {
                break;
            }
            i = freeEnd;
        }
        force(freeStart, size);
        return freeStart;
    }

    @VisibleForTesting
    public IntSet getUsed() {
        return (IntSet) this.used.stream().collect(IntArraySet::new, (v0, v1) -> {
            v0.add(v1);
        }, (v0, v1) -> {
            v0.addAll(v1);
        });
    }
}
