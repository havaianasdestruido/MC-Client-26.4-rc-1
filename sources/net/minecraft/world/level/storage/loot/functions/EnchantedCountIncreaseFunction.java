package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/EnchantedCountIncreaseFunction.class */
public class EnchantedCountIncreaseFunction extends LootItemConditionalFunction.ContextUser {
    public static final int NO_LIMIT = 0;
    public static final MapCodec<EnchantedCountIncreaseFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(i.group(Enchantment.CODEC.fieldOf("enchantment").forGetter(f -> {
            return f.enchantment;
        }), ContextFloatProviders.CODEC.fieldOf(ItemInstance.FIELD_COUNT).forGetter(f2 -> {
            return f2.count;
        }), Codec.INT.optionalFieldOf("limit", 0).forGetter(f3 -> {
            return Integer.valueOf(f3.limit);
        }))).apply(i, (v1, v2, v3, v4) -> {
            return new EnchantedCountIncreaseFunction(v1, v2, v3, v4);
        });
    });
    private final Holder<Enchantment> enchantment;
    private final Holder<ContextFloatProvider> count;
    private final int limit;

    private EnchantedCountIncreaseFunction(final Optional<Holder<LootItemCondition>> condition, final Holder<Enchantment> enchantment, final Holder<ContextFloatProvider> count, final int limit) {
        super(condition);
        this.enchantment = enchantment;
        this.count = count;
        this.limit = limit;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction.ContextUser, net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public MapCodec<EnchantedCountIncreaseFunction> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.LootContextUser
    public Set<ContextKey<?>> getRequiredParams() {
        return Set.of(LootContextParams.ATTACKING_ENTITY);
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction.ContextUser, net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public void validateCustom(final ValidationContext context) {
        super.validateCustom(context);
        Validatable.validateHolder(context, ItemInstance.FIELD_COUNT, this.count);
    }

    private boolean hasLimit() {
        return this.limit > 0;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public ItemStack run(final ItemStack itemStack, final LootContext context) {
        Entity killer = (Entity) context.getOptional(LootContextParams.ATTACKING_ENTITY);
        if (killer instanceof LivingEntity) {
            LivingEntity entity = (LivingEntity) killer;
            int level = EnchantmentHelper.getEnchantmentLevel(this.enchantment, entity);
            if (level == 0) {
                return itemStack;
            }
            float addition = level * this.count.value().getFloat(context);
            itemStack.grow(Math.round(addition));
            if (hasLimit()) {
                itemStack.limitSize(this.limit);
            }
        }
        return itemStack;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/EnchantedCountIncreaseFunction$Builder.class */
    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private final Holder<Enchantment> enchantment;
        private final Holder<ContextFloatProvider> count;
        private int limit = 0;

        public Builder(final Holder<Enchantment> enchantment, final Holder<ContextFloatProvider> count) {
            this.enchantment = enchantment;
            this.count = count;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction.Builder
        public Builder getThis() {
            return this;
        }

        public Builder setLimit(final int limit) {
            this.limit = limit;
            return this;
        }

        @Override // net.minecraft.world.level.storage.loot.functions.LootItemFunction.Builder
        public LootItemFunction build() {
            return new EnchantedCountIncreaseFunction(getCondition(), this.enchantment, this.count, this.limit);
        }
    }

    public static Builder lootingMultiplier(final HolderGetter<Enchantment> enchantments, final Holder<ContextFloatProvider> count) {
        return new Builder(enchantments.getOrThrow(Enchantments.LOOTING), count);
    }
}
