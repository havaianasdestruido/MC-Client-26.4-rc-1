package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/DiscardItem.class */
public class DiscardItem extends LootItemConditionalFunction {
    public static final MapCodec<DiscardItem> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).apply(i, DiscardItem::new);
    });

    protected DiscardItem(final Optional<Holder<LootItemCondition>> condition) {
        super(condition);
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public MapCodec<DiscardItem> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    protected void validateCustom(final ValidationContext context) {
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    protected ItemStack run(final ItemStack itemStack, final LootContext context) {
        return ItemStack.EMPTY;
    }

    public static LootItemConditionalFunction.Builder<?> discardItem() {
        return simpleBuilder(DiscardItem::new);
    }
}
