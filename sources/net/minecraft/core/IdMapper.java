package net.minecraft.core;

import com.google.common.collect.Iterators;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/* loaded from: client (1).jar:net/minecraft/core/IdMapper.class */
public class IdMapper<T> implements IdMap<T> {
    private int nextId;
    private final Reference2IntMap<T> tToId;
    private final List<T> idToT;

    public IdMapper() {
        this(512);
    }

    public IdMapper(final int expectedSize) {
        this.idToT = new ArrayList(expectedSize);
        this.tToId = new Reference2IntOpenHashMap(expectedSize);
        this.tToId.defaultReturnValue(-1);
    }

    public void addMapping(final T thing, final int id) {
        this.tToId.put(thing, id);
        while (this.idToT.size() <= id) {
            this.idToT.add(null);
        }
        this.idToT.set(id, thing);
        if (this.nextId <= id) {
            this.nextId = id + 1;
        }
    }

    public void add(final T thing) {
        addMapping(thing, this.nextId);
    }

    @Override // net.minecraft.core.IdMap
    public int getId(final T thing) {
        return this.tToId.getInt(thing);
    }

    @Override // net.minecraft.core.IdMap, net.minecraft.core.DefaultedRegistry
    public final T byId(final int id) {
        if (id >= 0 && id < this.idToT.size()) {
            return this.idToT.get(id);
        }
        return null;
    }

    @Override // java.lang.Iterable
    public Iterator<T> iterator() {
        return Iterators.filter(this.idToT.iterator(), Objects::nonNull);
    }

    public boolean contains(final int id) {
        return byId(id) != null;
    }

    @Override // net.minecraft.core.IdMap
    public int size() {
        return this.tToId.size();
    }
}
