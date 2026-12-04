package com.mojang.blaze3d.resource;

/* loaded from: client (1).jar:com/mojang/blaze3d/resource/GraphicsResourceAllocator.class */
public interface GraphicsResourceAllocator {
    public static final GraphicsResourceAllocator UNPOOLED = new GraphicsResourceAllocator() { // from class: com.mojang.blaze3d.resource.GraphicsResourceAllocator.1
        @Override // com.mojang.blaze3d.resource.GraphicsResourceAllocator
        public <T> T acquire(final ResourceDescriptor<T> descriptor) {
            T resource = descriptor.allocate();
            descriptor.prepare(resource);
            return resource;
        }

        @Override // com.mojang.blaze3d.resource.GraphicsResourceAllocator
        public <T> void release(final ResourceDescriptor<T> descriptor, final T resource) {
            descriptor.free(resource);
        }
    };

    <T> T acquire(ResourceDescriptor<T> descriptor);

    <T> void release(ResourceDescriptor<T> descriptor, T resource);
}
