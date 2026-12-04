package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/LootItemFunction.class */
public interface LootItemFunction extends Validatable, BiFunction<ItemStack, LootContext, ItemStack> {

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/LootItemFunction$Builder.class */
    public interface Builder {
        LootItemFunction build();
    }

    MapCodec<? extends LootItemFunction> codec();

    static Consumer<ItemStack> decorate(final Optional<Holder<LootItemFunction>> maybeFunction, final Consumer<ItemStack> output, final LootContext context) {
        if (maybeFunction.isPresent()) {
            Holder<LootItemFunction> function = maybeFunction.get();
            return drop -> {
                output.accept(((LootItemFunction) function.value()).apply(drop, context));
            };
        }
        return output;
    }
}
