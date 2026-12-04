package com.mojang.blaze3d.resource;

import com.google.common.annotations.VisibleForTesting;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;

/* loaded from: client (1).jar:com/mojang/blaze3d/resource/CrossFrameResourcePool.class */
public class CrossFrameResourcePool implements GraphicsResourceAllocator, AutoCloseable {
    private final int framesToKeepResource;
    private final Deque<ResourceEntry<?>> pool = new ArrayDeque();

    public CrossFrameResourcePool(final int framesToKeepResource) {
        this.framesToKeepResource = framesToKeepResource;
    }

    public void endFrame() {
        Iterator<? extends ResourceEntry<?>> iterator = this.pool.iterator();
        while (iterator.hasNext()) {
            ResourceEntry<?> entry = iterator.next();
            int i = ((ResourceEntry) entry).framesToLive;
            ((ResourceEntry) entry).framesToLive = i - 1;
            if (i == 0) {
                entry.close();
                iterator.remove();
            }
        }
    }

    @Override // com.mojang.blaze3d.resource.GraphicsResourceAllocator
    public <T> T acquire(final ResourceDescriptor<T> descriptor) {
        T resource = (T) acquireWithoutPreparing(descriptor);
        descriptor.prepare(resource);
        return resource;
    }

    private <T> T acquireWithoutPreparing(final ResourceDescriptor<T> descriptor) {
        Iterator<? extends ResourceEntry<?>> iterator = this.pool.iterator();
        while (iterator.hasNext()) {
            ResourceEntry<?> entry = iterator.next();
            if (descriptor.canUsePhysicalResource(((ResourceEntry) entry).descriptor)) {
                iterator.remove();
                return ((ResourceEntry) entry).value;
            }
        }
        return descriptor.allocate();
    }

    @Override // com.mojang.blaze3d.resource.GraphicsResourceAllocator
    public <T> void release(final ResourceDescriptor<T> descriptor, final T resource) {
        this.pool.addFirst(new ResourceEntry<>(descriptor, resource, this.framesToKeepResource));
    }

    public void clear() {
        this.pool.forEach((v0) -> {
            v0.close();
        });
        this.pool.clear();
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        clear();
    }

    @VisibleForTesting
    protected Collection<ResourceEntry<?>> entries() {
        return this.pool;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @VisibleForTesting
    /* loaded from: client (1).jar:com/mojang/blaze3d/resource/CrossFrameResourcePool$ResourceEntry.class */
    public static final class ResourceEntry<T> implements AutoCloseable {
        private final ResourceDescriptor<T> descriptor;
        private final T value;
        private int framesToLive;

        private ResourceEntry(final ResourceDescriptor<T> descriptor, final T value, final int framesToLive) {
            this.descriptor = descriptor;
            this.value = value;
            this.framesToLive = framesToLive;
        }

        @Override // java.lang.AutoCloseable
        public void close() {
            this.descriptor.free(this.value);
        }
    }
}
