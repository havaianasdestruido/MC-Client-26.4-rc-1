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

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/predicates/AllOfCondition.class */
public class AllOfCondition extends CompositeLootItemCondition {
    public static final MapCodec<AllOfCondition> MAP_CODEC = createCodec(AllOfCondition::new);

    private AllOfCondition(final HolderSet<LootItemCondition> terms) {
        super(terms, combine(terms));
    }

    private static Predicate<LootContext> combine(final HolderSet<LootItemCondition> terms) {
        if (!terms.isBound()) {
            return context -> {
                Iterator i$ = terms.iterator();
                while (i$.hasNext()) {
                    Holder<LootItemCondition> entry = (Holder) i$.next();
                    if (!entry.value().test(context)) {
                        return false;
                    }
                }
                return true;
            };
        }
        return Util.allOf(holdersToLazyPredicates(terms));
    }

    @Override // net.minecraft.world.level.storage.loot.predicates.LootItemCondition
    public Boolean constantValue(final LootItemCondition.ConstantConditionEvaluationContext context) {
        Boolean result = true;
        Iterator<LootItemCondition> it = this.terms.iterator();
        while (it.hasNext()) {
            Holder<LootItemCondition> term = (Holder) it.next();
            LootItemCondition subCondition = term.value();
            if (!context.push(subCondition)) {
                return null;
            }
            result = TriBool.and(result, subCondition.constantValue(context));
            context.pop(subCondition);
        }
        return result;
    }

    public static AllOfCondition allOf(final HolderSet<LootItemCondition> terms) {
        return new AllOfCondition(terms);
    }

    @Override // net.minecraft.world.level.storage.loot.predicates.CompositeLootItemCondition, net.minecraft.world.level.storage.loot.predicates.LootItemCondition
    public MapCodec<AllOfCondition> codec() {
        return MAP_CODEC;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/predicates/AllOfCondition$Builder.class */
    public static class Builder extends CompositeLootItemCondition.Builder {
        public Builder(final LootItemCondition.Builder... terms) {
            super(terms);
        }

        @Override // net.minecraft.world.level.storage.loot.predicates.LootItemCondition.Builder
        public Builder and(final LootItemCondition.Builder term) {
            addTerm(term);
            return this;
        }

        @Override // net.minecraft.world.level.storage.loot.predicates.CompositeLootItemCondition.Builder
        protected LootItemCondition create(final HolderSet<LootItemCondition> terms) {
            return new AllOfCondition(terms);
        }
    }

    public static Builder allOf(final LootItemCondition.Builder... terms) {
        return new Builder(terms);
    }
}
