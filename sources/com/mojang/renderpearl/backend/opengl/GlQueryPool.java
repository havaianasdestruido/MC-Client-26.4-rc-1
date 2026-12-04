package com.mojang.renderpearl.backend.opengl;

import com.mojang.renderpearl.api.commands.GpuQueryPool;
import java.util.OptionalLong;
import org.lwjgl.opengl.GL33C;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlQueryPool.class */
public class GlQueryPool implements GpuQueryPool {
    private final GlDevice device;
    private final int[] handles;
    private boolean closed;

    public GlQueryPool(final GlDevice device, final int size) {
        this.device = device;
        this.handles = new int[size];
        GL33C.glGenQueries(this.handles);
    }

    @Override // com.mojang.renderpearl.api.commands.GpuQueryPool
    public int size() {
        return this.handles.length;
    }

    @Override // com.mojang.renderpearl.api.commands.GpuQueryPool
    public OptionalLong getValue(final int index) {
        this.device.ensureCurrent();
        int handle = this.handles[index];
        if (GL33C.glGetQueryObjecti(handle, 34919) == 0) {
            return OptionalLong.empty();
        }
        return OptionalLong.of(GL33C.glGetQueryObjectui64(handle, 34918));
    }

    @Override // com.mojang.renderpearl.api.commands.GpuQueryPool
    public OptionalLong[] getValues(final int index, final int count) {
        if (index + count > this.handles.length) {
            throw new IndexOutOfBoundsException("getValues would read out-of-bounds for an array of " + count + " starting at " + index + ", when total size is " + this.handles.length);
        }
        OptionalLong[] result = new OptionalLong[count];
        for (int i = 0; i < count; i++) {
            result[i] = getValue(index + i);
        }
        return result;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void writeTimestamp(final int index) {
        this.device.ensureCurrent();
        GL33C.glQueryCounter(this.handles[index], 36392);
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
        if (!this.closed) {
            this.closed = true;
            this.device.ensureCurrent();
            GL33C.glDeleteQueries(this.handles);
        }
    }
}
