package com.mojang.renderpearl.api.buffers;

import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.util.UncheckedAutoCloseable;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/* loaded from: client (1).jar:com/mojang/renderpearl/api/buffers/GpuBuffer.class */
public interface GpuBuffer extends UncheckedAutoCloseable {
    public static final int USAGE_MAP_READ = 1;
    public static final int USAGE_MAP_WRITE = 2;
    public static final int USAGE_HINT_CLIENT_STORAGE = 4;
    public static final int USAGE_COPY_DST = 8;
    public static final int USAGE_COPY_SRC = 16;
    public static final int USAGE_VERTEX = 32;
    public static final int USAGE_INDEX = 64;
    public static final int USAGE_UNIFORM = 128;
    public static final int USAGE_UNIFORM_TEXEL_BUFFER = 256;
    public static final int USAGE_INDIRECT_PARAMETERS = 512;

    @Target({ElementType.TYPE_USE})
    @Retention(RetentionPolicy.CLASS)
    /* loaded from: client (1).jar:com/mojang/renderpearl/api/buffers/GpuBuffer$Usage.class */
    public @interface Usage {
    }

    long size();

    int usage();

    boolean isClosed();

    GpuBufferSlice.MappedView map(long offset, long length, boolean read, boolean write);

    default GpuBufferSlice slice(final long offset, final long length) {
        if (offset < 0 || length < 0 || offset + length > size()) {
            size();
            IllegalArgumentException illegalArgumentException = new IllegalArgumentException("Offset of " + offset + " and length " + illegalArgumentException + " would put new slice outside buffer's range (of 0," + length + ")");
            throw illegalArgumentException;
        }
        return new GpuBufferSlice(this, offset, length);
    }

    default GpuBufferSlice slice() {
        return new GpuBufferSlice(this, 0L, size());
    }

    default GpuBufferSlice.MappedView map(final boolean read, final boolean write) {
        return map(0L, size(), read, write);
    }
}
