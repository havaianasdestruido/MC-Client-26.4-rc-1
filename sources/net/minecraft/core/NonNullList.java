package net.minecraft.core;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/* loaded from: client (1).jar:net/minecraft/core/NonNullList.class */
public class NonNullList<E> extends AbstractList<E> {
    private final List<E> list;
    private final E defaultValue;

    public static <E> NonNullList<E> create() {
        return new NonNullList<>(new ArrayList(), null);
    }

    public static <E> NonNullList<E> createWithCapacity(final int capacity) {
        return new NonNullList<>(new ArrayList(capacity), null);
    }

    public static <E> NonNullList<E> withSize(final int size, final E defaultValue) {
        Objects.requireNonNull(defaultValue);
        Object[] objects = new Object[size];
        Arrays.fill(objects, defaultValue);
        return new NonNullList<>(Arrays.asList(objects), defaultValue);
    }

    @SafeVarargs
    public static <E> NonNullList<E> of(final E defaultValue, final E... values) {
        return new NonNullList<>(Arrays.asList(values), defaultValue);
    }

    protected NonNullList(final List<E> list, final E defaultValue) {
        this.list = list;
        this.defaultValue = defaultValue;
    }

    @Override // java.util.AbstractList, java.util.List
    public E get(final int index) {
        return this.list.get(index);
    }

    @Override // java.util.AbstractList, java.util.List
    public E set(final int index, final E element) {
        Objects.requireNonNull(element);
        return this.list.set(index, element);
    }

    @Override // java.util.AbstractList, java.util.List
    public void add(final int index, final E element) {
        Objects.requireNonNull(element);
        this.list.add(index, element);
    }

    @Override // java.util.AbstractList, java.util.List
    public E remove(final int index) {
        return this.list.remove(index);
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public int size() {
        return this.list.size();
    }

    @Override // java.util.AbstractList, java.util.AbstractCollection, java.util.Collection, java.util.List
    public void clear() {
        if (this.defaultValue == null) {
            super.clear();
            return;
        }
        for (int i = 0; i < size(); i++) {
            set(i, this.defaultValue);
        }
    }
}
