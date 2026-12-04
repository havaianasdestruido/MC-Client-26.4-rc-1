package net.minecraft.world.level.storage.loot.predicates;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/predicates/ConditionUserBuilder.class */
public interface ConditionUserBuilder<T extends ConditionUserBuilder<T>> {
    T when(Holder<LootItemCondition> condition);

    T unwrap();

    default T when(final LootItemCondition.Builder builder) {
        return when(Holder.direct(builder.build()));
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r0v10, types: [net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder] */
    default <E> T when(final Iterable<E> collection, final Function<E, LootItemCondition.Builder> conditionProvider) {
        T result = unwrap();
        for (E value : collection) {
            result = result.when(conditionProvider.apply(value));
        }
        return result;
    }

    static Optional<Holder<LootItemCondition>> buildCondition(final List<Holder<LootItemCondition>> conditions) {
        if (conditions.isEmpty()) {
            return Optional.empty();
        }
        if (conditions.size() == 1) {
            return Optional.of((Holder) conditions.getFirst());
        }
        return Optional.of(Holder.direct(AllOfCondition.allOf(HolderSet.direct(conditions))));
    }
}
