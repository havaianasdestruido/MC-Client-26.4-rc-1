package net.minecraft.core;

import java.util.stream.Stream;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

/* loaded from: client (1).jar:net/minecraft/core/TypedInstance.class */
public interface TypedInstance<T> {
    Holder<T> typeHolder();

    default Stream<TagKey<T>> tags() {
        return typeHolder().tags();
    }

    default boolean is(final TagKey<T> tag) {
        return typeHolder().is(tag);
    }

    default boolean is(final HolderSet<T> set) {
        return set.contains(typeHolder());
    }

    default boolean is(final T rawType) {
        return typeHolder().value() == rawType;
    }

    default boolean is(final Holder<T> type) {
        return typeHolder() == type;
    }

    default boolean is(final ResourceKey<T> type) {
        return typeHolder().is(type);
    }
}
