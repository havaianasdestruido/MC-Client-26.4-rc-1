package net.minecraft.server.level;

/* loaded from: client (1).jar:net/minecraft/server/level/FullChunkStatus.class */
public enum FullChunkStatus {
    INACCESSIBLE,
    FULL,
    BLOCK_TICKING,
    ENTITY_TICKING;

    public boolean isOrAfter(final FullChunkStatus step) {
        return ordinal() >= step.ordinal();
    }
}
