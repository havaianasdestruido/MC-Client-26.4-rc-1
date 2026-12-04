package com.mojang.renderpearl.backend.vulkan;

import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.backend.common.BaseGpuBuffer;
import java.nio.ByteBuffer;
import java.util.Objects;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.vma.Vma;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/VulkanGpuBuffer.class */
public abstract class VulkanGpuBuffer extends BaseGpuBuffer implements Destroyable {
    private final long vkBuffer;

    public VulkanGpuBuffer(final long vkBuffer, final int usage, final long size) {
        super(usage, size);
        this.vkBuffer = vkBuffer;
    }

    public long vkBuffer() {
        return this.vkBuffer;
    }

    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/VulkanGpuBuffer$Direct.class */
    public static class Direct extends VulkanGpuBuffer {
        private boolean closed;
        protected final VulkanDevice device;
        private final long vmaAllocation;
        private int mappingRefCount;

        /* JADX WARN: Illegal instructions before constructor call */
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public Direct(final com.mojang.renderpearl.backend.vulkan.VulkanDevice r9, final java.util.function.Supplier<java.lang.String> r10, final int r11, final long r12, final boolean r14) {
            /*
                Method dump skipped, instructions count: 324
                To view this dump change 'Code comments level' option to 'DEBUG'
            */
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.vulkan.VulkanGpuBuffer.Direct.<init>(com.mojang.renderpearl.backend.vulkan.VulkanDevice, java.util.function.Supplier, int, long, boolean):void");
        }

        @Override // com.mojang.renderpearl.backend.vulkan.Destroyable
        public void destroy() {
            Vma.vmaDestroyBuffer(this.device.vma(), vkBuffer(), this.vmaAllocation);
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
            if (this.mappingRefCount != 0) {
                throw new IllegalStateException("Attempt to close a mapped buffer");
            }
            this.device.createCommandEncoder().queueForDestroy(this);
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
            } else if (length > 2147483647L) {
                throw new IllegalArgumentException("Mapping buffer slice larger than 2GB is not supported");
            } else {
                if (offset < 0 || length < 0) {
                    throw new IllegalArgumentException("Offset or length must be positive integer values");
                }
                this.mappingRefCount++;
                MemoryStack stack = MemoryStack.stackPush();
                try {
                    PointerBuffer pointer = stack.callocPointer(1);
                    VulkanUtils.crashIfFailure(this.device, Vma.vmaMapMemory(this.device.vma(), this.vmaAllocation, pointer), "Failed to map buffer");
                    ByteBuffer byteBuffer = MemoryUtil.memByteBuffer(pointer.get(0) + offset, (int) length);
                    GpuBufferSlice.MappedView mappedView = new GpuBufferSlice.MappedView(slice(offset, length), byteBuffer, new Runnable(this) { // from class: com.mojang.renderpearl.backend.vulkan.VulkanGpuBuffer.Direct.1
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
                            this.this$0.mappingRefCount--;
                            Vma.vmaUnmapMemory(this.this$0.device.vma(), this.this$0.vmaAllocation);
                        }
                    });
                    if (stack != null) {
                        stack.close();
                    }
                    return mappedView;
                } catch (Throwable th) {
                    if (stack != null) {
                        try {
                            stack.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            }
        }
    }
}
