package net.minecraft.client.renderer;

/* loaded from: client (1).jar:net/minecraft/client/renderer/RenderBuffers.class */
public class RenderBuffers implements AutoCloseable {
    private final SectionBufferBuilderPool sectionBufferPool;
    private final SectionBufferBuilderPack fixedBufferPack = new SectionBufferBuilderPack();
    private final StagedVertexBuffer stagedVertexBuffer = new StagedVertexBuffer(() -> {
        return "Shared Buffer";
    }, 4194304);

    public RenderBuffers(final int maxSectionBuilders) {
        this.sectionBufferPool = SectionBufferBuilderPool.allocate(maxSectionBuilders);
    }

    public SectionBufferBuilderPack fixedBufferPack() {
        return this.fixedBufferPack;
    }

    public SectionBufferBuilderPool sectionBufferPool() {
        return this.sectionBufferPool;
    }

    public StagedVertexBuffer stagedVertexBuffer() {
        return this.stagedVertexBuffer;
    }

    public void endFrame() {
        this.stagedVertexBuffer.endFrame();
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.sectionBufferPool.close();
        this.stagedVertexBuffer.close();
    }
}
