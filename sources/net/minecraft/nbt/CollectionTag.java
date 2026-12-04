package net.minecraft.nbt;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/* loaded from: client (1).jar:net/minecraft/nbt/CollectionTag.class */
public interface CollectionTag extends Tag, Iterable<Tag> {
    void clear();

    boolean setTag(int index, Tag tag);

    boolean addTag(int index, Tag tag);

    Tag remove(int index);

    Tag get(int index);

    int size();

    default boolean isEmpty() {
        return size() == 0;
    }

    @Override // java.lang.Iterable
    default Iterator<Tag> iterator() {
        return new Iterator<Tag>(this) { // from class: net.minecraft.nbt.CollectionTag.1
            private int index;
            final /* synthetic */ CollectionTag this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // java.util.Iterator
            public boolean hasNext() {
                return this.index < this.this$0.size();
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.Iterator
            public Tag next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                CollectionTag collectionTag = this.this$0;
                int i = this.index;
                this.index = i + 1;
                return collectionTag.get(i);
            }
        };
    }

    default Stream<Tag> stream() {
        return StreamSupport.stream(spliterator(), false);
    }
}
