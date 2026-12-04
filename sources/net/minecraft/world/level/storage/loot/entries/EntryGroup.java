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

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/EntryGroup.class */
public class EntryGroup extends CompositeEntryBase {
    public static final MapCodec<EntryGroup> MAP_CODEC = createCodec(EntryGroup::new);

    public EntryGroup(final List<LootPoolEntryContainer> children, final Optional<Holder<LootItemCondition>> condition, final Optional<Holder<LootItemFunction>> modifier) {
        super(children, condition, modifier);
    }

    @Override // net.minecraft.world.level.storage.loot.entries.CompositeEntryBase, net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer
    public MapCodec<EntryGroup> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.entries.CompositeEntryBase
    protected ComposableEntryContainer compose(final List<? extends ComposableEntryContainer> entries) {
        switch (entries.size()) {
            case 0:
                return ALWAYS_TRUE;
            case 1:
                ComposableEntryContainer entry = entries.get(0);
                return context, output -> {
                    entry.expand(context, output);
                    return true;
                };
            case 2:
                ComposableEntryContainer first = entries.get(0);
                ComposableEntryContainer second = entries.get(1);
                return context2, output2 -> {
                    first.expand(context2, output2);
                    second.expand(context2, output2);
                    return true;
                };
            default:
                return context3, output3 -> {
                    Iterator i$ = entries.iterator();
                    while (i$.hasNext()) {
                        ComposableEntryContainer entry2 = (ComposableEntryContainer) i$.next();
                        entry2.expand(context3, output3);
                    }
                    return true;
                };
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/EntryGroup$Builder.class */
    public static class Builder extends CompositeEntryBase.Builder<EntryGroup, Builder> {
        public Builder(final LootPoolEntryContainer.Builder<?>... entries) {
            super(entries);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
        public Builder getThis() {
            return this;
        }

        @Override // net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
        public Builder append(final LootPoolEntryContainer.Builder<?> other) {
            addEntry(other);
            return this;
        }

        @Override // net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
        public LootPoolEntryContainer build() {
            return build(EntryGroup::new);
        }
    }

    public static Builder list(final LootPoolEntryContainer.Builder<?>... entries) {
        return new Builder(entries);
    }
}
