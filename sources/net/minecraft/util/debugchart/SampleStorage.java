package net.minecraft.util.debugchart;

/* loaded from: client (1).jar:net/minecraft/util/debugchart/SampleStorage.class */
public interface SampleStorage {
    int capacity();

    int size();

    long get(final int index);

    long get(final int index, final int dimension);

    void reset();
}
