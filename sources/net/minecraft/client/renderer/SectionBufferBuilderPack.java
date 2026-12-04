package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import java.util.Arrays;
import java.util.Map;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/client/renderer/SectionBufferBuilderPack.class */
public class SectionBufferBuilderPack implements AutoCloseable {
    public static final int TOTAL_BUFFERS_SIZE = Arrays.stream(ChunkSectionLayer.values()).mapToInt((v0) -> {
        return v0.bufferSize();
    }).sum();
    private final Map<ChunkSectionLayer, ByteBufferBuilder> buffers = Util.makeEnumMap(ChunkSectionLayer.class, layer -> {
        return new ByteBufferBuilder(layer.bufferSize());
    });

    public ByteBufferBuilder buffer(final ChunkSectionLayer layer) {
        return this.buffers.get(layer);
    }

    public void clearAll() {
        this.buffers.values().forEach((v0) -> {
            v0.clear();
        });
    }

    public void discardAll() {
        this.buffers.values().forEach((v0) -> {
            v0.discard();
        });
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.buffers.values().forEach((v0) -> {
            v0.close();
        });
    }
}
