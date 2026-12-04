package net.minecraft.world.level.chunk;

/* loaded from: client (1).jar:net/minecraft/world/level/chunk/MissingPaletteEntryException.class */
public class MissingPaletteEntryException extends RuntimeException {
    public MissingPaletteEntryException(final int index) {
        super("Missing Palette entry for index " + index + ".");
    }
}
