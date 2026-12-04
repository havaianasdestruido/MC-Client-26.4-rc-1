package com.mojang.renderpearl.backend.opengl;

import com.mojang.jtracy.MemoryPool;
import com.mojang.jtracy.TracyClient;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.backend.common.BaseGpuBuffer;
import java.nio.ByteBuffer;
import java.util.Objects;
import org.lwjgl.system.MemoryUtil;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlBuffer.class */
public abstract class GlBuffer extends BaseGpuBuffer {
    protected static final MemoryPool MEMORY_POOL = TracyClient.createMemoryPool("GPU Buffers");
    protected final GlDevice device;
    private final int handle;
    protected final boolean canPersistentMap;
    protected int mappingRefCount;

    /* JADX INFO: Access modifiers changed from: protected */
    public GlBuffer(final GlDevice device, final int usage, final long size, final int handle, final boolean canPersistentMap) {
        super(usage, size);
        this.mappingRefCount = 0;
        this.device = device;
        this.handle = handle;
        this.canPersistentMap = canPersistentMap;
    }

    public int handle() {
        return this.handle;
    }

    @Override // com.mojang.renderpearl.backend.common.BaseGpuBuffer
    public void checkCanBeUsed() {
        if (!this.canPersistentMap && this.mappingRefCount != 0) {
            throw new IllegalStateException("Attempt to use buffer while mapped without persistent mapping capability");
        }
    }

    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlBuffer$Direct.class */
    static class Direct extends GlBuffer {
        private boolean closed;
        private final DirectStateAccess dsa;
        protected final int mappingFlags;
        protected ByteBuffer mappedBuffer;

        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public Direct(final GlDevice device, final GlHeuristics heuristics, final DirectStateAccess dsa, final int usage, final long size, final int handle, final boolean canPersistentMap) {
            super(device, usage, size, handle, canPersistentMap);
            this.dsa = dsa;
            int clampedSize = (int) Math.min(size, 2147483647L);
            MEMORY_POOL.malloc(handle, clampedSize);
            int mappingFlags = 0;
            mappingFlags = (usage & 1) != 0 ? 0 | 1 : mappingFlags;
            if ((usage & 2) != 0) {
                mappingFlags |= 2;
                if (!heuristics.isGlOnDx12()) {
                    mappingFlags |= 32;
                }
            }
            this.mappingFlags = canPersistentMap ? mappingFlags | 192 : mappingFlags;
            if (canPersistentMap && (usage & 3) != 0) {
                map(0L, size, (usage & 1) != 0, (usage & 2) != 0);
            }
        }

        @Override // com.mojang.renderpearl.api.buffers.GpuBuffer
        public boolean isClosed() {
            return this.closed;
        }

        @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
        public void close() {
            if (this.closed) {
                return;
            }
            this.closed = true;
            if (this.canPersistentMap && (usage() & 3) != 0) {
                unmap();
            }
            if (this.mappingRefCount != 0) {
                throw new IllegalStateException("Attempt to close a mapped buffer");
            }
            this.device.ensureCurrent();
            GlStateManager._glDeleteBuffers(handle());
            MEMORY_POOL.free(handle());
        }

        @Override // com.mojang.renderpearl.api.buffers.GpuBuffer
        public GpuBufferSlice.MappedView map(final long offset, final long length, final boolean read, final boolean write) {
            if (isClosed()) {
                throw new IllegalStateException("Buffer already closed");
            }
            if (!read && !write) {
                throw new IllegalArgumentException("At least read or write must be true");
            }
            if (read && (usage() & 1) == 0) {
                throw new IllegalStateException("Buffer is not readable");
            }
            if (write && (usage() & 2) == 0) {
                throw new IllegalStateException("Buffer is not writable");
            }
            if (offset + length > size()) {
                size();
                IllegalArgumentException illegalArgumentException = new IllegalArgumentException("Cannot map more data than this buffer can hold (attempting to map " + length + " bytes at offset " + illegalArgumentException + " from " + offset + " size buffer)");
                throw illegalArgumentException;
            } else if (offset > 2147483647L || length > 2147483647L) {
                throw new IllegalArgumentException("Mapping buffers larger than 2GB is not supported");
            } else {
                if (offset < 0 || length < 0) {
                    throw new IllegalArgumentException("Offset or length must be positive integer values");
                }
                this.mappingRefCount++;
                if (this.mappedBuffer == null) {
                    this.device.ensureCurrent();
                    GlStateManager.clearGlErrors();
                    this.mappedBuffer = this.dsa.mapBufferRange(handle(), 0L, size(), this.mappingFlags, usage());
                    if (this.mappedBuffer == null) {
                        throw new IllegalStateException("Failed to map buffer");
                    }
                }
                return new GpuBufferSlice.MappedView(slice(offset, length), MemoryUtil.memSlice(this.mappedBuffer, (int) offset, (int) length), new Runnable(this) { // from class: com.mojang.renderpearl.backend.opengl.GlBuffer.Direct.1
                    private boolean closed;
                    final /* synthetic */ Direct this$0;

                    {
                        Objects.requireNonNull(this);
                        this.this$0 = this;
                        this.closed = false;
                    }

                    @Override // java.lang.Runnable
                    public void run() {
                        if (this.closed) {
                            return;
                        }
                        this.closed = true;
                        this.this$0.unmap();
                    }
                });
            }
        }

        private void unmap() {
            this.mappingRefCount--;
            if (this.mappingRefCount == 0) {
                this.device.ensureCurrent();
                this.dsa.unmapBuffer(handle(), usage());
                this.mappedBuffer = null;
            }
        }
    }
}
