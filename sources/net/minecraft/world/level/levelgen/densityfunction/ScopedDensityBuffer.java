package net.minecraft.world.level.levelgen.densityfunction;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/densityfunction/ScopedDensityBuffer.class */
public class ScopedDensityBuffer extends DensityBuffer implements AutoCloseable {
    private final DensityBufferArena arena;
    private int age;
    private boolean closed;

    /* JADX INFO: Access modifiers changed from: package-private */
    public ScopedDensityBuffer(final DensityBufferArena arena, final int capacity, final int size) {
        super(capacity);
        this.size = size;
        this.arena = arena;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void restore(final int size) {
        if (size > this.values.length) {
            throw new IllegalArgumentException("Cannot set size larger than buffer capacity");
        }
        if (!this.closed) {
            throw new IllegalArgumentException("Buffer is already in use");
        }
        this.age = 0;
        this.closed = false;
        this.size = size;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public int incrementAge() {
        int i = this.age + 1;
        this.age = i;
        return i;
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        if (this.closed) {
            return;
        }
        this.closed = true;
        this.arena.release(this);
    }
}
