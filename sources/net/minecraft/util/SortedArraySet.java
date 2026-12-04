package net.minecraft.util;

import it.unimi.dsi.fastutil.objects.ObjectArrays;
import java.util.AbstractSet;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/* loaded from: client (1).jar:net/minecraft/util/SortedArraySet.class */
public class SortedArraySet<T> extends AbstractSet<T> {
    private static final int DEFAULT_INITIAL_CAPACITY = 10;
    private final Comparator<T> comparator;
    private T[] contents;
    private int size;

    private SortedArraySet(final int initialCapacity, final Comparator<T> comparator) {
        this.comparator = comparator;
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("Initial capacity (" + initialCapacity + ") is negative");
        }
        this.contents = (T[]) castRawArray(new Object[initialCapacity]);
    }

    public static <T extends Comparable<T>> SortedArraySet<T> create() {
        return create(10);
    }

    public static <T extends Comparable<T>> SortedArraySet<T> create(final int initialCapacity) {
        return new SortedArraySet<>(initialCapacity, Comparator.naturalOrder());
    }

    public static <T> SortedArraySet<T> create(final Comparator<T> comparator) {
        return create(comparator, 10);
    }

    public static <T> SortedArraySet<T> create(final Comparator<T> comparator, final int initialCapacity) {
        return new SortedArraySet<>(initialCapacity, comparator);
    }

    /* JADX WARN: Multi-variable type inference failed */
    private static <T> T[] castRawArray(final Object[] array) {
        return array;
    }

    private int findIndex(final T t) {
        return Arrays.binarySearch(this.contents, 0, this.size, t, this.comparator);
    }

    private static int getInsertionPosition(final int position) {
        return (-position) - 1;
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
    public boolean add(final T t) {
        int position = findIndex(t);
        if (position >= 0) {
            return false;
        }
        int pos = getInsertionPosition(position);
        addInternal(t, pos);
        return true;
    }

    private void grow(int capacity) {
        if (capacity <= this.contents.length) {
            return;
        }
        if (this.contents != ObjectArrays.DEFAULT_EMPTY_ARRAY) {
            capacity = Util.growByHalf(this.contents.length, capacity);
        } else if (capacity < 10) {
            capacity = 10;
        }
        Object[] t = new Object[capacity];
        System.arraycopy(this.contents, 0, t, 0, this.size);
        this.contents = (T[]) castRawArray(t);
    }

    private void addInternal(final T t, final int pos) {
        grow(this.size + 1);
        if (pos != this.size) {
            System.arraycopy(this.contents, pos, this.contents, pos + 1, this.size - pos);
        }
        this.contents[pos] = t;
        this.size++;
    }

    private void removeInternal(final int position) {
        this.size--;
        if (position != this.size) {
            System.arraycopy(this.contents, position + 1, this.contents, position, this.size - position);
        }
        this.contents[this.size] = null;
    }

    private T getInternal(final int position) {
        return this.contents[position];
    }

    public T addOrGet(final T t) {
        int position = findIndex(t);
        if (position >= 0) {
            return getInternal(position);
        }
        addInternal(t, getInsertionPosition(position));
        return t;
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
    public boolean remove(final Object o) {
        int position = findIndex(o);
        if (position >= 0) {
            removeInternal(position);
            return true;
        }
        return false;
    }

    public T get(final T t) {
        int position = findIndex(t);
        if (position >= 0) {
            return getInternal(position);
        }
        return null;
    }

    public T first() {
        return getInternal(0);
    }

    public T last() {
        return getInternal(this.size - 1);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
    public boolean contains(final Object o) {
        int result = findIndex(o);
        return result >= 0;
    }

    /* loaded from: client (1).jar:net/minecraft/util/SortedArraySet$ArrayIterator.class */
    private class ArrayIterator implements Iterator<T> {
        private int index;
        private int last;
        final /* synthetic */ SortedArraySet this$0;

        private ArrayIterator(final SortedArraySet this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.last = -1;
        }

        @Override // java.util.Iterator
        public boolean hasNext() {
            return this.index < this.this$0.size;
        }

        @Override // java.util.Iterator
        public T next() {
            if (this.index >= this.this$0.size) {
                throw new NoSuchElementException();
            }
            int i = this.index;
            this.index = i + 1;
            this.last = i;
            return this.this$0.contents[this.last];
        }

        @Override // java.util.Iterator
        public void remove() {
            if (this.last == -1) {
                throw new IllegalStateException();
            }
            this.this$0.removeInternal(this.last);
            this.index--;
            this.last = -1;
        }
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.lang.Iterable, java.util.Set
    public Iterator<T> iterator() {
        return new ArrayIterator(this);
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
    public int size() {
        return this.size;
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
    public Object[] toArray() {
        return Arrays.copyOf(this.contents, this.size, Object[].class);
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
    public <U> U[] toArray(final U[] a) {
        if (a.length < this.size) {
            return (U[]) Arrays.copyOf(this.contents, this.size, a.getClass());
        }
        System.arraycopy(this.contents, 0, a, 0, this.size);
        if (a.length > this.size) {
            a[this.size] = null;
        }
        return a;
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
    public void clear() {
        Arrays.fill(this.contents, 0, this.size, (Object) null);
        this.size = 0;
    }

    @Override // java.util.AbstractSet, java.util.Collection, java.util.Set
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o instanceof SortedArraySet) {
            SortedArraySet<?> that = (SortedArraySet) o;
            if (this.comparator.equals(that.comparator)) {
                return this.size == that.size && Arrays.equals(this.contents, that.contents);
            }
        }
        return super.equals(o);
    }
}
