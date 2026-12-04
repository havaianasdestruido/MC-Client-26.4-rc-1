package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.MapCodec;
import java.util.Iterator;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.util.TriBool;
import net.minecraft.util.Util;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.CompositeLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/predicates/AnyOfCondition.class */
public class AnyOfCondition extends CompositeLootItemCondition {
    public static final MapCodec<AnyOfCondition> MAP_CODEC = createCodec(AnyOfCondition::new);

    private AnyOfCondition(final HolderSet<LootItemCondition> terms) {
        super(terms, combine(terms));
    }

    private static Predicate<LootContext> combine(final HolderSet<LootItemCondition> terms) {
        if (!terms.isBound()) {
            return context -> {
                Iterator i$ = terms.iterator();
                while (i$.hasNext()) {
                    Holder<LootItemCondition> entry = (Holder) i$.next();
                    if (entry.value().test(context)) {
                        return true;
                    }
                }
                return false;
            };
        }
        return Util.anyOf(holdersToLazyPredicates(terms));
    }

    @Override // net.minecraft.world.level.storage.loot.predicates.LootItemCondition
    public Boolean constantValue(final LootItemCondition.ConstantConditionEvaluationContext context) {
        Boolean result = false;
        Iterator<LootItemCondition> it = this.terms.iterator();
        while (it.hasNext()) {
            Holder<LootItemCondition> term = (Holder) it.next();
            LootItemCondition subCondition = term.value();
            if (!context.push(subCondition)) {
                return null;
            }
            result = TriBool.or(result, subCondition.constantValue(context));
            context.pop(subCondition);
        }
        return result;
    }

    @Override // net.minecraft.world.level.storage.loot.predicates.CompositeLootItemCondition, net.minecraft.world.level.storage.loot.predicates.LootItemCondition
    public MapCodec<AnyOfCondition> codec() {
        return MAP_CODEC;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/predicates/AnyOfCondition$Builder.class */
    public static class Builder extends CompositeLootItemCondition.Builder {
        public Builder(final LootItemCondition.Builder... terms) {
            super(terms);
        }

        @Override // net.minecraft.world.level.storage.loot.predicates.LootItemCondition.Builder
        public Builder or(final LootItemCondition.Builder term) {
            addTerm(term);
            return this;
        }

        public Builder or(final Holder<LootItemCondition> term) {
            addTerm(term);
            return this;
        }

        @Override // net.minecraft.world.level.storage.loot.predicates.CompositeLootItemCondition.Builder
        protected LootItemCondition create(final HolderSet<LootItemCondition> terms) {
            return new AnyOfCondition(terms);
        }
    }

    public static Builder anyOf(final LootItemCondition.Builder... terms) {
        return new Builder(terms);
    }
}
