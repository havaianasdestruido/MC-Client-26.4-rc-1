package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/SetComponentsFunction.class */
public class SetComponentsFunction extends LootItemConditionalFunction {
    public static final MapCodec<SetComponentsFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(DataComponentPatch.CODEC.fieldOf(ItemInstance.FIELD_COMPONENTS).forGetter(f -> {
            return f.components;
        })).apply(i, SetComponentsFunction::new);
    });
    private final DataComponentPatch components;

    private SetComponentsFunction(final Optional<Holder<LootItemCondition>> condition, final DataComponentPatch components) {
        super(condition);
        this.components = components;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public MapCodec<SetComponentsFunction> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    protected void validateCustom(final ValidationContext context) {
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public ItemStack run(final ItemStack itemStack, final LootContext context) {
        itemStack.applyComponentsAndValidate(this.components);
        return itemStack;
    }

    public static <T> LootItemConditionalFunction.Builder<?> setComponent(final DataComponentType<T> type, final T value) {
        return simpleBuilder(conditions -> {
            return new SetComponentsFunction(conditions, DataComponentPatch.builder().set(type, value).build());
        });
    }
}
