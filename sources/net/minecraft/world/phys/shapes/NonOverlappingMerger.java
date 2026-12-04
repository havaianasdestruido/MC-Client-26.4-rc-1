package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.AbstractDoubleList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import net.minecraft.world.phys.shapes.IndexMerger;

/* loaded from: client (1).jar:net/minecraft/world/phys/shapes/NonOverlappingMerger.class */
public class NonOverlappingMerger extends AbstractDoubleList implements IndexMerger {
    private final DoubleList lower;
    private final DoubleList upper;
    private final boolean swap;

    /* JADX INFO: Access modifiers changed from: protected */
    public NonOverlappingMerger(final DoubleList lower, final DoubleList upper, final boolean swap) {
        this.lower = lower;
        this.upper = upper;
        this.swap = swap;
    }

    @Override // net.minecraft.world.phys.shapes.IndexMerger
    public int size() {
        return this.lower.size() + this.upper.size();
    }

    @Override // net.minecraft.world.phys.shapes.IndexMerger
    public boolean forMergedIndexes(final IndexMerger.IndexConsumer consumer) {
        if (this.swap) {
            return forNonSwappedIndexes(firstIndex, secondIndex, resultIndex -> {
                return consumer.merge(secondIndex, firstIndex, resultIndex);
            });
        }
        return forNonSwappedIndexes(consumer);
    }

    private boolean forNonSwappedIndexes(final IndexMerger.IndexConsumer consumer) {
        int lowerSize = this.lower.size();
        for (int i = 0; i < lowerSize; i++) {
            if (!consumer.merge(i, -1, i)) {
                return false;
            }
        }
        int upperSize = this.upper.size() - 1;
        for (int i2 = 0; i2 < upperSize; i2++) {
            if (!consumer.merge(lowerSize - 1, i2, lowerSize + i2)) {
                return false;
            }
        }
        return true;
    }

    public double getDouble(final int index) {
        if (index < this.lower.size()) {
            return this.lower.getDouble(index);
        }
        return this.upper.getDouble(index - this.lower.size());
    }

    @Override // net.minecraft.world.phys.shapes.IndexMerger
    public DoubleList getList() {
        return this;
    }
}
