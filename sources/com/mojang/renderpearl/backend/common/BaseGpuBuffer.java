package com.mojang.renderpearl.backend.common;

import com.mojang.renderpearl.api.buffers.GpuBuffer;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/common/BaseGpuBuffer.class */
public abstract class BaseGpuBuffer implements GpuBuffer {
    private final int usage;
    private final long size;

    public BaseGpuBuffer(final int usage, final long size) {
        this.size = size;
        this.usage = usage;
    }

    @Override // com.mojang.renderpearl.api.buffers.GpuBuffer
    public long size() {
        return this.size;
    }

    @Override // com.mojang.renderpearl.api.buffers.GpuBuffer
    public int usage() {
        return this.usage;
    }

    public void checkCanBeUsed() {
    }
}
