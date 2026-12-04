package net.minecraft.world.level.storage.loot.entries;

import com.mojang.serialization.MapCodec;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.entries.CompositeEntryBase;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/AlternativesEntry.class */
public class AlternativesEntry extends CompositeEntryBase {
    public static final MapCodec<AlternativesEntry> MAP_CODEC = createCodec(AlternativesEntry::new);
    public static final ProblemReporter.Problem UNREACHABLE_PROBLEM = new ProblemReporter.Warning() { // from class: net.minecraft.world.level.storage.loot.entries.AlternativesEntry.1
        @Override // net.minecraft.util.ProblemReporter.Problem
        public String description() {
            return "Unreachable entry!";
        }
    };

    public AlternativesEntry(final List<LootPoolEntryContainer> children, final Optional<Holder<LootItemCondition>> condition, final Optional<Holder<LootItemFunction>> modifier) {
        super(children, condition, modifier);
    }

    @Override // net.minecraft.world.level.storage.loot.entries.CompositeEntryBase, net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer
    public MapCodec<AlternativesEntry> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.entries.CompositeEntryBase
    protected ComposableEntryContainer compose(final List<? extends ComposableEntryContainer> entries) {
        switch (entries.size()) {
            case 0:
                return ALWAYS_FALSE;
            case 1:
                return entries.get(0);
            case 2:
                return entries.get(0).or(entries.get(1));
            default:
                return context, output -> {
                    Iterator i$ = entries.iterator();
                    while (i$.hasNext()) {
                        ComposableEntryContainer entry = (ComposableEntryContainer) i$.next();
                        if (entry.expand(context, output)) {
                            return true;
                        }
                    }
                    return false;
                };
        }
    }

    @Override // net.minecraft.world.level.storage.loot.entries.CompositeEntryBase, net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer, net.minecraft.world.level.storage.loot.Validatable
    public void validate(final ValidationContext context) {
        super.validate(context);
        for (int i = 0; i < this.children.size() - 1; i++) {
            if (this.children.get(i).condition.isEmpty()) {
                context.reportProblem(UNREACHABLE_PROBLEM);
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/AlternativesEntry$Builder.class */
    public static class Builder extends CompositeEntryBase.Builder<AlternativesEntry, Builder> {
        public Builder(final LootPoolEntryContainer.Builder<?>... entries) {
            super(entries);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
        public Builder getThis() {
            return this;
        }

        @Override // net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
        public Builder otherwise(final LootPoolEntryContainer.Builder<?> other) {
            addEntry(other);
            return this;
        }

        @Override // net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
        public LootPoolEntryContainer build() {
            return build(AlternativesEntry::new);
        }
    }

    public static Builder alternatives(final LootPoolEntryContainer.Builder<?>... entries) {
        return new Builder(entries);
    }

    public static <E> Builder alternatives(final Collection<E> items, final Function<E, LootPoolEntryContainer.Builder<?>> provider) {
        Stream<E> stream = items.stream();
        Objects.requireNonNull(provider);
        return new Builder((LootPoolEntryContainer.Builder[]) stream.map(this::apply).toArray(x$0 -> {
            return new LootPoolEntryContainer.Builder[x$0];
        }));
    }
}
