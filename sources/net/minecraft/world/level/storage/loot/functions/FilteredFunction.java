package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/FilteredFunction.class */
public class FilteredFunction extends LootItemConditionalFunction {
    public static final MapCodec<FilteredFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(i.group(ItemPredicate.CODEC.fieldOf("item_filter").forGetter(f -> {
            return f.filter;
        }), LootItemFunctions.CODEC.optionalFieldOf("on_pass").forGetter(f2 -> {
            return f2.onPass;
        }), LootItemFunctions.CODEC.optionalFieldOf("on_fail").forGetter(f3 -> {
            return f3.onFail;
        }))).apply(i, FilteredFunction::new);
    });
    private final ItemPredicate filter;
    private final Optional<Holder<LootItemFunction>> onPass;
    private final Optional<Holder<LootItemFunction>> onFail;

    private FilteredFunction(final Optional<Holder<LootItemCondition>> condition, final ItemPredicate filter, final Optional<Holder<LootItemFunction>> onPass, final Optional<Holder<LootItemFunction>> onFail) {
        super(condition);
        this.filter = filter;
        this.onPass = onPass;
        this.onFail = onFail;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public MapCodec<FilteredFunction> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public ItemStack run(final ItemStack itemStack, final LootContext context) {
        Optional<Holder<LootItemFunction>> function = this.filter.test((ItemInstance) itemStack) ? this.onPass : this.onFail;
        if (function.isPresent()) {
            return function.get().value().apply(itemStack, context);
        }
        return itemStack;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public void validateCustom(final ValidationContext context) {
        Validatable.validateHolder(context, "on_pass", this.onPass);
        Validatable.validateHolder(context, "on_fail", this.onFail);
    }

    public static Builder filtered(final ItemPredicate predicate) {
        return new Builder(predicate);
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/FilteredFunction$Builder.class */
    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private final ItemPredicate itemPredicate;
        private Optional<Holder<LootItemFunction>> onPass = Optional.empty();
        private Optional<Holder<LootItemFunction>> onFail = Optional.empty();

        private Builder(final ItemPredicate itemPredicate) {
            this.itemPredicate = itemPredicate;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction.Builder
        public Builder getThis() {
            return this;
        }

        public Builder onPass(final LootItemFunction onPass) {
            this.onPass = Optional.of(Holder.direct(onPass));
            return this;
        }

        public Builder onFail(final LootItemFunction onFail) {
            this.onFail = Optional.of(Holder.direct(onFail));
            return this;
        }

        @Override // net.minecraft.world.level.storage.loot.functions.LootItemFunction.Builder
        public LootItemFunction build() {
            return new FilteredFunction(getCondition(), this.itemPredicate, this.onPass, this.onFail);
        }
    }
}
