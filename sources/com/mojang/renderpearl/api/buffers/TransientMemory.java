package com.mojang.renderpearl.api.buffers;

import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import java.nio.ByteBuffer;
import java.util.List;

/* loaded from: client (1).jar:com/mojang/renderpearl/api/buffers/TransientMemory.class */
public interface TransientMemory {
    ByteBuffer allocateCpu(final long size, final long alignment, final long minimumAllocation, final long elementSize);

    GpuBufferSlice.MappedView allocateStaging(final long size, final long alignment, final int usage, final long minimumAllocation, final long elementSize);

    GpuBufferSlice allocateGpu(final long size, final long alignment, final int usage, final long minimumAllocation, final long elementSize);

    GpuBufferSlice.MappedView allocateGpuMapped(final long size, final long alignment, final int usage, final long minimumAllocation, final long elementSize);

    GpuBufferSlice uploadStaging(final List<ByteBuffer> data, final long alignment, final int usage, final long minimumAllocation, final long elementSize);

    GpuBufferSlice uploadGpu(final List<ByteBuffer> data, final long alignment, final int usage, final long minimumAllocation, final long elementSize);

    List<GpuBufferSlice> multiUploadStaging(final List<ByteBuffer> data, final long alignment, final int usage);

    List<GpuBufferSlice> multiUploadGpu(final List<ByteBuffer> data, final long alignment, final int usage);

    default ByteBuffer allocateCpu(final long size, final long alignment) {
        return allocateCpu(size, alignment, size, 1L);
    }

    default GpuBufferSlice.MappedView allocateStaging(final long size, final long alignment, final int usage) {
        return allocateStaging(size, alignment, usage, size, 1L);
    }

    default GpuBufferSlice allocateGpu(final long size, final long alignment, final int usage) {
        return allocateGpu(size, alignment, usage, size, 1L);
    }

    default GpuBufferSlice.MappedView allocateGpuMapped(final long size, final long alignment, final int usage) {
        return allocateGpuMapped(size, alignment, usage, size, 1L);
    }

    default GpuBufferSlice uploadStaging(final ByteBuffer data, final long alignment, final int usage) {
        return uploadStaging(data, alignment, usage, data.remaining(), 1L);
    }

    default GpuBufferSlice uploadStaging(final ByteBuffer data, final long alignment, final int usage, final long minimumAllocation, final long elementSize) {
        return uploadStaging(List.of(data), alignment, usage, minimumAllocation, elementSize);
    }

    default GpuBufferSlice uploadStaging(final List<ByteBuffer> data, final long alignment, final int usage) {
        long totalSize = 0;
        for (ByteBuffer buffer : data) {
            totalSize += buffer.remaining();
        }
        return uploadStaging(data, alignment, usage, totalSize, 1L);
    }

    default GpuBufferSlice uploadGpu(final ByteBuffer data, final long alignment, final int usage) {
        return uploadGpu(data, alignment, usage, data.remaining(), 1L);
    }

    default GpuBufferSlice uploadGpu(final ByteBuffer data, final long alignment, final int usage, final long minimumAllocation, final long elementSize) {
        return uploadGpu(List.of(data), alignment, usage, minimumAllocation, elementSize);
    }

    default GpuBufferSlice uploadGpu(final List<ByteBuffer> data, final long alignment, final int usage) {
        long totalSize = 0;
        for (ByteBuffer buffer : data) {
            totalSize += buffer.remaining();
        }
        return uploadGpu(data, alignment, usage, totalSize, 1L);
    }
}
