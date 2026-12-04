package net.minecraft.util;

import com.google.common.annotations.VisibleForTesting;
import java.util.AbstractList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/* loaded from: client (1).jar:net/minecraft/util/ArrayListDeque.class */
public class ArrayListDeque<T> extends AbstractList<T> implements ListAndDeque<T> {
    private static final int MIN_GROWTH = 1;
    private Object[] contents;
    private int head;
    private int size;

    public ArrayListDeque() {
        this(1);
    }

    public ArrayListDeque(final int capacity) {
        this.contents = new Object[capacity];
        this.head = 0;
        this.size = 0;
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List, java.util.Deque
    public int size() {
        return this.size;
    }

    @VisibleForTesting
    public int capacity() {
        return this.contents.length;
    }

    private int getIndex(final int index) {
        return (index + this.head) % this.contents.length;
    }

    @Override // java.util.AbstractList, java.util.List
    public T get(final int index) {
        verifyIndexInRange(index);
        return getInner(getIndex(index));
    }

    private static void verifyIndexInRange(final int index, final int size) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException(index);
        }
    }

    private void verifyIndexInRange(final int index) {
        verifyIndexInRange(index, this.size);
    }

    private T getInner(final int innerIndex) {
        return (T) this.contents[innerIndex];
    }

    @Override // java.util.AbstractList, java.util.List
    public T set(final int index, final T element) {
        verifyIndexInRange(index);
        Objects.requireNonNull(element);
        int innerIndex = getIndex(index);
        T current = getInner(innerIndex);
        this.contents[innerIndex] = element;
        return current;
    }

    @Override // java.util.AbstractList, java.util.List
    public void add(final int index, final T element) {
        verifyIndexInRange(index, this.size + 1);
        Objects.requireNonNull(element);
        if (this.size == this.contents.length) {
            grow();
        }
        int internalIndex = getIndex(index);
        if (index == this.size) {
            this.contents[internalIndex] = element;
        } else if (index == 0) {
            this.head--;
            if (this.head < 0) {
                this.head += this.contents.length;
            }
            this.contents[getIndex(0)] = element;
        } else {
            for (int i = this.size - 1; i >= index; i--) {
                this.contents[getIndex(i + 1)] = this.contents[getIndex(i)];
            }
            this.contents[internalIndex] = element;
        }
        this.modCount++;
        this.size++;
    }

    private void grow() {
        int newLength = this.contents.length + Math.max(this.contents.length >> 1, 1);
        Object[] newContents = new Object[newLength];
        copyCount(newContents, this.size);
        this.head = 0;
        this.contents = newContents;
    }

    @Override // java.util.AbstractList, java.util.List
    public T remove(final int index) {
        verifyIndexInRange(index);
        int innerIndex = getIndex(index);
        T value = getInner(innerIndex);
        if (index == 0) {
            this.contents[innerIndex] = null;
            this.head++;
        } else if (index == this.size - 1) {
            this.contents[innerIndex] = null;
        } else {
            for (int i = index + 1; i < this.size; i++) {
                this.contents[getIndex(i - 1)] = get(i);
            }
            this.contents[getIndex(this.size - 1)] = null;
        }
        this.modCount++;
        this.size--;
        return value;
    }

    @Override // java.util.Collection
    public boolean removeIf(final Predicate<? super T> filter) {
        int removed = 0;
        for (int i = 0; i < this.size; i++) {
            T value = get(i);
            if (filter.test(value)) {
                removed++;
            } else if (removed != 0) {
                this.contents[getIndex(i - removed)] = value;
                this.contents[getIndex(i)] = null;
            }
        }
        this.modCount += removed;
        this.size -= removed;
        return removed != 0;
    }

    private void copyCount(final Object[] newContents, final int count) {
        for (int i = 0; i < count; i++) {
            newContents[i] = get(i);
        }
    }

    @Override // java.util.List
    public void replaceAll(final UnaryOperator<T> operator) {
        for (int i = 0; i < this.size; i++) {
            int index = getIndex(i);
            this.contents[index] = Objects.requireNonNull(operator.apply(getInner(i)));
        }
    }

    @Override // java.lang.Iterable
    public void forEach(final Consumer<? super T> action) {
        for (int i = 0; i < this.size; i++) {
            action.accept(get(i));
        }
    }

    @Override // net.minecraft.util.ListAndDeque, java.util.Deque
    public void addFirst(final T value) {
        add(0, value);
    }

    @Override // net.minecraft.util.ListAndDeque, java.util.Deque
    public void addLast(final T value) {
        add(this.size, value);
    }

    @Override // java.util.Deque
    public boolean offerFirst(final T value) {
        addFirst(value);
        return true;
    }

    @Override // java.util.Deque
    public boolean offerLast(final T value) {
        addLast(value);
        return true;
    }

    @Override // net.minecraft.util.ListAndDeque, java.util.Deque
    public T removeFirst() {
        if (this.size == 0) {
            throw new NoSuchElementException();
        }
        return remove(0);
    }

    @Override // net.minecraft.util.ListAndDeque, java.util.Deque
    public T removeLast() {
        if (this.size == 0) {
            throw new NoSuchElementException();
        }
        return remove(this.size - 1);
    }

    @Override // net.minecraft.util.ListAndDeque
    /* renamed from: reversed */
    public ListAndDeque<T> mo2637reversed() {
        return new ReversedView(this, this);
    }

    @Override // java.util.Deque
    public T pollFirst() {
        if (this.size == 0) {
            return null;
        }
        return removeFirst();
    }

    @Override // java.util.Deque
    public T pollLast() {
        if (this.size == 0) {
            return null;
        }
        return removeLast();
    }

    @Override // net.minecraft.util.ListAndDeque, java.util.Deque
    public T getFirst() {
        if (this.size == 0) {
            throw new NoSuchElementException();
        }
        return get(0);
    }

    @Override // net.minecraft.util.ListAndDeque, java.util.Deque
    public T getLast() {
        if (this.size == 0) {
            throw new NoSuchElementException();
        }
        return get(this.size - 1);
    }

    @Override // java.util.Deque
    public T peekFirst() {
        if (this.size == 0) {
            return null;
        }
        return getFirst();
    }

    @Override // java.util.Deque
    public T peekLast() {
        if (this.size == 0) {
            return null;
        }
        return getLast();
    }

    @Override // java.util.Deque
    public boolean removeFirstOccurrence(final Object o) {
        for (int i = 0; i < this.size; i++) {
            T value = get(i);
            if (Objects.equals(o, value)) {
                remove(i);
                return true;
            }
        }
        return false;
    }

    @Override // java.util.Deque
    public boolean removeLastOccurrence(final Object o) {
        for (int i = this.size - 1; i >= 0; i--) {
            T value = get(i);
            if (Objects.equals(o, value)) {
                remove(i);
                return true;
            }
        }
        return false;
    }

    @Override // java.util.Deque
    public Iterator<T> descendingIterator() {
        return new DescendingIterator(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/util/ArrayListDeque$DescendingIterator.class */
    public class DescendingIterator implements Iterator<T> {
        private int index;
        final /* synthetic */ ArrayListDeque this$0;

        public DescendingIterator(final ArrayListDeque this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.index = this$0.size() - 1;
        }

        @Override // java.util.Iterator
        public boolean hasNext() {
            return this.index >= 0;
        }

        @Override // java.util.Iterator
        public T next() {
            ArrayListDeque arrayListDeque = this.this$0;
            int i = this.index;
            this.index = i - 1;
            return (T) arrayListDeque.get(i);
        }

        @Override // java.util.Iterator
        public void remove() {
            this.this$0.remove(this.index + 1);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/util/ArrayListDeque$ReversedView.class */
    public class ReversedView extends AbstractList<T> implements ListAndDeque<T> {
        private final ArrayListDeque<T> source;
        final /* synthetic */ ArrayListDeque this$0;

        public ReversedView(final ArrayListDeque this$0, final ArrayListDeque<T> source) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.source = source;
        }

        @Override // net.minecraft.util.ListAndDeque
        /* renamed from: reversed */
        public ListAndDeque<T> mo2637reversed() {
            return this.source;
        }

        @Override // net.minecraft.util.ListAndDeque, java.util.Deque
        public T getFirst() {
            return this.source.getLast();
        }

        @Override // net.minecraft.util.ListAndDeque, java.util.Deque
        public T getLast() {
            return this.source.getFirst();
        }

        @Override // net.minecraft.util.ListAndDeque, java.util.Deque
        public void addFirst(final T t) {
            this.source.addLast(t);
        }

        @Override // net.minecraft.util.ListAndDeque, java.util.Deque
        public void addLast(final T t) {
            this.source.addFirst(t);
        }

        @Override // java.util.Deque
        public boolean offerFirst(final T t) {
            return this.source.offerLast(t);
        }

        @Override // java.util.Deque
        public boolean offerLast(final T t) {
            return this.source.offerFirst(t);
        }

        @Override // java.util.Deque
        public T pollFirst() {
            return this.source.pollLast();
        }

        @Override // java.util.Deque
        public T pollLast() {
            return this.source.pollFirst();
        }

        @Override // java.util.Deque
        public T peekFirst() {
            return this.source.peekLast();
        }

        @Override // java.util.Deque
        public T peekLast() {
            return this.source.peekFirst();
        }

        @Override // net.minecraft.util.ListAndDeque, java.util.Deque
        public T removeFirst() {
            return this.source.removeLast();
        }

        @Override // net.minecraft.util.ListAndDeque, java.util.Deque
        public T removeLast() {
            return this.source.removeFirst();
        }

        @Override // java.util.Deque
        public boolean removeFirstOccurrence(final Object o) {
            return this.source.removeLastOccurrence(o);
        }

        @Override // java.util.Deque
        public boolean removeLastOccurrence(final Object o) {
            return this.source.removeFirstOccurrence(o);
        }

        @Override // java.util.Deque
        public Iterator<T> descendingIterator() {
            return this.source.iterator();
        }

        @Override // java.util.AbstractCollection, java.util.Collection, java.util.List, java.util.Deque
        public int size() {
            return this.source.size();
        }

        @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
        public boolean isEmpty() {
            return this.source.isEmpty();
        }

        @Override // java.util.AbstractCollection, java.util.Collection, java.util.List, java.util.Deque
        public boolean contains(final Object o) {
            return this.source.contains(o);
        }

        @Override // java.util.AbstractList, java.util.List
        public T get(final int index) {
            return this.source.get(reverseIndex(index));
        }

        @Override // java.util.AbstractList, java.util.List
        public T set(final int index, final T element) {
            return this.source.set(reverseIndex(index), element);
        }

        @Override // java.util.AbstractList, java.util.List
        public void add(final int index, final T element) {
            this.source.add(reverseIndex(index) + 1, element);
        }

        @Override // java.util.AbstractList, java.util.List
        public T remove(final int index) {
            return this.source.remove(reverseIndex(index));
        }

        @Override // java.util.AbstractList, java.util.List
        public int indexOf(final Object o) {
            return reverseIndex(this.source.lastIndexOf(o));
        }

        @Override // java.util.AbstractList, java.util.List
        public int lastIndexOf(final Object o) {
            return reverseIndex(this.source.indexOf(o));
        }

        @Override // java.util.AbstractList, java.util.List
        public List<T> subList(final int fromIndex, final int toIndex) {
            return this.source.subList(reverseIndex(toIndex) + 1, reverseIndex(fromIndex) + 1).reversed();
        }

        @Override // java.util.AbstractList, java.util.AbstractCollection, java.util.Collection, java.lang.Iterable, java.util.List, java.util.Deque
        public Iterator<T> iterator() {
            return this.source.descendingIterator();
        }

        @Override // java.util.AbstractList, java.util.AbstractCollection, java.util.Collection, java.util.List
        public void clear() {
            this.source.clear();
        }

        private int reverseIndex(final int index) {
            if (index == -1) {
                return -1;
            }
            return (this.source.size() - 1) - index;
        }
    }
}
