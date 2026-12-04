package net.minecraft.util;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterators;
import java.util.AbstractCollection;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

/* loaded from: client (1).jar:net/minecraft/util/ClassInstanceMultiMap.class */
public class ClassInstanceMultiMap<T> extends AbstractCollection<T> {
    private final Class<T> baseClass;
    private final Map<Class<?>, List<T>> byClass = new HashMap();
    private final List<T> allInstances = new ArrayList();

    public ClassInstanceMultiMap(final Class<T> baseClass) {
        this.baseClass = baseClass;
        this.byClass.put(baseClass, this.allInstances);
    }

    @Override // java.util.AbstractCollection, java.util.Collection
    public boolean add(final T instance) {
        boolean success = false;
        for (Map.Entry<Class<?>, List<T>> entry : this.byClass.entrySet()) {
            if (entry.getKey().isInstance(instance)) {
                success |= entry.getValue().add(instance);
            }
        }
        return success;
    }

    @Override // java.util.AbstractCollection, java.util.Collection
    public boolean remove(final Object object) {
        boolean success = false;
        for (Map.Entry<Class<?>, List<T>> entry : this.byClass.entrySet()) {
            if (entry.getKey().isInstance(object)) {
                List<T> list = entry.getValue();
                success |= list.remove(object);
            }
        }
        return success;
    }

    @Override // java.util.AbstractCollection, java.util.Collection
    public boolean contains(final Object o) {
        return find(o.getClass()).contains(o);
    }

    public <S> Collection<S> find(final Class<S> index) {
        if (!this.baseClass.isAssignableFrom(index)) {
            throw new IllegalArgumentException("Don't know how to search for " + String.valueOf(index));
        }
        return Collections.unmodifiableCollection(this.byClass.computeIfAbsent(index, k -> {
            Stream<T> stream = this.allInstances.stream();
            Objects.requireNonNull(k);
            return (List) stream.filter(this::isInstance).collect(Util.toMutableList());
        }));
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.lang.Iterable
    public Iterator<T> iterator() {
        if (this.allInstances.isEmpty()) {
            return Collections.emptyIterator();
        }
        return Iterators.unmodifiableIterator(this.allInstances.iterator());
    }

    public List<T> getAllInstances() {
        return ImmutableList.copyOf(this.allInstances);
    }

    @Override // java.util.AbstractCollection, java.util.Collection
    public int size() {
        return this.allInstances.size();
    }
}
