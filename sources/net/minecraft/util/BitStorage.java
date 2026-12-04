package net.minecraft.util;

import java.util.function.IntConsumer;

/* loaded from: client (1).jar:net/minecraft/util/BitStorage.class */
public interface BitStorage {
    int getAndSet(int index, int value);

    void set(int index, int value);

    void fill(int value);

    int get(int index);

    long[] getRaw();

    int getSize();

    int getBits();

    void getAll(IntConsumer output);

    void unpack(int[] output);

    BitStorage copy();
}
