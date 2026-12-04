package net.minecraft.util;

import com.google.common.collect.AbstractIterator;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayDeque;
import java.util.Deque;

/* loaded from: client (1).jar:net/minecraft/util/SequencedPriorityIterator.class */
public final class SequencedPriorityIterator<T> extends AbstractIterator<T> {
    private static final int MIN_PRIO = Integer.MIN_VALUE;
    private Deque<T> highestPrioQueue = null;
    private int highestPrio = Integer.MIN_VALUE;
    private final Int2ObjectMap<Deque<T>> queuesByPriority = new Int2ObjectOpenHashMap();

    public void add(final T data, final int priority) {
        if (priority == this.highestPrio && this.highestPrioQueue != null) {
            this.highestPrioQueue.addLast(data);
            return;
        }
        Deque<T> queue = (Deque) this.queuesByPriority.computeIfAbsent(priority, order -> {
            return new ArrayDeque();
        });
        queue.addLast(data);
        if (priority >= this.highestPrio) {
            this.highestPrioQueue = queue;
            this.highestPrio = priority;
        }
    }

    protected T computeNext() {
        if (this.highestPrioQueue == null) {
            return (T) endOfData();
        }
        T result = this.highestPrioQueue.removeFirst();
        if (result == null) {
            return (T) endOfData();
        }
        if (this.highestPrioQueue.isEmpty()) {
            switchCacheToNextHighestPrioQueue();
        }
        return result;
    }

    private void switchCacheToNextHighestPrioQueue() {
        int foundHighestPrio = Integer.MIN_VALUE;
        Deque<T> foundHighestPrioQueue = null;
        ObjectIterator it = Int2ObjectMaps.fastIterable(this.queuesByPriority).iterator();
        while (it.hasNext()) {
            Int2ObjectMap.Entry<Deque<T>> entry = (Int2ObjectMap.Entry) it.next();
            Deque<T> queue = (Deque) entry.getValue();
            int prio = entry.getIntKey();
            if (prio > foundHighestPrio && !queue.isEmpty()) {
                foundHighestPrio = prio;
                foundHighestPrioQueue = queue;
                if (prio == this.highestPrio - 1) {
                    break;
                }
            }
        }
        this.highestPrio = foundHighestPrio;
        this.highestPrioQueue = foundHighestPrioQueue;
    }
}
