package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/SetRandomPotionFunction.class */
public class SetRandomPotionFunction extends LootItemConditionalFunction {
    public static final MapCodec<SetRandomPotionFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(RegistryCodecs.holderSet(Registries.POTION).optionalFieldOf("options").forGetter(f -> {
            return f.options;
        })).apply(i, SetRandomPotionFunction::new);
    });
    private final Optional<HolderSet<Potion>> options;

    private SetRandomPotionFunction(final Optional<Holder<LootItemCondition>> condition, final Optional<HolderSet<Potion>> options) {
        super(condition);
        this.options = options;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public MapCodec<SetRandomPotionFunction> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    protected void validateCustom(final ValidationContext context) {
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public ItemStack run(final ItemStack itemStack, final LootContext context) {
        Optional<? extends Holder<Potion>> potion;
        if (this.options.isPresent()) {
            potion = this.options.get().getRandomElement(context.getRandom());
        } else {
            potion = context.getLevel().registryAccess().lookupOrThrow((ResourceKey) Registries.POTION).getRandom(context.getRandom());
        }
        if (potion.isPresent()) {
            itemStack.update(DataComponents.POTION_CONTENTS, PotionContents.EMPTY, potion.get(), (v0, v1) -> {
                return v0.withPotion(v1);
            });
        }
        return itemStack;
    }

    public static LootItemConditionalFunction.Builder<?> fromTagKey(final HolderSet<Potion> tagKey) {
        return simpleBuilder(conditions -> {
            return new SetRandomPotionFunction(conditions, Optional.of(tagKey));
        });
    }
}
