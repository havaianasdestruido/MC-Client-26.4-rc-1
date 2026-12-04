package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/SetItemCountFunction.class */
public class SetItemCountFunction extends LootItemConditionalFunction {
    public static final MapCodec<SetItemCountFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(i.group(ContextIntProviders.CODEC.fieldOf(ItemInstance.FIELD_COUNT).forGetter(f -> {
            return f.count;
        }), Codec.BOOL.optionalFieldOf("add", false).forGetter(f2 -> {
            return Boolean.valueOf(f2.add);
        }))).apply(i, (v1, v2, v3) -> {
            return new SetItemCountFunction(v1, v2, v3);
        });
    });
    private final Holder<ContextIntProvider> count;
    private final boolean add;

    private SetItemCountFunction(final Optional<Holder<LootItemCondition>> condition, final Holder<ContextIntProvider> count, final boolean add) {
        super(condition);
        this.count = count;
        this.add = add;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public MapCodec<SetItemCountFunction> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public void validateCustom(final ValidationContext context) {
        Validatable.validateHolder(context, ItemInstance.FIELD_COUNT, this.count);
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public ItemStack run(final ItemStack itemStack, final LootContext context) {
        int base = this.add ? itemStack.getCount() : 0;
        itemStack.setCount(base + this.count.value().getInt(context));
        return itemStack;
    }

    public static LootItemConditionalFunction.Builder<?> setCount(final Holder<ContextIntProvider> count) {
        return simpleBuilder(conditions -> {
            return new SetItemCountFunction(conditions, count, false);
        });
    }

    public static LootItemConditionalFunction.Builder<?> setCount(final Holder<ContextIntProvider> count, final boolean add) {
        return simpleBuilder(conditions -> {
            return new SetItemCountFunction(conditions, count, add);
        });
    }
}
