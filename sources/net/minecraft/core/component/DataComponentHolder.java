package net.minecraft.core.component;

import java.util.stream.Stream;

/* loaded from: client (1).jar:net/minecraft/core/component/DataComponentHolder.class */
public interface DataComponentHolder extends DataComponentGetter {
    DataComponentMap getComponents();

    @Override // net.minecraft.core.component.DataComponentGetter
    default <T> T get(final DataComponentType<? extends T> type) {
        return (T) getComponents().get(type);
    }

    default <T> Stream<T> getAllOfType(final Class<? extends T> valueClass) {
        return getComponents().stream().map((v0) -> {
            return v0.value();
        }).filter(value -> {
            return valueClass.isAssignableFrom(value.getClass());
        }).map(value2 -> {
            return value2;
        });
    }

    @Override // net.minecraft.core.component.DataComponentGetter
    default <T> T getOrDefault(final DataComponentType<? extends T> type, final T defaultValue) {
        return (T) getComponents().getOrDefault(type, defaultValue);
    }

    default boolean has(final DataComponentType<?> type) {
        return getComponents().has(type);
    }
}
