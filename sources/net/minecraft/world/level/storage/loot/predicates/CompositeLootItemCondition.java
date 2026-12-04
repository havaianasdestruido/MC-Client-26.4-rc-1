package net.minecraft.world.level.storage.loot.predicates;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/predicates/CompositeLootItemCondition.class */
public abstract class CompositeLootItemCondition implements LootItemCondition {
    protected final HolderSet<LootItemCondition> terms;
    private final Predicate<LootContext> composedPredicate;

    @Override // net.minecraft.world.level.storage.loot.predicates.LootItemCondition
    public abstract MapCodec<? extends CompositeLootItemCondition> codec();

    /* JADX INFO: Access modifiers changed from: protected */
    public CompositeLootItemCondition(final HolderSet<LootItemCondition> terms, final Predicate<LootContext> composedPredicate) {
        this.terms = terms;
        this.composedPredicate = composedPredicate;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static List<Predicate<LootContext>> holdersToLazyPredicates(final HolderSet<LootItemCondition> terms) {
        return terms.stream().map(CompositeLootItemCondition::holderToLazyPredicate).toList();
    }

    private static Predicate<LootContext> holderToLazyPredicate(final Holder<LootItemCondition> h) {
        return context -> {
            return ((LootItemCondition) h.value()).test(context);
        };
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static <T extends CompositeLootItemCondition> MapCodec<T> createCodec(final Function<HolderSet<LootItemCondition>, T> factory) {
        return RecordCodecBuilder.mapCodec(i -> {
            return i.group(LootItemCondition.LIST_CODEC.fieldOf("terms").forGetter(condition -> {
                return condition.terms;
            })).apply(i, factory);
        });
    }

    @Override // java.util.function.Predicate
    public final boolean test(final LootContext context) {
        return this.composedPredicate.test(context);
    }

    @Override // net.minecraft.world.level.storage.loot.Validatable
    public void validate(final ValidationContext output) {
        Validatable.validateHolderSet(output, "terms", this.terms);
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/predicates/CompositeLootItemCondition$Builder.class */
    public static abstract class Builder implements LootItemCondition.Builder {
        private final ImmutableList.Builder<Holder<LootItemCondition>> terms = ImmutableList.builder();

        protected abstract LootItemCondition create(HolderSet<LootItemCondition> terms);

        /* JADX INFO: Access modifiers changed from: protected */
        public Builder(final LootItemCondition.Builder... terms) {
            for (LootItemCondition.Builder term : terms) {
                this.terms.add(Holder.direct(term.build()));
            }
        }

        public void addTerm(final LootItemCondition.Builder term) {
            addTerm(Holder.direct(term.build()));
        }

        public void addTerm(final Holder<LootItemCondition> term) {
            this.terms.add(term);
        }

        @Override // net.minecraft.world.level.storage.loot.predicates.LootItemCondition.Builder
        public LootItemCondition build() {
            return create(HolderSet.direct((List) this.terms.build()));
        }
    }
}
