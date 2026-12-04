package net.minecraft.world.level.storage.loot.functions;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/SmeltItemFunction.class */
public class SmeltItemFunction extends LootItemConditionalFunction {
    private final boolean useInputCount;
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final MapCodec<SmeltItemFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(Codec.BOOL.optionalFieldOf("use_input_count", true).forGetter(o -> {
            return Boolean.valueOf(o.useInputCount);
        })).apply(i, (v1, v2) -> {
            return new SmeltItemFunction(v1, v2);
        });
    });

    private SmeltItemFunction(final Optional<Holder<LootItemCondition>> condition, final boolean useInputCount) {
        super(condition);
        this.useInputCount = useInputCount;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public MapCodec<SmeltItemFunction> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    protected void validateCustom(final ValidationContext context) {
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public ItemStack run(final ItemStack itemStack, final LootContext context) {
        if (itemStack.isEmpty()) {
            return itemStack;
        }
        SingleRecipeInput input = new SingleRecipeInput(itemStack);
        Optional<RecipeHolder<SmeltingRecipe>> recipe = context.getLevel().recipeAccess().getRecipeFor(RecipeType.SMELTING, input, context.getLevel());
        if (recipe.isPresent()) {
            ItemStack result = recipe.get().value().assemble(input);
            if (!result.isEmpty()) {
                int newCount = (this.useInputCount ? itemStack.count() : 1) * result.getCount();
                return result.copyWithCount(Math.min(newCount, result.getMaxStackSize()));
            }
        }
        LOGGER.warn("Couldn't smelt {} because there is no smelting recipe", itemStack);
        return itemStack;
    }

    public static LootItemConditionalFunction.Builder<?> smelted() {
        return smelted(true);
    }

    public static LootItemConditionalFunction.Builder<?> smelted(final boolean useInputCount) {
        return simpleBuilder(predicates -> {
            return new SmeltItemFunction(predicates, useInputCount);
        });
    }
}
