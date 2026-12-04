package net.minecraft.resources;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/resources/DependantName.class */
public interface DependantName<T, V> {
    V get(ResourceKey<T> id);

    static <T, V> DependantName<T, V> fixed(final V value) {
        return id -> {
            return value;
        };
    }
}
