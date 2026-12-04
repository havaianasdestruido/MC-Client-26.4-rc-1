package net.minecraft.util;

import com.google.common.base.Predicates;
import com.google.common.collect.Iterators;
import java.util.Arrays;
import java.util.Iterator;
import net.minecraft.core.IdMap;

/* loaded from: client (1).jar:net/minecraft/util/CrudeIncrementalIntIdentityHashBiMap.class */
public class CrudeIncrementalIntIdentityHashBiMap<K> implements IdMap<K> {
    private static final int NOT_FOUND = -1;
    private static final Object EMPTY_SLOT = null;
    private static final float LOADFACTOR = 0.8f;
    private K[] keys;
    private int[] values;
    private K[] byId;
    private int nextId;
    private int size;

    private CrudeIncrementalIntIdentityHashBiMap(final int capacity) {
        this.keys = (K[]) new Object[capacity];
        this.values = new int[capacity];
        this.byId = (K[]) new Object[capacity];
    }

    private CrudeIncrementalIntIdentityHashBiMap(final K[] keys, final int[] values, final K[] byId, final int nextId, final int size) {
        this.keys = keys;
        this.values = values;
        this.byId = byId;
        this.nextId = nextId;
        this.size = size;
    }

    public static <A> CrudeIncrementalIntIdentityHashBiMap<A> create(final int initialCapacity) {
        return new CrudeIncrementalIntIdentityHashBiMap<>((int) (initialCapacity / 0.8f));
    }

    @Override // net.minecraft.core.IdMap
    public int getId(final K thing) {
        return getValue(indexOf(thing, hash(thing)));
    }

    @Override // net.minecraft.core.IdMap, net.minecraft.core.DefaultedRegistry
    public K byId(final int id) {
        if (id < 0 || id >= this.byId.length) {
            return null;
        }
        return this.byId[id];
    }

    private int getValue(final int index) {
        if (index == -1) {
            return -1;
        }
        return this.values[index];
    }

    public boolean contains(final K key) {
        return getId(key) != -1;
    }

    public boolean contains(final int id) {
        return byId(id) != null;
    }

    public int add(final K key) {
        int value = nextId();
        addMapping(key, value);
        return value;
    }

    private int nextId() {
        while (this.nextId < this.byId.length && this.byId[this.nextId] != null) {
            this.nextId++;
        }
        return this.nextId;
    }

    private void grow(final int newSize) {
        K[] oldKeys = this.keys;
        int[] oldValues = this.values;
        CrudeIncrementalIntIdentityHashBiMap<K> resized = new CrudeIncrementalIntIdentityHashBiMap<>(newSize);
        for (int i = 0; i < oldKeys.length; i++) {
            if (oldKeys[i] != null) {
                resized.addMapping(oldKeys[i], oldValues[i]);
            }
        }
        this.keys = resized.keys;
        this.values = resized.values;
        this.byId = resized.byId;
        this.nextId = resized.nextId;
        this.size = resized.size;
    }

    public void addMapping(final K key, final int id) {
        int newSize;
        int minSize = Math.max(id, this.size + 1);
        if (minSize >= this.keys.length * 0.8f) {
            int length = this.keys.length;
            while (true) {
                newSize = length << 1;
                if (newSize >= id) {
                    break;
                }
                length = newSize;
            }
            grow(newSize);
        }
        int index = findEmpty(hash(key));
        this.keys[index] = key;
        this.values[index] = id;
        this.byId[id] = key;
        this.size++;
        if (id == this.nextId) {
            this.nextId++;
        }
    }

    private int hash(final K key) {
        return (Mth.murmurHash3Mixer(System.identityHashCode(key)) & Integer.MAX_VALUE) % this.keys.length;
    }

    private int indexOf(final K key, final int startFrom) {
        for (int i = startFrom; i < this.keys.length; i++) {
            if (this.keys[i] == key) {
                return i;
            }
            if (this.keys[i] == EMPTY_SLOT) {
                return -1;
            }
        }
        for (int i2 = 0; i2 < startFrom; i2++) {
            if (this.keys[i2] == key) {
                return i2;
            }
            if (this.keys[i2] == EMPTY_SLOT) {
                return -1;
            }
        }
        return -1;
    }

    private int findEmpty(final int startFrom) {
        for (int i = startFrom; i < this.keys.length; i++) {
            if (this.keys[i] == EMPTY_SLOT) {
                return i;
            }
        }
        for (int i2 = 0; i2 < startFrom; i2++) {
            if (this.keys[i2] == EMPTY_SLOT) {
                return i2;
            }
        }
        throw new RuntimeException("Overflowed :(");
    }

    @Override // java.lang.Iterable
    public Iterator<K> iterator() {
        return Iterators.filter(Iterators.forArray(this.byId), Predicates.notNull());
    }

    public void clear() {
        Arrays.fill(this.keys, (Object) null);
        Arrays.fill(this.byId, (Object) null);
        this.nextId = 0;
        this.size = 0;
    }

    @Override // net.minecraft.core.IdMap
    public int size() {
        return this.size;
    }

    public CrudeIncrementalIntIdentityHashBiMap<K> copy() {
        return new CrudeIncrementalIntIdentityHashBiMap<>((Object[]) this.keys.clone(), (int[]) this.values.clone(), (Object[]) this.byId.clone(), this.nextId, this.size);
    }
}
