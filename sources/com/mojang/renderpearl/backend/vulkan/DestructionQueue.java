package com.mojang.renderpearl.backend.vulkan;

import com.mojang.renderpearl.util.UncheckedAutoCloseable;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import it.unimi.dsi.fastutil.objects.ReferenceList;
import java.util.Objects;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/DestructionQueue.class */
public class DestructionQueue<T> implements UncheckedAutoCloseable {
    private final Destroyer<T> destroyCallback;
    private final ReferenceList<ReferenceArrayList<T>> destructionQueues;
    private int currentDestructionQueueIndex = 0;

    public DestructionQueue(final int internalQueueCount, final Destroyer<T> destroyCallback) {
        this.destroyCallback = destroyCallback;
        this.destructionQueues = new ReferenceArrayList(internalQueueCount);
        for (int i = 0; i < internalQueueCount; i++) {
            this.destructionQueues.add(new ReferenceArrayList());
        }
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
        int i = 0;
        while (i < this.destructionQueues.size()) {
            if (rotate()) {
                i = 0;
            }
            i++;
        }
    }

    public boolean rotate() {
        this.currentDestructionQueueIndex++;
        this.currentDestructionQueueIndex %= this.destructionQueues.size();
        ReferenceArrayList<T> currentQueue = (ReferenceArrayList) this.destructionQueues.set(this.currentDestructionQueueIndex, new ReferenceArrayList());
        if (currentQueue.isEmpty()) {
            return false;
        }
        this.destroyCallback.begin(currentQueue.size());
        Destroyer<T> destroyer = this.destroyCallback;
        Objects.requireNonNull(destroyer);
        currentQueue.forEach(this::destroy);
        this.destroyCallback.end();
        return true;
    }

    public void add(final T t) {
        ReferenceArrayList<T> currentQueue = (ReferenceArrayList) this.destructionQueues.get(this.currentDestructionQueueIndex);
        currentQueue.add(t);
    }

    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/DestructionQueue$Destroyer.class */
    public interface Destroyer<T> {
        void destroy(T t);

        default void begin(final int count) {
        }

        default void end() {
        }
    }
}
