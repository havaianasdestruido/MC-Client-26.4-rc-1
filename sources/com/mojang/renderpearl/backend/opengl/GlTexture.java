package com.mojang.renderpearl.backend.opengl;

import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.backend.common.BaseGpuTexture;
import com.mojang.renderpearl.backend.opengl.FrameBufferCache;
import java.util.ArrayList;
import java.util.List;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlTexture.class */
class GlTexture extends BaseGpuTexture implements FrameBufferAttachment {
    private static final int EMPTY = -1;
    private final GlDevice device;
    protected final int id;
    private final FrameBufferCache frameBufferCache;
    private final List<FrameBufferCache.CacheKey> fboKeys;
    protected boolean closed;
    private int views;

    /* JADX INFO: Access modifiers changed from: protected */
    public GlTexture(final GlDevice device, final int usage, final String label, final GpuFormat format, final int width, final int height, final int depthOrLayers, final int mipLevels, final int id, final FrameBufferCache frameBufferCache) {
        super(usage, label, format, width, height, depthOrLayers, mipLevels);
        this.fboKeys = new ArrayList();
        this.device = device;
        this.id = id;
        this.frameBufferCache = frameBufferCache;
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
        if (this.closed) {
            return;
        }
        this.closed = true;
        if (this.views == 0) {
            destroyImmediately();
        }
    }

    private void destroyImmediately() {
        this.device.ensureCurrent();
        while (!this.fboKeys.isEmpty()) {
            this.frameBufferCache.destroyFbo((FrameBufferCache.CacheKey) this.fboKeys.getLast());
        }
        this.device.stateManager()._deleteTexture(this.id);
    }

    @Override // com.mojang.renderpearl.api.textures.GpuTexture
    public boolean isClosed() {
        return this.closed;
    }

    @Override // com.mojang.renderpearl.backend.opengl.FrameBufferAttachment
    public int glId() {
        return this.id;
    }

    @Override // com.mojang.renderpearl.backend.opengl.FrameBufferAttachment
    public int fboMipLevel() {
        return 0;
    }

    @Override // com.mojang.renderpearl.backend.opengl.FrameBufferAttachment
    public void addAssociatedFbo(final FrameBufferCache.CacheKey fboKey) {
        this.fboKeys.add(fboKey);
    }

    @Override // com.mojang.renderpearl.backend.opengl.FrameBufferAttachment
    public void removeAssociatedFbo(final FrameBufferCache.CacheKey fboKey) {
        this.fboKeys.remove(fboKey);
    }

    public void addViews() {
        this.views++;
    }

    public void removeViews() {
        this.views--;
        if (this.closed && this.views == 0) {
            destroyImmediately();
        }
    }
}
