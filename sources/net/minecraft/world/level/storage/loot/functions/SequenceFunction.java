package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/SequenceFunction.class */
public class SequenceFunction extends LootItemConditionalFunction {
    private static final BiFunction<ItemStack, LootContext, ItemStack> IDENTITY = stack, lootContext -> {
        return stack;
    };
    public static final MapCodec<SequenceFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(LootItemFunctions.LIST_CODEC.fieldOf("functions").forGetter(f -> {
            return f.functions;
        })).apply(i, SequenceFunction::new);
    });
    public static final Codec<SequenceFunction> INLINE_CODEC = LootItemFunctions.LIST_CODEC.xmap(SequenceFunction::new, f -> {
        return f.functions;
    });
    private final HolderSet<LootItemFunction> functions;
    private final BiFunction<ItemStack, LootContext, ItemStack> compositeFunction;

    public SequenceFunction(final HolderSet<LootItemFunction> functions) {
        this(Optional.empty(), functions);
    }

    public SequenceFunction(final Optional<Holder<LootItemCondition>> condition, final HolderSet<LootItemFunction> functions) {
        super(condition);
        this.functions = functions;
        this.compositeFunction = compose(functions);
    }

    public boolean canUseInlineCodec() {
        return this.condition.isEmpty();
    }

    private static BiFunction<ItemStack, LootContext, ItemStack> compose(final HolderSet<LootItemFunction> functions) {
        if (!functions.isBound()) {
            return itemStack, context -> {
                Iterator i$ = functions.iterator();
                while (i$.hasNext()) {
                    Holder<LootItemFunction> function = (Holder) i$.next();
                    itemStack = function.value().apply(itemStack, context);
                }
                return itemStack;
            };
        }
        switch (functions.size()) {
            case 0:
                return IDENTITY;
            case 1:
                Holder<LootItemFunction> function = functions.get(0);
                return stack, context2 -> {
                    return ((LootItemFunction) function.value()).apply(stack, context2);
                };
            case 2:
                Holder<LootItemFunction> first = functions.get(0);
                Holder<LootItemFunction> second = functions.get(1);
                return itemStack2, context3 -> {
                    return ((LootItemFunction) second.value()).apply(((LootItemFunction) first.value()).apply(itemStack2, context3), context3);
                };
            default:
                return itemStack3, context4 -> {
                    Iterator i$ = functions.iterator();
                    while (i$.hasNext()) {
                        Holder<LootItemFunction> function2 = (Holder) i$.next();
                        itemStack3 = function2.value().apply(itemStack3, context4);
                    }
                    return itemStack3;
                };
        }
    }

    public static SequenceFunction of(final List<Holder<LootItemFunction>> functions) {
        return new SequenceFunction(Optional.empty(), HolderSet.direct(functions));
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public ItemStack run(final ItemStack stack, final LootContext context) {
        return this.compositeFunction.apply(stack, context);
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public void validateCustom(final ValidationContext output) {
        Validatable.validateHolderSet(output, "functions", this.functions);
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public MapCodec<SequenceFunction> codec() {
        return MAP_CODEC;
    }
}
