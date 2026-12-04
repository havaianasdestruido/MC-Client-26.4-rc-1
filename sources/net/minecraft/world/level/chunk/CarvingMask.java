package net.minecraft.world.level.chunk;

import java.util.BitSet;
import java.util.Objects;

/* loaded from: client (1).jar:net/minecraft/world/level/chunk/CarvingMask.class */
public class CarvingMask implements CarverOutput {
    private final int minY;
    private final int maxY;
    private final int height;
    private final BitSet mask;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/chunk/CarvingMask$Filter.class */
    public interface Filter {
        boolean test(int x, int y, int z);
    }

    public CarvingMask(final int minY, final int maxY) {
        this.minY = minY;
        this.maxY = maxY;
        this.height = (maxY - minY) + 1;
        this.mask = new BitSet(256 * this.height);
    }

    private int getIndex(final int x, final int y, final int z) {
        return (y - this.minY) + getIndexXz(x, z);
    }

    private int getIndexXz(final int x, final int z) {
        return (z + (x << 4)) * this.height;
    }

    @Override // net.minecraft.world.level.chunk.CarverOutput
    public int minY() {
        return this.minY;
    }

    @Override // net.minecraft.world.level.chunk.CarverOutput
    public int maxY() {
        return this.maxY;
    }

    @Override // net.minecraft.world.level.chunk.CarverOutput
    public void carve(final int x, final int y, final int z) {
        this.mask.set(getIndex(x, y, z));
    }

    public void applyFilter(final Filter filter) {
        if (this.mask.isEmpty()) {
            return;
        }
        int index = 0;
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 0; y < this.height; y++) {
                    if (this.mask.get(index) && !filter.test(x, y + this.minY, z)) {
                        this.mask.clear(index);
                    }
                    index++;
                }
            }
        }
    }

    public Column getColumn(final int x, final int z) {
        if (x < 0 || z < 0 || x >= 16 || z >= 16) {
            throw new IllegalArgumentException("[" + x + "; " + z + "] is out of bounds");
        }
        return new Column(this, getIndexXz(x, z));
    }

    public boolean isEmpty() {
        return this.mask.isEmpty();
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/chunk/CarvingMask$Column.class */
    public class Column {
        private final int baseIndex;
        final /* synthetic */ CarvingMask this$0;

        private Column(final CarvingMask this$0, final int baseIndex) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.baseIndex = baseIndex;
        }

        public boolean isCarved(final int y) {
            int indexY = y - this.this$0.minY;
            if (indexY < 0 || indexY >= this.this$0.height) {
                return false;
            }
            return this.this$0.mask.get(this.baseIndex + indexY);
        }
    }
}
