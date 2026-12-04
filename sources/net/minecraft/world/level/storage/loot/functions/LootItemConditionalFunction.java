package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.Products;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootContextUser;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/LootItemConditionalFunction.class */
public abstract class LootItemConditionalFunction implements LootItemFunction {
    protected final Optional<Holder<LootItemCondition>> condition;

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public abstract MapCodec<? extends LootItemConditionalFunction> codec();

    protected abstract ItemStack run(final ItemStack itemStack, final LootContext context);

    protected abstract void validateCustom(final ValidationContext context);

    /* JADX INFO: Access modifiers changed from: protected */
    public LootItemConditionalFunction(final Optional<Holder<LootItemCondition>> condition) {
        this.condition = condition;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static <T extends LootItemConditionalFunction> Products.P1<RecordCodecBuilder.Mu<T>, Optional<Holder<LootItemCondition>>> commonFields(final RecordCodecBuilder.Instance<T> i) {
        return i.group(LootItemCondition.CODEC.optionalFieldOf("condition").forGetter(f -> {
            return f.condition;
        }));
    }

    @Override // java.util.function.BiFunction
    public final ItemStack apply(final ItemStack itemStack, final LootContext context) {
        return (this.condition.isEmpty() || this.condition.get().value().test(context)) ? run(itemStack, context) : itemStack;
    }

    @Override // net.minecraft.world.level.storage.loot.Validatable
    public final void validate(final ValidationContext context) {
        if (Validatable.validateIfConditionCanPass(context, "condition", this.condition)) {
            validateCustom(context);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/LootItemConditionalFunction$ContextUser.class */
    public static abstract class ContextUser extends LootItemConditionalFunction implements LootContextUser {
        @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
        public abstract MapCodec<? extends ContextUser> codec();

        @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, java.util.function.BiFunction
        public /* bridge */ /* synthetic */ ItemStack apply(final ItemStack itemStack, final LootContext context) {
            return super.apply(itemStack, context);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        public ContextUser(final Optional<Holder<LootItemCondition>> condition) {
            super(condition);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
        public void validateCustom(final ValidationContext context) {
            validateContextUsage(context);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/LootItemConditionalFunction$Builder.class */
    public static abstract class Builder<T extends Builder<T>> implements LootItemFunction.Builder, ConditionUserBuilder<T> {
        private final ImmutableList.Builder<Holder<LootItemCondition>> conditions = ImmutableList.builder();

        protected abstract T getThis();

        @Override // net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder
        public /* bridge */ /* synthetic */ ConditionUserBuilder when(final Holder condition) {
            return when((Holder<LootItemCondition>) condition);
        }

        @Override // net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder
        public T when(final Holder<LootItemCondition> condition) {
            this.conditions.add(condition);
            return getThis();
        }

        @Override // net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder
        public final T unwrap() {
            return getThis();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        public Optional<Holder<LootItemCondition>> getCondition() {
            return ConditionUserBuilder.buildCondition(this.conditions.build());
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/LootItemConditionalFunction$DummyBuilder.class */
    private static final class DummyBuilder extends Builder<DummyBuilder> {
        private final Function<Optional<Holder<LootItemCondition>>, LootItemFunction> constructor;

        public DummyBuilder(final Function<Optional<Holder<LootItemCondition>>, LootItemFunction> constructor) {
            this.constructor = constructor;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction.Builder
        public DummyBuilder getThis() {
            return this;
        }

        @Override // net.minecraft.world.level.storage.loot.functions.LootItemFunction.Builder
        public LootItemFunction build() {
            return this.constructor.apply(getCondition());
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static Builder<?> simpleBuilder(final Function<Optional<Holder<LootItemCondition>>, LootItemFunction> constructor) {
        return new DummyBuilder(constructor);
    }
}
