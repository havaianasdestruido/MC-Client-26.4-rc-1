package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/SetPotionFunction.class */
public class SetPotionFunction extends LootItemConditionalFunction {
    public static final MapCodec<SetPotionFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(Potion.CODEC.fieldOf("id").forGetter(f -> {
            return f.potion;
        })).apply(i, SetPotionFunction::new);
    });
    private final Holder<Potion> potion;

    private SetPotionFunction(final Optional<Holder<LootItemCondition>> condition, final Holder<Potion> potion) {
        super(condition);
        this.potion = potion;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public MapCodec<SetPotionFunction> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    protected void validateCustom(final ValidationContext context) {
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public ItemStack run(final ItemStack itemStack, final LootContext context) {
        itemStack.update(DataComponents.POTION_CONTENTS, PotionContents.EMPTY, this.potion, (v0, v1) -> {
            return v0.withPotion(v1);
        });
        return itemStack;
    }

    public static LootItemConditionalFunction.Builder<?> setPotion(final Holder<Potion> value) {
        return simpleBuilder(conditions -> {
            return new SetPotionFunction(conditions, value);
        });
    }
}
