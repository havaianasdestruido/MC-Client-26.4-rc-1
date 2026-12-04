package net.minecraft.world.level.storage.loot.entries;

import com.mojang.serialization.MapCodec;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.entries.CompositeEntryBase;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/SequentialEntry.class */
public class SequentialEntry extends CompositeEntryBase {
    public static final MapCodec<SequentialEntry> MAP_CODEC = createCodec(SequentialEntry::new);

    public SequentialEntry(final List<LootPoolEntryContainer> children, final Optional<Holder<LootItemCondition>> condition, final Optional<Holder<LootItemFunction>> modifier) {
        super(children, condition, modifier);
    }

    @Override // net.minecraft.world.level.storage.loot.entries.CompositeEntryBase, net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer
    public MapCodec<SequentialEntry> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.entries.CompositeEntryBase
    protected ComposableEntryContainer compose(final List<? extends ComposableEntryContainer> entries) {
        switch (entries.size()) {
            case 0:
                return ALWAYS_TRUE;
            case 1:
                return entries.get(0);
            case 2:
                return entries.get(0).and(entries.get(1));
            default:
                return context, output -> {
                    Iterator i$ = entries.iterator();
                    while (i$.hasNext()) {
                        ComposableEntryContainer entry = (ComposableEntryContainer) i$.next();
                        if (!entry.expand(context, output)) {
                            return false;
                        }
                    }
                    return true;
                };
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/SequentialEntry$Builder.class */
    public static class Builder extends CompositeEntryBase.Builder<SequentialEntry, Builder> {
        public Builder(final LootPoolEntryContainer.Builder<?>... entries) {
            super(entries);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
        public Builder getThis() {
            return this;
        }

        @Override // net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
        public Builder then(final LootPoolEntryContainer.Builder<?> other) {
            addEntry(other);
            return this;
        }

        @Override // net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
        public LootPoolEntryContainer build() {
            return build(SequentialEntry::new);
        }
    }

    public static Builder sequential(final LootPoolEntryContainer.Builder<?>... entries) {
        return new Builder(entries);
    }
}
