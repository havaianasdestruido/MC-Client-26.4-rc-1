package com.mojang.renderpearl.backend.opengl;

import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.backend.opengl.FrameBufferCache;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/FrameBufferAttachment.class */
public interface FrameBufferAttachment {
    int glId();

    int fboMipLevel();

    void addAssociatedFbo(FrameBufferCache.CacheKey fboKey);

    void removeAssociatedFbo(FrameBufferCache.CacheKey fboKey);

    GpuFormat getFormat();
}
