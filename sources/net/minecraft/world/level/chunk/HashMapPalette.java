package net.minecraft.world.level.chunk;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.core.IdMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.VarInt;
import net.minecraft.util.CrudeIncrementalIntIdentityHashBiMap;

/* loaded from: client (1).jar:net/minecraft/world/level/chunk/HashMapPalette.class */
public class HashMapPalette<T> implements Palette<T> {
    private final CrudeIncrementalIntIdentityHashBiMap<T> values;
    private final int bits;

    public HashMapPalette(final int bits, final List<T> values) {
        this(bits);
        CrudeIncrementalIntIdentityHashBiMap<T> crudeIncrementalIntIdentityHashBiMap = this.values;
        Objects.requireNonNull(crudeIncrementalIntIdentityHashBiMap);
        values.forEach(this::add);
    }

    public HashMapPalette(final int bits) {
        this(bits, CrudeIncrementalIntIdentityHashBiMap.create(1 << bits));
    }

    private HashMapPalette(final int bits, final CrudeIncrementalIntIdentityHashBiMap<T> values) {
        this.bits = bits;
        this.values = values;
    }

    public static <A> Palette<A> create(final int bits, final List<A> paletteEntries) {
        return new HashMapPalette(bits, paletteEntries);
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public int idFor(final T value, final PaletteResize<T> resizeHandler) {
        int id = this.values.getId(value);
        if (id == -1) {
            id = this.values.add(value);
            if (id >= (1 << this.bits)) {
                id = resizeHandler.onResize(this.bits + 1, value);
            }
        }
        return id;
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public boolean maybeHas(final Predicate<T> predicate) {
        for (int i = 0; i < getSize(); i++) {
            if (predicate.test(this.values.byId(i))) {
                return true;
            }
        }
        return false;
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public T valueFor(final int index) {
        T value = this.values.byId(index);
        if (value == null) {
            throw new MissingPaletteEntryException(index);
        }
        return value;
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public void read(final FriendlyByteBuf buffer, final IdMap<T> globalMap) {
        this.values.clear();
        int size = buffer.readVarInt();
        for (int i = 0; i < size; i++) {
            this.values.add(globalMap.byIdOrThrow(buffer.readVarInt()));
        }
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public void write(final FriendlyByteBuf buffer, final IdMap<T> globalMap) {
        int size = getSize();
        buffer.writeVarInt(size);
        for (int i = 0; i < size; i++) {
            buffer.writeVarInt(globalMap.getId(this.values.byId(i)));
        }
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public int getSerializedSize(final IdMap<T> globalMap) {
        int size = VarInt.getByteSize(getSize());
        for (int i = 0; i < getSize(); i++) {
            size += VarInt.getByteSize(globalMap.getId(this.values.byId(i)));
        }
        return size;
    }

    public List<T> getEntries() {
        ArrayList<T> list = new ArrayList<>();
        Iterator<T> it = this.values.iterator();
        Objects.requireNonNull(list);
        it.forEachRemaining(this::add);
        return list;
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public int getSize() {
        return this.values.size();
    }

    @Override // net.minecraft.world.level.chunk.Palette
    public Palette<T> copy() {
        return new HashMapPalette(this.bits, this.values.copy());
    }
}
