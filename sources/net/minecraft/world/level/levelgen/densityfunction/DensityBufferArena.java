package net.minecraft.world.level.levelgen.densityfunction;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/densityfunction/DensityBufferArena.class */
public interface DensityBufferArena {
    public static final DensityBufferArena GLOBAL = new DensityBufferArena() { // from class: net.minecraft.world.level.levelgen.densityfunction.DensityBufferArena.1
        @Override // net.minecraft.world.level.levelgen.densityfunction.DensityBufferArena
        public ScopedDensityBuffer acquire(final int size) {
            return new ScopedDensityBuffer(this, size, size);
        }

        @Override // net.minecraft.world.level.levelgen.densityfunction.DensityBufferArena
        public void release(final ScopedDensityBuffer buffer) {
        }
    };

    ScopedDensityBuffer acquire(int size);

    void release(ScopedDensityBuffer buffer);
}
