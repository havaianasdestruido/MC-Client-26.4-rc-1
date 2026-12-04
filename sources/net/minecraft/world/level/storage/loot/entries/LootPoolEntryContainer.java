package net.minecraft.world.level.storage.loot.entries;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.Products;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.EntryGroup;
import net.minecraft.world.level.storage.loot.entries.SequentialEntry;
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/LootPoolEntryContainer.class */
public abstract class LootPoolEntryContainer implements ComposableEntryContainer, Validatable {
    protected final Optional<Holder<LootItemCondition>> condition;
    protected final Optional<Holder<LootItemFunction>> modifier;

    protected abstract boolean expandRaw(final LootContext context, final Consumer<LootPoolEntry> output);

    public abstract MapCodec<? extends LootPoolEntryContainer> codec();

    /* JADX INFO: Access modifiers changed from: protected */
    public LootPoolEntryContainer(final Optional<Holder<LootItemCondition>> condition, final Optional<Holder<LootItemFunction>> modifier) {
        this.condition = condition;
        this.modifier = modifier;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static <T extends LootPoolEntryContainer> Products.P2<RecordCodecBuilder.Mu<T>, Optional<Holder<LootItemCondition>>, Optional<Holder<LootItemFunction>>> commonFields(final RecordCodecBuilder.Instance<T> i) {
        return i.group(LootItemCondition.CODEC.optionalFieldOf("condition").forGetter(e -> {
            return e.condition;
        }), LootItemFunctions.CODEC.optionalFieldOf("modifier").forGetter(e2 -> {
            return e2.modifier;
        }));
    }

    public void validate(final ValidationContext output) {
        if (Validatable.validateIfConditionCanPass(output, "condition", this.condition)) {
            Validatable.validateHolder(output, "modifier", this.modifier);
        }
    }

    @Override // net.minecraft.world.level.storage.loot.entries.ComposableEntryContainer
    public final boolean expand(final LootContext context, final Consumer<LootPoolEntry> output) {
        if (!canRun(context)) {
            return false;
        }
        return expandRaw(context, adjustOutput(output));
    }

    private Consumer<LootPoolEntry> adjustOutput(final Consumer<LootPoolEntry> output) {
        if (this.modifier.isEmpty()) {
            return output;
        }
        return rawEntry -> {
            output.accept(new LootPoolEntry(this) { // from class: net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.1
                final /* synthetic */ LootPoolEntryContainer this$0;

                {
                    Objects.requireNonNull(this);
                    this.this$0 = this;
                }

                @Override // net.minecraft.world.level.storage.loot.entries.LootPoolEntry
                public int getWeight(final float luck) {
                    return rawEntry.getWeight(luck);
                }

                @Override // net.minecraft.world.level.storage.loot.entries.LootPoolEntry
                public void createItemStack(final Consumer<ItemStack> output2, final LootContext context) {
                    rawEntry.createItemStack(LootItemFunction.decorate(this.this$0.modifier, output2, context), context);
                }
            });
        };
    }

    private boolean canRun(final LootContext context) {
        return this.condition.isEmpty() || this.condition.get().value().test(context);
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/LootPoolEntryContainer$Builder.class */
    public static abstract class Builder<T extends Builder<T>> implements ConditionUserBuilder<T>, FunctionUserBuilder<T> {
        private final ImmutableList.Builder<Holder<LootItemCondition>> conditions = ImmutableList.builder();
        private final ImmutableList.Builder<Holder<LootItemFunction>> modifiers = ImmutableList.builder();

        /* JADX INFO: Access modifiers changed from: protected */
        public abstract T getThis();

        public abstract LootPoolEntryContainer build();

        @Override // net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder
        public /* bridge */ /* synthetic */ ConditionUserBuilder when(final Holder condition) {
            return when((Holder<LootItemCondition>) condition);
        }

        @Override // net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder
        public /* bridge */ /* synthetic */ FunctionUserBuilder apply(final Holder function) {
            return apply((Holder<LootItemFunction>) function);
        }

        @Override // net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder
        public T when(final Holder<LootItemCondition> condition) {
            this.conditions.add(condition);
            return getThis();
        }

        @Override // net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder
        public T apply(final Holder<LootItemFunction> function) {
            this.modifiers.add(function);
            return getThis();
        }

        @Override // net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder, net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder
        public final T unwrap() {
            return getThis();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        public Optional<Holder<LootItemCondition>> getCondition() {
            return ConditionUserBuilder.buildCondition(this.conditions.build());
        }

        /* JADX INFO: Access modifiers changed from: protected */
        public Optional<Holder<LootItemFunction>> getModifier() {
            return FunctionUserBuilder.buildFunction(this.modifiers.build());
        }

        public AlternativesEntry.Builder otherwise(final Builder<?> other) {
            return new AlternativesEntry.Builder(this, other);
        }

        public EntryGroup.Builder append(final Builder<?> other) {
            return new EntryGroup.Builder(this, other);
        }

        public SequentialEntry.Builder then(final Builder<?> other) {
            return new SequentialEntry.Builder(this, other);
        }
    }
}
