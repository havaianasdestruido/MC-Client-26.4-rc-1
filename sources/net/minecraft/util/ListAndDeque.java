package net.minecraft.util;

import java.io.Serializable;
import java.util.Deque;
import java.util.List;
import java.util.RandomAccess;

/* loaded from: client (1).jar:net/minecraft/util/ListAndDeque.class */
public interface ListAndDeque<T> extends List<T>, RandomAccess, Cloneable, Serializable, Deque<T> {
    @Override // 
    /* renamed from: reversed */
    ListAndDeque<T> mo2637reversed();

    T getFirst();

    T getLast();

    void addFirst(T t);

    void addLast(T t);

    T removeFirst();

    T removeLast();

    @Override // java.util.Deque, java.util.Queue
    default boolean offer(final T value) {
        return offerLast(value);
    }

    @Override // java.util.Deque, java.util.Queue
    default T remove() {
        return removeFirst();
    }

    @Override // java.util.Deque, java.util.Queue
    default T poll() {
        return pollFirst();
    }

    @Override // java.util.Deque, java.util.Queue
    default T element() {
        return getFirst();
    }

    @Override // java.util.Deque, java.util.Queue
    default T peek() {
        return peekFirst();
    }

    @Override // java.util.Deque
    default void push(final T value) {
        addFirst(value);
    }

    @Override // java.util.Deque
    default T pop() {
        return removeFirst();
    }
}
