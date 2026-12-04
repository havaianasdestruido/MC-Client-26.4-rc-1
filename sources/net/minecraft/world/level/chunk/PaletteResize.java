package net.minecraft.world.level.chunk;

/* loaded from: client (1).jar:net/minecraft/world/level/chunk/PaletteResize.class */
public interface PaletteResize<T> {
    int onResize(int bits, T lastAddedValue);

    static <T> PaletteResize<T> noResizeExpected() {
        return bits, lastAddedValue -> {
            throw new IllegalArgumentException("Unexpected palette resize, bits = " + bits + ", added value = " + String.valueOf(lastAddedValue));
        };
    }
}
