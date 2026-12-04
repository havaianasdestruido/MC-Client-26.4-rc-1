package net.minecraft.util;

import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.world.level.ChunkPos;

/* loaded from: client (1).jar:net/minecraft/util/StaticCache2D.class */
public class StaticCache2D<T> {
    private final int minX;
    private final int minZ;
    private final int sizeX;
    private final int sizeZ;
    private final Object[] cache;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/util/StaticCache2D$Initializer.class */
    public interface Initializer<T> {
        T get(int x, int z);
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/util/StaticCache2D$MappingFunction.class */
    public interface MappingFunction<T, U> {
        U apply(T value, int x, int z);
    }

    public static <T> StaticCache2D<T> create(final int centerX, final int centerZ, final int range, final Initializer<T> initializer) {
        int minX = centerX - range;
        int minZ = centerZ - range;
        int size = (2 * range) + 1;
        return new StaticCache2D<>(minX, minZ, size, size, initializer);
    }

    private StaticCache2D(final int minX, final int minZ, final int sizeX, final int sizeZ, final Initializer<T> initializer) {
        this.minX = minX;
        this.minZ = minZ;
        this.sizeX = sizeX;
        this.sizeZ = sizeZ;
        this.cache = new Object[this.sizeX * this.sizeZ];
        for (int x = minX; x < minX + sizeX; x++) {
            for (int z = minZ; z < minZ + sizeZ; z++) {
                this.cache[getIndex(x, z)] = initializer.get(x, z);
            }
        }
    }

    public <U> StaticCache2D<U> map(final MappingFunction<T, U> function) {
        return new StaticCache2D<>(this.minX, this.minZ, this.sizeX, this.sizeZ, x, z -> {
            return function.apply(get(x, z), x, z);
        });
    }

    /* JADX WARN: Multi-variable type inference failed */
    public void forEach(final Consumer<T> consumer) {
        Object[] objArr;
        for (Object o : this.cache) {
            consumer.accept(o);
        }
    }

    public T get(final ChunkPos pos) {
        return get(pos.x(), pos.z());
    }

    public T get(final int x, final int z) {
        if (!contains(x, z)) {
            throw new IllegalArgumentException("Requested out of range value (" + x + "," + z + ") from " + String.valueOf(this));
        }
        return (T) this.cache[getIndex(x, z)];
    }

    public boolean contains(final int x, final int z) {
        int deltaX = x - this.minX;
        int deltaZ = z - this.minZ;
        return deltaX >= 0 && deltaX < this.sizeX && deltaZ >= 0 && deltaZ < this.sizeZ;
    }

    public String toString() {
        return String.format(Locale.ROOT, "StaticCache2D[%d, %d, %d, %d]", Integer.valueOf(this.minX), Integer.valueOf(this.minZ), Integer.valueOf(this.minX + this.sizeX), Integer.valueOf(this.minZ + this.sizeZ));
    }

    private int getIndex(final int x, final int z) {
        int deltaX = x - this.minX;
        int deltaZ = z - this.minZ;
        return (deltaX * this.sizeZ) + deltaZ;
    }
}
