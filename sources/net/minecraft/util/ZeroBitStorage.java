package net.minecraft.util;

import java.util.Arrays;
import java.util.function.IntConsumer;
import org.apache.commons.lang3.Validate;

/* loaded from: client (1).jar:net/minecraft/util/ZeroBitStorage.class */
public class ZeroBitStorage implements BitStorage {
    public static final long[] RAW = new long[0];
    private final int size;

    public ZeroBitStorage(final int size) {
        this.size = size;
    }

    @Override // net.minecraft.util.BitStorage
    public int getAndSet(final int index, final int value) {
        Validate.inclusiveBetween(0L, this.size - 1, index);
        Validate.inclusiveBetween(0L, 0L, value);
        return 0;
    }

    @Override // net.minecraft.util.BitStorage
    public void set(final int index, final int value) {
        Validate.inclusiveBetween(0L, this.size - 1, index);
        Validate.inclusiveBetween(0L, 0L, value);
    }

    @Override // net.minecraft.util.BitStorage
    public void fill(final int value) {
        Validate.inclusiveBetween(0L, 0L, value);
    }

    @Override // net.minecraft.util.BitStorage
    public int get(final int index) {
        Validate.inclusiveBetween(0L, this.size - 1, index);
        return 0;
    }

    @Override // net.minecraft.util.BitStorage
    public long[] getRaw() {
        return RAW;
    }

    @Override // net.minecraft.util.BitStorage
    public int getSize() {
        return this.size;
    }

    @Override // net.minecraft.util.BitStorage
    public int getBits() {
        return 0;
    }

    @Override // net.minecraft.util.BitStorage
    public void getAll(final IntConsumer output) {
        for (int i = 0; i < this.size; i++) {
            output.accept(0);
        }
    }

    @Override // net.minecraft.util.BitStorage
    public void unpack(final int[] output) {
        Arrays.fill(output, 0, this.size, 0);
    }

    @Override // net.minecraft.util.BitStorage
    public BitStorage copy() {
        return this;
    }
}
