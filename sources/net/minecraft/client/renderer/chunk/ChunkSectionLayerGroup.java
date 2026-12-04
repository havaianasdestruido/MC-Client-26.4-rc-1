package net.minecraft.client.renderer.chunk;

import java.util.Locale;

/* loaded from: client (1).jar:net/minecraft/client/renderer/chunk/ChunkSectionLayerGroup.class */
public enum ChunkSectionLayerGroup {
    OPAQUE(ChunkSectionLayer.SOLID, ChunkSectionLayer.CUTOUT),
    TRANSLUCENT(ChunkSectionLayer.TRANSLUCENT);
    
    private final String label = toString().toLowerCase(Locale.ROOT);
    private final ChunkSectionLayer[] layers;

    ChunkSectionLayerGroup(final ChunkSectionLayer... layers) {
        this.layers = layers;
    }

    public String label() {
        return this.label;
    }

    public ChunkSectionLayer[] layers() {
        return this.layers;
    }
}
