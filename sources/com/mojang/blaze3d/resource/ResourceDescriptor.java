package com.mojang.blaze3d.resource;

/* loaded from: client (1).jar:com/mojang/blaze3d/resource/ResourceDescriptor.class */
public interface ResourceDescriptor<T> {
    T allocate();

    void free(T resource);

    default void prepare(final T resource) {
    }

    default boolean canUsePhysicalResource(final ResourceDescriptor<?> other) {
        return equals(other);
    }
}
