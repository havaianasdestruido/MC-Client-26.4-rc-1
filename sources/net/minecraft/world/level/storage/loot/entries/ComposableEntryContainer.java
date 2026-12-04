package net.minecraft.world.level.storage.loot.entries;

import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.loot.LootContext;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/ComposableEntryContainer.class */
public interface ComposableEntryContainer {
    public static final ComposableEntryContainer ALWAYS_FALSE = context, output -> {
        return false;
    };
    public static final ComposableEntryContainer ALWAYS_TRUE = context, output -> {
        return true;
    };

    boolean expand(final LootContext context, final Consumer<LootPoolEntry> output);

    default ComposableEntryContainer and(final ComposableEntryContainer other) {
        Objects.requireNonNull(other);
        return context, output -> {
            return expand(context, output) && other.expand(context, output);
        };
    }

    default ComposableEntryContainer or(final ComposableEntryContainer other) {
        Objects.requireNonNull(other);
        return context, output -> {
            return expand(context, output) || other.expand(context, output);
        };
    }
}
