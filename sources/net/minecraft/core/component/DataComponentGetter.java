package net.minecraft.core.component;

/* loaded from: client (1).jar:net/minecraft/core/component/DataComponentGetter.class */
public interface DataComponentGetter {
    <T> T get(DataComponentType<? extends T> type);

    default <T> T getOrDefault(final DataComponentType<? extends T> type, final T defaultValue) {
        T value = (T) get(type);
        return value != null ? value : defaultValue;
    }

    default <T> TypedDataComponent<T> getTyped(final DataComponentType<T> type) {
        Object obj = get(type);
        if (obj != null) {
            return new TypedDataComponent<>(type, obj);
        }
        return null;
    }
}
