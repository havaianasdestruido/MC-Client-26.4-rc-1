package net.minecraft.client.searchtree;

import com.google.common.collect.AbstractIterator;
import com.google.common.collect.Iterators;
import com.google.common.collect.PeekingIterator;
import java.util.Comparator;
import java.util.Iterator;

/* loaded from: client (1).jar:net/minecraft/client/searchtree/IntersectionIterator.class */
public class IntersectionIterator<T> extends AbstractIterator<T> {
    private final PeekingIterator<T> firstIterator;
    private final PeekingIterator<T> secondIterator;
    private final Comparator<T> comparator;

    public IntersectionIterator(final Iterator<T> firstIterator, final Iterator<T> secondIterator, final Comparator<T> comparator) {
        this.firstIterator = Iterators.peekingIterator(firstIterator);
        this.secondIterator = Iterators.peekingIterator(secondIterator);
        this.comparator = comparator;
    }

    /* JADX WARN: Multi-variable type inference failed */
    protected T computeNext() {
        while (this.firstIterator.hasNext() && this.secondIterator.hasNext()) {
            int compare = this.comparator.compare(this.firstIterator.peek(), this.secondIterator.peek());
            if (compare == 0) {
                this.secondIterator.next();
                return (T) this.firstIterator.next();
            } else if (compare < 0) {
                this.firstIterator.next();
            } else {
                this.secondIterator.next();
            }
        }
        return (T) endOfData();
    }
}
