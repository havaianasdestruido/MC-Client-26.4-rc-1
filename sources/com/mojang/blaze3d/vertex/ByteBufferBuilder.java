package com.mojang.blaze3d.vertex;

import com.mojang.jtracy.MemoryPool;
import com.mojang.jtracy.TracyClient;
import com.mojang.logging.LogUtils;
import java.nio.ByteBuffer;
import java.util.Objects;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/blaze3d/vertex/ByteBufferBuilder.class */
public class ByteBufferBuilder implements AutoCloseable {
    private static final MemoryPool MEMORY_POOL = TracyClient.createMemoryPool("ByteBufferBuilder");
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final MemoryUtil.MemoryAllocator ALLOCATOR = MemoryUtil.getAllocator(false);
    private static final long DEFAULT_MAX_CAPACITY = 4294967295L;
    private static final int MAX_GROWTH_SIZE = 2097152;
    private static final int BUFFER_FREED_GENERATION = -1;
    private long pointer;
    private long capacity;
    private final long maxCapacity;
    private long writeOffset;
    private long nextResultOffset;
    private int resultCount;
    private int generation;

    public ByteBufferBuilder(final int initialCapacity, final long maxCapacity) {
        this.capacity = initialCapacity;
        this.maxCapacity = maxCapacity;
        this.pointer = ALLOCATOR.malloc(initialCapacity);
        MEMORY_POOL.malloc(this.pointer, initialCapacity);
        if (this.pointer == 0) {
            throw new OutOfMemoryError("Failed to allocate " + initialCapacity + " bytes");
        }
    }

    public ByteBufferBuilder(final int initialCapacity) {
        this(initialCapacity, DEFAULT_MAX_CAPACITY);
    }

    public static ByteBufferBuilder exactlySized(final int capacity) {
        return new ByteBufferBuilder(capacity, capacity);
    }

    public long reserve(final int size) {
        long offset = this.writeOffset;
        long nextOffset = Math.addExact(offset, size);
        ensureCapacity(nextOffset);
        this.writeOffset = nextOffset;
        return Math.addExact(this.pointer, offset);
    }

    private void ensureCapacity(final long requiredCapacity) {
        if (requiredCapacity > this.capacity) {
            if (requiredCapacity > this.maxCapacity) {
                IllegalArgumentException illegalArgumentException = new IllegalArgumentException("Maximum capacity of ByteBufferBuilder (" + this.maxCapacity + ") exceeded, required " + illegalArgumentException);
                throw illegalArgumentException;
            }
            long preferredGrowth = Math.min(this.capacity, 2097152L);
            long newCapacity = Math.clamp(this.capacity + preferredGrowth, requiredCapacity, this.maxCapacity);
            resize(newCapacity);
        }
    }

    private void resize(final long newCapacity) {
        MEMORY_POOL.free(this.pointer);
        this.pointer = ALLOCATOR.realloc(this.pointer, newCapacity);
        MEMORY_POOL.malloc(this.pointer, (int) Math.min(newCapacity, 2147483647L));
        LOGGER.debug("Needed to grow BufferBuilder buffer: Old size {} bytes, new size {} bytes.", Long.valueOf(this.capacity), Long.valueOf(newCapacity));
        if (this.pointer == 0) {
            OutOfMemoryError outOfMemoryError = new OutOfMemoryError("Failed to resize buffer from " + this.capacity + " bytes to " + outOfMemoryError + " bytes");
            throw outOfMemoryError;
        } else {
            this.capacity = newCapacity;
        }
    }

    public Result build() {
        checkOpen();
        long offset = this.nextResultOffset;
        long size = this.writeOffset - offset;
        if (size == 0) {
            return null;
        }
        if (size > 2147483647L) {
            throw new IllegalStateException("Cannot build buffer larger than 2147483647 bytes (was " + size + ")");
        }
        this.nextResultOffset = this.writeOffset;
        this.resultCount++;
        return new Result(this, offset, (int) size, this.generation);
    }

    public void clear() {
        if (this.resultCount > 0) {
            LOGGER.warn("Clearing BufferBuilder with unused batches");
        }
        discard();
    }

    public void discard() {
        checkOpen();
        if (this.resultCount > 0) {
            discardResults();
            this.resultCount = 0;
        }
    }

    private boolean isValid(final int generation) {
        return generation == this.generation;
    }

    private void freeResult() {
        int i = this.resultCount - 1;
        this.resultCount = i;
        if (i <= 0) {
            discardResults();
        }
    }

    private void discardResults() {
        long currentSize = this.writeOffset - this.nextResultOffset;
        if (currentSize > 0) {
            MemoryUtil.memCopy(this.pointer + this.nextResultOffset, this.pointer, currentSize);
        }
        this.writeOffset = currentSize;
        this.nextResultOffset = 0L;
        this.generation++;
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        if (this.pointer != 0) {
            MEMORY_POOL.free(this.pointer);
            ALLOCATOR.free(this.pointer);
            this.pointer = 0L;
            this.generation = -1;
        }
    }

    private void checkOpen() {
        if (this.pointer == 0) {
            throw new IllegalStateException("Buffer has been freed");
        }
    }

    /* loaded from: client (1).jar:com/mojang/blaze3d/vertex/ByteBufferBuilder$Result.class */
    public class Result implements AutoCloseable {
        private final long offset;
        private final int size;
        private final int generation;
        private boolean closed;
        final /* synthetic */ ByteBufferBuilder this$0;

        private Result(final ByteBufferBuilder this$0, final long offset, final int size, final int generation) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.offset = offset;
            this.size = size;
            this.generation = generation;
        }

        public ByteBuffer byteBuffer() {
            if (!this.this$0.isValid(this.generation)) {
                throw new IllegalStateException("Buffer is no longer valid");
            }
            return MemoryUtil.memByteBuffer(this.this$0.pointer + this.offset, this.size);
        }

        public int size() {
            return this.size;
        }

        @Override // java.lang.AutoCloseable
        public void close() {
            if (this.closed) {
                return;
            }
            this.closed = true;
            if (this.this$0.isValid(this.generation)) {
                this.this$0.freeResult();
            }
        }
    }
}
