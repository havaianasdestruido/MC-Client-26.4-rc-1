package net.minecraft.world.level.entity;

import net.minecraft.server.level.FullChunkStatus;

/* loaded from: client (1).jar:net/minecraft/world/level/entity/Visibility.class */
public enum Visibility {
    HIDDEN(false, false),
    TRACKED(true, false),
    TICKING(true, true);
    
    private final boolean accessible;
    private final boolean ticking;

    Visibility(final boolean accessible, final boolean ticking) {
        this.accessible = accessible;
        this.ticking = ticking;
    }

    public boolean isTicking() {
        return this.ticking;
    }

    public boolean isAccessible() {
        return this.accessible;
    }

    public static Visibility fromFullChunkStatus(final FullChunkStatus status) {
        if (status.isOrAfter(FullChunkStatus.ENTITY_TICKING)) {
            return TICKING;
        }
        if (status.isOrAfter(FullChunkStatus.FULL)) {
            return TRACKED;
        }
        return HIDDEN;
    }
}
