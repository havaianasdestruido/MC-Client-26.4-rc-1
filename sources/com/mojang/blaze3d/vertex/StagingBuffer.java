package com.mojang.blaze3d.vertex;

import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.device.GpuDevice;
import java.nio.ByteBuffer;
import java.util.Objects;
import net.minecraft.client.renderer.MappableRingBuffer;
import org.lwjgl.system.MemoryUtil;

/* loaded from: client (1).jar:com/mojang/blaze3d/vertex/StagingBuffer.class */
public abstract class StagingBuffer implements AutoCloseable {
    private int nextWriteOffset;
    private int usedBufferCount;

    protected abstract ByteBuffer getWriteBuffer();

    protected abstract void copyTo(final CommandEncoder encoder, final GpuBuffer dstBuffer, long dstOffset, long stagingBufferOffset, long copySize);

    @Override // java.lang.AutoCloseable
    public abstract void close();

    public static StagingBuffer create(final String name, final GpuDevice gpuDevice, final int bufferSize) {
        if (gpuDevice.getDeviceInfo().hintsAndWorkarounds().writeToBufferIsSlow() && gpuDevice.getDeviceInfo().features().persistentMapping()) {
            return new PersistentlyMapped(name, bufferSize);
        }
        return new Cpu(bufferSize);
    }

    public BufferHandle tryAppend(final ByteBuffer buffer) {
        int writeOffset = this.nextWriteOffset;
        int bufferSize = buffer.remaining();
        ByteBuffer writeBuffer = getWriteBuffer();
        if (bufferSize > writeBuffer.capacity()) {
            throw new IllegalArgumentException("Cannot fit allocation of size " + bufferSize + " into staging buffer of size " + writeBuffer.capacity());
        }
        if (bufferSize > writeBuffer.capacity() - writeOffset) {
            return null;
        }
        MemoryUtil.memCopy(buffer, writeBuffer.position(writeOffset));
        this.nextWriteOffset += bufferSize;
        this.usedBufferCount++;
        return new BufferHandle(this, writeOffset, bufferSize);
    }

    protected void rotateBuffer() {
    }

    public Uploader startUploading(final CommandEncoder encoder) {
        return new Uploader(this, encoder);
    }

    private void tryClearAndRotate() {
        if (this.nextWriteOffset > 0 && this.usedBufferCount == 0) {
            rotateBuffer();
            this.nextWriteOffset = 0;
        }
    }

    /* loaded from: client (1).jar:com/mojang/blaze3d/vertex/StagingBuffer$Cpu.class */
    private static class Cpu extends StagingBuffer {
        private final ByteBuffer stagingBuffer;

        private Cpu(final int bufferSize) {
            this.stagingBuffer = MemoryUtil.memAlloc(bufferSize);
        }

        @Override // com.mojang.blaze3d.vertex.StagingBuffer
        protected ByteBuffer getWriteBuffer() {
            return this.stagingBuffer;
        }

        @Override // com.mojang.blaze3d.vertex.StagingBuffer
        protected void copyTo(final CommandEncoder encoder, final GpuBuffer dstBuffer, final long dstOffset, final long stagingBufferOffset, final long copySize) {
            encoder.writeToBuffer(dstBuffer.slice(dstOffset, copySize), this.stagingBuffer.slice((int) stagingBufferOffset, (int) copySize));
        }

        @Override // com.mojang.blaze3d.vertex.StagingBuffer, java.lang.AutoCloseable
        public void close() {
            MemoryUtil.memFree(this.stagingBuffer);
        }
    }

    /* loaded from: client (1).jar:com/mojang/blaze3d/vertex/StagingBuffer$PersistentlyMapped.class */
    private static class PersistentlyMapped extends StagingBuffer {
        private final MappableRingBuffer mappableRingBuffer;
        private GpuBufferSlice.MappedView currentMappedView;
        private GpuBuffer currentGPUBuffer;
        private ByteBuffer currentBuffer;

        private PersistentlyMapped(final String name, final int bufferSize) {
            this.mappableRingBuffer = new MappableRingBuffer(() -> {
                return name + " staging buffer";
            }, 18, bufferSize / 2);
            this.currentGPUBuffer = this.mappableRingBuffer.currentBuffer();
            this.currentMappedView = this.currentGPUBuffer.map(false, true);
            this.currentBuffer = this.currentMappedView.data();
        }

        @Override // com.mojang.blaze3d.vertex.StagingBuffer
        protected ByteBuffer getWriteBuffer() {
            return this.currentBuffer;
        }

        @Override // com.mojang.blaze3d.vertex.StagingBuffer
        protected void copyTo(final CommandEncoder encoder, final GpuBuffer dstBuffer, final long dstOffset, final long stagingBufferOffset, final long copySize) {
            encoder.copyToBuffer(this.currentGPUBuffer.slice(stagingBufferOffset, copySize), dstBuffer.slice(dstOffset, copySize));
        }

        @Override // com.mojang.blaze3d.vertex.StagingBuffer
        protected void rotateBuffer() {
            this.currentMappedView.close();
            this.mappableRingBuffer.rotate();
            this.currentGPUBuffer = this.mappableRingBuffer.currentBuffer();
            this.currentMappedView = this.currentGPUBuffer.map(false, true);
            this.currentBuffer = this.currentMappedView.data();
        }

        @Override // com.mojang.blaze3d.vertex.StagingBuffer, java.lang.AutoCloseable
        public void close() {
            this.currentMappedView.close();
            this.mappableRingBuffer.close();
        }
    }

    /* loaded from: client (1).jar:com/mojang/blaze3d/vertex/StagingBuffer$Uploader.class */
    public class Uploader implements AutoCloseable {
        private final CommandEncoder encoder;
        final /* synthetic */ StagingBuffer this$0;

        public Uploader(final StagingBuffer this$0, final CommandEncoder encoder) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.encoder = encoder;
        }

        public void copyTo(final BufferHandle srcBuffer, final GpuBuffer dstBuffer, final long dstOffset) {
            srcBuffer.checkValidFor(this.this$0);
            this.this$0.copyTo(this.encoder, dstBuffer, dstOffset, srcBuffer.offset, srcBuffer.size);
        }

        @Override // java.lang.AutoCloseable
        public void close() {
            this.this$0.tryClearAndRotate();
        }

        public void checkValidFor(final StagingBuffer stagingBuffer) {
            if (stagingBuffer != this.this$0) {
                throw new IllegalArgumentException("Uploader is not valid for " + String.valueOf(stagingBuffer));
            }
        }
    }

    /* loaded from: client (1).jar:com/mojang/blaze3d/vertex/StagingBuffer$BufferHandle.class */
    public class BufferHandle implements AutoCloseable {
        private final int offset;
        private final int size;
        private boolean closed;
        final /* synthetic */ StagingBuffer this$0;

        public BufferHandle(final StagingBuffer this$0, final int offset, final int size) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.offset = offset;
            this.size = size;
        }

        private void checkValidFor(final StagingBuffer stagingBuffer) {
            if (this.closed) {
                throw new IllegalStateException("Buffer has already been closed");
            }
            if (stagingBuffer != this.this$0) {
                throw new IllegalArgumentException("Buffer is not valid for " + String.valueOf(stagingBuffer));
            }
        }

        public long size() {
            return this.size;
        }

        @Override // java.lang.AutoCloseable
        public void close() {
            if (this.closed) {
                return;
            }
            this.closed = true;
            this.this$0.usedBufferCount--;
        }
    }
}
