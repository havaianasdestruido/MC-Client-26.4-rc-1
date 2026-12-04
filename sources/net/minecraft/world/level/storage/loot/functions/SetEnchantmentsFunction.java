package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/SetEnchantmentsFunction.class */
public class SetEnchantmentsFunction extends LootItemConditionalFunction {
    public static final MapCodec<SetEnchantmentsFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(i.group(Codec.unboundedMap(Enchantment.CODEC, ContextIntProviders.CODEC).optionalFieldOf("enchantments", Map.of()).forGetter(f -> {
            return f.enchantments;
        }), Codec.BOOL.optionalFieldOf("add", false).forGetter(f2 -> {
            return Boolean.valueOf(f2.add);
        }))).apply(i, (v1, v2, v3) -> {
            return new SetEnchantmentsFunction(v1, v2, v3);
        });
    });
    private final Map<Holder<Enchantment>, Holder<ContextIntProvider>> enchantments;
    private final boolean add;

    private SetEnchantmentsFunction(final Optional<Holder<LootItemCondition>> condition, final Map<Holder<Enchantment>, Holder<ContextIntProvider>> enchantments, final boolean add) {
        super(condition);
        this.enchantments = Map.copyOf(enchantments);
        this.add = add;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public MapCodec<SetEnchantmentsFunction> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public void validateCustom(final ValidationContext context) {
        this.enchantments.forEach(enchantment, holder -> {
            ((ContextIntProvider) holder.value()).validate(context.forMapField("enchantments", enchantment.getRegisteredName()));
        });
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public ItemStack run(ItemStack itemStack, final LootContext context) {
        if (itemStack.is((ItemStack) Items.BOOK)) {
            itemStack = itemStack.transmuteCopy(Items.ENCHANTED_BOOK);
        }
        EnchantmentHelper.updateEnchantments(itemStack, enchantments -> {
            if (this.add) {
                this.enchantments.forEach(enchantment, levelProvider -> {
                    enchantments.set(enchantment, Math.clamp(enchantments.getLevel(enchantment) + ((ContextIntProvider) levelProvider.value()).getInt(context), 0, 255));
                });
            } else {
                this.enchantments.forEach(enchantment2, levelProvider2 -> {
                    enchantments.set(enchantment2, Math.clamp(((ContextIntProvider) levelProvider2.value()).getInt(context), 0, 255));
                });
            }
        });
        return itemStack;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/SetEnchantmentsFunction$Builder.class */
    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private final ImmutableMap.Builder<Holder<Enchantment>, Holder<ContextIntProvider>> enchantments;
        private final boolean add;

        public Builder() {
            this(false);
        }

        public Builder(final boolean add) {
            this.enchantments = ImmutableMap.builder();
            this.add = add;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction.Builder
        public Builder getThis() {
            return this;
        }

        public Builder withEnchantment(final Holder<Enchantment> enchantment, final Holder<ContextIntProvider> levelProvider) {
            this.enchantments.put(enchantment, levelProvider);
            return this;
        }

        @Override // net.minecraft.world.level.storage.loot.functions.LootItemFunction.Builder
        public LootItemFunction build() {
            return new SetEnchantmentsFunction(getCondition(), this.enchantments.build(), this.add);
        }
    }
}
