package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.DoubleList;

/* loaded from: client (1).jar:net/minecraft/world/phys/shapes/IndexMerger.class */
public interface IndexMerger {

    /* loaded from: client (1).jar:net/minecraft/world/phys/shapes/IndexMerger$IndexConsumer.class */
    public interface IndexConsumer {
        boolean merge(int firstIndex, int secondIndex, int resultIndex);
    }

    DoubleList getList();

    boolean forMergedIndexes(IndexConsumer consumer);

    int size();
}
