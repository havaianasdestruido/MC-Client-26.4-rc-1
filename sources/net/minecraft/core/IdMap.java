package net.minecraft.core;

/* loaded from: client (1).jar:net/minecraft/core/IdMap.class */
public interface IdMap<T> extends Iterable<T> {
    public static final int DEFAULT = -1;

    int getId(T thing);

    T byId(int id);

    int size();

    default T byIdOrThrow(final int id) {
        T result = byId(id);
        if (result == null) {
            throw new IllegalArgumentException("No value with id " + id);
        }
        return result;
    }

    default int getIdOrThrow(final T value) {
        int id = getId(value);
        if (id == -1) {
            throw new IllegalArgumentException("Can't find id for '" + String.valueOf(value) + "' in map " + String.valueOf(this));
        }
        return id;
    }
}
