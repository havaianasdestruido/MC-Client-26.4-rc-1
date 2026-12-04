package com.mojang.renderpearl.backend.opengl;

import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.backend.common.BaseGpuTextureView;
import com.mojang.renderpearl.backend.opengl.FrameBufferCache;
import java.util.ArrayList;
import java.util.List;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlTextureView.class */
public class GlTextureView extends BaseGpuTextureView implements FrameBufferAttachment {
    private static final int EMPTY = -1;
    private boolean closed;
    private final GlDevice device;
    private final FrameBufferCache frameBufferCache;
    private final List<FrameBufferCache.CacheKey> fboKeys;

    /* JADX INFO: Access modifiers changed from: protected */
    public GlTextureView(final GlDevice device, final GlTexture texture, final int baseMipLevel, final int mipLevels, final FrameBufferCache frameBufferCache) {
        super(texture, baseMipLevel, mipLevels);
        this.fboKeys = new ArrayList();
        texture.addViews();
        this.device = device;
        this.frameBufferCache = frameBufferCache;
    }

    @Override // com.mojang.renderpearl.api.textures.GpuTextureView
    public boolean isClosed() {
        return this.closed;
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
        if (!this.closed) {
            this.closed = true;
            this.device.ensureCurrent();
            texture().removeViews();
            while (!this.fboKeys.isEmpty()) {
                this.frameBufferCache.destroyFbo((FrameBufferCache.CacheKey) this.fboKeys.getLast());
            }
        }
    }

    @Override // com.mojang.renderpearl.backend.common.BaseGpuTextureView, com.mojang.renderpearl.api.textures.GpuTextureView
    public GlTexture texture() {
        return (GlTexture) super.texture();
    }

    @Override // com.mojang.renderpearl.backend.opengl.FrameBufferAttachment
    public int glId() {
        return texture().id;
    }

    @Override // com.mojang.renderpearl.backend.opengl.FrameBufferAttachment
    public int fboMipLevel() {
        return baseMipLevel();
    }

    @Override // com.mojang.renderpearl.backend.opengl.FrameBufferAttachment
    public void addAssociatedFbo(final FrameBufferCache.CacheKey fboKey) {
        this.fboKeys.add(fboKey);
    }

    @Override // com.mojang.renderpearl.backend.opengl.FrameBufferAttachment
    public void removeAssociatedFbo(final FrameBufferCache.CacheKey fboKey) {
        this.fboKeys.remove(fboKey);
    }

    @Override // com.mojang.renderpearl.backend.opengl.FrameBufferAttachment
    public GpuFormat getFormat() {
        return texture().getFormat();
    }
}
