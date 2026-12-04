package net.minecraft.world.level.storage.loot.functions;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/FunctionUserBuilder.class */
public interface FunctionUserBuilder<T extends FunctionUserBuilder<T>> {
    T apply(Holder<LootItemFunction> function);

    T unwrap();

    default T apply(final LootItemFunction.Builder builder) {
        return apply(Holder.direct(builder.build()));
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r0v10, types: [net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder] */
    default <E> T apply(final Iterable<E> collection, final Function<E, LootItemFunction.Builder> functionProvider) {
        T result = unwrap();
        for (E value : collection) {
            result = result.apply(functionProvider.apply(value));
        }
        return result;
    }

    default <E> T apply(final E[] collection, final Function<E, LootItemFunction.Builder> functionProvider) {
        return apply(Arrays.asList(collection), functionProvider);
    }

    static Optional<Holder<LootItemFunction>> buildFunction(final List<Holder<LootItemFunction>> conditions) {
        if (conditions.isEmpty()) {
            return Optional.empty();
        }
        if (conditions.size() == 1) {
            return Optional.of((Holder) conditions.getFirst());
        }
        return Optional.of(Holder.direct(SequenceFunction.of(conditions)));
    }
}
